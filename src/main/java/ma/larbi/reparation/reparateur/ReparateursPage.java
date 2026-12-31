package ma.larbi.reparation.reparateur;

import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;

import ma.larbi.reparation.boutique.BoutiqueService;
import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.modele.Boutique;
import ma.larbi.reparation.modele.Reparateur;
import ma.larbi.reparation.reparateur.ReparateurService.Identifiants;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Formulaire;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Tableau;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class ReparateursPage extends Page {
    private static final long serialVersionUID = 1L;
    private final int proprietaireId;

    public ReparateursPage(int proprietaireId) {
        super("Gestion de l'équipe", "Réparateurs", "Recrutez vos réparateurs et suivez leurs comptes.");
        this.proprietaireId = proprietaireId;
        action(Ui.boutonPrincipal("+  Recruter un réparateur", () -> recruterDans(0)));
    }

    @Override
    protected void construire() {
        List<Reparateur> liste = ReparateurService.lister(proprietaireId);
        Tableau<Reparateur> tableau = new Tableau<>(new String[] { "Réparateur", "CIN", "Âge", "Login", "Boutique", "Pourcentage", "Compte" }, liste,
                r -> new Object[] { r.getNomComplet(), r.getCin(), r.getAge(), r.getLogin(), r.getBoutique().getNom(), pourcent(r) + " %",
                        r.isActif() ? Badge.vert("Actif") : Badge.gris("Désactivé") },
                "Aucun réparateur. Recrutez le premier avec le bouton en haut à droite.").largeurs(150, 90, 45, 140, 130, 90, 100);

        JButton modifier = Ui.bouton("Modifier", () -> modifier(tableau.getSelection()));
        JButton motDePasse = Ui.bouton("Réinitialiser le mot de passe", () -> reinitialiser(tableau.getSelection()));
        JButton compte = Ui.bouton("Désactiver le compte", () -> basculer(tableau.getSelection()));
        Runnable ajuster = () -> {
            Reparateur r = tableau.getSelection();
            modifier.setEnabled(r != null);
            motDePasse.setEnabled(r != null && r.isActif());
            compte.setEnabled(r != null);
            compte.setText(r == null || r.isActif() ? "Désactiver le compte" : "Réactiver le compte");
        };
        tableau.surSelection(ajuster);
        ajuster.run();
        corps.ajouter(Ui.deuxBouts(Ui.discret("Sélectionnez un réparateur pour gérer son compte."),
                Ui.ligne(FlowLayout.RIGHT, 8, modifier, motDePasse, compte)), 0).ajouter(tableau, 12);
    }

    private static String pourcent(Reparateur r) { return Argent.format(r.getPourcentage()).replace(" DH", ""); }

    /** Ouvre le recrutement avec cette boutique déjà choisie ; boutiqueId 0 = la première de la liste. */
    public void recruterDans(int boutiqueId) {
        Identifiants[] resultat = { null };
        if (!formulaire(null, resultat, boutiqueId).ouvrir()) return;
        recharger();
        fenetreIdentifiants("Réparateur recruté", resultat[0]).ouvrir();
    }

    private void modifier(Reparateur r) {
        if (formulaire(r, null, r.getBoutique().getId()).ouvrir()) recharger();
    }

    private void reinitialiser(Reparateur r) {
        if (!Ui.confirmer(this, "L'ancien mot de passe de " + r.getNomComplet() + " ne fonctionnera plus. Un nouveau sera généré.", "Réinitialiser")) return;
        Identifiants i = ReparateurService.reinitialiserMotDePasse(proprietaireId, r.getId());
        recharger();
        fenetreIdentifiants("Mot de passe réinitialisé", i).ouvrir();
    }

    private void basculer(Reparateur r) {
        if (r.isActif() && !Ui.confirmer(this, r.getNomComplet() + " ne pourra plus se connecter. Ses réparations et sa caisse sont conservées.", "Désactiver")) return;
        ReparateurService.changerActif(proprietaireId, r.getId(), !r.isActif());
        recharger();
    }

    /** existant nul = recrutement ; les identifiants créés sont placés dans resultat[0]. */
    Formulaire formulaire(Reparateur existant, Identifiants[] resultat, int boutiqueId) {
        List<Boutique> boutiques = BoutiqueService.lister(proprietaireId);
        if (boutiques.isEmpty()) throw new ErreurMetier("Créez d'abord une boutique.");
        JTextField prenom = Ui.champ("Youssef");
        JTextField nom = Ui.champ("Benali");
        JTextField cin = Ui.champ("AB123456");
        JTextField age = Ui.champ("28");
        JTextField pourcentage = Ui.champ("70");
        JComboBox<Boutique> boutique = new JComboBox<>(boutiques.toArray(new Boutique[0]));
        if (existant != null) {
            prenom.setText(existant.getPrenom());
            nom.setText(existant.getNom());
            cin.setText(existant.getCin());
            age.setText(String.valueOf(existant.getAge()));
            pourcentage.setText(pourcent(existant));
        }
        boutiques.stream().filter(b -> b.getId() == boutiqueId).findFirst().ifPresent(boutique::setSelectedItem);
        return new Formulaire(this, existant == null ? "Recruter un réparateur" : "Modifier le réparateur",
                existant == null ? "Son login et son mot de passe initial seront générés." : "Login : " + existant.getLogin(),
                existant == null ? "Recruter" : "Enregistrer", () -> {
                    Reparateur r = new Reparateur();
                    r.setPrenom(prenom.getText());
                    r.setNom(nom.getText());
                    r.setCin(cin.getText());
                    if (!age.getText().trim().matches("\\d{1,3}")) throw new ErreurMetier("Âge : saisissez un nombre.");
                    r.setAge(Integer.parseInt(age.getText().trim()));
                    r.setPourcentage(Argent.lire(pourcentage.getText(), "Pourcentage"));
                    r.setBoutique((Boutique) boutique.getSelectedItem());
                    if (existant == null) {
                        resultat[0] = ReparateurService.recruter(proprietaireId, r);
                    } else {
                        r.setId(existant.getId());
                        ReparateurService.modifier(proprietaireId, r);
                    }
                }).ajouter(Ui.colonnes(12, Ui.avecLibelle("Prénom", prenom), Ui.avecLibelle("Nom", nom)))
                .ajouter(Ui.colonnes(12, Ui.avecLibelle("CIN", cin), Ui.avecLibelle("Âge", age)))
                .champ("Boutique", boutique).champ("Part du réparateur sur les recettes (%)", pourcentage);
    }

    Formulaire fenetreIdentifiants(String titre, Identifiants i) {
        Carte carte = new Carte(new java.awt.BorderLayout(), Theme.BLEU_CLAIR, null, 16);
        carte.add(new Pile().ajouter(Ui.discret("Login"), 0).ajouter(Ui.texte(i.login(), Font.BOLD, 16, Theme.TEXTE), 3)
                .ajouter(Ui.discret("Mot de passe provisoire"), 14).ajouter(Ui.texte(i.motDePasse(), Font.BOLD, 16, Theme.TEXTE), 3));
        return new Formulaire(this, titre,
                "Remettez ces identifiants au réparateur. Le mot de passe ne sera plus affiché ; il devra le changer à sa prochaine connexion.",
                "Copier et fermer", () -> Ui.copier("Login : " + i.login() + "\nMot de passe : " + i.motDePasse())).ajouter(carte).sansAnnuler();
    }
}
