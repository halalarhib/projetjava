package ma.larbi.reparation.authentification;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Fenetre;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class AccueilPage extends PagePublique {
    private static final long serialVersionUID = 1L;

    public AccueilPage(Fenetre f) {
        super(null);
        Carte hero = new Carte(new BorderLayout(), Theme.MARINE, null, 28);
        hero.add(new Pile()
                .ajouter(Ui.texte("RÉPARATION & SUIVI", Font.BOLD, 11, Theme.MARINE_TEXTE), 0)
                .ajouter(Ui.texte("Votre réparation,", Font.BOLD, 30, Color.WHITE), 14)
                .ajouter(Ui.texte("à portée de main.", Font.BOLD, 30, Color.WHITE), 2)
                .ajouter(Ui.paragraphe("Téléphone, tablette ou PC : suivez l'avancement de votre réparation, sans créer de compte.",
                        LARGEUR - 70, Theme.MARINE_TEXTE), 14));
        Carte info = new Carte(new BorderLayout(12, 0), Color.WHITE, Theme.BORD, 14);
        info.add(Ui.pastille(Icone.Forme.BOUCLIER), BorderLayout.WEST);
        info.add(new Pile().ajouter(Ui.gras("Pas besoin de compte"), 0)
                .ajouter(Ui.discret("Votre code figure sur le reçu remis en boutique."), 3));
        colonne.ajouter(hero, 0)
                .ajouter(Ui.boutonPrincipal("Suivre la réparation", f::suivi), 16)
                .ajouter(Ui.bouton("Se connecter", f::connexion), 10)
                .ajouter(info, 16);
    }
}
