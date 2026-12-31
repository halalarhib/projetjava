package ma.larbi.reparation.modele;

public enum TypeAppareil {
    TELEPHONE("Téléphone"), TABLETTE("Tablette"), PC("PC"), AUTRE("Autre");

    private final String libelle;

    TypeAppareil(String libelle) { this.libelle = libelle; }

    @Override
    public String toString() { return libelle; }
}
