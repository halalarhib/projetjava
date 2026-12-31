package ma.larbi.reparation.commun;

import java.time.format.DateTimeFormatter;

public final class Dates {
    public static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter JOUR_COURT = DateTimeFormatter.ofPattern("dd/MM");
    public static final DateTimeFormatter JOUR_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Dates() { }
}
