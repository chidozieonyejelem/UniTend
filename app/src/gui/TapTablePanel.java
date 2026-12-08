package gui;

import model.Session;
import model.TapRecord;
import validation.TapValidator;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

//Panel with the table that shows every tap kept in the session
public class TapTablePanel extends JPanel {

    String[] columnNames = {"#", "Student Number", "Student Name", "Tap Time", "Status", "Reason"};
    DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0);
    JTable table = new JTable(tableModel);
    private SimpleDateFormat tapTimeFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

    //Constructor used to create the table inside a scroll pane
    public TapTablePanel() {
        this.setLayout(new BorderLayout());
        table.setDefaultEditor(Object.class, null);
        table.setRowHeight(22);
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(5).setPreferredWidth(300);

        //Colours the taps that are not valid or not on the class list red, and repeat taps grey
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component cell = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    return cell;
                }
                cell.setForeground(Color.BLACK);
                String reason = (String) tableModel.getValueAt(row, 5);
                if (tableModel.getValueAt(row, 4).equals(TapRecord.DUPLICATE)) {
                    cell.setBackground(new Color(235, 235, 235));
                } else if (tableModel.getValueAt(row, 4).equals(TapRecord.NOT_VALID) || reason.startsWith(TapValidator.NOT_ON_LIST)) {
                    cell.setBackground(new Color(255, 225, 225));
                } else {
                    cell.setBackground(Color.WHITE);
                }
                return cell;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Taps"));
        this.add(scrollPane, BorderLayout.CENTER);
    }

    //Numbers the taps that will be saved, then shows every tap with repeat taps left unnumbered
    public void showTaps(Session session) {
        ArrayList<TapRecord> kept = session.getKeptTaps();
        for (int i = 0; i < kept.size(); i++) {
            kept.get(i).setTapNumber(i + 1);
        }

        tableModel.setRowCount(0);
        ArrayList<TapRecord> taps = session.getTaps();
        for (int i = 0; i < taps.size(); i++) {
            TapRecord tap = taps.get(i);
            String number = "";
            if (!tap.getStatus().equals(TapRecord.DUPLICATE)) {
                number = String.valueOf(tap.getTapNumber());
            }
            tableModel.addRow(new Object[]{number, tap.getStudentNumber(), tap.getStudentName(), tapTimeFormat.format(tap.getTapTime()), tap.getStatus(), tap.getReason()});
        }
    }

    //Removes every row from the table
    public void clear() {
        tableModel.setRowCount(0);
    }
}
