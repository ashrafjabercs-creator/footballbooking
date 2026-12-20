package com.mycompany.footballbooking;

import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Screen 5: Daily & Monthly Income Report (Admin only) */
public class IncomeReportFrame extends JFrame {
    private final JRadioButton rdoDaily = new JRadioButton("Daily", true);
    private final JRadioButton rdoMonthly = new JRadioButton("Monthly");
    private final JTextField txtDate = new JTextField(DataStore.DEMO_DATE.format(DataStore.DATE_FMT), 9);
    private final JComboBox<Object> cmbPitch = new JComboBox<>();
    private final JButton btnShow = new JButton("Show Report");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Date", "Total Bookings", "Paid Bookings", "Unpaid Bookings", "Total Income"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public IncomeReportFrame() {
        super("Income Report (Admin)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        ButtonGroup g = new ButtonGroup();
        g.add(rdoDaily); g.add(rdoMonthly);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.add(new JLabel("Report Type:"));
        top.add(rdoDaily);
        top.add(rdoMonthly);
        top.add(new JLabel("Select Date:"));
        top.add(txtDate);
        cmbPitch.addItem("All Pitches");
        for (Pitch p : DataStore.pitches) cmbPitch.addItem(p);
        top.add(new JLabel("Pitch:"));
        top.add(cmbPitch);
        top.add(btnShow);
        add(top, BorderLayout.NORTH);

        table.setRowHeight(24);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(sp, BorderLayout.CENTER);

        btnShow.addActionListener(e -> showReport());
        showReport();
        setSize(860, 280);
        setLocationRelativeTo(null);
    }

    private void showReport() {
        LocalDate d;
        try { d = LocalDate.parse(txtDate.getText().trim(), DataStore.DATE_FMT); }
        catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Date must be in the format dd/MM/yyyy", "Invalid date", JOptionPane.WARNING_MESSAGE);
            return;
        }
        model.setRowCount(0);
        if (rdoDaily.isSelected()) {
            addRow(d.format(DataStore.DATE_FMT), d, d);
        } else {
            YearMonth ym = YearMonth.from(d);
            addRow(ym.getMonthValue() + "/" + ym.getYear(), ym.atDay(1), ym.atEndOfMonth());
        }
    }

    private void addRow(String label, LocalDate from, LocalDate to) {
        int total = 0, paid = 0;
        double income = 0;
        for (Booking b : DataStore.bookings) {
            if (b.getDate().isBefore(from) || b.getDate().isAfter(to)) continue;
            Object pf = cmbPitch.getSelectedItem();
            if (pf instanceof Pitch && b.getPitch() != pf) continue;
            total++;
            if (b.isPaid()) { paid++; income += b.getPrice(); }
        }
        model.addRow(new Object[]{label, total, paid, total - paid, String.format("%.2f JD", income)});
    }
}
