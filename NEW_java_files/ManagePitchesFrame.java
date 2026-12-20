package com.mycompany.footballbooking;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Screen 4: Manage Pitches (Admin only) */
public class ManagePitchesFrame extends JFrame {
    private final JTextField txtName = new JTextField(14);
    private final JTextField txtPrice = new JTextField(6);
    private final JButton btnAdd = new JButton("Add / Update");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Pitch ID", "Pitch Name", "Price per Hour"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public ManagePitchesFrame() {
        super("Manage Pitches (Admin)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        form.add(new JLabel("Pitch Name:"));
        form.add(txtName);
        form.add(new JLabel("Price / Hour:"));
        form.add(txtPrice);
        form.add(btnAdd);
        add(form, BorderLayout.NORTH);

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(sp, BorderLayout.CENTER);

        // selecting a row copies it into the fields so it can be updated
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0 && !e.getValueIsAdjusting()) {
                Pitch p = DataStore.pitches.get(r);
                txtName.setText(p.getName());
                txtPrice.setText(String.format("%.2f", p.getPricePerHour()));
            }
        });
        btnAdd.addActionListener(e -> addOrUpdate());

        load();
        setSize(560, 340);
        setLocationRelativeTo(null);
    }

    private void load() {
        model.setRowCount(0);
        for (Pitch p : DataStore.pitches)
            model.addRow(new Object[]{p.getId(), p.getName(), String.format("%.2f JD", p.getPricePerHour())});
    }

    private void addOrUpdate() {
        String name = txtName.getText().trim();
        double price;
        try { price = Double.parseDouble(txtPrice.getText().trim()); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price must be a number.", "Invalid price", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (name.isEmpty() || price <= 0) {
            JOptionPane.showMessageDialog(this, "Enter a pitch name and a price greater than 0.", "Check your input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pitch existing = null;
        for (Pitch p : DataStore.pitches) if (p.getName().equalsIgnoreCase(name)) existing = p;
        if (existing != null) { existing.setPricePerHour(price); }
        else DataStore.addPitch(name, price);
        load();
        txtName.setText(""); txtPrice.setText("");
    }
}
