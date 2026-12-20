package com.mycompany.footballbooking;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Screen 2: Main Bookings Dashboard */
public class DashboardFrame extends JFrame {
    private final JTextField txtDate = new JTextField(DataStore.DEMO_DATE.format(DataStore.DATE_FMT), 9);
    private final JTextField txtSearch = new JTextField(14);
    private final JComboBox<Object> cmbPitchFilter = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"All", "Paid", "Unpaid"});
    private final JButton btnFilter = new JButton("Filter");
    private final JButton btnNew = new JButton("+ New Booking");
    private final JButton btnManagePitches = new JButton("Manage Pitches");
    private final JButton btnReport = new JButton("Income Report");
    private final JButton btnEdit = new JButton("Edit Selected");
    private final JButton btnCancel = new JButton("Cancel Booking");
    private final JButton btnPaid = new JButton("Mark Paid / Unpaid");
    private final JButton btnLogout = new JButton("Logout");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Pitch", "Customer Name", "Phone", "Time Slot", "Paid"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private List<Booking> shown;

    public DashboardFrame() {
        super("Football Pitch Booking System - Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // ---- top area ----
        User u = DataStore.currentUser;
        boolean admin = u.isAdmin();

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        actions.add(btnNew);
        actions.add(btnManagePitches);
        actions.add(btnReport);
        btnManagePitches.setEnabled(admin);
        btnReport.setEnabled(admin);

        String who = admin ? "Owner (Admin)" : "Staff (" + u.getUsername() + ")";
        JPanel header = new JPanel(new BorderLayout());
        header.add(new JLabel("Main Dashboard - Logged in as: " + who), BorderLayout.WEST);
        header.add(btnLogout, BorderLayout.EAST);

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filter.add(new JLabel("Date:"));
        filter.add(txtDate);
        filter.add(new JLabel("Search:"));
        filter.add(txtSearch);
        cmbPitchFilter.addItem("All Pitches");
        for (Pitch p : DataStore.pitches) cmbPitchFilter.addItem(p);
        filter.add(new JLabel("Pitch:"));
        filter.add(cmbPitchFilter);
        filter.add(new JLabel("Status:"));
        filter.add(cmbStatus);
        filter.add(btnFilter);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));
        top.add(actions);
        top.add(header);
        top.add(filter);
        add(top, BorderLayout.NORTH);

        // ---- table ----
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(5).setMaxWidth(70);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(sp, BorderLayout.CENTER);

        // ---- bottom buttons ----
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        bottom.add(btnEdit);
        bottom.add(btnCancel);
        bottom.add(btnPaid);
        add(bottom, BorderLayout.SOUTH);

        // ---- events ----
        btnFilter.addActionListener(e -> refresh());
        txtSearch.addActionListener(e -> refresh());
        txtDate.addActionListener(e -> refresh());
        btnNew.addActionListener(e -> new BookingFrame(this, null).setVisible(true));
        btnEdit.addActionListener(e -> {
            Booking b = selected();
            if (b != null) new BookingFrame(this, b).setVisible(true);
        });
        btnCancel.addActionListener(e -> cancelSelected());
        btnPaid.addActionListener(e -> {
            Booking b = selected();
            if (b == null) return;
            b.setPaid(!b.isPaid());
            refresh();
        });
        btnManagePitches.addActionListener(e -> new ManagePitchesFrame().setVisible(true));
        btnReport.addActionListener(e -> new IncomeReportFrame().setVisible(true));
        btnLogout.addActionListener(e -> {
            DataStore.currentUser = null;
            new LoginFrame().setVisible(true);
            dispose();
        });

        refresh();
        setSize(900, 520);
        setLocationRelativeTo(null);
    }

    public void setDate(LocalDate d) { txtDate.setText(d.format(DataStore.DATE_FMT)); }

    /** Reloads the table using the date and search text currently entered. */
    public void refresh() {
        LocalDate d = null;
        String text = txtDate.getText().trim();
        if (!text.isEmpty()) {
            try { d = LocalDate.parse(text, DataStore.DATE_FMT); }
            catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Date must be in the format dd/MM/yyyy", "Invalid date", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        shown = DataStore.search(d, txtSearch.getText().trim());
        Object pf = cmbPitchFilter.getSelectedItem();
        String st = (String) cmbStatus.getSelectedItem();
        shown.removeIf(b -> (pf instanceof Pitch && b.getPitch() != pf)
                || ("Paid".equals(st) && !b.isPaid())
                || ("Unpaid".equals(st) && b.isPaid()));
        shown.sort((x, y) -> x.getStart().compareTo(y.getStart()));
        model.setRowCount(0);
        for (Booking b : shown) {
            model.addRow(new Object[]{b.getId(), b.getPitch().getName(), b.getCustomerName(), b.getPhone(),
                    b.getStart().format(DataStore.TIME_FMT) + " - " + b.getEnd().format(DataStore.TIME_FMT),
                    b.isPaid() ? "Yes" : "No"});
        }
    }

    private Booking selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking first.", "No selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return shown.get(row);
    }

    private void cancelSelected() {
        Booking b = selected();
        if (b == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Cancel the booking of " + b.getCustomerName() + "?", "Confirm cancel", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            DataStore.bookings.remove(b);
            refresh();
        }
    }
}
