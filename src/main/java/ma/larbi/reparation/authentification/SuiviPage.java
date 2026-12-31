package ma.larbi.reparation.authentification;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.JPanel;
import javax.swing.JTextField;

import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.reparations.ReparationService;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Fenetre;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class SuiviPage extends PagePublique {
    private static final long serialVersionUID = 1L;
    private final JTextField code = Ui.champ("Ex. REP-2026-0042");
    private final JPanel erreur = Ui.transparent(new BorderLayout());
    private final transient Fenetre fenetre;

    public SuiviPage(Fenetre f) {
        super(f::accueil);
        fenetre = f;
        code.addActionListener(e -> Ui.essayer(this, this::chercher));
        Carte carte = new Carte(new BorderLayout(), Color.WHITE, Theme.BORD, 18);
        carte.add(new Pile().ajouter(erreur, 0).ajouter(Ui.avecLibelle("Code de suivi", code), 0)
                .ajouter(Ui.boutonPrincipal("OK", this::chercher), 14));
        colonne.ajouterAGauche(Ui.pastille(Icone.Forme.RECHERCHE), 0)
                .ajouter(Ui.surtitre("Portail client"), 14)
                .ajouter(Ui.titre("Suivre la réparation", 26), 6)
                .ajouter(Ui.paragraphe("Consultez votre dossier avec le code remis en boutique.", LARGEUR, Theme.GRIS), 6)
                .ajouter(carte, 18);
    }

    private void chercher() {
        try {
            fenetre.resultat(ReparationService.parCode(code.getText()));
        } catch (ErreurMetier e) {
            erreur.removeAll();
            erreur.add(Ui.alerte(e.getMessage(), LARGEUR - 70, Theme.ROUGE, Theme.ROUGE_CLAIR));
            erreur.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 14, 0));
            code.putClientProperty("JComponent.outline", "error");
            code.requestFocusInWindow();
            code.selectAll();
            revalidate();
        }
    }
}
