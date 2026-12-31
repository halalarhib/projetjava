package ma.larbi.reparation.authentification;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.JPasswordField;

import ma.larbi.reparation.modele.Utilisateur;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Fenetre;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class PremiereConnexionPage extends PagePublique {
    private static final long serialVersionUID = 1L;

    public PremiereConnexionPage(Fenetre f, Utilisateur u) {
        super(f::accueil);
        JPasswordField nouveau = Ui.champSecret("Nouveau mot de passe");
        JPasswordField confirmation = Ui.champSecret("Retapez-le");
        Runnable enregistrer = () -> {
            AuthentificationService.redefinirMotDePasse(u, new String(nouveau.getPassword()), new String(confirmation.getPassword()));
            f.entrer(u);
        };
        confirmation.addActionListener(e -> Ui.essayer(this, enregistrer));
        Carte carte = new Carte(new BorderLayout(), Color.WHITE, Theme.BORD, 18);
        carte.add(new Pile().ajouter(Ui.avecLibelle("Nouveau mot de passe", nouveau), 0)
                .ajouter(Ui.avecLibelle("Confirmer le mot de passe", confirmation), 14)
                .ajouter(Ui.discret("Minimum " + AuthentificationService.LONGUEUR_MIN + " caractères."), 10)
                .ajouter(Ui.boutonPrincipal("Enregistrer et continuer", enregistrer), 14));
        colonne.ajouterAGauche(Ui.pastille(Icone.Forme.CADENAS), 0)
                .ajouter(Ui.surtitre("Espace professionnel"), 14)
                .ajouter(Ui.titre("Première connexion", 26), 6)
                .ajouter(Ui.paragraphe("Bonjour " + u.getPrenom() + ". Pour continuer, choisissez un nouveau mot de passe.", LARGEUR, Theme.GRIS), 6)
                .ajouter(carte, 18);
    }
}
