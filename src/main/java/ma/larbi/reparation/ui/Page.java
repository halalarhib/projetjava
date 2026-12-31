package ma.larbi.reparation.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Écran d'un espace connecté : en-tête, actions à droite, contenu qui défile. */
public abstract class Page extends JPanel {
    private static final long serialVersionUID = 1L;
    protected final Pile corps = new Pile();
    private final JPanel actions = Ui.ligne(FlowLayout.RIGHT, 8);

    protected Page(String surtitre, String titre, String sousTitre) {
        super(new BorderLayout());
        setBackground(Theme.FOND);
        Pile textes = new Pile().ajouter(Ui.surtitre(surtitre), 0).ajouter(Ui.titre(titre, 25), 4).ajouter(Ui.discret(sousTitre), 4);
        JPanel tete = Ui.deuxBouts(textes, actions);
        tete.setBorder(BorderFactory.createEmptyBorder(22, 28, 14, 28));
        add(tete, BorderLayout.NORTH);
        corps.setBorder(BorderFactory.createEmptyBorder(2, 28, 24, 28));
        JScrollPane defilement = new JScrollPane(corps, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        defilement.setBorder(null);
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        add(defilement);
    }

    /** Remplit « corps » avec les données à jour. */
    protected abstract void construire();

    public final void recharger() {
        corps.vider();
        construire();
        corps.finir();
        revalidate();
        repaint();
    }

    protected void action(JComponent c) { actions.add(c); }
}
