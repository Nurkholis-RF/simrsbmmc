package integration_idrg;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTableDiagnosa extends DefaultTableCellRenderer {

    // ===== WARNA TEMA NAVY HARMONIS =====
    private final Color NAVY_PRIMARY   = new Color(25, 42, 86);     // #192A56 - Navy (Primary)
    private final Color GOLD_ACCENT    = new Color(212, 175, 55);   // #D4AF37 - Gold (Secondary)
    private final Color CREAM_LIGHT    = new Color(245, 247, 252);  // #F5F7FC - Cream/biru sangat muda (zebra)
    private final Color WHITE          = Color.WHITE;

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        String status = table.getValueAt(row, 2).toString();

        // ===== DEFAULT ZEBRA =====
        if (row % 2 == 0) {
            c.setBackground(WHITE);
        } else {
            c.setBackground(CREAM_LIGHT);
        }
        c.setForeground(Color.BLACK);

        // ===== STATUS =====
        if (status.equals("Primary")) {
            c.setBackground(NAVY_PRIMARY);
            c.setForeground(Color.WHITE);

        } else if (status.equals("Secondary")) {
            c.setBackground(GOLD_ACCENT);
            c.setForeground(Color.BLACK); // teks hitam agar kontras dgn gold
        }

        // ===== SELECTED =====
        if (isSelected) {
            c.setBackground(NAVY_PRIMARY);
            c.setForeground(Color.WHITE);
        }

        return c;
    }
}