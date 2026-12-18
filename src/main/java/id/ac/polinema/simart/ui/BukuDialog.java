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
public class BukuDialog extends javax.swing.JDialog {
    private final AppContext context;
    private final Buku existing;
    public BukuDialog() {
        this(null,new AppContext(),null);
    }
    public BukuDialog(Frame parent,AppContext context,Buku existing) {
        super(parent,true);
        this.context=context;
        this.existing=existing;
        initComponents();

        idValue.setText(existing==null?context.buku.nextId():existing.getId());
        for(Kategori k:context.buku.kategori())categoryCombo.addItem(k);
        conditionCombo.addItem("Baru");
        conditionCombo.addItem("Bekas");
        priceField.setText("0");
        stockField.setText("0");
        if(existing!=null) {
            titleField.setText(existing.getJudul());
            authorField.setText(existing.getPenulis());
            categoryCombo.setSelectedItem(existing.getKategori());
            saleCheck.setSelected(existing instanceof BukuJual);
            saleCheck.setEnabled(false);
            if(existing instanceof BukuJual j) {
                conditionCombo.setSelectedItem(j.getKondisi());
                priceField.setText(j.getHarga().toPlainString());
                stockField.setText(String.valueOf(j.getStok()));
            }
        }
        configureSale();
        getRootPane().setDefaultButton(saveButton);
        setSize(520,450);
        setLocationRelativeTo(parent);
    }
    private void configureSale() {
        boolean v=saleCheck.isSelected();
        conditionCombo.setEnabled(v);
        priceField.setEnabled(v);
        stockField.setEnabled(v);
    }
    private void save() {
        try {
            boolean sale=saleCheck.isSelected();
            context.buku.simpan(existing==null?null:existing.getId(),titleField.getText(),authorField.getText(),(Kategori)categoryCombo.getSelectedItem(),sale,sale?Ui.amount(priceField.getText()):null,sale?Ui.integer(stockField.getText()):0,sale?String.valueOf(conditionCombo.getSelectedItem()):null);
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
        idValue = new javax.swing.JLabel();
        formFieldsLabel1 = new javax.swing.JLabel();
        titleField = new javax.swing.JTextField();
        formFieldsLabel2 = new javax.swing.JLabel();
        authorField = new javax.swing.JTextField();
        formFieldsLabel3 = new javax.swing.JLabel();
        categoryCombo = new javax.swing.JComboBox<>();
        formFieldsLabel4 = new javax.swing.JLabel();
        saleCheck = new javax.swing.JCheckBox();
        formFieldsLabel5 = new javax.swing.JLabel();
        conditionCombo = new javax.swing.JComboBox<>();
        formFieldsLabel6 = new javax.swing.JLabel();
        priceField = new javax.swing.JTextField();
        formFieldsLabel7 = new javax.swing.JLabel();
        stockField = new javax.swing.JTextField();
        actions = new javax.swing.JPanel();
        saveButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        titleLabel.setText("Informasi Buku");
        formFields.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        formFields.add(formFieldsLabel0);
        formFields.add(idValue);
        formFields.add(formFieldsLabel1);
        formFields.add(titleField);
        formFields.add(formFieldsLabel2);
        formFields.add(authorField);
        formFields.add(formFieldsLabel3);
        formFields.add(categoryCombo);
        formFields.add(formFieldsLabel4);
        formFields.add(saleCheck);
        formFields.add(formFieldsLabel5);
        formFields.add(conditionCombo);
        formFields.add(formFieldsLabel6);
        formFields.add(priceField);
        formFields.add(formFieldsLabel7);
        formFields.add(stockField);
        formFieldsLabel0.setText("Kode buku");
        idValue.setText("B000");
        formFieldsLabel1.setText("Judul");
        formFieldsLabel2.setText("Penulis");
        formFieldsLabel3.setText("Kategori");
        formFieldsLabel4.setText("Buku dijual");
        saleCheck.setText("Ya, tersedia untuk dijual");
        formFieldsLabel5.setText("Kondisi");
        formFieldsLabel6.setText("Harga (Rp)");
        formFieldsLabel7.setText("Stok");
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(saveButton);
        actions.add(cancelButton);
        saveButton.setText("Simpan");
        cancelButton.setText("Batal");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Tambah / Edit Buku");
        saleCheck.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saleCheckActionPerformed(evt);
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
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 456, Short.MAX_VALUE).addComponent(formFields, javax.swing.GroupLayout.DEFAULT_SIZE, 456, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 456, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(formFields, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void saleCheckActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saleCheckActionPerformed
        configureSale();
    }//GEN-LAST:event_saleCheckActionPerformed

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
    private javax.swing.JTextField titleField;
    private javax.swing.JLabel formFieldsLabel2;
    private javax.swing.JTextField authorField;
    private javax.swing.JLabel formFieldsLabel3;
    private javax.swing.JComboBox<Object> categoryCombo;
    private javax.swing.JLabel formFieldsLabel4;
    private javax.swing.JCheckBox saleCheck;
    private javax.swing.JLabel formFieldsLabel5;
    private javax.swing.JComboBox<Object> conditionCombo;
    private javax.swing.JLabel formFieldsLabel6;
    private javax.swing.JTextField priceField;
    private javax.swing.JLabel formFieldsLabel7;
    private javax.swing.JTextField stockField;
    private javax.swing.JPanel actions;
    private javax.swing.JButton saveButton;
    private javax.swing.JButton cancelButton;
    // End of variables declaration//GEN-END:variables
}
