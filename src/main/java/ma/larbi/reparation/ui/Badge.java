package ma.larbi.reparation.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;

import ma.larbi.reparation.modele.EtatReparation;

/** Étiquette colorée : états des réparations, comptes actifs, caisses ouvertes... */
public class Badge extends JLabel {
    private static final long serialVersionUID = 1L;

    public Badge(String texte, Color couleur, Color fond) {
        super("•  " + texte);
        setFont(Theme.police(Font.BOLD, 11));
        setForeground(couleur);
        setBackground(fond);
        setBorder(BorderFactory.createEmptyBorder(4, 9, 4, 10));
    }

    public static Badge etat(EtatReparation e) {
        return switch (e) {
            case EN_COURS -> new Badge(e.toString(), Theme.BLEU_FONCE, new Color(0xDCE8FF));
            case BLOQUE -> new Badge(e.toString(), Theme.ORANGE, Theme.ORANGE_CLAIR);
            case TERMINE -> vert(e.toString());
            case LIVRE -> gris(e.toString());
            case ANNULE -> new Badge(e.toString(), Theme.ROUGE, new Color(0xFFDFE1));
        };
    }

    public static Badge vert(String texte) { return new Badge(texte, Theme.VERT, Theme.VERT_CLAIR); }

    public static Badge gris(String texte) { return new Badge(texte, Theme.ARDOISE, Theme.ARDOISE_CLAIR); }

    public static Badge orange(String texte) { return new Badge(texte, Theme.ORANGE, Theme.ORANGE_CLAIR); }

    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
        g.dispose();
        super.paintComponent(graphics);
    }
}
