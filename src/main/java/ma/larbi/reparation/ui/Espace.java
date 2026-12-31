package ma.larbi.reparation.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Espace connecté : menu latéral à gauche, page à droite. */
public class Espace extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Pile menu = new Pile();
    private final JPanel contenu = new JPanel(new BorderLayout());
    private final Map<String, JButton> boutons = new LinkedHashMap<>();
    private final transient Map<String, Supplier<Page>> pages = new LinkedHashMap<>();

    public Espace(String nomEspace, String detail, String nomUtilisateur, String role, Runnable deconnexion) {
        super(new BorderLayout());
        JPanel barre = new JPanel(new BorderLayout());
        barre.setBackground(Theme.NUIT);
        barre.setPreferredSize(new Dimension(236, 0));
        barre.setBorder(BorderFactory.createEmptyBorder(20, 16, 18, 16));

        Carte carteEspace = new Carte(new BorderLayout(0, 4), Theme.NUIT_CARTE, null, 12);
        carteEspace.add(Ui.texte(nomEspace.toUpperCase(), Font.BOLD, 10, Theme.MARINE_TEXTE), BorderLayout.NORTH);
        carteEspace.add(Ui.texte(detail, Font.BOLD, 13, Color.WHITE));
        barre.add(new Pile().ajouter(logo(Color.WHITE), 0).ajouter(carteEspace, 18).ajouter(menu, 18).finir());

        Carte profil = new Carte(new BorderLayout(10, 0), Theme.NUIT_CARTE, null, 10);
        profil.add(Ui.pastille(new Icone(Icone.Forme.PERSONNES, 18, Color.WHITE), Theme.NUIT_ACTIF, 34), BorderLayout.WEST);
        profil.add(new Pile().ajouter(Ui.texte(nomUtilisateur, Font.BOLD, 13, Color.WHITE), 0)
                .ajouter(Ui.texte(role, Font.PLAIN, 11, Theme.MARINE_TEXTE), 2));
        barre.add(new Pile().ajouter(profil, 0).ajouter(lien("Déconnexion", Icone.Forme.SORTIE, deconnexion), 10), BorderLayout.SOUTH);

        add(barre, BorderLayout.WEST);
        add(contenu);
    }

    public Espace entree(String nom, Icone.Forme icone, Supplier<Page> page) {
        JButton b = lien(nom, icone, () -> ouvrir(nom));
        boutons.put(nom, b);
        pages.put(nom, page);
        menu.ajouter(b, 4);
        return this;
    }

    /** Ouvre une page du menu, avec des données fraîches. */
    public Page ouvrir(String nom) {
        Page page = pages.get(nom).get();
        montrer(page);
        boutons.forEach((n, b) -> b.putClientProperty("FlatLaf.style", styleLien(n.equals(nom))));
        return page;
    }

    /** Affiche une page de détail, sans changer l'entrée active du menu. */
    public void montrer(Page page) {
        page.recharger();
        contenu.removeAll();
        contenu.add(page);
        contenu.revalidate();
        contenu.repaint();
    }

    public static JPanel logo(Color couleurTexte) {
        JPanel p = Ui.transparent(new BorderLayout(10, 0));
        p.add(Ui.pastille(new Icone(Icone.Forme.OUTIL, 17, Color.WHITE), Theme.BLEU, 32), BorderLayout.WEST);
        p.add(Ui.texte("larbi moul tilifonate", Font.BOLD, 14, couleurTexte));
        return p;
    }

    private static JButton lien(String nom, Icone.Forme icone, Runnable action) {
        JButton b = new JButton(nom, new Icone(icone, 17, Theme.MARINE_TEXTE));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setIconTextGap(12);
        b.setFont(Theme.police(Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style", styleLien(false));
        b.addActionListener(e -> Ui.essayer(b, action));
        return b;
    }

    private static String styleLien(boolean actif) {
        String fond = actif ? "#24406f" : "#111c35";
        return "background: " + fond + "; focusedBackground: " + fond + "; hoverBackground: #1c2c4f; foreground: "
                + (actif ? "#ffffff" : "#b4c4e4") + "; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0; margin: 9,12,9,12";
    }
}
