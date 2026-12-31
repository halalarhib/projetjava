package ma.larbi.reparation.ui;

import java.awt.Color;
import java.awt.Font;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;

/** Couleurs et polices de la maquette Figma. */
public final class Theme {
    public static final Color FOND = new Color(0xF5F7FC);
    public static final Color NUIT = new Color(0x111C35);
    public static final Color NUIT_CARTE = new Color(0x1C2C4F);
    public static final Color NUIT_ACTIF = new Color(0x24406F);
    public static final Color MARINE = new Color(0x152544);
    public static final Color MARINE_TEXTE = new Color(0xB4C4E4);
    public static final Color BLEU = new Color(0x2563EB);
    public static final Color BLEU_FONCE = new Color(0x1D4FBF);
    public static final Color BLEU_CLAIR = new Color(0xE8F0FF);
    public static final Color BLEU_BARRE = new Color(0x9DBBFF);
    public static final Color TEXTE = new Color(0x17213C);
    public static final Color GRIS = new Color(0x5B6985);
    public static final Color BORD = new Color(0xDFE6F2);
    public static final Color ENTETE = new Color(0xF0F4FB);
    public static final Color VERT = new Color(0x17663F);
    public static final Color VERT_CLAIR = new Color(0xDDF5E7);
    public static final Color ORANGE = new Color(0x9A4A0C);
    public static final Color ORANGE_CLAIR = new Color(0xFFEBD2);
    public static final Color ROUGE = new Color(0xA61B32);
    public static final Color ROUGE_CLAIR = new Color(0xFFE9EA);
    public static final Color ARDOISE = new Color(0x4A5670);
    public static final Color ARDOISE_CLAIR = new Color(0xE8ECF3);

    private Theme() { }

    public static void installer() {
        FlatInterFont.install();
        UIManager.put("defaultFont", new Font(FlatInterFont.FAMILY, Font.PLAIN, 13));
        FlatLightLaf.setup();
        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", BLEU_BARRE);
        UIManager.put("Component.focusedBorderColor", BLEU);
        UIManager.put("Component.borderColor", new Color(0xCBD5E6));
        UIManager.put("Label.foreground", TEXTE);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        // Textes des boîtes de dialogue en français
        UIManager.put("OptionPane.yesButtonText", "Oui");
        UIManager.put("OptionPane.noButtonText", "Non");
        UIManager.put("OptionPane.cancelButtonText", "Annuler");
        UIManager.put("OptionPane.okButtonText", "OK");
    }

    public static Font police(int style, int taille) { return new Font(FlatInterFont.FAMILY, style, taille); }
}
