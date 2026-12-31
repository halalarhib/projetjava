package ma.larbi.reparation.modele;

import java.time.LocalDateTime;

/** caissePreteuseId est nul quand l'argent vient d'une autre personne. */
public record Pret(int id, double montant, LocalDateTime date, boolean rembourse, Integer caissePreteuseId, String preteur) {
}
