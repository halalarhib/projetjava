package ma.larbi.reparation.commun;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Accès à la base MySQL/MariaDB de XAMPP. */
public final class Bdd {
    private static final Properties CONFIG = charger();

    private Bdd() { }

    @FunctionalInterface
    public interface Travail<T> { T executer(Connection cn) throws SQLException; }

    @FunctionalInterface
    public interface Lecteur<T> { T lire(ResultSet rs) throws SQLException; }

    /** Exécute tout le travail, ou rien du tout si une erreur survient. */
    public static <T> T transaction(Travail<T> travail) {
        try (Connection cn = DriverManager.getConnection(url(config("bdd.nom")), config("bdd.utilisateur"), config("bdd.motdepasse"))) {
            cn.setAutoCommit(false);
            try {
                T resultat = travail.executer(cn);
                cn.commit();
                return resultat;
            } catch (SQLException | RuntimeException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw traduireDoublon(e);
        } catch (SQLException e) {
            throw new ErreurBdd("Impossible d'accéder à la base de données.", e);
        }
    }

    public static <T> List<T> lister(Connection cn, String sql, Lecteur<T> lecteur, Object... parametres) throws SQLException {
        try (PreparedStatement ps = preparer(cn, sql, parametres); ResultSet rs = ps.executeQuery()) {
            List<T> lignes = new ArrayList<>();
            while (rs.next()) lignes.add(lecteur.lire(rs));
            return lignes;
        }
    }

    /** Première ligne du résultat, ou null s'il est vide. */
    public static <T> T trouver(Connection cn, String sql, Lecteur<T> lecteur, Object... parametres) throws SQLException {
        List<T> lignes = lister(cn, sql, lecteur, parametres);
        return lignes.isEmpty() ? null : lignes.get(0);
    }

    public static int modifier(Connection cn, String sql, Object... parametres) throws SQLException {
        try (PreparedStatement ps = preparer(cn, sql, parametres)) {
            return ps.executeUpdate();
        }
    }

    /** Insère une ligne et retourne son id. */
    public static int inserer(Connection cn, String sql, Object... parametres) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            remplir(ps, parametres);
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                cles.next();
                return cles.getInt(1);
            }
        }
    }

    /** Crée la base, les tables et les données de démonstration au premier lancement. */
    public static void initialiser() {
        String nom = config("bdd.nom");
        if (!nom.matches("\\w+")) throw new IllegalStateException("Nom de base invalide : " + nom);
        try (Connection cn = DriverManager.getConnection(url(""), config("bdd.utilisateur"), config("bdd.motdepasse"));
             Statement st = cn.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS " + nom + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            st.execute("USE " + nom);
            Integer tables = trouver(cn, "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = ?", rs -> rs.getInt(1), nom);
            if (tables > 0) return;
            for (String instruction : lireScript().split(";\\s*(\\r?\\n|$)")) {
                String sql = instruction.replaceAll("(?m)^--.*$", "").trim();
                if (sql.isEmpty() || sql.startsWith("CREATE DATABASE") || sql.startsWith("USE ")) continue;
                st.execute(sql);
            }
        } catch (SQLException e) {
            throw new ErreurBdd("Impossible de préparer la base de données.", e);
        }
    }

    private static PreparedStatement preparer(Connection cn, String sql, Object... parametres) throws SQLException {
        PreparedStatement ps = cn.prepareStatement(sql);
        remplir(ps, parametres);
        return ps;
    }

    private static void remplir(PreparedStatement ps, Object... parametres) throws SQLException {
        for (int i = 0; i < parametres.length; i++) {
            Object p = parametres[i];
            ps.setObject(i + 1, p instanceof Enum<?> e ? e.name() : p);
        }
    }

    private static RuntimeException traduireDoublon(SQLException e) {
        String m = String.valueOf(e.getMessage());
        if (m.contains("uk_patente")) return new ErreurMetier("Ce numéro de patente est déjà utilisé par une autre boutique.");
        if (m.contains("uk_cin")) return new ErreurMetier("Ce CIN est déjà enregistré.");
        return new ErreurBdd("La base de données a refusé l'opération.", e);
    }

    private static String url(String base) {
        return "jdbc:mariadb://" + config("bdd.hote") + ":" + config("bdd.port") + "/" + base + "?connectTimeout=4000";
    }

    /** Une option -Dbdd.xxx au lancement remplace la valeur du fichier. */
    private static String config(String cle) { return System.getProperty(cle, CONFIG.getProperty(cle, "")).trim(); }

    private static Properties charger() {
        Properties p = new Properties();
        try (InputStream in = Bdd.class.getResourceAsStream("/bdd.properties")) {
            p.load(in);
            return p;
        } catch (IOException e) {
            throw new IllegalStateException("bdd.properties illisible", e);
        }
    }

    private static String lireScript() {
        try (InputStream in = Bdd.class.getResourceAsStream("/reparation.sql")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("reparation.sql illisible", e);
        }
    }
}
