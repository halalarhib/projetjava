package ma.larbi.reparation.modele;

import ma.larbi.reparation.commun.Argent;

public class Appareil {
    private int id;
    private final TypeAppareil type;
    private final String modele;
    private final String cause;
    private final double cout;
    private final double avance;
    private EtatReparation etat = EtatReparation.EN_COURS;

    public Appareil(TypeAppareil type, String modele, String cause, double cout, double avance) {
        this.type = type;
        this.modele = modele;
        this.cause = cause;
        this.cout = cout;
        this.avance = avance;
    }

    public double reste() { return Argent.arrondir(cout - avance); }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public TypeAppareil getType() { return type; }
    public String getModele() { return modele; }
    public String getCause() { return cause; }
    public double getCout() { return cout; }
    public double getAvance() { return avance; }
    public EtatReparation getEtat() { return etat; }
    public void setEtat(EtatReparation etat) { this.etat = etat; }
}
