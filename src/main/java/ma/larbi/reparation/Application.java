package ma.larbi.reparation;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import ma.larbi.reparation.commun.Bdd;
import ma.larbi.reparation.commun.ErreurBdd;
import ma.larbi.reparation.ui.Fenetre;
import ma.larbi.reparation.ui.Theme;
import ma.larbi.reparation.ui.Ui;

/** Point d'entrée : clic droit > Run As > Java Application. */
public class Application {
    public static void main(String[] args) {
        Theme.installer();
        SwingUtilities.invokeLater(() -> {
            while (true) {
                try {
                    Bdd.initialiser();
                    break;
                } catch (ErreurBdd e) {
                    e.printStackTrace();
                    Object[] choix = { "Réessayer", "Quitter" };
                    int reponse = JOptionPane.showOptionDialog(null, Ui.AIDE_XAMPP, "Base de données inaccessible",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.ERROR_MESSAGE, null, choix, choix[0]);
                    if (reponse != 0) return;
                }
            }
            new Fenetre().setVisible(true);
        });
    }
}
