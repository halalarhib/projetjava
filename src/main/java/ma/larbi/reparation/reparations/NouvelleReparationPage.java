package ma.larbi.reparation.reparations;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ma.larbi.reparation.authentification.ResultatSuiviPage;
import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.modele.Appareil;
import ma.larbi.reparation.modele.Client;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Espace;
import ma.larbi.reparation.ui.Formulaire;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class NouvelleReparationPage extends Page {
    private static final long serialVersionUID = 1L;
    private final transient List<Appareil> appareils = new ArrayList<>();
    private final JTextField nom = Ui.champ("Imane Chraibi");
    private final JTextField telephone = Ui.champ("0612345678");
    private final int reparateurId;
    private final Espace espace;

    public NouvelleReparationPage(Espace espace, int reparateurId) {
        super("Atelier", "Nouvelle réparation", "Enregistrez le client et ses appareils, puis remettez-lui le code de suivi.");
        this.espace = espace;
        this.reparateurId = reparateurId;
    }

    @Override
    protected void construire() {
        Carte client = new Carte();
        client.add(new Pile().ajouter(Ui.titre("1. Client", 15), 0)
                .ajouter(Ui.colonnes(14, Ui.avecLibelle("Nom complet", nom), Ui.avecLibelle("Téléphone", telephone)), 12));

        Pile liste = new Pile().ajouter(Ui.deuxBouts(Ui.titre("2. Appareils", 15), Ui.bouton("+  Ajouter un appareil", this::ajouterAppareil)), 0);
        if (appareils.isEmpty()) liste.ajouter(Ui.discret("Ajoutez au moins un appareil."), 12);
        for (Appareil a : appareils) liste.ajouter(ligne(a), 10);
        Carte carteAppareils = new Carte();
        carteAppareils.add(liste);

        Reparation r = new Reparation();
        appareils.forEach(r::ajouterAppareil);
        Carte recap = new Carte(new BorderLayout(), Theme.MARINE, null, 20);
        JButton creer = Ui.boutonPrincipal("Créer la réparation", this::creer);
        creer.setEnabled(!appareils.isEmpty());
        recap.add(new Pile().ajouter(Ui.texte("3. Récapitulatif", Font.BOLD, 15, Color.WHITE), 0)
                .ajouter(montant("Total", r.calculerTotal()), 14).ajouter(montant("Avance à encaisser", r.calculerAvance()), 8)
                .ajouter(montant("Reste à payer", r.calculerReste()), 8).ajouter(creer, 18));
        corps.ajouter(client, 0).ajouter(carteAppareils, 14).ajouter(recap, 14);
    }

    /** Pour préparer l'écran avec des appareils déjà saisis. */
    void ajouter(Appareil a) { appareils.add(a); }

    private JPanel ligne(Appareil a) {
        Carte c = new Carte(new BorderLayout(12, 0), Theme.FOND, Theme.BORD, 12);
        c.add(Ui.centrer(Ui.pastille(ResultatSuiviPage.icone(a))), BorderLayout.WEST);
        c.add(new Pile().ajouter(Ui.gras(a.getModele()), 0).ajouter(Ui.discret(a.getType() + " · " + a.getCause()), 3)
                .ajouter(Ui.discret("Coût " + Argent.format(a.getCout()) + " · avance " + Argent.format(a.getAvance())), 3));
        c.add(Ui.centrer(Ui.boutonDanger("Retirer", () -> {
            appareils.remove(a);
            recharger();
        })), BorderLayout.EAST);
        return c;
    }

    private static JPanel montant(String libelle, double valeur) {
        return Ui.deuxBouts(Ui.texte(libelle, Font.PLAIN, 13, Theme.MARINE_TEXTE), Ui.texte(Argent.format(valeur), Font.BOLD, 14, Color.WHITE));
    }

    private void ajouterAppareil() {
        if (AppareilFormulaire.creer(this, appareils::add).ouvrir()) recharger();
    }

    private void creer() {
        String code = ReparationService.creer(reparateurId, new Client(nom.getText(), telephone.getText()), appareils);
        fenetreCode(code).ouvrir();
        espace.ouvrir("Mes réparations");
    }

    Formulaire fenetreCode(String code) {
        Carte carte = new Carte(new BorderLayout(), Theme.BLEU_CLAIR, null, 20);
        carte.add(Ui.centrer(Ui.texte(code, Font.BOLD, 26, Theme.BLEU_FONCE)));
        return new Formulaire(this, "Réparation créée", "Remettez ce code au client : il lui permet de suivre sa réparation depuis l'accueil.",
                "Copier et fermer", () -> Ui.copier(code)).ajouter(carte).sansAnnuler();
    }
}
