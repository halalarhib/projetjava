package ma.larbi.reparation.reparateur;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

import ma.larbi.reparation.authentification.AuthentificationService;
import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.commun.MotDePasse;
import ma.larbi.reparation.commun.Saisie;
import ma.larbi.reparation.modele.Boutique;
import ma.larbi.reparation.modele.Reparateur;

public final class ReparateurService {
    private static final String SELECTION = "SELECT u.*, b.nom AS b_nom, b.ville AS b_ville, b.adresse AS b_adresse, "
            + "b.numero_patente AS b_patente FROM utilisateur u JOIN boutique b ON b.id = u.boutique_id ";

    /** Identifiants à remettre au réparateur. Le mot de passe n'est plus lisible ensuite. */
    public record Identifiants(String login, String motDePasse) { }

    private ReparateurService() { }

    public static List<Reparateur> lister(int proprietaireId) {
        return Bdd.transaction(cn -> Bdd.lister(cn,
                SELECTION + "WHERE b.proprietaire_id = ? ORDER BY u.actif DESC, u.nom, u.prenom", ReparateurService::lire, proprietaireId));
    }

    public static Reparateur parLogin(Connection cn, String login) throws SQLException {
        return Bdd.trouver(cn, SELECTION + "WHERE u.login = ?", ReparateurService::lire, login);
    }

    public static Identifiants recruter(int proprietaireId, Reparateur r) {
        valider(r);
        String motDePasse = MotDePasse.generer();
        String login = Bdd.transaction(cn -> {
            verifierBoutique(cn, proprietaireId, r);
            String libre = genererLogin(cn, r);
            int id = Bdd.inserer(cn, "INSERT INTO utilisateur (role, nom, prenom, cin, age, login, mot_de_passe, "
                    + "premiere_connexion, actif, pourcentage, boutique_id) VALUES ('REPARATEUR', ?, ?, ?, ?, ?, ?, TRUE, TRUE, ?, ?)",
                    r.getNom(), r.getPrenom(), r.getCin(), r.getAge(), libre, MotDePasse.hacher(motDePasse),
                    r.getPourcentage(), r.getBoutique().getId());
            // Chaque réparateur a sa propre caisse
            Bdd.inserer(cn, "INSERT INTO caisse (reparateur_id) VALUES (?)", id);
            r.setId(id);
            return libre;
        });
        r.setLogin(login);
        return new Identifiants(login, motDePasse);
    }

    public static void modifier(int proprietaireId, Reparateur r) {
        valider(r);
        Bdd.transaction(cn -> {
            verifierProprietaire(cn, proprietaireId, r.getId());
            verifierBoutique(cn, proprietaireId, r);
            return Bdd.modifier(cn, "UPDATE utilisateur SET nom = ?, prenom = ?, cin = ?, age = ?, pourcentage = ?, boutique_id = ? WHERE id = ?",
                    r.getNom(), r.getPrenom(), r.getCin(), r.getAge(), r.getPourcentage(), r.getBoutique().getId(), r.getId());
        });
    }

    public static void changerActif(int proprietaireId, int reparateurId, boolean actif) {
        Bdd.transaction(cn -> {
            verifierProprietaire(cn, proprietaireId, reparateurId);
            return Bdd.modifier(cn, "UPDATE utilisateur SET actif = ? WHERE id = ?", actif, reparateurId);
        });
    }

    /** Remplace un mot de passe oublié. Le réparateur devra en choisir un nouveau à sa prochaine connexion. */
    public static Identifiants reinitialiserMotDePasse(int proprietaireId, int reparateurId) {
        String motDePasse = MotDePasse.generer();
        return Bdd.transaction(cn -> {
            verifierProprietaire(cn, proprietaireId, reparateurId);
            Bdd.modifier(cn, "UPDATE utilisateur SET mot_de_passe = ?, premiere_connexion = TRUE WHERE id = ?",
                    MotDePasse.hacher(motDePasse), reparateurId);
            String login = Bdd.trouver(cn, "SELECT login FROM utilisateur WHERE id = ?", rs -> rs.getString(1), reparateurId);
            return new Identifiants(login, motDePasse);
        });
    }

    private static void valider(Reparateur r) {
        r.setNom(Saisie.obligatoire(r.getNom(), "Nom", 60));
        r.setPrenom(Saisie.obligatoire(r.getPrenom(), "Prénom", 60));
        r.setCin(Saisie.obligatoire(r.getCin(), "CIN", 20).toUpperCase(Locale.ROOT));
        if (r.getAge() < 16 || r.getAge() > 80) throw new ErreurMetier("Âge : saisissez une valeur entre 16 et 80.");
        if (!(r.getPourcentage() >= 0 && r.getPourcentage() <= 100)) {
            throw new ErreurMetier("Pourcentage : saisissez une valeur entre 0 et 100.");
        }
        if (r.getBoutique() == null) throw new ErreurMetier("Créez d'abord une boutique.");
    }

    private static void verifierBoutique(Connection cn, int proprietaireId, Reparateur r) throws SQLException {
        if (Bdd.trouver(cn, "SELECT id FROM boutique WHERE id = ? AND proprietaire_id = ?", rs -> rs.getInt(1),
                r.getBoutique().getId(), proprietaireId) == null) {
            throw new ErreurMetier("Cette boutique ne vous appartient pas.");
        }
    }

    private static void verifierProprietaire(Connection cn, int proprietaireId, int reparateurId) throws SQLException {
        if (Bdd.trouver(cn, SELECTION + "WHERE u.id = ? AND b.proprietaire_id = ?", rs -> rs.getInt("id"),
                reparateurId, proprietaireId) == null) {
            throw new ErreurMetier("Ce réparateur ne travaille pas dans vos boutiques.");
        }
    }

    /** prenom.nom sans accents, suivi d'un numéro s'il est déjà pris. */
    private static String genererLogin(Connection cn, Reparateur r) throws SQLException {
        String base = simplifier(r.getPrenom()) + "." + simplifier(r.getNom());
        if (base.length() < 3) base = "reparateur";
        String login = base;
        for (int n = 2; Bdd.trouver(cn, "SELECT id FROM utilisateur WHERE login = ?", rs -> rs.getInt(1), login) != null; n++) {
            login = base + n;
        }
        return login;
    }

    private static String simplifier(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private static Reparateur lire(ResultSet rs) throws SQLException {
        Reparateur r = new Reparateur();
        AuthentificationService.remplir(r, rs);
        r.setPourcentage(rs.getDouble("pourcentage"));
        Boutique b = new Boutique();
        b.setId(rs.getInt("boutique_id"));
        b.modifierInfos(rs.getString("b_nom"), rs.getString("b_ville"), rs.getString("b_adresse"), rs.getString("b_patente"), null);
        r.setBoutique(b);
        return r;
    }
}
