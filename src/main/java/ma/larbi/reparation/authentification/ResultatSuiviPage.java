package ma.larbi.reparation.authentification;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.commun.Dates;
import ma.larbi.reparation.modele.Appareil;
import ma.larbi.reparation.modele.EtatReparation;
import ma.larbi.reparation.modele.Reparation;
import ma.larbi.reparation.reparations.ReparationService;
import ma.larbi.reparation.ui.Badge;
import ma.larbi.reparation.ui.Carte;
import ma.larbi.reparation.ui.Fenetre;
import ma.larbi.reparation.ui.Icone;
import ma.larbi.reparation.ui.Pile;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

public class ResultatSuiviPage extends PagePublique {
    private static final long serialVersionUID = 1L;

    public ResultatSuiviPage(Fenetre f, Reparation r) {
        super(f::suivi);
        colonne.ajouter(Ui.surtitre("Dossier de réparation"), 0).ajouter(Ui.titre(r.getCodeSuivi(), 26), 6);
        colonne.ajouter(ligne(Icone.Forme.HORLOGE, "État global",
                r.getNomBoutique() + " · créé le " + r.getDateCreation().format(Dates.JOUR), r.getEtat()), 14);
        colonne.ajouter(Ui.titre("Appareils (" + r.getAppareils().size() + ")", 15), 16);
        for (Appareil a : r.getAppareils()) {
            colonne.ajouter(ligne(icone(a), a.getModele(), a.getType() + " · " + a.getCause(), a.getEtat()), 8);
        }
        // Une réparation livrée est entièrement payée, une réparation annulée est remboursée
        boolean finie = r.getEtat().estFinal();
        Carte recap = new Carte(new BorderLayout(), Color.WHITE, Theme.BORD, 16);
        recap.add(new Pile().ajouter(Ui.titre("Récapitulatif", 14), 0)
                .ajouter(Ui.deuxBouts(Ui.discret("Total"), Ui.gras(Argent.format(r.getTotal()))), 12)
                .ajouter(Ui.deuxBouts(Ui.discret(r.getEtat() == EtatReparation.ANNULE ? "Avance remboursée" : "Avance"),
                        Ui.gras(Argent.format(r.calculerAvance()))), 8)
                .ajouter(Ui.deuxBouts(Ui.gras("Reste à payer"),
                        Ui.texte(Argent.format(finie ? 0 : r.calculerReste()), Font.BOLD, 16, Theme.BLEU_FONCE)), 12));
        colonne.ajouter(recap, 14).ajouter(Ui.bouton("Actualiser", () -> f.resultat(ReparationService.parCode(r.getCodeSuivi()))), 14);
    }

    public static Icone.Forme icone(Appareil a) {
        return switch (a.getType()) {
            case TELEPHONE -> Icone.Forme.TELEPHONE;
            case TABLETTE -> Icone.Forme.TABLETTE;
            case PC -> Icone.Forme.PC;
            case AUTRE -> Icone.Forme.AUTRE;
        };
    }

    private static Carte ligne(Icone.Forme icone, String titre, String detail, EtatReparation etat) {
        Carte c = new Carte(new BorderLayout(12, 0), Color.WHITE, Theme.BORD, 14);
        c.add(Ui.centrer(Ui.pastille(icone)), BorderLayout.WEST);
        c.add(new Pile().ajouter(Ui.gras(titre), 0).ajouter(Ui.discret(detail), 3));
        c.add(Ui.centrer(Badge.etat(etat)), BorderLayout.EAST);
        return c;
    }
}
