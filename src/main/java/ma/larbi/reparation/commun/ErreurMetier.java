package ma.larbi.reparation.commun;

/** Règle de gestion non respectée : le message est affiché tel quel à l'utilisateur. */
public class ErreurMetier extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ErreurMetier(String message) { super(message); }
}
