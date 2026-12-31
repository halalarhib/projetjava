package ma.larbi.reparation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ma.larbi.reparation.authentification.AuthentificationService;
import ma.larbi.reparation.boutique.BoutiqueService;
import ma.larbi.reparation.caisse.CaisseService;
import ma.larbi.reparation.caisse.PretService;
import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurMetier;
import ma.larbi.reparation.modele.Appareil;
import ma.larbi.reparation.modele.Boutique;
import ma.larbi.reparation.modele.Caisse;
import ma.larbi.reparation.modele.Client;
import ma.larbi.reparation.modele.EtatReparation;
import ma.larbi.reparation.modele.Mouvement;
import ma.larbi.reparation.modele.Reparateur;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.modele.TypeAppareil;
import ma.larbi.reparation.modele.Utilisateur;
import ma.larbi.reparation.reparateur.ReparateurService;
import ma.larbi.reparation.reparations.ReparationService;
import ma.larbi.reparation.tableaudebord.TableauDeBordService;

/**
 * Vérifie les règles de gestion sur une base séparée (larbi_reparation_test), recréée à chaque test.
 * Les tests sont ignorés si MySQL n'est pas démarré.
 */
class ScenarioTest {
    private static final String BASE = "larbi_reparation_test";
    private static final int PROPRIETAIRE = 1;
    private static final int SALMA = 3;
    private int rep;

    @BeforeEach
    void preparer() {
        System.setProperty("bdd.nom", BASE);
        String url = "jdbc:mariadb://localhost:" + System.getProperty("bdd.port", "3306") + "/?connectTimeout=2000";
        try (Connection cn = DriverManager.getConnection(url, "root", "")) {
            cn.createStatement().execute("DROP DATABASE IF EXISTS " + BASE);
        } catch (SQLException e) {
            Assumptions.abort("MySQL n'est pas démarré");
        }
        Bdd.initialiser();
        rep = recruter("Hassan", "Amrani", "ZZ1");
    }

    private static int recruter(String prenom, String nom, String cin) {
        Reparateur r = new Reparateur();
        r.setPrenom(prenom);
        r.setNom(nom);
        r.setCin(cin);
        r.setAge(30);
        r.setPourcentage(70);
        r.setBoutique(BoutiqueService.lister(PROPRIETAIRE).get(0));
        ReparateurService.recruter(PROPRIETAIRE, r);
        return r.getId();
    }

    private static Appareil appareil(double cout, double avance) { return new Appareil(TypeAppareil.PC, "HP", "Écran", cout, avance); }

    private int creer(Appareil... appareils) {
        String code = ReparationService.creer(rep, new Client("Ali", "06 12 34 56 78"), List.of(appareils));
        return ReparationService.parCode(code).getId();
    }

    private void terminer(int id) {
        for (Appareil a : ReparationService.parId(rep, id).getAppareils()) {
            ReparationService.changerEtatAppareil(rep, id, a.getId(), EtatReparation.TERMINE);
        }
    }

    private double solde() { return caisse().getSolde(); }

    private Caisse caisse() { return CaisseService.parReparateur(rep); }

    private static void refuse(String extrait, Runnable action) {
        String m = assertThrows(ErreurMetier.class, action::run).getMessage();
        assertTrue(m.contains(extrait), m);
    }

    @Test
    void donneesDeDemonstrationCoherentes() {
        for (Caisse c : CaisseService.listerPourProprietaire(PROPRIETAIRE)) {
            assertEquals(c.getMouvements().stream().mapToDouble(Mouvement::montantSigne).sum(), c.getSolde(), 0.001);
        }
        for (int id : new int[] { 2, SALMA }) {
            for (Reparation r : ReparationService.lister(id, "", null)) {
                assertEquals(Bdd.transaction(cn -> Bdd.trouver(cn, "SELECT etat FROM reparation WHERE id = ?", rs -> rs.getString(1), r.getId())),
                        r.getEtat().name());
            }
        }
        Bdd.initialiser(); // un second lancement ne recrée rien
        assertEquals(3, BoutiqueService.lister(PROPRIETAIRE).size());
    }

    @Test
    void connexionEtPremierMotDePasse() {
        refuse("incorrects", () -> AuthentificationService.connecter("inconnu", "x"));
        refuse("incorrects", () -> AuthentificationService.connecter("youssef.benali", "mauvais"));
        refuse("désactivé", () -> AuthentificationService.connecter("omar.fassi", "Demo2026!"));
        Utilisateur u = AuthentificationService.connecter("karim.tazi", "Demo2026!");
        assertTrue(u.isPremiereConnexion());
        refuse("8 caractères", () -> AuthentificationService.redefinirMotDePasse(u, "court", "court"));
        refuse("différents", () -> AuthentificationService.redefinirMotDePasse(u, "Nouveau2026", "Nouveau2027"));
        AuthentificationService.redefinirMotDePasse(u, "Nouveau2026", "Nouveau2026");
        assertFalse(AuthentificationService.connecter("karim.tazi", "Nouveau2026").isPremiereConnexion());
        refuse("incorrects", () -> AuthentificationService.connecter("karim.tazi", "Demo2026!"));
    }

    @Test
    void boutiqueEtRecrutement() {
        Boutique b = new Boutique();
        b.modifierInfos("Hay Riad", "Rabat", "12, avenue Annakhil", "28471635", null);
        refuse("patente", () -> BoutiqueService.creer(PROPRIETAIRE, b));
        b.modifierInfos("Hay Riad", "Rabat", "12, avenue Annakhil", "999", null);
        BoutiqueService.creer(PROPRIETAIRE, b);
        assertEquals(4, BoutiqueService.lister(PROPRIETAIRE).size());

        Reparateur r = new Reparateur();
        r.setPrenom("Hassan");
        r.setNom("Amrani");
        r.setCin("zz1");
        r.setAge(25);
        r.setPourcentage(60);
        r.setBoutique(b);
        refuse("CIN", () -> ReparateurService.recruter(PROPRIETAIRE, r));
        r.setCin("ZZ9");
        ReparateurService.Identifiants i = ReparateurService.recruter(PROPRIETAIRE, r);
        assertEquals("hassan.amrani2", i.login());
        assertTrue(AuthentificationService.connecter(i.login(), i.motDePasse()).isPremiereConnexion());
        ReparateurService.changerActif(PROPRIETAIRE, r.getId(), false);
        refuse("désactivé", () -> AuthentificationService.connecter(i.login(), i.motDePasse()));
        refuse("vos boutiques", () -> ReparateurService.changerActif(999, r.getId(), true));
    }

    @Test
    void reinitialisationDuMotDePasse() {
        Utilisateur u = AuthentificationService.connecter("youssef.benali", "Demo2026!");
        assertFalse(u.isPremiereConnexion());
        refuse("vos boutiques", () -> ReparateurService.reinitialiserMotDePasse(999, u.getId()));
        AuthentificationService.connecter("youssef.benali", "Demo2026!"); // le refus n'a rien changé
        ReparateurService.Identifiants i = ReparateurService.reinitialiserMotDePasse(PROPRIETAIRE, u.getId());
        assertEquals("youssef.benali", i.login());
        refuse("incorrects", () -> AuthentificationService.connecter("youssef.benali", "Demo2026!"));
        assertTrue(AuthentificationService.connecter(i.login(), i.motDePasse()).isPremiereConnexion());
    }

    @Test
    void livraisonEncaisseLeReste() {
        int id = creer(appareil(500, 100), appareil(300, 0));
        assertEquals(100, solde());
        ReparationService.ajouterAppareil(rep, id, appareil(200, 50));
        assertEquals(150, solde());
        refuse("terminés", () -> ReparationService.livrer(rep, id));
        ReparationService.changerEtatAppareil(rep, id, ReparationService.parId(rep, id).getAppareils().get(0).getId(), EtatReparation.BLOQUE);
        assertEquals(EtatReparation.BLOQUE, ReparationService.parId(rep, id).getEtat());
        terminer(id);
        refuse("pas dans votre liste", () -> ReparationService.livrer(SALMA, id));
        ReparationService.livrer(rep, id);
        assertEquals(1000, solde());
        assertEquals(300, caisse().calculerPartProprietaire());
        refuse("déjà", () -> ReparationService.annuler(rep, id));
        refuse("introuvable", () -> ReparationService.parCode("REP-0000-0000"));
    }

    @Test
    void annulationSansArgentPuisAvecPret() {
        int id = creer(appareil(500, 200));
        CaisseService.retirer(rep, 200, "Achat de pièces");
        refuse("insuffisant", () -> ReparationService.annuler(rep, id));
        assertEquals(EtatReparation.EN_COURS, ReparationService.parId(rep, id).getEtat()); // rien n'a changé
        double soldeSalma = CaisseService.parReparateur(SALMA).getSolde();
        PretService.emprunterACaisse(rep, SALMA, 200);
        assertEquals(soldeSalma - 200, CaisseService.parReparateur(SALMA).getSolde());
        ReparationService.annuler(rep, id);
        assertEquals(0, solde());
        assertEquals(0, caisse().calculerRecettes());
        CaisseService.apporter(rep, 200, "Fond de caisse");
        PretService.rembourser(rep, caisse().getPrets().get(0).id());
        assertEquals(soldeSalma, CaisseService.parReparateur(SALMA).getSolde());
        refuse("déjà remboursé", () -> PretService.rembourser(rep, caisse().getPrets().get(0).id()));
    }

    @Test
    void clotureBloqueeTantQueLaCaisseNEstPasNette() {
        int id = creer(appareil(1000, 0));
        terminer(id);
        ReparationService.livrer(rep, id);
        PretService.emprunterAPersonne(rep, "Ahmed", 300);
        refuse("différent du solde", () -> CaisseService.cloturer(rep, 1290));
        refuse("prêts", () -> CaisseService.cloturer(rep, 1300));
        CaisseService.regulariser(rep, 1290);
        assertEquals(990, solde());
        assertEquals(300, CaisseService.cloturer(rep, 990));
        Caisse c = caisse();
        assertTrue(c.isCloturee());
        assertEquals(690, c.getSolde());
        assertTrue(c.getMouvements().isEmpty());
        refuse("clôturée", () -> creer(appareil(100, 50)));
        refuse("déjà clôturée", () -> CaisseService.cloturer(rep, 690));
        CaisseService.ouvrir(rep);
        creer(appareil(100, 50));
        assertEquals(15, caisse().calculerPartProprietaire()); // la journée précédente n'est pas recomptée
    }

    @Test
    void creationsSimultanees() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(6);
        List<Callable<Integer>> taches = java.util.Collections.nCopies(24, () -> creer(appareil(100, 10)));
        for (Future<Integer> f : pool.invokeAll(taches)) f.get();
        pool.shutdown();
        assertEquals(240, solde());
        assertEquals(24, ReparationService.lister(rep, "", null).stream().map(Reparation::getCodeSuivi).distinct().count());
    }

    @Test
    void tableauDeBord() {
        double avant = TableauDeBordService.suivreActivite(PROPRIETAIRE, 0).encaisseAujourdhui();
        creer(appareil(500, 100));
        TableauDeBordService.Activite a = TableauDeBordService.suivreActivite(PROPRIETAIRE, 0);
        assertEquals(avant + 100, a.encaisseAujourdhui());
        assertEquals(7, a.encaissements().size());
        assertEquals(6, a.recentes().size());
    }

    @Test
    void rechercheEtSaisiesInvalides() {
        creer(appareil(500, 100));
        assertEquals(1, ReparationService.lister(rep, "061234", null).size());
        assertEquals(0, ReparationService.lister(rep, "%", null).size());
        assertEquals(0, ReparationService.lister(rep, "", EtatReparation.LIVRE).size());
        refuse("Avance", () -> creer(appareil(100, 150)));
        refuse("Coût", () -> creer(appareil(0, 0)));
        refuse("supérieur à 0", () -> CaisseService.retirer(rep, -5, "x"));
        refuse("Téléphone", () -> ReparationService.creer(rep, new Client("Ali", "abc"), List.of(appareil(10, 0))));
    }
}
