package ma.larbi.reparation.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import ma.larbi.reparation.commun.ErreurBdd;
import ma.larbi.reparation.commun.ErreurMetier;

/** Fabrique des composants communs, pour que tous les modules se ressemblent. */
public final class Ui {
    public static final String AIDE_XAMPP = "La base de données ne répond pas.\n\n"
            + "1. Ouvrez XAMPP Control Panel.\n2. Cliquez sur « Start » à côté de MySQL.\n3. Réessayez.\n\n"
            + "Si votre MySQL n'utilise pas les réglages par défaut, modifiez src/main/resources/bdd.properties.";

    private Ui() { }

    // ----- Textes -----

    public static JLabel texte(String contenu, int style, int taille, Color couleur) {
        JLabel l = new JLabel();
        l.putClientProperty("html.disable", Boolean.TRUE); // un nom saisi ne doit jamais être lu comme du HTML
        l.setText(contenu);
        l.setFont(Theme.police(style, taille));
        l.setForeground(couleur);
        return l;
    }

    public static JLabel texte(String contenu) { return texte(contenu, Font.PLAIN, 13, Theme.TEXTE); }
    public static JLabel gras(String contenu) { return texte(contenu, Font.BOLD, 13, Theme.TEXTE); }
    public static JLabel discret(String contenu) { return texte(contenu, Font.PLAIN, 12, Theme.GRIS); }
    public static JLabel titre(String contenu, int taille) { return texte(contenu, Font.BOLD, taille, Theme.TEXTE); }
    public static JLabel surtitre(String contenu) { return texte(contenu.toUpperCase(), Font.BOLD, 10, Theme.BLEU_FONCE); }

    /** Texte sur plusieurs lignes, coupé à la largeur donnée. */
    public static JLabel paragraphe(String contenu, int largeur, Color couleur) {
        String sur = contenu.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        JLabel l = new JLabel("<html><div style='width:" + Math.round(largeur / 1.3) + "px'>" + sur + "</div></html>");
        l.setForeground(couleur);
        return l;
    }

    // ----- Boutons -----

    public static JButton boutonPrincipal(String texte, Runnable action) {
        return bouton(texte, action, Theme.BLEU, Color.WHITE, Theme.BLEU);
    }

    public static JButton bouton(String texte, Runnable action) {
        return bouton(texte, action, Color.WHITE, Theme.TEXTE, new Color(0xCBD5E6));
    }

    public static JButton boutonDanger(String texte, Runnable action) {
        return bouton(texte, action, Color.WHITE, Theme.ROUGE, new Color(0xF2C2C8));
    }

    private static JButton bouton(String texte, Runnable action, Color fond, Color couleur, Color bord) {
        JButton b = new JButton(texte);
        b.setFont(Theme.police(Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("FlatLaf.style", "background: " + hex(fond) + "; foreground: " + hex(couleur) + "; borderColor: " + hex(bord)
                + "; focusedBackground: " + hex(fond) + "; hoverBackground: darken(" + hex(fond) + ",4%); margin: 8,16,8,16");
        b.addActionListener(e -> essayer(b, action));
        return b;
    }

    private static String hex(Color c) { return String.format("#%06x", c.getRGB() & 0xFFFFFF); }

    // ----- Champs -----

    public static JTextField champ(String exemple) { return preparer(new JTextField(), exemple); }

    public static JPasswordField champSecret(String exemple) {
        JPasswordField p = preparer(new JPasswordField(), exemple);
        p.putClientProperty("FlatLaf.style", "showRevealButton: true");
        return p;
    }

    private static <T extends JTextField> T preparer(T champ, String exemple) {
        champ.putClientProperty("JTextField.placeholderText", exemple);
        champ.setPreferredSize(new Dimension(120, 38));
        champ.setMargin(new java.awt.Insets(2, 8, 2, 8));
        return champ;
    }

    /** Un champ avec son libellé au-dessus. */
    public static JPanel avecLibelle(String libelle, JComponent champ) {
        JPanel p = transparent(new BorderLayout(0, 6));
        JLabel l = texte(libelle, Font.BOLD, 12, Theme.TEXTE);
        l.setLabelFor(champ);
        p.add(l, BorderLayout.NORTH);
        p.add(champ);
        if (champ.getPreferredSize().height < 38) champ.setPreferredSize(new Dimension(champ.getPreferredSize().width, 38));
        return p;
    }

    // ----- Disposition -----

    public static JPanel transparent(java.awt.LayoutManager disposition) {
        JPanel p = new JPanel(disposition);
        p.setOpaque(false);
        return p;
    }

    public static JPanel ligne(int alignement, int espace, Component... composants) {
        JPanel p = transparent(new FlowLayout(alignement, espace, 0));
        // FlowLayout ajoute l'espace aussi sur les bords : on le compense
        p.setBorder(BorderFactory.createEmptyBorder(0, -espace, 0, -espace));
        for (Component c : composants) p.add(c);
        return p;
    }

    public static JPanel colonnes(int espace, JComponent... composants) {
        JPanel p = transparent(new GridLayout(1, 0, espace, 0));
        for (JComponent c : composants) p.add(c);
        return p;
    }

    public static JPanel deuxBouts(JComponent gauche, JComponent droite) {
        JPanel p = transparent(new BorderLayout(12, 0));
        p.add(gauche, BorderLayout.CENTER);
        p.add(centrer(droite), BorderLayout.EAST);
        return p;
    }

    /** Centre verticalement et horizontalement sans étirer. */
    public static JPanel centrer(JComponent c) {
        JPanel p = transparent(new GridBagLayout());
        p.add(c);
        return p;
    }

    public static JComponent pastille(Icon icone, Color fond, int cote) {
        Carte c = new Carte(new GridBagLayout(), fond, null, 0);
        c.add(new JLabel(icone));
        c.setPreferredSize(new Dimension(cote, cote));
        c.setMinimumSize(new Dimension(cote, cote));
        return c;
    }

    public static JComponent pastille(Icone.Forme forme) {
        return pastille(new Icone(forme, 18, Theme.BLEU_FONCE), Theme.BLEU_CLAIR, 34);
    }

    public static Carte alerte(String message, int largeur, Color couleur, Color fond) {
        Carte c = new Carte(new BorderLayout(), fond, null, 12);
        c.add(paragraphe(message, largeur, couleur));
        return c;
    }

    // ----- Messages -----

    /** Exécute une action et affiche clairement ce qui a échoué. */
    public static void essayer(Component parent, Runnable action) {
        try {
            action.run();
        } catch (ErreurMetier e) {
            JOptionPane.showMessageDialog(parent, texteDialogue(e.getMessage()), "Action impossible", JOptionPane.WARNING_MESSAGE);
        } catch (ErreurBdd e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, e.getMessage() + "\n\n" + AIDE_XAMPP, "Base de données", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void informer(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, texteDialogue(message), "C'est fait", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmer(Component parent, String question, String action) {
        Object[] choix = { action, "Retour" };
        return JOptionPane.showOptionDialog(parent, texteDialogue(question), "Confirmation", JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE, null, choix, choix[1]) == 0;
    }

    private static JLabel texteDialogue(String message) { return paragraphe(message, 380, Theme.TEXTE); }

    public static void copier(String texte) {
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(texte), null);
    }
}
