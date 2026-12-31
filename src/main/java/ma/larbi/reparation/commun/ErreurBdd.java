package ma.larbi.reparation.commun;

/** Problème technique avec la base de données. */
public class ErreurBdd extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ErreurBdd(String message, Throwable cause) { super(message, cause); }
}
