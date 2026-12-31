package ma.larbi.reparation.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import ma.larbi.reparation.commun.ErreurMetier;

/** Fenêtre de saisie. Les erreurs s'affichent dedans, sans perdre ce qui est déjà saisi. */
public class Formulaire {
    private static final int LARGEUR = 420;
    private final JDialog dialogue;
    private final Pile champs = new Pile();
    private final JPanel erreur = Ui.transparent(new BorderLayout());
    private final JButton valider;
    private final JButton annuler;
    private boolean valide;

    public Formulaire(Component parent, String titre, String sousTitre, String libelleValider, Runnable action) {
        dialogue = new JDialog(parent == null ? null : SwingUtilities.getWindowAncestor(parent), titre, Dialog.ModalityType.APPLICATION_MODAL);
        valider = Ui.boutonPrincipal(libelleValider, () -> soumettre(action));
        annuler = Ui.bouton("Annuler", dialogue::dispose);
        champs.ajouter(Ui.titre(titre, 18), 0).ajouter(Ui.paragraphe(sousTitre, LARGEUR, Theme.GRIS), 4).ajouter(erreur, 8);
        JPanel fond = new JPanel(new BorderLayout(0, 18));
        fond.setBackground(Color.WHITE);
        fond.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        fond.add(champs);
        fond.add(Ui.ligne(FlowLayout.RIGHT, 8, annuler, valider), BorderLayout.SOUTH);
        dialogue.setContentPane(fond);
        dialogue.getRootPane().setDefaultButton(valider);
        dialogue.setResizable(false);
    }

    public Formulaire champ(String libelle, JComponent champ) {
        champs.ajouter(Ui.avecLibelle(libelle, champ), 12);
        return this;
    }

    public Formulaire ajouter(JComponent c) {
        champs.ajouter(c, 12);
        return this;
    }

    /** Fenêtre d'information : rien à annuler, un seul bouton. */
    public Formulaire sansAnnuler() {
        annuler.setVisible(false);
        return this;
    }

    /** Affiche la fenêtre ; retourne vrai si l'action a réussi. */
    public boolean ouvrir() {
        ajuster();
        dialogue.setLocationRelativeTo(dialogue.getOwner());
        dialogue.setVisible(true);
        return valide;
    }

    public void ajuster() {
        dialogue.pack();
    }

    public JComponent getContenu() { return (JComponent) dialogue.getContentPane(); }

    private void soumettre(Runnable action) {
        try {
            action.run();
            valide = true;
            dialogue.dispose();
        } catch (ErreurMetier e) {
            erreur.removeAll();
            erreur.add(Ui.alerte(e.getMessage(), LARGEUR - 30, Theme.ROUGE, Theme.ROUGE_CLAIR));
            ajuster();
        }
    }
}
