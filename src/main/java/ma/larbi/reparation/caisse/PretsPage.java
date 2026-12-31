package ma.larbi.reparation.caisse;

import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Dates;
import ma.larbi.reparation.modele.Caisse;
import ma.larbi.reparation.modele.Pret;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Formulaire;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Tableau;
import ma.larbi.reparation.ui.Ui;

public class PretsPage extends Page {
    private static final long serialVersionUID = 1L;
    private static final String AUTRE_PERSONNE = "Une autre personne";
    private final int reparateurId;

    /** Une caisse prêteuse dans la liste déroulante. */
    private record Choix(Caisse caisse) {
        @Override public String toString() { return caisse.getReparateur().getNomComplet() + " (" + Argent.format(caisse.getSolde()) + ")"; }
    }

    public PretsPage(int reparateurId) {
        super("Gestion de l'argent", "Mes prêts", "Empruntez quand la caisse est vide, puis remboursez avant la clôture.");
        this.reparateurId = reparateurId;
        action(Ui.boutonPrincipal("+  Nouveau prêt", () -> {
            if (formulaire().ouvrir()) recharger();
        }));
    }

    @Override
    protected void construire() {
        Caisse c = CaisseService.parReparateur(reparateurId);
        List<Pret> prets = c.getPrets();
        Tableau<Pret> tableau = new Tableau<>(new String[] { "Prêteur", "Montant", "Date", "État" }, prets,
                p -> new Object[] { p.preteur(), Argent.format(p.montant()), p.date().format(Dates.JOUR_HEURE),
                        p.rembourse() ? Badge.vert("Remboursé") : Badge.orange("À rembourser") },
                "Aucun prêt.").largeurs(240, 110, 140, 130);
        JButton rembourser = Ui.bouton("Rembourser le prêt sélectionné", () -> rembourser(tableau.getSelection()));
        rembourser.setEnabled(false);
        tableau.surSelection(() -> rembourser.setEnabled(tableau.getSelection() != null && !tableau.getSelection().rembourse()));
        corps.ajouter(Ui.deuxBouts(Ui.discret("Solde de la caisse : " + Argent.format(c.getSolde())
                + " · à rembourser : " + Argent.format(c.calculerPretsRestants())), rembourser), 0).ajouter(tableau, 12);
    }

    private void rembourser(Pret p) {
        if (!Ui.confirmer(this, "Rembourser " + Argent.format(p.montant()) + " à « " + p.preteur() + " » ?", "Rembourser")) return;
        PretService.rembourser(reparateurId, p.id());
        recharger();
    }

    Formulaire formulaire() {
        JComboBox<Object> source = new JComboBox<>();
        for (Caisse c : CaisseService.listerPreteuses(reparateurId)) source.addItem(new Choix(c));
        source.addItem(AUTRE_PERSONNE);
        JTextField personne = Ui.champ("Seulement pour une autre personne");
        JTextField montant = Ui.champ("300");
        Runnable ajuster = () -> personne.setEnabled(source.getSelectedItem() == AUTRE_PERSONNE);
        source.addActionListener(e -> ajuster.run());
        ajuster.run();
        return new Formulaire(this, "Nouveau prêt", "L'argent est ajouté à votre caisse et le prêt est enregistré.", "Emprunter", () -> {
            double m = Argent.lire(montant.getText(), "Montant");
            if (source.getSelectedItem() instanceof Choix c) {
                PretService.emprunterACaisse(reparateurId, c.caisse().getReparateur().getId(), m);
            } else {
                PretService.emprunterAPersonne(reparateurId, personne.getText(), m);
            }
        }).champ("Emprunter à la caisse de", source).champ("Nom du prêteur", personne).champ("Montant (DH)", montant);
    }
}
