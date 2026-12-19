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
public class KunjunganDialog extends javax.swing.JDialog {
    private final AppContext context;
    public KunjunganDialog() {
        this(null,new AppContext());
    }
    public KunjunganDialog(Frame parent,AppContext context) {
        super(parent,true);
        this.context=context;
        initComponents();

        ButtonGroup group=new ButtonGroup();
        group.add(memberRadio);
        group.add(nonmemberRadio);
        nonmemberRadio.setSelected(true);
        for(PengunjungMember p:context.kunjungan.members())memberCombo.addItem(p);
        configureType();
        getRootPane().setDefaultButton(saveButton);
        setSize(570,370);
        setLocationRelativeTo(parent);
    }
    private void configureType() {
        boolean m=memberRadio.isSelected();
        memberCombo.setEnabled(m);
        nameField.setEnabled(!m);
        phoneField.setEnabled(!m);
    }
    private void save() {
        try {
            if(memberRadio.isSelected())context.kunjungan.catatMember((PengunjungMember)memberCombo.getSelectedItem(),purposeField.getText());
            else context.kunjungan.catatNonmember(nameField.getText(),phoneField.getText().trim(),purposeField.getText());
            dispose();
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
        types = new javax.swing.JPanel();
        memberRadio = new javax.swing.JRadioButton();
        nonmemberRadio = new javax.swing.JRadioButton();
        formFieldsLabel1 = new javax.swing.JLabel();
        memberCombo = new javax.swing.JComboBox<>();
        formFieldsLabel2 = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        formFieldsLabel3 = new javax.swing.JLabel();
        phoneField = new javax.swing.JTextField();
        formFieldsLabel4 = new javax.swing.JLabel();
        purposeField = new javax.swing.JTextField();
        formFieldsLabel5 = new javax.swing.JLabel();
        timeValue = new javax.swing.JLabel();
        actions = new javax.swing.JPanel();
        saveButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        titleLabel.setText("Catat Kunjungan");
        formFields.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        formFields.add(formFieldsLabel0);
        formFields.add(types);
        formFields.add(formFieldsLabel1);
        formFields.add(memberCombo);
        formFields.add(formFieldsLabel2);
        formFields.add(nameField);
        formFields.add(formFieldsLabel3);
        formFields.add(phoneField);
        formFields.add(formFieldsLabel4);
        formFields.add(purposeField);
        formFields.add(formFieldsLabel5);
        formFields.add(timeValue);
        formFieldsLabel0.setText("Jenis");
        types.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        types.add(memberRadio);
        types.add(nonmemberRadio);
        memberRadio.setText("Member");
        nonmemberRadio.setText("Nonmember");
        formFieldsLabel1.setText("Pilih member");
        formFieldsLabel2.setText("Nama nonmember");
        formFieldsLabel3.setText("Nomor HP (08...)");
        formFieldsLabel4.setText("Keperluan");
        formFieldsLabel5.setText("Tanggal / Jam");
        timeValue.setText("Otomatis");
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(saveButton);
        actions.add(cancelButton);
        saveButton.setText("Simpan");
        cancelButton.setText("Batal");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Catat Kunjungan");
        memberRadio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                memberRadioActionPerformed(evt);
            }
        });
        nonmemberRadio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                nonmemberRadioActionPerformed(evt);
            }
        });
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
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 516, Short.MAX_VALUE).addComponent(formFields, javax.swing.GroupLayout.DEFAULT_SIZE, 516, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 516, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(formFields, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void memberRadioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_memberRadioActionPerformed
        configureType();
    }//GEN-LAST:event_memberRadioActionPerformed

    private void nonmemberRadioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_nonmemberRadioActionPerformed
        configureType();
    }//GEN-LAST:event_nonmemberRadioActionPerformed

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
    private javax.swing.JPanel types;
    private javax.swing.JRadioButton memberRadio;
    private javax.swing.JRadioButton nonmemberRadio;
    private javax.swing.JLabel formFieldsLabel1;
    private javax.swing.JComboBox<Object> memberCombo;
    private javax.swing.JLabel formFieldsLabel2;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel formFieldsLabel3;
    private javax.swing.JTextField phoneField;
    private javax.swing.JLabel formFieldsLabel4;
    private javax.swing.JTextField purposeField;
    private javax.swing.JLabel formFieldsLabel5;
    private javax.swing.JLabel timeValue;
    private javax.swing.JPanel actions;
    private javax.swing.JButton saveButton;
    private javax.swing.JButton cancelButton;
    // End of variables declaration//GEN-END:variables
}
