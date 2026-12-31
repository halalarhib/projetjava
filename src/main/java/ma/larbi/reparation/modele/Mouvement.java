package ma.larbi.reparation.modele;

import java.time.LocalDateTime;

/** reparationId est nul quand le mouvement ne vient pas d'une réparation (prêt, apport, retrait). */
public record Mouvement(LocalDateTime date, double montant, TypeMouvement type, String libelle, Integer reparationId) {

    public double montantSigne() { return type.estEntree() ? montant : -montant; }
}
