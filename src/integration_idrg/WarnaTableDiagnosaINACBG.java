package integration_idrg;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTableDiagnosaINACBG extends DefaultTableCellRenderer {

    // ===== WARNA TEMA NAVY HARMONIS =====
    private static final Color NAVY_PRIMARY   = new Color(25, 42, 86);     // #192A56 - Navy tua
    private static final Color NAVY_SECONDARY = new Color(39, 60, 117);    // #273C75 - Navy medium
    private static final Color NAVY_ZEBRA     = new Color(232, 238, 250);  // #E8EEFA - Navy sangat muda
    private static final Color ERROR          = new Color(239, 83, 80);    // #EF5350 - Merah (error)

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        String status = String.valueOf(table.getValueAt(row, 2));
        String statusDiagnosa = String.valueOf(table.getValueAt(row, 3));

        // default (zebra)
        c.setBackground(row % 2 == 0 ? Color.WHITE : NAVY_ZEBRA);
        c.setForeground(Color.BLACK);

        // error (prioritas tertinggi)
        if ("0".equals(statusDiagnosa)) {
            c.setBackground(ERROR);
            c.setForeground(Color.WHITE);
            return c;
        }

        // status
        if ("Primary".equalsIgnoreCase(status)) {
            c.setBackground(NAVY_PRIMARY);
            c.setForeground(Color.WHITE);
        } else if ("Secondary".equalsIgnoreCase(status)) {
            c.setBackground(NAVY_SECONDARY);
            c.setForeground(Color.WHITE);
        }

        return c;
    }
}