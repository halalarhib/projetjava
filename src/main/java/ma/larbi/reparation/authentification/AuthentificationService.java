package ma.larbi.reparation.authentification;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.modele.Proprietaire;
import ma.larbi.reparation.modele.Utilisateur;
import ma.larbi.reparation.reparateur.ReparateurService;

public final class AuthentificationService {
    public static final int LONGUEUR_MIN = 8;

    private AuthentificationService() { }

    public static Utilisateur connecter(String login, String motDePasse) {
        Utilisateur u = Bdd.transaction(cn -> chercher(cn, login.trim()));
        if (u == null || !u.authentifier(motDePasse)) {
            throw new ErreurMetier("Identifiants incorrects. Vérifiez votre login et votre mot de passe.");
        }
        if (!u.isActif()) throw new ErreurMetier("Compte désactivé. Contactez le propriétaire de la boutique.");
        return u;
    }

    public static void redefinirMotDePasse(Utilisateur u, String nouveau, String confirmation) {
        if (nouveau.length() < LONGUEUR_MIN) {
            throw new ErreurMetier("Le mot de passe doit contenir au moins " + LONGUEUR_MIN + " caractères.");
        }
        if (!nouveau.equals(confirmation)) throw new ErreurMetier("Les deux mots de passe sont différents.");
        if (u.authentifier(nouveau)) throw new ErreurMetier("Choisissez un mot de passe différent de l'ancien.");
        u.redefinirMotDePasse(nouveau);
        Bdd.transaction(cn -> Bdd.modifier(cn,
                "UPDATE utilisateur SET mot_de_passe = ?, premiere_connexion = FALSE WHERE id = ?", u.getMotDePasse(), u.getId()));
    }

    private static Utilisateur chercher(Connection cn, String login) throws SQLException {
        String role = Bdd.trouver(cn, "SELECT role FROM utilisateur WHERE login = ?", rs -> rs.getString(1), login);
        if (role == null) return null;
        if (role.equals("REPARATEUR")) return ReparateurService.parLogin(cn, login);
        return Bdd.trouver(cn, "SELECT * FROM utilisateur WHERE login = ?", rs -> {
            Proprietaire p = new Proprietaire();
            remplir(p, rs);
            return p;
        }, login);
    }

    /** Lit les colonnes communes à tous les utilisateurs. */
    public static void remplir(Utilisateur u, ResultSet rs) throws SQLException {
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setCin(rs.getString("cin"));
        u.setAge(rs.getInt("age"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setPremiereConnexion(rs.getBoolean("premiere_connexion"));
        u.setActif(rs.getBoolean("actif"));
    }
}
