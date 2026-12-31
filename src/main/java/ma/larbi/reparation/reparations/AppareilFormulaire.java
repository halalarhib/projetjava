package ma.larbi.reparation.reparations;

import java.awt.Component;
import java.util.function.Consumer;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import ma.larbi.reparation.commun.Argent;
import ma.larbi.reparation.modele.Appareil;
import ma.larbi.reparation.modele.TypeAppareil;
import ma.larbi.reparation.ui.Formulaire;
import ma.larbi.reparation.ui.Ui;

final class AppareilFormulaire {
    private AppareilFormulaire() { }

    /** L'action reçoit l'appareil saisi, déjà vérifié. */
    static Formulaire creer(Component parent, Consumer<Appareil> action) {
        JComboBox<TypeAppareil> type = new JComboBox<>(TypeAppareil.values());
        JTextField modele = Ui.champ("iPhone 13");
        JTextField cause = Ui.champ("Écran fissuré");
        JTextField cout = Ui.champ("950");
        JTextField avance = Ui.champ("0");
        return new Formulaire(parent, "Ajouter un appareil", "L'avance est encaissée dans votre caisse à l'enregistrement.", "Ajouter", () -> {
            String a = avance.getText().isBlank() ? "0" : avance.getText();
            Appareil appareil = new Appareil((TypeAppareil) type.getSelectedItem(), modele.getText().trim(), cause.getText().trim(),
                    Argent.lire(cout.getText(), "Coût"), Argent.lire(a, "Avance"));
            ReparationService.valider(appareil);
            action.accept(appareil);
        }).champ("Type", type).champ("Marque et modèle", modele).champ("Cause de la panne", cause)
                .ajouter(Ui.colonnes(12, Ui.avecLibelle("Coût (DH)", cout), Ui.avecLibelle("Avance (DH)", avance)));
    }
}
