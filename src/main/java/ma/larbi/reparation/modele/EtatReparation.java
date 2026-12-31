package ma.larbi.reparation.modele;

public enum EtatReparation {
    EN_COURS("En cours"), BLOQUE("Bloqué"), ANNULE("Annulé"), TERMINE("Terminé"), LIVRE("Livré");

    private final String libelle;

    EtatReparation(String libelle) { this.libelle = libelle; }

    /** Une réparation livrée ou annulée ne peut plus changer. */
    public boolean estFinal() { return this == LIVRE || this == ANNULE; }

    @Override
    public String toString() { return libelle; }
}
