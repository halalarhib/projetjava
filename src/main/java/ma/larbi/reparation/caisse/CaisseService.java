package ma.larbi.reparation.caisse;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.commun.Saisie;
import ma.larbi.reparation.modele.Boutique;
import ma.larbi.reparation.modele.Caisse;
import ma.larbi.reparation.modele.Mouvement;
import ma.larbi.reparation.modele.Pret;
import ma.larbi.reparation.modele.Reparateur;
import ma.larbi.reparation.modele.TypeMouvement;

public final class CaisseService {
    private static final String SELECTION = "SELECT c.*, u.nom, u.prenom, u.pourcentage, u.actif, b.id AS b_id, b.nom AS b_nom, "
            + "b.ville AS b_ville FROM caisse c JOIN utilisateur u ON u.id = c.reparateur_id JOIN boutique b ON b.id = u.boutique_id ";

    private CaisseService() { }

    // ----- Consultation -----

    public static Caisse parReparateur(int reparateurId) {
        return Bdd.transaction(cn -> completer(cn, Bdd.trouver(cn, SELECTION + "WHERE c.reparateur_id = ?", CaisseService::lire, reparateurId)));
    }

    /** Caisses de tous les réparateurs du propriétaire. */
    public static List<Caisse> listerPourProprietaire(int proprietaireId) {
        return Bdd.transaction(cn -> {
            List<Caisse> caisses = Bdd.lister(cn, SELECTION + "WHERE b.proprietaire_id = ? ORDER BY b.nom, u.nom", CaisseService::lire, proprietaireId);
            for (Caisse c : caisses) completer(cn, c);
            return caisses;
        });
    }

    /** Caisses ouvertes et non vides des autres réparateurs du même propriétaire. */
    public static List<Caisse> listerPreteuses(int reparateurId) {
        return Bdd.transaction(cn -> Bdd.lister(cn, SELECTION + "WHERE c.reparateur_id <> ? AND u.actif AND NOT c.cloturee AND c.solde > 0 "
                + "AND b.proprietaire_id = (SELECT b2.proprietaire_id FROM utilisateur u2 JOIN boutique b2 ON b2.id = u2.boutique_id WHERE u2.id = ?) "
                + "ORDER BY u.nom", CaisseService::lire, reparateurId, reparateurId));
    }

    // ----- Opérations du réparateur -----

    public static void apporter(int reparateurId, double montant, String motif) {
        String libelle = Saisie.obligatoire(motif, "Motif", 150);
        Bdd.transaction(cn -> {
            encaisser(cn, verrouiller(cn, reparateurId), montant, TypeMouvement.ENCAISSEMENT, libelle, null);
            return null;
        });
    }

    public static void retirer(int reparateurId, double montant, String motif) {
        String libelle = Saisie.obligatoire(motif, "Motif", 150);
        Bdd.transaction(cn -> {
            retirer(cn, verrouiller(cn, reparateurId), montant, TypeMouvement.RETRAIT, libelle, null);
            return null;
        });
    }

    public static void ouvrir(int reparateurId) {
        Bdd.transaction(cn -> Bdd.modifier(cn, "UPDATE caisse SET cloturee = FALSE WHERE reparateur_id = ?", reparateurId));
    }

    /** Enregistre l'écart entre l'argent compté et le solde, puis rembourse tous les prêts en cours. */
    public static void regulariser(int reparateurId, double especesComptees) {
        // L'écart est enregistré même si un remboursement échoue ensuite faute d'argent
        Bdd.transaction(cn -> {
            Caisse c = verrouiller(cn, reparateurId);
            double ecart = Argent.arrondir(especesComptees - c.getSolde());
            if (ecart > 0) encaisser(cn, c, ecart, TypeMouvement.ENCAISSEMENT, "Régularisation : excédent", null);
            if (ecart < 0) retirer(cn, c, -ecart, TypeMouvement.RETRAIT, "Régularisation : manque", null);
            return null;
        });
        for (Pret p : parReparateur(reparateurId).getPrets()) {
            if (!p.rembourse()) PretService.rembourser(reparateurId, p.id());
        }
    }

    /** Clôture de fin de journée : la part du propriétaire sort de la caisse, le reste y demeure. */
    public static double cloturer(int reparateurId, double especesComptees) {
        return Bdd.transaction(cn -> {
            Caisse c = completer(cn, verrouiller(cn, reparateurId));
            if (!Argent.egal(especesComptees, c.getSolde())) {
                throw new ErreurMetier("L'argent compté est différent du solde. Régularisez la caisse avant de clôturer.");
            }
            double recettes = c.calculerRecettes();
            double part = c.calculerPartProprietaire();
            double solde = c.getSolde();
            if (part > 0 && !c.isCloturee() && c.verifierCaisseNette()) {
                retirer(cn, c, part, TypeMouvement.RETRAIT, "Part du propriétaire", null);
            }
            c.cloturer();
            int clotureId = Bdd.inserer(cn, "INSERT INTO cloture (caisse_id, date_cloture, solde, recettes, part_proprietaire) VALUES (?, ?, ?, ?, ?)",
                    c.getId(), LocalDateTime.now(), solde, recettes, part);
            Bdd.modifier(cn, "UPDATE mouvement SET cloture_id = ? WHERE caisse_id = ? AND cloture_id IS NULL", clotureId, c.getId());
            Bdd.modifier(cn, "UPDATE caisse SET cloturee = TRUE WHERE id = ?", c.getId());
            return part;
        });
    }

    // ----- Briques utilisées par les autres modules, à l'intérieur de leur transaction -----

    /** Réserve la caisse jusqu'à la fin de la transaction pour éviter deux modifications en même temps. */
    public static Caisse verrouiller(Connection cn, int reparateurId) throws SQLException {
        return Bdd.trouver(cn, SELECTION + "WHERE c.reparateur_id = ? FOR UPDATE", CaisseService::lire, reparateurId);
    }

    static Caisse verrouillerParId(Connection cn, int caisseId) throws SQLException {
        return Bdd.trouver(cn, SELECTION + "WHERE c.id = ? FOR UPDATE", CaisseService::lire, caisseId);
    }

    public static void encaisser(Connection cn, Caisse c, double montant, TypeMouvement type, String libelle, Integer reparationId) throws SQLException {
        c.encaisser(montant);
        enregistrer(cn, c.getId(), montant, type, libelle, reparationId);
    }

    public static void retirer(Connection cn, Caisse c, double montant, TypeMouvement type, String libelle, Integer reparationId) throws SQLException {
        c.retirer(montant);
        enregistrer(cn, c.getId(), montant, type, libelle, reparationId);
    }

    static void enregistrer(Connection cn, int caisseId, double montant, TypeMouvement type, String libelle, Integer reparationId) throws SQLException {
        Bdd.inserer(cn, "INSERT INTO mouvement (caisse_id, date_mouvement, montant, type, libelle, reparation_id) VALUES (?, ?, ?, ?, ?, ?)",
                caisseId, LocalDateTime.now(), montant, type, libelle, reparationId);
        Bdd.modifier(cn, "UPDATE caisse SET solde = solde + ? WHERE id = ?", type.estEntree() ? montant : -montant, caisseId);
    }

    private static Caisse completer(Connection cn, Caisse c) throws SQLException {
        c.getMouvements().addAll(Bdd.lister(cn, "SELECT * FROM mouvement WHERE caisse_id = ? AND cloture_id IS NULL ORDER BY date_mouvement DESC, id DESC",
                rs -> new Mouvement(rs.getObject("date_mouvement", LocalDateTime.class), rs.getDouble("montant"),
                        TypeMouvement.valueOf(rs.getString("type")), rs.getString("libelle"), rs.getObject("reparation_id", Integer.class)), c.getId()));
        c.getPrets().addAll(Bdd.lister(cn, "SELECT * FROM pret WHERE caisse_id = ? ORDER BY rembourse, date_pret DESC, id DESC",
                rs -> new Pret(rs.getInt("id"), rs.getDouble("montant"), rs.getObject("date_pret", LocalDateTime.class),
                        rs.getBoolean("rembourse"), rs.getObject("caisse_preteuse_id", Integer.class), rs.getString("preteur")), c.getId()));
        return c;
    }

    private static Caisse lire(ResultSet rs) throws SQLException {
        Reparateur r = new Reparateur();
        r.setId(rs.getInt("reparateur_id"));
        r.setNom(rs.getString("nom"));
        r.setPrenom(rs.getString("prenom"));
        r.setActif(rs.getBoolean("actif"));
        r.setPourcentage(rs.getDouble("pourcentage"));
        Boutique b = new Boutique();
        b.setId(rs.getInt("b_id"));
        b.modifierInfos(rs.getString("b_nom"), rs.getString("b_ville"), null, null, null);
        r.setBoutique(b);
        return new Caisse(rs.getInt("id"), r, rs.getDouble("solde"), rs.getBoolean("cloturee"));
    }
}
