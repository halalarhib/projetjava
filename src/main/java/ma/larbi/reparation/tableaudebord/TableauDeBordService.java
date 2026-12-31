package ma.larbi.reparation.tableaudebord;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.reparations.ReparationService;

public final class TableauDeBordService {
    private static final String FILTRE = " JOIN utilisateur u ON u.id = %s JOIN boutique b ON b.id = u.boutique_id "
            + "WHERE b.proprietaire_id = ? AND (? = 0 OR b.id = ?) ";

    /** encaissements : montant de chacun des 7 derniers jours, aujourd'hui en dernier. */
    public record Activite(int enCours, int terminees, int livrees, double partDuJour,
                           Map<LocalDate, Double> encaissements, List<Reparation> recentes) {

        public double totalPeriode() { return encaissements.values().stream().mapToDouble(Double::doubleValue).sum(); }

        public double encaisseAujourdhui() { return encaissements.getOrDefault(LocalDate.now(), 0.0); }
    }

    private TableauDeBordService() { }

    /** boutiqueId 0 = toutes les boutiques. */
    public static Activite suivreActivite(int proprietaireId, int boutiqueId) {
        LocalDate aujourdhui = LocalDate.now();
        LocalDate debut = aujourdhui.minusDays(6);
        List<Reparation> recentes = ReparationService.recentes(proprietaireId, boutiqueId, 6);
        return Bdd.transaction(cn -> {
            int[] n = Bdd.trouver(cn, "SELECT COALESCE(SUM(r.etat IN ('EN_COURS','BLOQUE')), 0), COALESCE(SUM(r.etat = 'TERMINE'), 0), "
                    + "COALESCE(SUM(r.etat = 'LIVRE' AND r.date_maj >= ?), 0) FROM reparation r" + FILTRE.formatted("r.reparateur_id"),
                    rs -> new int[] { rs.getInt(1), rs.getInt(2), rs.getInt(3) }, debut, proprietaireId, boutiqueId, boutiqueId);

            String mouvements = " FROM mouvement m JOIN caisse c ON c.id = m.caisse_id" + FILTRE.formatted("c.reparateur_id")
                    + "AND m.reparation_id IS NOT NULL AND m.date_mouvement >= ? ";
            Map<LocalDate, Double> jours = new LinkedHashMap<>();
            for (LocalDate j = debut; !j.isAfter(aujourdhui); j = j.plusDays(1)) jours.put(j, 0.0);
            Bdd.lister(cn, "SELECT DATE(m.date_mouvement), SUM(m.montant)" + mouvements + "AND m.type = 'ENCAISSEMENT' GROUP BY DATE(m.date_mouvement)",
                    rs -> jours.replace(rs.getObject(1, LocalDate.class), rs.getDouble(2)), proprietaireId, boutiqueId, boutiqueId, debut);

            double part = Bdd.lister(cn, "SELECT SUM(IF(m.type = 'ENCAISSEMENT', m.montant, -m.montant)) * (100 - u.pourcentage) / 100"
                    + mouvements + "GROUP BY u.id, u.pourcentage", rs -> Math.max(0, rs.getDouble(1)), proprietaireId, boutiqueId, boutiqueId, aujourdhui)
                    .stream().mapToDouble(Double::doubleValue).sum();
            return new Activite(n[0], n[1], n[2], Argent.arrondir(part), jours, recentes);
        });
    }
}
