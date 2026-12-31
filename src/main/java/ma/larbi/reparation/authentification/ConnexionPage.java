package ma.larbi.reparation.authentification;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.modele.Utilisateur;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Fenetre;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class ConnexionPage extends PagePublique {
    private static final long serialVersionUID = 1L;
    private final JTextField login = Ui.champ("Ex. prenom.nom");
    private final JPasswordField motDePasse = Ui.champSecret("Mot de passe");
    private final JPanel erreur = Ui.transparent(new BorderLayout());
    private final transient Fenetre fenetre;

    public ConnexionPage(Fenetre f) {
        super(f::accueil);
        fenetre = f;
        login.addActionListener(e -> motDePasse.requestFocusInWindow());
        motDePasse.addActionListener(e -> Ui.essayer(this, this::connecter));
        Carte carte = new Carte(new BorderLayout(), Color.WHITE, Theme.BORD, 18);
        carte.add(new Pile().ajouter(erreur, 0).ajouter(Ui.avecLibelle("Login", login), 0)
                .ajouter(Ui.avecLibelle("Mot de passe", motDePasse), 14)
                .ajouter(Ui.boutonPrincipal("Se connecter", this::connecter), 16));
        colonne.ajouterAGauche(Ui.pastille(Icone.Forme.CADENAS), 0)
                .ajouter(Ui.surtitre("Espace professionnel"), 14)
                .ajouter(Ui.titre("Se connecter", 26), 6)
                .ajouter(Ui.discret("Accédez à votre espace de gestion."), 6)
                .ajouter(carte, 18);
    }

    private void connecter() {
        try {
            Utilisateur u = AuthentificationService.connecter(login.getText(), new String(motDePasse.getPassword()));
            fenetre.entrer(u);
        } catch (ErreurMetier e) {
            erreur.removeAll();
            erreur.add(Ui.alerte(e.getMessage(), LARGEUR - 70, Theme.ROUGE, Theme.ROUGE_CLAIR));
            erreur.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
            motDePasse.setText("");
            motDePasse.requestFocusInWindow();
            revalidate();
        }
    }
}
