package ma.larbi.reparation.commun;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public final class Argent {
    private Argent() { }

    public static double arrondir(double montant) { return Math.round(montant * 100) / 100.0; }

    public static boolean egal(double a, double b) { return Math.abs(a - b) < 0.005; }

    public static String format(double montant) {
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator(' ');
        s.setDecimalSeparator(',');
        String motif = egal(montant, Math.rint(montant)) ? "#,##0" : "#,##0.00";
        return new DecimalFormat(motif, s).format(montant) + " DH";
    }

    /** Lit un montant saisi au clavier : « 1 250,50 » ou « 1250.50 ». */
    public static double lire(String texte, String champ) {
        String propre = texte.replaceAll("[\\s\\u00a0]|DH", "").replace(',', '.');
        if (!propre.matches("\\d{1,8}(\\.\\d{1,2})?")) {
            throw new ErreurMetier(champ + " : saisissez un montant valide, par exemple 250 ou 99,50.");
        }
        return Double.parseDouble(propre);
    }
}
