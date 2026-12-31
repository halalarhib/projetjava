package ma.larbi.reparation.modele;

/** Ses opérations sont dans ReparationService, CaisseService et PretService. */
public class Reparateur extends Utilisateur {
    /** Part des recettes qui revient au réparateur (0 à 100). Le reste revient au propriétaire. */
    private double pourcentage;
    private Boutique boutique;

    public double getPourcentage() { return pourcentage; }
    public void setPourcentage(double pourcentage) { this.pourcentage = pourcentage; }
    public Boutique getBoutique() { return boutique; }
    public void setBoutique(Boutique boutique) { this.boutique = boutique; }
}
