package ma.larbi.reparation.reparations;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import ma.larbi.reparation.caisse.CaisseService;
import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.commun.Saisie;
import ma.larbi.reparation.modele.Appareil;
import ma.larbi.reparation.modele.Client;
import ma.larbi.reparation.modele.EtatReparation;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.modele.TypeAppareil;
import ma.larbi.reparation.modele.TypeMouvement;

public final class ReparationService {
    private static final String SELECTION = "SELECT r.*, c.nom AS c_nom, c.telephone, b.nom AS b_nom, a.id AS a_id, a.type, a.modele, a.cause, "
            + "a.cout, a.avance, a.etat AS a_etat FROM reparation r JOIN client c ON c.id = r.client_id "
            + "JOIN utilisateur u ON u.id = r.reparateur_id JOIN boutique b ON b.id = u.boutique_id "
            + "JOIN appareil a ON a.reparation_id = r.id ";

    private ReparationService() { }

    // ----- Consultation -----

    /** Réparations du réparateur ; etat nul = tous les états. */
    public static List<Reparation> lister(int reparateurId, String recherche, EtatReparation etat) {
        String motif = "%" + recherche.trim().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return Bdd.transaction(cn -> charger(cn, "WHERE r.reparateur_id = ? AND (r.code_suivi LIKE ? ESCAPE '!' OR c.nom LIKE ? ESCAPE '!' "
                + "OR c.telephone LIKE ? ESCAPE '!') AND (? = '' OR r.etat = ?) ORDER BY r.date_creation DESC, r.id DESC, a.id",
                reparateurId, motif, motif, motif, etat == null ? "" : etat.name(), etat == null ? "" : etat.name()));
    }

    /** Dernières réparations mises à jour ; boutiqueId 0 = toutes les boutiques du propriétaire. */
    public static List<Reparation> recentes(int proprietaireId, int boutiqueId, int nombre) {
        return Bdd.transaction(cn -> charger(cn, "JOIN (SELECT r2.id FROM reparation r2 JOIN utilisateur u2 ON u2.id = r2.reparateur_id "
                + "JOIN boutique b2 ON b2.id = u2.boutique_id WHERE b2.proprietaire_id = ? AND (? = 0 OR b2.id = ?) "
                + "ORDER BY r2.date_maj DESC, r2.id DESC LIMIT " + nombre + ") x ON x.id = r.id ORDER BY r.date_maj DESC, r.id DESC, a.id",
                proprietaireId, boutiqueId, boutiqueId));
    }

    /** Suivi public par le client. */
    public static Reparation parCode(String code) {
        String propre = code.trim().toUpperCase(Locale.ROOT);
        Reparation r = Bdd.transaction(cn -> premiere(charger(cn, "WHERE r.code_suivi = ? ORDER BY a.id", propre)));
        if (r == null) throw new ErreurMetier("Code introuvable. Vérifiez votre code de suivi et réessayez.");
        return r;
    }

    public static Reparation parId(int reparateurId, int reparationId) {
        return Bdd.transaction(cn -> mienne(cn, reparateurId, reparationId));
    }

    // ----- Opérations -----

    /** Crée la réparation, encaisse les avances et retourne le code de suivi à remettre au client. */
    public static String creer(int reparateurId, Client client, List<Appareil> appareils) {
        String nom = Saisie.obligatoire(client.getNom(), "Nom du client", 100);
        String telephone = Saisie.telephone(client.getTelephone());
        if (appareils.isEmpty()) throw new ErreurMetier("Ajoutez au moins un appareil.");
        Reparation r = new Reparation();
        for (Appareil a : appareils) {
            valider(a);
            r.ajouterAppareil(a);
        }
        return Bdd.transaction(cn -> {
            Integer clientId = Bdd.trouver(cn, "SELECT id FROM client WHERE nom = ? AND telephone = ? LIMIT 1", rs -> rs.getInt(1), nom, telephone);
            if (clientId == null) clientId = Bdd.inserer(cn, "INSERT INTO client (nom, telephone) VALUES (?, ?)", nom, telephone);
            String code = genererCode(cn);
            LocalDateTime maintenant = LocalDateTime.now();
            int id = Bdd.inserer(cn, "INSERT INTO reparation (code_suivi, date_creation, date_maj, total, etat, client_id, reparateur_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    code, maintenant, maintenant, r.getTotal(), r.getEtat(), clientId, reparateurId);
            for (Appareil a : appareils) insererAppareil(cn, id, a);
            encaisser(cn, reparateurId, r.calculerAvance(), "Avance " + code, id);
            return code;
        });
    }

    public static void ajouterAppareil(int reparateurId, int reparationId, Appareil a) {
        valider(a);
        Bdd.transaction(cn -> {
            Reparation r = modifiable(cn, reparateurId, reparationId);
            r.ajouterAppareil(a);
            insererAppareil(cn, reparationId, a);
            enregistrer(cn, r);
            encaisser(cn, reparateurId, a.getAvance(), "Avance " + r.getCodeSuivi(), reparationId);
            return null;
        });
    }

    /** Seuls « en cours », « bloqué » et « terminé » se choisissent appareil par appareil. */
    public static void changerEtatAppareil(int reparateurId, int reparationId, int appareilId, EtatReparation etat) {
        if (etat.estFinal()) throw new ErreurMetier("Utilisez « Livrer » ou « Annuler » pour toute la réparation.");
        Bdd.transaction(cn -> {
            Reparation r = modifiable(cn, reparateurId, reparationId);
            Appareil a = r.getAppareils().stream().filter(x -> x.getId() == appareilId).findFirst()
                    .orElseThrow(() -> new ErreurMetier("Appareil introuvable."));
            a.setEtat(etat);
            enregistrer(cn, r);
            return null;
        });
    }

    /** Livre la réparation et encaisse le reste à payer. */
    public static void livrer(int reparateurId, int reparationId) {
        Bdd.transaction(cn -> {
            Reparation r = modifiable(cn, reparateurId, reparationId);
            if (r.calculerEtat() != EtatReparation.TERMINE) {
                throw new ErreurMetier("Tous les appareils doivent être terminés avant la livraison.");
            }
            r.livrer();
            enregistrer(cn, r);
            encaisser(cn, reparateurId, r.calculerReste(), "Solde " + r.getCodeSuivi(), reparationId);
            return null;
        });
    }

    /** Annule la réparation et rend l'avance au client. */
    public static void annuler(int reparateurId, int reparationId) {
        Bdd.transaction(cn -> {
            Reparation r = modifiable(cn, reparateurId, reparationId);
            r.annuler();
            enregistrer(cn, r);
            if (r.calculerAvance() > 0) {
                CaisseService.retirer(cn, CaisseService.verrouiller(cn, reparateurId), r.calculerAvance(),
                        TypeMouvement.REMBOURSEMENT_CLIENT, "Avance rendue " + r.getCodeSuivi(), reparationId);
            }
            return null;
        });
    }

    public static void valider(Appareil a) {
        Saisie.obligatoire(a.getModele(), "Marque et modèle", 100);
        Saisie.obligatoire(a.getCause(), "Cause de la panne", 255);
        if (!(a.getCout() > 0)) throw new ErreurMetier("Coût : le montant doit être supérieur à 0.");
        if (a.getAvance() < 0 || a.getAvance() > a.getCout()) throw new ErreurMetier("Avance : elle ne peut pas dépasser le coût.");
    }

    // ----- Outils internes -----

    private static void encaisser(Connection cn, int reparateurId, double montant, String libelle, int reparationId) throws SQLException {
        if (montant > 0) {
            CaisseService.encaisser(cn, CaisseService.verrouiller(cn, reparateurId), montant, TypeMouvement.ENCAISSEMENT, libelle, reparationId);
        }
    }

    private static Reparation modifiable(Connection cn, int reparateurId, int reparationId) throws SQLException {
        Bdd.trouver(cn, "SELECT id FROM reparation WHERE id = ? FOR UPDATE", rs -> rs.getInt(1), reparationId);
        Reparation r = mienne(cn, reparateurId, reparationId);
        if (r.getEtat().estFinal()) throw new ErreurMetier("Cette réparation est déjà " + r.getEtat().toString().toLowerCase(Locale.ROOT) + "e.");
        return r;
    }

    private static Reparation mienne(Connection cn, int reparateurId, int reparationId) throws SQLException {
        Reparation r = premiere(charger(cn, "WHERE r.id = ? AND r.reparateur_id = ? ORDER BY a.id", reparationId, reparateurId));
        if (r == null) throw new ErreurMetier("Cette réparation n'est pas dans votre liste.");
        return r;
    }

    private static Reparation premiere(List<Reparation> liste) { return liste.isEmpty() ? null : liste.get(0); }

    private static void insererAppareil(Connection cn, int reparationId, Appareil a) throws SQLException {
        a.setId(Bdd.inserer(cn, "INSERT INTO appareil (reparation_id, type, modele, cause, cout, avance, etat) VALUES (?, ?, ?, ?, ?, ?, ?)",
                reparationId, a.getType(), a.getModele().trim(), a.getCause().trim(), a.getCout(), a.getAvance(), a.getEtat()));
    }

    private static void enregistrer(Connection cn, Reparation r) throws SQLException {
        Bdd.modifier(cn, "UPDATE reparation SET etat = ?, total = ?, date_maj = ? WHERE id = ?",
                r.calculerEtat(), r.calculerTotal(), LocalDateTime.now(), r.getId());
        for (Appareil a : r.getAppareils()) Bdd.modifier(cn, "UPDATE appareil SET etat = ? WHERE id = ?", a.getEtat(), a.getId());
    }

    /** REP-année-numéro, le numéro repart à 1 chaque année. */
    private static String genererCode(Connection cn) throws SQLException {
        String prefixe = "REP-" + Year.now() + "-";
        int dernier = Bdd.trouver(cn, "SELECT COALESCE(MAX(CAST(SUBSTRING(code_suivi, 10) AS UNSIGNED)), 0) FROM reparation WHERE code_suivi LIKE ? FOR UPDATE",
                rs -> rs.getInt(1), prefixe + "%");
        return prefixe + String.format("%04d", dernier + 1);
    }

    private static List<Reparation> charger(Connection cn, String suite, Object... parametres) throws SQLException {
        Map<Integer, Reparation> parId = new LinkedHashMap<>();
        Bdd.lister(cn, SELECTION + suite, rs -> {
            Reparation r = parId.get(rs.getInt("id"));
            if (r == null) {
                r = lire(rs);
                parId.put(r.getId(), r);
            }
            Appareil a = new Appareil(TypeAppareil.valueOf(rs.getString("type")), rs.getString("modele"), rs.getString("cause"),
                    rs.getDouble("cout"), rs.getDouble("avance"));
            a.setId(rs.getInt("a_id"));
            a.setEtat(EtatReparation.valueOf(rs.getString("a_etat")));
            r.ajouterAppareil(a);
            return r;
        }, parametres);
        return new ArrayList<>(parId.values());
    }

    private static Reparation lire(ResultSet rs) throws SQLException {
        Reparation r = new Reparation();
        r.setId(rs.getInt("id"));
        r.setCodeSuivi(rs.getString("code_suivi"));
        r.setDateCreation(rs.getObject("date_creation", LocalDateTime.class));
        r.setDateMaj(rs.getObject("date_maj", LocalDateTime.class));
        r.setClient(new Client(rs.getString("c_nom"), rs.getString("telephone")));
        r.setNomBoutique(rs.getString("b_nom"));
        return r;
    }
}
