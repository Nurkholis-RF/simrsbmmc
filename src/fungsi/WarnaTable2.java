/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

package fungsi;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Owner
 */
public class WarnaTable2 extends DefaultTableCellRenderer {
    public int kolom;
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column){
        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (row % 2 == 1){
            component.setBackground(new Color(242,247,250));
        }else{
            component.setBackground(new Color(255,255,255));
        } 
        if (column == kolom){
            component.setBackground(new Color(220,238,247));
            component.setForeground(new Color(18,60,82));
            try {
                if(!table.getValueAt(row,kolom).toString().equals("")){
                    component.setBackground(new Color(255,255,255));
                    component.setForeground(new Color(25,78,112));
                }
            } catch (Exception e) {
            }
        }else{
            component.setForeground(new Color(70,70,70));
        }
        if (isSelected) {
            component.setBackground(table.getSelectionBackground());
            component.setForeground(table.getSelectionForeground());
        }
        return component;
    }

}
