package ma.larbi.reparation.modele;

public class Boutique {
    private int id;
    private String numeroPatente;
    private String nom;
    private String ville;
    private String adresse;
    /** Image PNG encodée en Base64, pour que toute l'équipe la voie depuis la base. */
    private String logo;

    public void modifierInfos(String nom, String ville, String adresse, String numeroPatente, String logo) {
        this.nom = nom;
        this.ville = ville;
        this.adresse = adresse;
        this.numeroPatente = numeroPatente;
        this.logo = logo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumeroPatente() { return numeroPatente; }
    public String getNom() { return nom; }
    public String getVille() { return ville; }
    public String getAdresse() { return adresse; }
    public String getLogo() { return logo; }

    /** Texte affiché dans les listes déroulantes. */
    @Override
    public String toString() { return nom + " · " + ville; }
}
