package integration_idrg;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class WarnaTableIDRGClaim extends DefaultTableCellRenderer {

    // ===== WARNA TEMA NAVY HARMONIS =====
    private final Color NAVY          = new Color(25, 42, 86);      // #192A56 - Navy tua (primary)
    private final Color NAVY_LIGHT    = new Color(232, 238, 250);   // #E8EEFA - Navy sangat muda (zebra)
    private final Color GREEN_SOFT    = new Color(76, 175, 154);    // #4CAF9A - Hijau lembut (selesai)
    private final Color YELLOW_SOFT   = new Color(255, 243, 205);   // #FFF3CD - Kuning lembut (perbaikan)
    private final Color RED_SOFT      = new Color(229, 115, 115);   // #E57373 - Merah lembut (error, cadangan)
    private final Color WHITE         = Color.WHITE;

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column);

        String statusVerif    = table.getValueAt(row, 9).toString();
        String statusKoding   = table.getValueAt(row, 11).toString();
        String statusKirim    = table.getValueAt(row, 13).toString();
        String statusDownload = table.getValueAt(row, 15).toString();

        // ================= BACKGROUND =================
        if (statusDownload.equals("Sudah Download")) {
            c.setBackground(GREEN_SOFT);
            c.setForeground(Color.WHITE);

        } else if (statusKirim.equals("Sudah Kirim")) {
            c.setBackground(GREEN_SOFT);
            c.setForeground(Color.WHITE);

        } else if (statusKoding.equals("Sudah Koding")) {
            c.setBackground(NAVY);
            c.setForeground(Color.WHITE);

        } else if (statusVerif.equals("Sudah Verif")) {
            c.setBackground(NAVY_LIGHT);
            c.setForeground(Color.BLACK);

        } else if (statusVerif.equals("Siap Verif")) {
            c.setBackground(NAVY);
            c.setForeground(Color.WHITE);

        } else if (statusVerif.equals("Perlu Perbaikan")) {
            c.setBackground(YELLOW_SOFT);
            c.setForeground(Color.BLACK);

        } else {
            // Zebra row default
            if (row % 2 == 0) {
                c.setBackground(WHITE);
            } else {
                c.setBackground(NAVY_LIGHT);
            }
            c.setForeground(Color.BLACK);
        }

        // ================= SELECTED =================
        if (isSelected) {
            c.setBackground(NAVY);
            c.setForeground(Color.WHITE);
        }

        return c;
    }
}