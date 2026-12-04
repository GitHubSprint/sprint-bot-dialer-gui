package pl.sprint.bot.dialer.gui;

import java.util.regex.Pattern;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 * Reusable helpers for Swing table models, sorting, and case-insensitive filtering.
 */
public final class TableHelper {

    private TableHelper() {
    }

    /**
     * Creates a read-only DefaultTableModel with the specified column headers.
     */
    public static DefaultTableModel createReadOnlyModel(String... columnNames) {
        DefaultTableModel model = new DefaultTableModel(0, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        if (columnNames != null && columnNames.length > 0) {
            model.setColumnIdentifiers(columnNames);
        }
        return model;
    }

    /**
     * Binds a model to a table, enables row sorting, and optionally sets compact widths on given columns.
     */
    public static void applyModel(JTable table, DefaultTableModel model, int narrowWidth, int... narrowColumns) {
        table.setModel(model);
        for (int col : narrowColumns) {
            if (col >= 0 && col < table.getColumnModel().getColumnCount()) {
                table.getColumnModel().getColumn(col).setPreferredWidth(narrowWidth);
            }
        }
        table.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);
        table.setAutoCreateRowSorter(true);
    }

    /**
     * Applies a case-insensitive literal substring filter to a JTable.
     */
    public static void applyFilter(JTable table, String query) {
        TableModel model = table.getModel();
        if (model == null) {
            return;
        }
        TableRowSorter<TableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        if (query == null || query.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(query)));
        }
    }
}
