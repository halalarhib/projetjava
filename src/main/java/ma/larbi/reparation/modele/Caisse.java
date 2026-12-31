package ma.larbi.reparation.modele;

import java.util.ArrayList;
import java.util.List;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.ErreurMetier;

public class Caisse {
    private final int id;
    private final Reparateur reparateur;
    private double solde;
    private boolean cloturee;
    /** Mouvements depuis la dernière clôture. */
    private final List<Mouvement> mouvements = new ArrayList<>();
    private final List<Pret> prets = new ArrayList<>();

    public Caisse(int id, Reparateur reparateur, double solde, boolean cloturee) {
        this.id = id;
        this.reparateur = reparateur;
        this.solde = solde;
        this.cloturee = cloturee;
    }

    public void encaisser(double montant) {
        verifierMontant(montant);
        solde = Argent.arrondir(solde + montant);
    }

    public void retirer(double montant) {
        verifierMontant(montant);
        if (montant > solde) {
            throw new ErreurMetier("Solde insuffisant : la caisse contient " + Argent.format(solde)
                    + " et il faut " + Argent.format(montant) + ". Vous pouvez emprunter depuis « Mes prêts ».");
        }
        solde = Argent.arrondir(solde - montant);
    }

    /** Encaissements des réparations moins les avances rendues, sans les prêts ni les apports. */
    public double calculerRecettes() {
        return Argent.arrondir(mouvements.stream()
                .filter(m -> m.reparationId() != null).mapToDouble(Mouvement::montantSigne).sum());
    }

    public double calculerPartProprietaire() {
        return Argent.arrondir(Math.max(0, calculerRecettes()) * (100 - reparateur.getPourcentage()) / 100);
    }

    public double calculerPretsRestants() {
        return Argent.arrondir(prets.stream().filter(p -> !p.rembourse()).mapToDouble(Pret::montant).sum());
    }

    /** Ce que contiendrait la caisse une fois tous les prêts remboursés. */
    public double calculerCaisseNette() { return Argent.arrondir(solde - calculerPretsRestants()); }

    public boolean verifierCaisseNette() { return Argent.egal(solde, calculerCaisseNette()); }

    public void cloturer() {
        if (cloturee) throw new ErreurMetier("La caisse est déjà clôturée.");
        if (!verifierCaisseNette()) throw new ErreurMetier("Remboursez d'abord les prêts en cours.");
        cloturee = true;
    }

    private void verifierMontant(double montant) {
        if (cloturee) throw new ErreurMetier("La caisse est clôturée. Ouvrez-la depuis « Ma caisse ».");
        if (!(montant > 0)) throw new ErreurMetier("Le montant doit être supérieur à 0.");
    }

    public int getId() { return id; }
    public Reparateur getReparateur() { return reparateur; }
    public double getSolde() { return solde; }
    public boolean isCloturee() { return cloturee; }
    public List<Mouvement> getMouvements() { return mouvements; }
    public List<Pret> getPrets() { return prets; }
}
