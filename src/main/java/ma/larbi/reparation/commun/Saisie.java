package ma.larbi.reparation.commun;

/** Contrôles communs à tous les formulaires. */
public final class Saisie {
    private Saisie() { }

    public static String obligatoire(String valeur, String champ, int longueurMax) {
        String v = valeur == null ? "" : valeur.trim();
        if (v.isEmpty()) throw new ErreurMetier(champ + " : ce champ est obligatoire.");
        if (v.length() > longueurMax) throw new ErreurMetier(champ + " : " + longueurMax + " caractères maximum.");
        return v;
    }

    public static String telephone(String valeur) {
        String v = obligatoire(valeur, "Téléphone", 30).replaceAll("[\\s.-]", "");
        if (!v.matches("\\+?\\d{9,14}")) throw new ErreurMetier("Téléphone : numéro invalide, par exemple 0612345678.");
        return v;
    }
}
