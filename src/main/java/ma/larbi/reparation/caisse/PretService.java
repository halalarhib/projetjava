package ma.larbi.reparation.caisse;

import java.time.LocalDateTime;

import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.commun.Saisie;
import ma.larbi.reparation.modele.Caisse;
import ma.larbi.reparation.modele.Pret;
import ma.larbi.reparation.modele.TypeMouvement;

public final class PretService {
    private PretService() { }

    /** Emprunte à la caisse d'un autre réparateur : l'argent passe d'une caisse à l'autre. */
    public static void emprunterACaisse(int reparateurId, int reparateurPreteurId, double montant) {
        if (reparateurId == reparateurPreteurId) throw new ErreurMetier("Choisissez la caisse d'un autre réparateur.");
        Bdd.transaction(cn -> {
            // Toujours verrouiller dans le même ordre, sinon deux prêts croisés se bloquent
            Caisse premiere = CaisseService.verrouiller(cn, Math.min(reparateurId, reparateurPreteurId));
            Caisse seconde = CaisseService.verrouiller(cn, Math.max(reparateurId, reparateurPreteurId));
            Caisse emprunteuse = reparateurId < reparateurPreteurId ? premiere : seconde;
            Caisse preteuse = emprunteuse == premiere ? seconde : premiere;
            if (preteuse.isCloturee()) throw new ErreurMetier("La caisse prêteuse est clôturée.");
            if (preteuse.getSolde() < montant) throw new ErreurMetier("La caisse prêteuse ne contient pas assez d'argent.");
            String preteur = "Caisse de " + preteuse.getReparateur().getNomComplet();
            CaisseService.encaisser(cn, emprunteuse, montant, TypeMouvement.PRET_RECU, "Prêt : " + preteur, null);
            CaisseService.retirer(cn, preteuse, montant, TypeMouvement.RETRAIT,
                    "Prêt accordé à " + emprunteuse.getReparateur().getNomComplet(), null);
            return Bdd.inserer(cn, "INSERT INTO pret (caisse_id, caisse_preteuse_id, preteur, montant, date_pret) VALUES (?, ?, ?, ?, ?)",
                    emprunteuse.getId(), preteuse.getId(), preteur, montant, LocalDateTime.now());
        });
    }

    /** Emprunte à une autre personne, hors de la plateforme. */
    public static void emprunterAPersonne(int reparateurId, String personne, double montant) {
        String preteur = Saisie.obligatoire(personne, "Nom du prêteur", 100);
        Bdd.transaction(cn -> {
            Caisse c = CaisseService.verrouiller(cn, reparateurId);
            CaisseService.encaisser(cn, c, montant, TypeMouvement.PRET_RECU, "Prêt : " + preteur, null);
            return Bdd.inserer(cn, "INSERT INTO pret (caisse_id, preteur, montant, date_pret) VALUES (?, ?, ?, ?)",
                    c.getId(), preteur, montant, LocalDateTime.now());
        });
    }

    public static void rembourser(int reparateurId, int pretId) {
        Bdd.transaction(cn -> {
            int[] caisses = Bdd.trouver(cn, "SELECT p.caisse_id, COALESCE(p.caisse_preteuse_id, 0) FROM pret p JOIN caisse c ON c.id = p.caisse_id "
                    + "WHERE p.id = ? AND c.reparateur_id = ?", rs -> new int[] { rs.getInt(1), rs.getInt(2) }, pretId, reparateurId);
            if (caisses == null) throw new ErreurMetier("Ce prêt n'existe pas dans votre caisse.");
            int[] ordre = caisses.clone();
            java.util.Arrays.sort(ordre);
            Caisse emprunteuse = null;
            for (int id : ordre) {
                if (id == 0) continue;
                Caisse c = CaisseService.verrouillerParId(cn, id);
                if (id == caisses[0]) emprunteuse = c;
            }
            Pret p = Bdd.trouver(cn, "SELECT * FROM pret WHERE id = ? FOR UPDATE", rs -> new Pret(rs.getInt("id"), rs.getDouble("montant"),
                    rs.getObject("date_pret", LocalDateTime.class), rs.getBoolean("rembourse"),
                    rs.getObject("caisse_preteuse_id", Integer.class), rs.getString("preteur")), pretId);
            if (p.rembourse()) throw new ErreurMetier("Ce prêt est déjà remboursé.");
            CaisseService.retirer(cn, emprunteuse, p.montant(), TypeMouvement.REMBOURSEMENT_PRET, "Remboursement : " + p.preteur(), null);
            if (p.caissePreteuseId() != null) {
                // Accepté même si la caisse prêteuse est clôturée : le montant comptera dans sa prochaine journée
                CaisseService.enregistrer(cn, p.caissePreteuseId(), p.montant(), TypeMouvement.ENCAISSEMENT,
                        "Prêt rendu par " + emprunteuse.getReparateur().getNomComplet(), null);
            }
            return Bdd.modifier(cn, "UPDATE pret SET rembourse = TRUE WHERE id = ?", pretId);
        });
    }
}
