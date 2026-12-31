package ma.larbi.reparation.commun;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hachage PBKDF2 des mots de passe. Format enregistré : iterations:sel:empreinte. */
public final class MotDePasse {
    private static final int ITERATIONS = 120_000;
    private static final SecureRandom ALEA = new SecureRandom();
    // Sans 0/O ni 1/l/I, pour être recopié sans erreur
    private static final String LETTRES = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private MotDePasse() { }

    public static String hacher(String clair) {
        byte[] sel = new byte[16];
        ALEA.nextBytes(sel);
        Base64.Encoder b64 = Base64.getEncoder();
        return ITERATIONS + ":" + b64.encodeToString(sel) + ":" + b64.encodeToString(deriver(clair, sel, ITERATIONS));
    }

    public static boolean verifier(String clair, String enregistre) {
        String[] p = enregistre.split(":");
        if (p.length != 3) return false;
        Base64.Decoder b64 = Base64.getDecoder();
        return MessageDigest.isEqual(b64.decode(p[2]), deriver(clair, b64.decode(p[1]), Integer.parseInt(p[0])));
    }

    /** Mot de passe initial remis au réparateur recruté. */
    public static String generer() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < 10; i++) s.append(LETTRES.charAt(ALEA.nextInt(LETTRES.length())));
        return s.toString();
    }

    private static byte[] deriver(String clair, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clair.toCharArray(), sel, iterations, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
