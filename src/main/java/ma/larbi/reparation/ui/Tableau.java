package ma.larbi.reparation.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

/**
 * Tableau dans une carte. Chaque ligne affiche un objet de type T.
 * Une cellule peut être un texte ou un Badge ; la première colonne est en bleu.
 */
public class Tableau<T> extends Carte {
    private static final long serialVersionUID = 1L;
    private final transient List<T> lignes;
    private final JTable table;

    public Tableau(String[] colonnes, List<T> lignes, Function<T, Object[]> cellules, String messageVide) {
        super(new BorderLayout(), Color.WHITE, Theme.BORD, 1);
        this.lignes = lignes;
        List<Object[]> valeurs = lignes.stream().map(cellules).toList();
        table = new JTable(new AbstractTableModel() {
            private static final long serialVersionUID = 1L;
            @Override public int getRowCount() { return valeurs.size(); }
            @Override public int getColumnCount() { return colonnes.length; }
            @Override public String getColumnName(int c) { return colonnes[c]; }
            @Override public Object getValueAt(int l, int c) { return valeurs.get(l)[c]; }
        });
        table.setRowHeight(40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(Theme.BORD);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setSelectionBackground(Theme.BLEU_CLAIR);
        table.setSelectionForeground(Theme.TEXTE);
        table.setOpaque(false);
        table.setDefaultRenderer(Object.class, new Cellule());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new EnTete());
        if (lignes.isEmpty()) {
            JPanel vide = Ui.centrer(Ui.discret(messageVide));
            vide.setBorder(BorderFactory.createEmptyBorder(28, 0, 28, 0));
            add(vide);
        } else {
            add(table.getTableHeader(), BorderLayout.NORTH);
            add(table);
        }
    }

    public Tableau<T> largeurs(int... largeurs) {
        for (int i = 0; i < largeurs.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        return this;
    }

    /** Un clic sur une ligne exécute l'action. */
    public Tableau<T> auClic(Consumer<T> action) {
        table.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int l = table.rowAtPoint(e.getPoint());
                if (l >= 0) Ui.essayer(Tableau.this, () -> action.accept(lignes.get(l)));
            }
        });
        return this;
    }

    /** Ligne sélectionnée, ou null. */
    public T getSelection() { return table.getSelectedRow() < 0 ? null : lignes.get(table.getSelectedRow()); }

    public void surSelection(Runnable action) { table.getSelectionModel().addListSelectionListener(e -> action.run()); }

    private static class Cellule implements TableCellRenderer {
        private final DefaultTableCellRenderer texte = new DefaultTableCellRenderer();

        Cellule() { texte.putClientProperty("html.disable", Boolean.TRUE); }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean choisi, boolean focus, int l, int c) {
            Color fond = choisi ? t.getSelectionBackground() : Color.WHITE;
            if (v instanceof Badge b) {
                JPanel p = new JPanel(new GridBagLayout());
                p.setBackground(fond);
                p.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));
                p.add(b, new java.awt.GridBagConstraints(0, 0, 1, 1, 1, 1, java.awt.GridBagConstraints.WEST, 0, new java.awt.Insets(0, 0, 0, 0), 0, 0));
                return p;
            }
            JLabel cell = (JLabel) texte.getTableCellRendererComponent(t, v, choisi, false, l, c);
            cell.setBackground(fond);
            cell.setForeground(c == 0 ? Theme.BLEU_FONCE : Theme.TEXTE);
            cell.setFont(Theme.police(c == 0 ? Font.BOLD : Font.PLAIN, 13));
            cell.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 6));
            return cell;
        }
    }

    private static class EnTete extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean choisi, boolean focus, int l, int c) {
            super.getTableCellRendererComponent(t, v, false, false, l, c);
            setFont(Theme.police(Font.BOLD, 11));
            setForeground(Theme.GRIS);
            setBackground(Theme.ENTETE);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 6));
            return this;
        }
    }
}
