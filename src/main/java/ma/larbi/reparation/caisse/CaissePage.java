package ma.larbi.reparation.caisse;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Dates;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.modele.Caisse;
import ma.larbi.reparation.modele.Mouvement;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Espace;
import ma.larbi.reparation.ui.Formulaire;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Tableau;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class CaissePage extends Page {
    private static final long serialVersionUID = 1L;
    private final int reparateurId;
    private final Espace espace;

    public CaissePage(Espace espace, int reparateurId) {
        super("Gestion de l'argent", "Ma caisse", "Mouvements depuis la dernière clôture.");
        this.espace = espace;
        this.reparateurId = reparateurId;
    }

    @Override
    protected void construire() {
        Caisse c = CaisseService.parReparateur(reparateurId);
        if (c.isCloturee()) {
            corps.ajouter(bandeau("La caisse est clôturée. Ouvrez-la pour commencer une nouvelle journée.", "Ouvrir la caisse", () -> {
                CaisseService.ouvrir(reparateurId);
                recharger();
            }), 0);
        } else if (c.getSolde() == 0) {
            corps.ajouter(bandeau("Votre caisse est vide. Vous pouvez emprunter à une autre caisse ou à une personne.", "Emprunter",
                    () -> espace.ouvrir("Mes prêts")), 0);
        }
        corps.ajouter(resume(c), c.isCloturee() || c.getSolde() == 0 ? 14 : 0);
        JComponent boutons = c.isCloturee() ? Badge.gris("Clôturée") : Ui.ligne(FlowLayout.RIGHT, 8,
                Ui.bouton("Ajouter de l'argent", () -> operation(true)), Ui.bouton("Retirer de l'argent", () -> operation(false)),
                Ui.boutonPrincipal("Clôturer la caisse", this::cloturer));
        corps.ajouter(Ui.deuxBouts(Ui.titre("Mouvements", 16), boutons), 20).ajouter(tableau(c.getMouvements()), 12);
    }

    static JComponent resume(Caisse c) {
        return Ui.colonnes(14, bloc("Solde", c.getSolde(), "Argent dans la caisse"),
                bloc("Recettes", c.calculerRecettes(), "Venant des réparations"),
                bloc("Part du propriétaire", c.calculerPartProprietaire(), "À remettre à la clôture"),
                bloc("Prêts à rembourser", c.calculerPretsRestants(), "Doit être à 0 pour clôturer"));
    }

    static Tableau<Mouvement> tableau(List<Mouvement> mouvements) {
        return new Tableau<>(new String[] { "Libellé", "Type", "Date", "Montant" }, mouvements,
                m -> new Object[] { m.libelle(), m.type(), m.date().format(Dates.JOUR_HEURE),
                        (m.type().estEntree() ? "+ " : "− ") + Argent.format(m.montant()) },
                "Aucun mouvement depuis la dernière clôture.").largeurs(260, 160, 140, 110);
    }

    private static JComponent bloc(String libelle, double montant, String detail) {
        Carte c = new Carte();
        c.add(new Pile().ajouter(Ui.discret(libelle), 0).ajouter(Ui.titre(Argent.format(montant), 20), 6).ajouter(Ui.texte(detail, Font.PLAIN, 11, Theme.GRIS), 4));
        return c;
    }

    private static JComponent bandeau(String message, String bouton, Runnable action) {
        Carte c = new Carte(new BorderLayout(12, 0), Theme.ORANGE_CLAIR, null, 12);
        c.add(Ui.texte(message, Font.BOLD, 13, Theme.ORANGE));
        c.add(Ui.bouton(bouton, action), BorderLayout.EAST);
        return c;
    }

    private void operation(boolean ajout) {
        JTextField montant = Ui.champ("200");
        JTextField motif = Ui.champ(ajout ? "Fond de caisse" : "Achat de pièces");
        Formulaire f = new Formulaire(this, ajout ? "Ajouter de l'argent" : "Retirer de l'argent",
                "Hors réparations : ce mouvement ne change pas la part du propriétaire.", "Enregistrer", () -> {
                    double m = Argent.lire(montant.getText(), "Montant");
                    if (ajout) CaisseService.apporter(reparateurId, m, motif.getText());
                    else CaisseService.retirer(reparateurId, m, motif.getText());
                }).champ("Montant (DH)", montant).champ("Motif", motif);
        if (f.ouvrir()) recharger();
    }

    private void cloturer() {
        Caisse c = CaisseService.parReparateur(reparateurId);
        if (formulaireCloture(c).ouvrir()) Ui.informer(this, "Caisse clôturée. La part du propriétaire est sortie de la caisse.");
        recharger();
    }

    Formulaire formulaireCloture(Caisse initiale) {
        Caisse[] caisse = { initiale };
        JTextField compte = Ui.champ("Comptez l'argent dans le tiroir");
        JLabel solde = Ui.gras("");
        JLabel prets = Ui.gras("");
        JLabel nette = Ui.gras("");
        JLabel part = Ui.gras("");
        JLabel ecart = Ui.gras("");
        Runnable afficher = () -> {
            Caisse c = caisse[0];
            solde.setText(Argent.format(c.getSolde()));
            prets.setText(Argent.format(c.calculerPretsRestants()));
            nette.setText(Argent.format(c.calculerCaisseNette()));
            part.setText(Argent.format(c.calculerPartProprietaire()));
            try {
                double e = Argent.arrondir(Argent.lire(compte.getText(), "Argent compté") - c.getSolde());
                ecart.setText(Argent.format(e));
                ecart.setForeground(e == 0 ? Theme.VERT : Theme.ROUGE);
            } catch (ErreurMetier e) {
                ecart.setText("—");
                ecart.setForeground(Theme.GRIS);
            }
        };
        compte.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { afficher.run(); }
            @Override public void removeUpdate(DocumentEvent e) { afficher.run(); }
            @Override public void changedUpdate(DocumentEvent e) { afficher.run(); }
        });
        Carte bilan = new Carte(new BorderLayout(), Theme.FOND, Theme.BORD, 14);
        bilan.add(new Pile().ajouter(Ui.deuxBouts(Ui.discret("Solde enregistré"), solde), 0)
                .ajouter(Ui.deuxBouts(Ui.discret("Prêts à rembourser"), prets), 8)
                .ajouter(Ui.deuxBouts(Ui.discret("Caisse nette (sans les prêts)"), nette), 8)
                .ajouter(Ui.deuxBouts(Ui.discret("Part du propriétaire"), part), 8)
                .ajouter(Ui.deuxBouts(Ui.discret("Écart avec l'argent compté"), ecart), 8));
        JComponent regulariser = Ui.bouton("Rembourser les prêts et régulariser", () -> {
            double m = Argent.lire(compte.getText(), "Argent compté");
            if (!Ui.confirmer(compte, "L'écart sera enregistré dans la caisse et tous les prêts seront remboursés.", "Régulariser")) return;
            try {
                CaisseService.regulariser(reparateurId, m);
            } finally {
                caisse[0] = CaisseService.parReparateur(reparateurId);
                compte.setText(Argent.format(caisse[0].getSolde()).replace(" DH", ""));
            }
        });
        afficher.run();
        return new Formulaire(this, "Clôturer la caisse", "L'écart et les prêts doivent être à 0. La part du propriétaire sera ensuite retirée.",
                "Clôturer", () -> CaisseService.cloturer(reparateurId, Argent.lire(compte.getText(), "Argent compté")))
                .champ("Argent compté (DH)", compte).ajouter(bilan).ajouter(regulariser);
    }
}
