package ma.larbi.reparation.ui;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Empile des composants de haut en bas, sur toute la largeur. */
public class Pile extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;
    private int ligne;

    public Pile() {
        super(new GridBagLayout());
        setOpaque(false);
    }

    public Pile ajouter(JComponent c, int espaceAvant) { return placer(c, espaceAvant, GridBagConstraints.HORIZONTAL, 0); }

    /** Garde la taille naturelle du composant, aligné à gauche. */
    public Pile ajouterAGauche(JComponent c, int espaceAvant) { return placer(c, espaceAvant, GridBagConstraints.NONE, 0); }

    /** Pousse le contenu vers le haut. */
    public Pile finir() {
        JPanel vide = new JPanel();
        vide.setOpaque(false);
        return placer(vide, 0, GridBagConstraints.BOTH, 1);
    }

    public void vider() {
        removeAll();
        ligne = 0;
    }

    private Pile placer(JComponent c, int espaceAvant, int remplissage, double poids) {
        add(c, new GridBagConstraints(0, ligne++, 1, 1, 1, poids, GridBagConstraints.WEST, remplissage, new Insets(espaceAvant, 0, 0, 0), 0, 0));
        return this;
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return getParent() != null && getParent().getHeight() > getPreferredSize().height; }
}
