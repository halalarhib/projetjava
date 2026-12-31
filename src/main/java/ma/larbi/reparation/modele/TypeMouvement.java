package ma.larbi.reparation.modele;

public enum TypeMouvement {
    ENCAISSEMENT("Encaissement", true),
    RETRAIT("Retrait", false),
    REMBOURSEMENT_CLIENT("Remboursement client", false),
    PRET_RECU("Prêt reçu", true),
    REMBOURSEMENT_PRET("Remboursement prêt", false);

    private final String libelle;
    private final boolean entree;

    TypeMouvement(String libelle, boolean entree) {
        this.libelle = libelle;
        this.entree = entree;
    }

    /** Vrai si l'argent entre dans la caisse, faux s'il en sort. */
    public boolean estEntree() { return entree; }

    @Override
    public String toString() { return libelle; }
}
