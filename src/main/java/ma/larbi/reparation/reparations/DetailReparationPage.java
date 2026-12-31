package ma.larbi.reparation.reparations;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;

import ma.larbi.reparation.authentification.ResultatSuiviPage;
import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Dates;
import ma.larbi.reparation.modele.Appareil;
import ma.larbi.reparation.modele.EtatReparation;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Espace;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class DetailReparationPage extends Page {
    private static final long serialVersionUID = 1L;
    private final int reparateurId;
    private final int reparationId;

    public DetailReparationPage(Espace espace, int reparateurId, int reparationId, String code) {
        super("Dossier de réparation", code, "Changez l'état des appareils, livrez ou annulez la réparation.");
        this.reparateurId = reparateurId;
        this.reparationId = reparationId;
        action(Ui.bouton("Copier le code", () -> Ui.copier(code)));
        action(Ui.bouton("Retour à la liste", () -> espace.ouvrir("Mes réparations")));
    }

    @Override
    protected void construire() {
        Reparation r = ReparationService.parId(reparateurId, reparationId);
        boolean modifiable = !r.getEtat().estFinal();

        corps.ajouter(Ui.colonnes(14,
                bloc("Client", r.getClient().getNom(), r.getClient().getTelephone()),
                bloc("Total", Argent.format(r.getTotal()), "Créée le " + r.getDateCreation().format(Dates.JOUR)),
                bloc("Avance", Argent.format(r.calculerAvance()), r.getEtat() == EtatReparation.ANNULE ? "Remboursée au client" : "Déjà encaissée"),
                bloc("Reste à payer", Argent.format(modifiable ? r.calculerReste() : 0), modifiable ? "À encaisser à la livraison" : "Dossier fermé")), 0);

        Pile liste = new Pile();
        JComponent titre = Ui.ligne(FlowLayout.LEFT, 10, Ui.titre("Appareils (" + r.getAppareils().size() + ")", 16), Badge.etat(r.getEtat()));
        if (modifiable) {
            liste.ajouter(Ui.deuxBouts(titre, Ui.bouton("+  Ajouter un appareil", () -> {
                if (AppareilFormulaire.creer(this, a -> ReparationService.ajouterAppareil(reparateurId, reparationId, a)).ouvrir()) recharger();
            })), 0);
        } else {
            liste.ajouter(titre, 0);
        }
        for (Appareil a : r.getAppareils()) liste.ajouter(ligne(a, modifiable), 10);
        Carte carte = new Carte();
        carte.add(liste);
        corps.ajouter(carte, 16);

        if (modifiable) {
            JButton livrer = Ui.boutonPrincipal("Livrer la réparation", () -> livrer(r));
            livrer.setEnabled(r.getEtat() == EtatReparation.TERMINE);
            corps.ajouter(Ui.deuxBouts(Ui.discret(livrer.isEnabled() ? "Tous les appareils sont terminés." : "La livraison est possible quand tous les appareils sont terminés."),
                    Ui.ligne(FlowLayout.RIGHT, 8, Ui.boutonDanger("Annuler la réparation", () -> annuler(r)), livrer)), 16);
        }
    }

    private static JComponent bloc(String libelle, String valeur, String detail) {
        Carte c = new Carte();
        c.add(new Pile().ajouter(Ui.discret(libelle), 0).ajouter(Ui.titre(valeur, 17), 6).ajouter(Ui.discret(detail), 4));
        return c;
    }

    private JComponent ligne(Appareil a, boolean modifiable) {
        Carte c = new Carte(new BorderLayout(12, 0), Theme.FOND, Theme.BORD, 12);
        c.add(Ui.centrer(Ui.pastille(ResultatSuiviPage.icone(a))), BorderLayout.WEST);
        c.add(new Pile().ajouter(Ui.gras(a.getModele()), 0).ajouter(Ui.discret(a.getType() + " · " + a.getCause()), 3)
                .ajouter(Ui.discret("Coût " + Argent.format(a.getCout()) + " · avance " + Argent.format(a.getAvance())
                        + " · reste " + Argent.format(a.reste())), 3));
        if (modifiable) {
            JComboBox<EtatReparation> etat = new JComboBox<>(new EtatReparation[] { EtatReparation.EN_COURS, EtatReparation.BLOQUE, EtatReparation.TERMINE });
            etat.setSelectedItem(a.getEtat());
            etat.setPreferredSize(new Dimension(130, 36));
            etat.addActionListener(e -> Ui.essayer(this, () -> {
                ReparationService.changerEtatAppareil(reparateurId, reparationId, a.getId(), (EtatReparation) etat.getSelectedItem());
                recharger();
            }));
            c.add(Ui.centrer(etat), BorderLayout.EAST);
        } else {
            c.add(Ui.centrer(Badge.etat(a.getEtat())), BorderLayout.EAST);
        }
        return c;
    }

    private void livrer(Reparation r) {
        if (!Ui.confirmer(this, "Reste à encaisser : " + Argent.format(r.calculerReste()) + ".\nConfirmez-vous la livraison au client ?", "Encaisser et livrer")) return;
        ReparationService.livrer(reparateurId, reparationId);
        recharger();
    }

    private void annuler(Reparation r) {
        String avance = r.calculerAvance() > 0 ? "Avance à rembourser au client : " + Argent.format(r.calculerAvance()) + ", retirée de votre caisse.\n" : "";
        if (!Ui.confirmer(this, avance + "L'annulation est définitive.", "Annuler la réparation")) return;
        ReparationService.annuler(reparateurId, reparationId);
        recharger();
    }
}
