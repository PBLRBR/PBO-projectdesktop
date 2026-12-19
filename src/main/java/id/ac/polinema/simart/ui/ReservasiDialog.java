package id.ac.polinema.simart.ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import id.ac.polinema.simart.*;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.exception.*;
public class ReservasiDialog extends javax.swing.JDialog {
    private final AppContext context;
    public ReservasiDialog() {
        this(null,new AppContext());
    }
    public ReservasiDialog(Frame parent,AppContext context) {
        super(parent,true);
        this.context=context;
        initComponents();

        idValue.setText(context.reservasi.nextId());
        for(Ruangan r:context.reservasi.ruangan())roomCombo.addItem(r);
        dateField.setText(LocalDate.now().plusDays(1).toString());
        startField.setText("09:00");
        endField.setText("11:00");
        getRootPane().setDefaultButton(saveButton);
        setSize(550,440);
        setLocationRelativeTo(parent);
    }
    private void save() {
        try {
            context.reservasi.tambah(eventField.getText(),nameField.getText(),phoneField.getText().trim(),(Ruangan)roomCombo.getSelectedItem(),LocalDate.parse(dateField.getText().trim()),LocalTime.parse(startField.getText().trim()),LocalTime.parse(endField.getText().trim()));
            dispose();
        }
        catch(java.time.format.DateTimeParseException ex) {
            Ui.error(this,new IllegalArgumentException("Gunakan format tanggal YYYY-MM-DD dan jam HH:mm."));
        }
        catch(IllegalArgumentException ex) {
            Ui.error(this,ex);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        formFields = new javax.swing.JPanel();
        formFieldsLabel0 = new javax.swing.JLabel();
        idValue = new javax.swing.JLabel();
        formFieldsLabel1 = new javax.swing.JLabel();
        eventField = new javax.swing.JTextField();
        formFieldsLabel2 = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        formFieldsLabel3 = new javax.swing.JLabel();
        phoneField = new javax.swing.JTextField();
        formFieldsLabel4 = new javax.swing.JLabel();
        roomCombo = new javax.swing.JComboBox<>();
        formFieldsLabel5 = new javax.swing.JLabel();
        dateField = new javax.swing.JTextField();
        formFieldsLabel6 = new javax.swing.JLabel();
        startField = new javax.swing.JTextField();
        formFieldsLabel7 = new javax.swing.JLabel();
        endField = new javax.swing.JTextField();
        actions = new javax.swing.JPanel();
        saveButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        titleLabel.setText("Pengajuan Reservasi");
        formFields.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        formFields.add(formFieldsLabel0);
        formFields.add(idValue);
        formFields.add(formFieldsLabel1);
        formFields.add(eventField);
        formFields.add(formFieldsLabel2);
        formFields.add(nameField);
        formFields.add(formFieldsLabel3);
        formFields.add(phoneField);
        formFields.add(formFieldsLabel4);
        formFields.add(roomCombo);
        formFields.add(formFieldsLabel5);
        formFields.add(dateField);
        formFields.add(formFieldsLabel6);
        formFields.add(startField);
        formFields.add(formFieldsLabel7);
        formFields.add(endField);
        formFieldsLabel0.setText("Kode");
        idValue.setText("R000");
        formFieldsLabel1.setText("Nama acara");
        formFieldsLabel2.setText("Nama pemohon");
        formFieldsLabel3.setText("Nomor HP (08...)");
        formFieldsLabel4.setText("Ruangan");
        formFieldsLabel5.setText("Tanggal (YYYY-MM-DD)");
        formFieldsLabel6.setText("Jam mulai (HH:mm)");
        formFieldsLabel7.setText("Jam selesai (HH:mm)");
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(saveButton);
        actions.add(cancelButton);
        saveButton.setText("Simpan");
        cancelButton.setText("Batal");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Tambah Reservasi");
        saveButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveButtonActionPerformed(evt);
            }
        });
        cancelButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cancelButtonActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 496, Short.MAX_VALUE).addComponent(formFields, javax.swing.GroupLayout.DEFAULT_SIZE, 496, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 496, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(formFields, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed
        save();
    }//GEN-LAST:event_saveButtonActionPerformed

    private void cancelButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cancelButtonActionPerformed
        dispose();
    }//GEN-LAST:event_cancelButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JPanel formFields;
    private javax.swing.JLabel formFieldsLabel0;
    private javax.swing.JLabel idValue;
    private javax.swing.JLabel formFieldsLabel1;
    private javax.swing.JTextField eventField;
    private javax.swing.JLabel formFieldsLabel2;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel formFieldsLabel3;
    private javax.swing.JTextField phoneField;
    private javax.swing.JLabel formFieldsLabel4;
    private javax.swing.JComboBox<Object> roomCombo;
    private javax.swing.JLabel formFieldsLabel5;
    private javax.swing.JTextField dateField;
    private javax.swing.JLabel formFieldsLabel6;
    private javax.swing.JTextField startField;
    private javax.swing.JLabel formFieldsLabel7;
    private javax.swing.JTextField endField;
    private javax.swing.JPanel actions;
    private javax.swing.JButton saveButton;
    private javax.swing.JButton cancelButton;
    // End of variables declaration//GEN-END:variables
}
