package com.mycompany.footballbooking;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.*;

/** Screen 3: Add / Edit Booking */
public class BookingFrame extends JFrame {
    private final DashboardFrame parent;
    private final Booking editing; // null when adding

    private final JComboBox<Pitch> cmbPitch = new JComboBox<>();
    private final JTextField txtDate = new JTextField(10);
    private final JComboBox<String> cmbStart = new JComboBox<>();
    private final JComboBox<String> cmbEnd = new JComboBox<>();
    private final JTextField txtName = new JTextField(18);
    private final JTextField txtPhone = new JTextField(18);
    private final JSpinner spnPlayers = new JSpinner(new SpinnerNumberModel(10, 1, 30, 1));
    private final JTextField txtNotes = new JTextField(18);
    private final JRadioButton rdoPaid = new JRadioButton("Paid");
    private final JRadioButton rdoUnpaid = new JRadioButton("Unpaid", true);
    private final JButton btnSave = new JButton("Save Booking");
    private final JButton btnCancel = new JButton("Cancel");

    public BookingFrame(DashboardFrame parent, Booking editing) {
        super(editing == null ? "Add Booking" : "Edit Booking");
        this.parent = parent;
        this.editing = editing;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        for (Pitch p : DataStore.pitches) cmbPitch.addItem(p);
        for (int h = 8; h <= 23; h++) {
            String t = String.format("%02d:00", h);
            if (h <= 22) cmbStart.addItem(t);
            if (h >= 9) cmbEnd.addItem(t);
        }
        ButtonGroup g = new ButtonGroup();
        g.add(rdoPaid); g.add(rdoUnpaid);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        addRow(form, c, 0, "Select Pitch:", cmbPitch);
        addRow(form, c, 1, "Date:", txtDate);
        addRow(form, c, 2, "Start Time:", cmbStart);
        addRow(form, c, 3, "End Time:", cmbEnd);
        addRow(form, c, 4, "Customer Name:", txtName);
        addRow(form, c, 5, "Phone Number:", txtPhone);
        JPanel pay = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pay.add(rdoPaid); pay.add(rdoUnpaid);
        addRow(form, c, 6, "Payment Status:", pay);
        addRow(form, c, 7, "Number of Players:", spnPlayers);
        addRow(form, c, 8, "Notes:", txtNotes);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttons.add(btnSave);
        buttons.add(btnCancel);
        add(buttons, BorderLayout.SOUTH);

        if (editing != null) {
            cmbPitch.setSelectedItem(editing.getPitch());
            txtDate.setText(editing.getDate().format(DataStore.DATE_FMT));
            cmbStart.setSelectedItem(editing.getStart().format(DataStore.TIME_FMT));
            cmbEnd.setSelectedItem(editing.getEnd().format(DataStore.TIME_FMT));
            txtName.setText(editing.getCustomerName());
            txtPhone.setText(editing.getPhone());
            rdoPaid.setSelected(editing.isPaid());
            rdoUnpaid.setSelected(!editing.isPaid());
            spnPlayers.setValue(editing.getPlayers());
            txtNotes.setText(editing.getNotes());
        } else {
            txtDate.setText(DataStore.DEMO_DATE.format(DataStore.DATE_FMT));
            cmbStart.setSelectedItem("19:00");
            cmbEnd.setSelectedItem("20:00");
        }

        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());

        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row; c.weightx = 0; p.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1; p.add(field, c);
    }

    private LocalTime parseTime(String s) {
        return LocalTime.parse(s, DataStore.TIME_FMT);
    }

    private void save() {
        Pitch pitch = (Pitch) cmbPitch.getSelectedItem();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        LocalDate date;
        try { date = LocalDate.parse(txtDate.getText().trim(), DataStore.DATE_FMT); }
        catch (DateTimeParseException ex) { warn("Date must be in the format dd/MM/yyyy"); return; }
        if (pitch == null) { warn("Please select a pitch."); return; }
        if (name.isEmpty()) { warn("Please enter the customer name."); return; }
        if (!phone.matches("07\\d{8}")) { warn("Phone number must be 10 digits and start with 07."); return; }

        LocalTime start = parseTime((String) cmbStart.getSelectedItem());
        LocalTime end = parseTime((String) cmbEnd.getSelectedItem());
        if (!end.isAfter(start)) { warn("End time must be after start time."); return; }

        if (editing != null && !DataStore.bookings.contains(editing)) {
            warn("This booking was cancelled and can no longer be edited.");
            parent.refresh();
            dispose();
            return;
        }
        int ignoreId = editing == null ? -1 : editing.getId();
        if (DataStore.hasConflict(pitch, date, start, end, ignoreId)) {
            JOptionPane.showMessageDialog(this,
                    pitch.getName() + " is already reserved at this time.\nPlease choose another time.",
                    "Booking conflict", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int players = (Integer) spnPlayers.getValue();
        String notes = txtNotes.getText().trim();
        Booking saved;
        if (editing == null) saved = DataStore.addBooking(pitch, name, phone, date, start, end, rdoPaid.isSelected());
        else { editing.update(pitch, name, phone, date, start, end, rdoPaid.isSelected()); saved = editing; }
        saved.setExtras(players, notes);

        parent.setDate(date);
        parent.refresh();
        JOptionPane.showMessageDialog(this, "Booking saved successfully.", "Saved", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Check your input", JOptionPane.WARNING_MESSAGE);
    }
}
