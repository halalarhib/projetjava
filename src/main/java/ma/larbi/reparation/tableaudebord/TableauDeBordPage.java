package ma.larbi.reparation.tableaudebord;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;

import ma.larbi.reparation.boutique.BoutiqueService;
import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Dates;
import ma.larbi.reparation.modele.Boutique;
import ma.larbi.reparation.tableaudebord.TableauDeBordService.Activite;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Page;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Tableau;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class TableauDeBordPage extends Page {
    private static final long serialVersionUID = 1L;
    private final int proprietaireId;
    private final JComboBox<Object> filtre = new JComboBox<>();

    public TableauDeBordPage(int proprietaireId) {
        super("Pilotage du réseau", "Tableau de bord", "Suivez l'activité de vos boutiques de réparation.");
        this.proprietaireId = proprietaireId;
        filtre.addItem("Toutes les boutiques");
        for (Boutique b : BoutiqueService.lister(proprietaireId)) filtre.addItem(b);
        filtre.setPreferredSize(new Dimension(230, 38));
        filtre.addActionListener(e -> Ui.essayer(this, this::recharger));
        action(Ui.discret(LocalDate.now().format(Dates.JOUR)));
        action(filtre);
    }

    @Override
    protected void construire() {
        int boutiqueId = filtre.getSelectedItem() instanceof Boutique b ? b.getId() : 0;
        Activite a = TableauDeBordService.suivreActivite(proprietaireId, boutiqueId);

        corps.ajouter(Ui.colonnes(12,
                indicateur(Icone.Forme.HORLOGE, "En cours", String.valueOf(a.enCours()), "Dossiers actifs"),
                indicateur(Icone.Forme.VALIDE, "Terminées", String.valueOf(a.terminees()), "Prêtes à remettre"),
                indicateur(Icone.Forme.BOITE, "Livrées", String.valueOf(a.livrees()), "Sur les 7 derniers jours"),
                indicateur(Icone.Forme.CAISSE, "Encaissé", Argent.format(a.encaisseAujourdhui()), "Aujourd'hui"),
                indicateur(Icone.Forme.TENDANCE, "Votre part", Argent.format(a.partDuJour()), "Aujourd'hui")), 0);

        Carte graphique = new Carte(new BorderLayout(0, 12), Color.WHITE, Theme.BORD, 16);
        graphique.add(new Pile().ajouter(Ui.titre("Encaissements sur 7 jours", 15), 0).ajouter(Ui.discret("Montants encaissés en DH"), 3), BorderLayout.NORTH);
        graphique.add(new Graphique(a.encaissements()));
        Carte synthese = new Carte(new BorderLayout(), Theme.MARINE, null, 20);
        synthese.setPreferredSize(new Dimension(250, 0));
        synthese.add(new Pile().ajouter(Ui.texte("SYNTHÈSE DE LA PÉRIODE", Font.BOLD, 10, Theme.MARINE_TEXTE), 0)
                .ajouter(Ui.texte(Argent.format(a.totalPeriode()), Font.BOLD, 24, Color.WHITE), 8)
                .ajouter(Ui.texte("Encaissé sur 7 jours", Font.PLAIN, 12, Theme.MARINE_TEXTE), 6)
                .ajouter(detail("Aujourd'hui", Argent.format(a.encaisseAujourdhui())), 22)
                .ajouter(detail("Moyenne par jour", Argent.format(Math.round(a.totalPeriode() / 7))), 12)
                .ajouter(detail("Boutiques suivies", String.valueOf(boutiqueId == 0 ? filtre.getItemCount() - 1 : 1)), 12).finir());
        JPanel milieu = Ui.transparent(new BorderLayout(14, 0));
        milieu.add(graphique);
        milieu.add(synthese, BorderLayout.EAST);
        corps.ajouter(milieu, 14);

        corps.ajouter(Ui.titre("Activité récente", 16), 20).ajouter(new Tableau<>(
                new String[] { "Dossier", "Appareil", "Boutique", "État", "Mise à jour" }, a.recentes(),
                r -> new Object[] { r.getCodeSuivi(), r.getNomsAppareils(), r.getNomBoutique(), Badge.etat(r.getEtat()), r.getDateMaj().format(Dates.JOUR) },
                "Aucune réparation pour l'instant.").largeurs(130, 250, 140, 110, 100), 12);
    }

    private static JComponent indicateur(Icone.Forme icone, String libelle, String valeur, String detail) {
        JPanel tete = Ui.transparent(new BorderLayout(8, 0));
        tete.add(Ui.pastille(new Icone(icone, 16, Theme.BLEU_FONCE), Theme.BLEU_CLAIR, 30), BorderLayout.WEST);
        tete.add(Ui.texte(libelle, Font.BOLD, 12, Theme.GRIS));
        Carte c = new Carte(new BorderLayout(), Color.WHITE, Theme.BORD, 14);
        c.add(new Pile().ajouter(tete, 0).ajouter(Ui.titre(valeur, 21), 10).ajouter(Ui.texte(detail, Font.PLAIN, 11, Theme.GRIS), 4));
        return c;
    }

    private static JComponent detail(String libelle, String valeur) {
        return Ui.deuxBouts(Ui.texte(libelle, Font.PLAIN, 12, Theme.MARINE_TEXTE), Ui.texte(valeur, Font.BOLD, 13, Color.WHITE));
    }
}
