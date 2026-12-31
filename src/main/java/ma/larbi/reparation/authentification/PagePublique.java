package ma.larbi.reparation.authentification;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import ma.larbi.reparation.ui.Espace;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

/** Base des écrans sans menu : en-tête, colonne centrée, pied de page. */
abstract class PagePublique extends JPanel {
    private static final long serialVersionUID = 1L;
    protected static final int LARGEUR = 430;
    protected final Pile colonne = new Pile();

    /** retour nul = pas de bouton retour. */
    PagePublique(Runnable retour) {
        super(new BorderLayout());
        setBackground(Theme.FOND);
        JPanel tete = new JPanel(new BorderLayout());
        tete.setBackground(Color.WHITE);
        tete.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORD),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        tete.add(Espace.logo(Theme.TEXTE), BorderLayout.WEST);
        if (retour != null) {
            JButton b = Ui.bouton("Retour", retour);
            tete.add(Ui.ligne(FlowLayout.RIGHT, 0, b), BorderLayout.EAST);
        }
        add(tete, BorderLayout.NORTH);

        JPanel cadre = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;
            @Override public Dimension getPreferredSize() { return new Dimension(LARGEUR, super.getPreferredSize().height); }
        };
        cadre.setOpaque(false);
        cadre.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        cadre.add(colonne);
        JScrollPane defilement = new JScrollPane(Ui.centrer(cadre));
        defilement.setBorder(null);
        defilement.setOpaque(false);
        defilement.getViewport().setOpaque(false);
        defilement.getVerticalScrollBar().setUnitIncrement(24);
        add(defilement);

        JPanel pied = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        pied.setBackground(Theme.ENTETE);
        pied.add(Ui.discret("© 2026 larbi moul tilifonate"));
        add(pied, BorderLayout.SOUTH);
    }
}
