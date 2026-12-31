package ma.larbi.reparation.boutique;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Base64;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JComponent;

import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.modele.Boutique;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

/** Conversion du logo entre fichier image et texte Base64 enregistré en base. */
final class Logo {
    private static final int COTE = 96;

    private Logo() { }

    static String lireFichier(File fichier) {
        try {
            BufferedImage source = ImageIO.read(fichier);
            if (source == null) throw new ErreurMetier("Logo : choisissez une image PNG ou JPG.");
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            ImageIO.write(redimensionner(source, COTE), "png", sortie);
            return Base64.getEncoder().encodeToString(sortie.toByteArray());
        } catch (IOException e) {
            throw new ErreurMetier("Logo : ce fichier est illisible.");
        }
    }

    static JComponent pastille(Boutique b, int cote) {
        if (b.getLogo() != null) {
            try {
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(Base64.getDecoder().decode(b.getLogo())));
                if (image != null) return Ui.pastille(new ImageIcon(redimensionner(image, cote)), Theme.BLEU_CLAIR, cote);
            } catch (IOException | IllegalArgumentException e) {
                // logo abîmé : on affiche l'icône par défaut
            }
        }
        return Ui.pastille(new Icone(Icone.Forme.BOUTIQUE, cote / 2, Theme.BLEU_FONCE), Theme.BLEU_CLAIR, cote);
    }

    private static BufferedImage redimensionner(BufferedImage source, int cote) {
        double echelle = Math.min((double) cote / source.getWidth(), (double) cote / source.getHeight());
        int l = Math.max(1, (int) (source.getWidth() * echelle));
        int h = Math.max(1, (int) (source.getHeight() * echelle));
        BufferedImage image = new BufferedImage(cote, cote, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(source, (cote - l) / 2, (cote - h) / 2, l, h, null);
        g.dispose();
        return image;
    }
}
