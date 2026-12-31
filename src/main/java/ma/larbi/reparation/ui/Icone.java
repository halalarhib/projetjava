package ma.larbi.reparation.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Icon;

/** Petites icônes au trait, dessinées sur une grille de 24 x 24. */
public class Icone implements Icon {
    public enum Forme { OUTIL, GRILLE, BOUTIQUE, PERSONNES, CAISSE, SORTIE, HORLOGE, VALIDE, BOITE, TENDANCE, RECHERCHE,
        CADENAS, TELEPHONE, TABLETTE, PC, AUTRE, LIEU, DOCUMENT, PLUS, RETOUR, BOUCLIER, ECHANGE }

    private final Forme forme;
    private final int taille;
    private final Color couleur;

    public Icone(Forme forme, int taille, Color couleur) {
        this.forme = forme;
        this.taille = taille;
        this.couleur = couleur;
    }

    @Override public int getIconWidth() { return taille; }
    @Override public int getIconHeight() { return taille; }

    @Override
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        g.scale(taille / 24.0, taille / 24.0);
        g.setColor(couleur);
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (forme) {
            case OUTIL -> { ligne(g, 4, 20, 13, 11); ligne(g, 20, 7, 17, 10, 14, 7, 17, 4); g.drawArc(11, 3, 10, 10, 60, 250); }
            case GRILLE -> { rect(g, 3, 3, 7, 7); rect(g, 14, 3, 7, 7); rect(g, 3, 14, 7, 7); rect(g, 14, 14, 7, 7); }
            case BOUTIQUE -> { ligne(g, 4, 11, 4, 20, 20, 20, 20, 11); ligne(g, 5, 4, 19, 4, 22, 10, 2, 10, 5, 4); ligne(g, 10, 20, 10, 15, 14, 15, 14, 20); }
            case PERSONNES -> { cercle(g, 9, 8, 4); g.drawArc(2, 14, 14, 14, 0, 180); g.drawArc(13, 4, 8, 8, -90, 180); g.drawArc(12, 14, 10, 14, 0, 80); }
            case CAISSE -> { rect(g, 3, 6, 18, 14); ligne(g, 3, 8, 5, 4, 17, 4, 17, 6); rect(g, 15, 11, 6, 4); }
            case SORTIE -> { ligne(g, 13, 4, 20, 4, 20, 20, 13, 20); ligne(g, 3, 12, 14, 12); ligne(g, 10, 8, 14, 12, 10, 16); }
            case HORLOGE -> { cercle(g, 12, 12, 9); ligne(g, 12, 7, 12, 12, 15, 14); }
            case VALIDE -> ligne(g, 5, 12, 10, 17, 19, 7);
            case BOITE -> { ligne(g, 12, 3, 20, 7, 20, 17, 12, 21, 4, 17, 4, 7, 12, 3); ligne(g, 4, 7, 12, 11, 20, 7); ligne(g, 12, 11, 12, 21); }
            case TENDANCE -> { ligne(g, 3, 17, 9, 11, 13, 15, 21, 7); ligne(g, 15, 7, 21, 7, 21, 13); }
            case RECHERCHE -> { cercle(g, 11, 11, 7); ligne(g, 16, 16, 21, 21); }
            case CADENAS -> { rect(g, 4, 11, 16, 10); g.drawArc(8, 3, 8, 12, 0, 180); ligne(g, 8, 9, 8, 11); ligne(g, 16, 9, 16, 11); }
            case TELEPHONE -> { rect(g, 7, 2, 10, 20); ligne(g, 11, 18, 13, 18); }
            case TABLETTE -> { rect(g, 4, 2, 16, 20); ligne(g, 11, 18, 13, 18); }
            case PC -> { rect(g, 4, 5, 16, 11); ligne(g, 2, 19, 22, 19); }
            case AUTRE -> { rect(g, 6, 6, 12, 12); ligne(g, 10, 2, 10, 6); ligne(g, 14, 2, 14, 6); ligne(g, 10, 18, 10, 22); ligne(g, 14, 18, 14, 22); ligne(g, 2, 10, 6, 10); ligne(g, 2, 14, 6, 14); ligne(g, 18, 10, 22, 10); ligne(g, 18, 14, 22, 14); }
            case LIEU -> { g.drawArc(5, 3, 14, 14, -25, 230); ligne(g, 6, 13, 12, 21, 18, 13); cercle(g, 12, 10, 2); }
            case DOCUMENT -> { ligne(g, 14, 3, 6, 3, 6, 21, 18, 21, 18, 7, 14, 3); ligne(g, 9, 12, 15, 12); ligne(g, 9, 16, 15, 16); }
            case PLUS -> { ligne(g, 12, 5, 12, 19); ligne(g, 5, 12, 19, 12); }
            case RETOUR -> { ligne(g, 19, 12, 5, 12); ligne(g, 11, 6, 5, 12, 11, 18); }
            case BOUCLIER -> { ligne(g, 12, 3, 19, 6, 19, 12, 16, 18, 12, 21, 8, 18, 5, 12, 5, 6, 12, 3); ligne(g, 9, 12, 11, 14, 15, 10); }
            case ECHANGE -> { ligne(g, 4, 8, 20, 8); ligne(g, 16, 4, 20, 8, 16, 12); ligne(g, 20, 16, 4, 16); ligne(g, 8, 12, 4, 16, 8, 20); }
        }
        g.dispose();
    }

    private static void ligne(Graphics2D g, double... p) {
        Path2D trait = new Path2D.Double();
        trait.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) trait.lineTo(p[i], p[i + 1]);
        g.draw(trait);
    }

    private static void rect(Graphics2D g, double x, double y, double l, double h) { g.draw(new RoundRectangle2D.Double(x, y, l, h, 3, 3)); }

    private static void cercle(Graphics2D g, double cx, double cy, double r) { g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r)); }
}
