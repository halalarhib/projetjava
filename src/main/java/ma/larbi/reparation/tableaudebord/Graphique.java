package ma.larbi.reparation.tableaudebord;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComponent;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Dates;
import ma.larbi.reparation.ui.Theme;

/** Encaissements par jour, en barres. Survoler une barre affiche son montant. */
class Graphique extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final int GAUCHE = 58;
    private static final int BAS = 24;
    private static final int HAUT = 8;
    private final transient List<Map.Entry<LocalDate, Double>> jours;
    private final double maximum;

    Graphique(Map<LocalDate, Double> valeurs) {
        jours = new ArrayList<>(valeurs.entrySet());
        maximum = echelle(jours.stream().mapToDouble(Map.Entry::getValue).max().orElse(0));
        setPreferredSize(new Dimension(300, 190));
        setToolTipText("");
    }

    /** Arrondit au-dessus : 1, 2, 4 ou 8 fois une puissance de 10, pour des graduations rondes. */
    private static double echelle(double max) {
        if (max <= 0) return 1000;
        double puissance = Math.pow(10, Math.floor(Math.log10(max)));
        for (double m : new double[] { 1, 2, 4, 8 }) if (max <= m * puissance) return m * puissance;
        return 10 * puissance;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(Theme.police(Font.PLAIN, 11));
        FontMetrics fm = g.getFontMetrics();
        int hauteur = getHeight() - BAS - HAUT;
        for (int i = 0; i <= 4; i++) {
            int y = HAUT + hauteur - hauteur * i / 4;
            g.setColor(Theme.ENTETE);
            g.drawLine(GAUCHE, y, getWidth(), y);
            g.setColor(Theme.GRIS);
            g.drawString(Argent.format(maximum * i / 4).replace(" DH", ""), 0, y + 4);
        }
        double pas = (getWidth() - GAUCHE) / (double) jours.size();
        int largeur = (int) Math.min(36, pas * 0.6);
        for (int i = 0; i < jours.size(); i++) {
            int centre = (int) (GAUCHE + pas * (i + 0.5));
            int h = (int) Math.round(hauteur * jours.get(i).getValue() / maximum);
            g.setColor(i == jours.size() - 1 ? Theme.BLEU : Theme.BLEU_BARRE);
            if (h > 0) g.fillRoundRect(centre - largeur / 2, HAUT + hauteur - h, largeur, h, 6, 6);
            String jour = jours.get(i).getKey().format(Dates.JOUR_COURT);
            g.setColor(Theme.GRIS);
            g.drawString(jour, centre - fm.stringWidth(jour) / 2, getHeight() - 6);
        }
        g.dispose();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = (int) ((e.getX() - GAUCHE) / ((getWidth() - GAUCHE) / (double) jours.size()));
        if (e.getX() < GAUCHE || i >= jours.size()) return null;
        return jours.get(i).getKey().format(Dates.JOUR) + " : " + Argent.format(jours.get(i).getValue());
    }
}
