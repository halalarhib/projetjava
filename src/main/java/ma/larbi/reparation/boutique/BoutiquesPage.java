package ma.larbi.reparation.boutique;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

import ma.larbi.reparation.modele.Boutique;
import ma.larbi.reparation.modele.Reparateur;
import ma.larbi.reparation.reparateur.ReparateurService;
import ma.larbi.reparation.reparateur.ReparateursPage;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Espace;
import ma.larbi.reparation.ui.Formulaire;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class BoutiquesPage extends Page {
    private static final long serialVersionUID = 1L;
    private final Espace espace;
    private final int proprietaireId;

    public BoutiquesPage(Espace espace, int proprietaireId) {
        super("Gestion du réseau", "Boutiques", "Retrouvez les adresses et les numéros de patente de vos points de service.");
        this.espace = espace;
        this.proprietaireId = proprietaireId;
        action(Ui.boutonPrincipal("+  Créer une boutique", this::creer));
    }

    @Override
    protected void construire() {
        List<Boutique> boutiques = BoutiqueService.lister(proprietaireId);
        List<Reparateur> reparateurs = ReparateurService.lister(proprietaireId);
        long villes = boutiques.stream().map(b -> b.getVille().toLowerCase()).distinct().count();

        Carte bandeau = new Carte(new BorderLayout(16, 0), Theme.MARINE, null, 18);
        bandeau.add(Ui.pastille(new Icone(Icone.Forme.BOUTIQUE, 22, Color.WHITE), Theme.NUIT_ACTIF, 46), BorderLayout.WEST);
        bandeau.add(new Pile().ajouter(Ui.texte("Votre réseau de réparation", Font.BOLD, 18, Color.WHITE), 0)
                .ajouter(Ui.texte("Téléphones, tablettes et ordinateurs.", Font.PLAIN, 12, Theme.MARINE_TEXTE), 4));
        bandeau.add(Ui.ligne(FlowLayout.RIGHT, 28, chiffre(boutiques.size(), "Boutiques"), chiffre(villes, "Villes couvertes")), BorderLayout.EAST);
        corps.ajouter(bandeau, 0);
        corps.ajouter(Ui.deuxBouts(Ui.titre("Répertoire des boutiques", 16), Ui.discret(boutiques.size() + " boutique(s)")), 20);

        if (boutiques.isEmpty()) {
            corps.ajouter(Ui.discret("Aucune boutique pour l'instant. Créez la première avec le bouton en haut à droite."), 14);
            return;
        }
        JPanel grille = Ui.transparent(new GridLayout(0, 3, 14, 14));
        for (Boutique b : boutiques) {
            List<Reparateur> employes = reparateurs.stream().filter(r -> r.getBoutique().getId() == b.getId()).toList();
            grille.add(carte(b, employes));
        }
        for (int i = boutiques.size(); i < 3; i++) grille.add(new JLabel());
        corps.ajouter(grille, 12);
    }

    private JComponent carte(Boutique b, List<Reparateur> employes) {
        JPanel tete = Ui.transparent(new BorderLayout(12, 0));
        tete.add(Logo.pastille(b, 44), BorderLayout.WEST);
        tete.add(new Pile().ajouter(Ui.titre(b.getNom(), 15), 2).ajouter(Ui.discret(b.getVille()), 3));
        String equipe = employes.isEmpty() ? "Aucun réparateur"
                : String.join(", ", employes.stream().map(r -> r.getNomComplet() + (r.isActif() ? "" : " (inactif)")).toList());
        Carte c = new Carte();
        c.add(new Pile().ajouter(tete, 0)
                .ajouter(info(Icone.Forme.LIEU, "Adresse", b.getAdresse()), 16)
                .ajouter(info(Icone.Forme.DOCUMENT, "N° de patente", b.getNumeroPatente()), 10)
                .ajouter(info(Icone.Forme.PERSONNES, "Réparateurs", equipe), 10)
                .ajouter(Ui.bouton("Modifier", () -> editer(b)), 16).finir());
        return c;
    }

    private static JComponent info(Icone.Forme icone, String libelle, String valeur) {
        JPanel p = Ui.transparent(new BorderLayout(10, 0));
        p.add(Ui.pastille(new Icone(icone, 15, Theme.GRIS), Theme.ENTETE, 32), BorderLayout.WEST);

        p.add(new Pile().ajouter(Ui.texte(libelle, Font.PLAIN, 11, Theme.GRIS), 0).ajouter(Ui.texte(valeur), 2));
        return p;
    }

    private static JComponent chiffre(long valeur, String libelle) {
        return new Pile().ajouter(Ui.texte(String.valueOf(valeur), Font.BOLD, 20, Color.WHITE), 0)
                .ajouter(Ui.texte(libelle, Font.PLAIN, 12, Theme.MARINE_TEXTE), 2);
    }

    /** Après la création, propose de recruter tout de suite un réparateur dans la nouvelle boutique. */
    private void creer() {
        Boutique[] creee = { null };
        if (!formulaire(null, creee).ouvrir()) return;
        recharger();
        if (Ui.confirmer(this, "La boutique « " + creee[0].getNom() + " » est créée. Voulez-vous recruter un réparateur maintenant ?", "Recruter")) {
            ((ReparateursPage) espace.ouvrir("Réparateurs")).recruterDans(creee[0].getId());
        }
    }

    private void editer(Boutique existante) {
        if (formulaire(existante, null).ouvrir()) recharger();
    }

    /** existante nulle = création ; la boutique créée est placée dans creee[0]. */
    Formulaire formulaire(Boutique existante, Boutique[] creee) {
        JTextField nom = Ui.champ("Boutique Hay Riad");
        JTextField ville = Ui.champ("Rabat");
        JTextField adresse = Ui.champ("12, avenue Annakhil");
        JTextField patente = Ui.champ("28590341");
        String[] logo = { null };
        JLabel nomLogo = Ui.discret("Aucun logo");
        if (existante != null) {
            nom.setText(existante.getNom());
            ville.setText(existante.getVille());
            adresse.setText(existante.getAdresse());
            patente.setText(existante.getNumeroPatente());
            logo[0] = existante.getLogo();
            if (logo[0] != null) nomLogo.setText("Logo enregistré");
        }
        JPanel choixLogo = Ui.deuxBouts(nomLogo, Ui.bouton("Choisir une image…", () -> {
            JFileChooser choix = new JFileChooser();
            choix.setFileFilter(new FileNameExtensionFilter("Images PNG ou JPG", "png", "jpg", "jpeg"));
            if (choix.showOpenDialog(nomLogo) == JFileChooser.APPROVE_OPTION) {
                File f = choix.getSelectedFile();
                logo[0] = Logo.lireFichier(f);
                nomLogo.setText(f.getName());
            }
        }));
        return new Formulaire(this, existante == null ? "Créer une boutique" : "Modifier la boutique",
                existante == null ? "Ajoutez un point de service à votre réseau." : "Le numéro de patente doit rester unique.",
                existante == null ? "Créer" : "Enregistrer", () -> {
                    Boutique b = new Boutique();
                    b.modifierInfos(nom.getText(), ville.getText(), adresse.getText(), patente.getText(), logo[0]);
                    if (existante == null) {
                        BoutiqueService.creer(proprietaireId, b);
                        creee[0] = b;
                    } else {
                        b.setId(existante.getId());
                        BoutiqueService.modifier(proprietaireId, b);
                    }
                }).champ("Nom de la boutique", nom).champ("Ville", ville).champ("Adresse", adresse)
                .champ("N° de patente", patente).champ("Logo (facultatif)", choixLogo);
    }
}
