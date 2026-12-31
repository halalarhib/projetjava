package ma.larbi.reparation.ui;

import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JComponent;
import javax.swing.JFrame;

import ma.larbi.reparation.authentification.AccueilPage;
import ma.larbi.reparation.authentification.ConnexionPage;
import ma.larbi.reparation.authentification.PremiereConnexionPage;
import ma.larbi.reparation.authentification.ResultatSuiviPage;
import ma.larbi.reparation.authentification.SuiviPage;
import ma.larbi.reparation.boutique.BoutiquesPage;
import ma.larbi.reparation.caisse.CaissePage;
import ma.larbi.reparation.caisse.CaissesPage;
import ma.larbi.reparation.caisse.PretsPage;
import ma.larbi.reparation.modele.Reparateur;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.modele.Utilisateur;
import ma.larbi.reparation.reparateur.ReparateursPage;
import ma.larbi.reparation.reparations.NouvelleReparationPage;
import ma.larbi.reparation.reparations.ReparationsPage;
import ma.larbi.reparation.tableaudebord.TableauDeBordPage;

/** Fenêtre unique de l'application : elle passe d'un écran à l'autre. */
public class Fenetre extends JFrame {
    private static final long serialVersionUID = 1L;

    public Fenetre() {
        super("larbi moul tilifonate");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImage(image());
        setMinimumSize(new Dimension(1080, 680));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        accueil();
    }

    public void accueil() { afficher(new AccueilPage(this)); }
    public void suivi() { afficher(new SuiviPage(this)); }
    public void resultat(Reparation r) { afficher(new ResultatSuiviPage(this, r)); }
    public void connexion() { afficher(new ConnexionPage(this)); }

    /** Après la connexion : nouveau mot de passe si besoin, puis l'espace correspondant au rôle. */
    public void entrer(Utilisateur u) {
        if (u.isPremiereConnexion()) afficher(new PremiereConnexionPage(this, u));
        else if (u instanceof Reparateur r) afficher(espaceReparateur(r));
        else afficher(espaceProprietaire(u));
    }

    /** seDeconnecter() du diagramme : l'espace et l'utilisateur sont oubliés. */
    private void seDeconnecter() { accueil(); }

    public Espace espaceProprietaire(Utilisateur p) {
        Espace e = new Espace("Espace propriétaire", "Réseau Maroc", p.getNomComplet(), "Propriétaire", this::seDeconnecter);
        e.entree("Tableau de bord", Icone.Forme.GRILLE, () -> new TableauDeBordPage(p.getId()))
                .entree("Boutiques", Icone.Forme.BOUTIQUE, () -> new BoutiquesPage(e, p.getId()))
                .entree("Réparateurs", Icone.Forme.PERSONNES, () -> new ReparateursPage(p.getId()))
                .entree("Caisses", Icone.Forme.CAISSE, () -> new CaissesPage(p.getId()));
        e.ouvrir("Tableau de bord");
        return e;
    }

    public Espace espaceReparateur(Reparateur r) {
        Espace e = new Espace("Espace réparateur", r.getBoutique().getNom(), r.getNomComplet(), "Réparateur", this::seDeconnecter);
        e.entree("Mes réparations", Icone.Forme.OUTIL, () -> new ReparationsPage(e, r.getId()))
                .entree("Nouvelle réparation", Icone.Forme.PLUS, () -> new NouvelleReparationPage(e, r.getId()))
                .entree("Ma caisse", Icone.Forme.CAISSE, () -> new CaissePage(e, r.getId()))
                .entree("Mes prêts", Icone.Forme.ECHANGE, () -> new PretsPage(r.getId()));
        e.ouvrir("Mes réparations");
        return e;
    }

    private void afficher(JComponent ecran) {
        setContentPane(ecran);
        revalidate();
        repaint();
    }

    private static java.awt.Image image() {
        java.awt.image.BufferedImage i = new java.awt.image.BufferedImage(64, 64, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = i.createGraphics();
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.BLEU);
        g.fillRoundRect(0, 0, 64, 64, 18, 18);
        new Icone(Icone.Forme.OUTIL, 40, Color.WHITE).paintIcon(null, g, 12, 12);
        g.dispose();
        return i;
    }
}
