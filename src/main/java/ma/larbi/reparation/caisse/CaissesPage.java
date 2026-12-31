package ma.larbi.reparation.caisse;

import java.util.List;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.modele.Caisse;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Tableau;
import ma.larbi.reparation.ui.Ui;

/** Le propriétaire consulte les caisses de tous ses réparateurs. */
public class CaissesPage extends Page {
    private static final long serialVersionUID = 1L;
    private final int proprietaireId;
    private int caisseChoisie;

    public CaissesPage(int proprietaireId) {
        super("Gestion de l'argent", "Caisses", "Cliquez sur une caisse pour voir ses mouvements depuis la dernière clôture.");
        this.proprietaireId = proprietaireId;
    }

    @Override
    protected void construire() {
        List<Caisse> caisses = CaisseService.listerPourProprietaire(proprietaireId);
        corps.ajouter(new Tableau<>(new String[] { "Réparateur", "Boutique", "Solde", "Recettes", "Part du propriétaire", "Prêts restants", "Caisse" }, caisses,
                c -> new Object[] { c.getReparateur().getNomComplet(), c.getReparateur().getBoutique().getNom(), Argent.format(c.getSolde()),
                        Argent.format(c.calculerRecettes()), Argent.format(c.calculerPartProprietaire()), Argent.format(c.calculerPretsRestants()),
                        c.isCloturee() ? Badge.gris("Clôturée") : Badge.vert("Ouverte") },
                "Aucune caisse : recrutez d'abord un réparateur.").largeurs(140, 130, 90, 90, 140, 110, 100)
                .auClic(c -> choisir(c.getId())), 0);
        caisses.stream().filter(c -> c.getId() == caisseChoisie).findFirst().ifPresent(c -> corps
                .ajouter(Ui.titre("Mouvements de " + c.getReparateur().getNomComplet(), 16), 22)
                .ajouter(CaissePage.tableau(c.getMouvements()), 12));
    }

    void choisir(int caisseId) {
        caisseChoisie = caisseId;
        recharger();
    }
}
