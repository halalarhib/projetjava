package ma.larbi.reparation.reparations;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Dates;
import ma.larbi.reparation.modele.EtatReparation;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Espace;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Tableau;
import ma.larbi.reparation.ui.Ui;

public class ReparationsPage extends Page {
    private static final long serialVersionUID = 1L;
    private final int reparateurId;
    private final Espace espace;
    private final JTextField recherche = Ui.champ("Code de suivi, client ou téléphone, puis Entrée");
    private final JComboBox<Object> filtre = new JComboBox<>();

    public ReparationsPage(Espace espace, int reparateurId) {
        super("Atelier", "Mes réparations", "Cliquez sur une réparation pour l'ouvrir.");
        this.espace = espace;
        this.reparateurId = reparateurId;
        filtre.addItem("Tous les états");
        for (EtatReparation e : EtatReparation.values()) filtre.addItem(e);
        filtre.setPreferredSize(new Dimension(170, 38));
        filtre.addActionListener(e -> Ui.essayer(this, this::recharger));
        recherche.addActionListener(e -> Ui.essayer(this, this::recharger));
        action(Ui.boutonPrincipal("+  Nouvelle réparation", () -> espace.ouvrir("Nouvelle réparation")));
    }

    @Override
    protected void construire() {
        JPanel barre = Ui.transparent(new BorderLayout(10, 0));
        barre.add(recherche);
        barre.add(filtre, BorderLayout.EAST);
        EtatReparation etat = filtre.getSelectedItem() instanceof EtatReparation e ? e : null;
        List<Reparation> liste = ReparationService.lister(reparateurId, recherche.getText(), etat);
        corps.ajouter(barre, 0).ajouter(new Tableau<>(
                new String[] { "Code", "Client", "Téléphone", "Appareils", "Total", "Reste", "État", "Créée le" }, liste,
                r -> new Object[] { r.getCodeSuivi(), r.getClient().getNom(), r.getClient().getTelephone(), r.getNomsAppareils(),
                        Argent.format(r.getTotal()), Argent.format(r.getEtat().estFinal() ? 0 : r.calculerReste()), Badge.etat(r.getEtat()),
                        r.getDateCreation().format(Dates.JOUR) },
                "Aucune réparation ne correspond.").largeurs(120, 120, 100, 210, 80, 80, 95, 90)
                .auClic(r -> espace.montrer(new DetailReparationPage(espace, reparateurId, r.getId(), r.getCodeSuivi()))), 12);
    }
}
