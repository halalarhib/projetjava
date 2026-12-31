package ma.larbi.reparation.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/** Panneau aux coins arrondis. */
public class Carte extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Color bord;

    public Carte() { this(new BorderLayout(), Color.WHITE, Theme.BORD, 16); }

    public Carte(LayoutManager disposition, Color fond, Color bord, int marge) {
        super(disposition);
        this.bord = bord;
        setBackground(fond);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(marge, marge, marge, marge));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        if (bord != null) {
            g.setColor(bord);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        }
        g.dispose();
    }
}
