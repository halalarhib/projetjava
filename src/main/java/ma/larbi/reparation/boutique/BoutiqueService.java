package ma.larbi.reparation.boutique;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.commun.Saisie;
import ma.larbi.reparation.modele.Boutique;

public final class BoutiqueService {
    private BoutiqueService() { }

    public static List<Boutique> lister(int proprietaireId) {
        return Bdd.transaction(cn -> Bdd.lister(cn,
                "SELECT * FROM boutique WHERE proprietaire_id = ? ORDER BY nom", BoutiqueService::lire, proprietaireId));
    }

    public static void creer(int proprietaireId, Boutique b) {
        valider(b);
        b.setId(Bdd.transaction(cn -> Bdd.inserer(cn,
                "INSERT INTO boutique (numero_patente, nom, ville, adresse, logo, proprietaire_id) VALUES (?, ?, ?, ?, ?, ?)",
                b.getNumeroPatente(), b.getNom(), b.getVille(), b.getAdresse(), b.getLogo(), proprietaireId)));
    }

    public static void modifier(int proprietaireId, Boutique b) {
        valider(b);
        Bdd.transaction(cn -> Bdd.modifier(cn,
                "UPDATE boutique SET numero_patente = ?, nom = ?, ville = ?, adresse = ?, logo = ? WHERE id = ? AND proprietaire_id = ?",
                b.getNumeroPatente(), b.getNom(), b.getVille(), b.getAdresse(), b.getLogo(), b.getId(), proprietaireId));
    }

    private static void valider(Boutique b) {
        b.modifierInfos(Saisie.obligatoire(b.getNom(), "Nom", 100), Saisie.obligatoire(b.getVille(), "Ville", 60),
                Saisie.obligatoire(b.getAdresse(), "Adresse", 200),
                Saisie.obligatoire(b.getNumeroPatente(), "N° de patente", 30), b.getLogo());
        if (!b.getNumeroPatente().matches("[0-9]+")) throw new ErreurMetier("N° de patente : chiffres uniquement.");
    }

    private static Boutique lire(ResultSet rs) throws SQLException {
        Boutique b = new Boutique();
        b.setId(rs.getInt("id"));
        b.modifierInfos(rs.getString("nom"), rs.getString("ville"), rs.getString("adresse"),
                rs.getString("numero_patente"), rs.getString("logo"));
        return b;
    }
}
