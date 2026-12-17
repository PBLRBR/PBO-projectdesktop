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
public class KasirPanel extends javax.swing.JPanel implements Refreshable {
    private final AppContext context;
    private final Map<String,Integer> cart=new LinkedHashMap<>();
    private DefaultTableModel model;
    public KasirPanel() {
        this(new AppContext());
    }
    public KasirPanel(AppContext context) {
        this.context=context;
        initComponents();


        model=Ui.table(cartTable);
        qtyField.setText("1");
        ButtonGroup group=new ButtonGroup();
        group.add(cashRadio);
        group.add(qrisRadio);
        cashRadio.setSelected(true);
        paymentMode();
        cartTable.getSelectionModel().addListSelectionListener(e->selectionChanged());
        refresh();
    }
    public void refresh() {
        Object old=bookCombo.getSelectedItem();
        String id=old instanceof BukuJual j?j.getId():null;
        bookCombo.removeAllItems();
        for(BukuJual b:context.buku.siapJual()) {
            bookCombo.addItem(b);
            if(b.getId().equals(id))bookCombo.setSelectedItem(b);
        }
        loadCart();
    }
    private void paymentMode() {
        cashField.setEnabled(cashRadio.isSelected());
        verifiedCheck.setEnabled(qrisRadio.isSelected());
        verifiedCheck.setSelected(false);
    }
    private void loadCart() {
        model.setRowCount(0);
        boolean valid=true;
        for(var entry:cart.entrySet()) {
            Buku b=context.buku.cari(entry.getKey());
            if(b instanceof BukuJual j) {
                model.addRow(new Object[] {
                    b.getId(),b.getJudul(),Ui.money(j.getHarga()),entry.getValue(),Ui.money(j.getHarga().multiply(BigDecimal.valueOf(entry.getValue())))
                });
                if(!b.isActive()||entry.getValue()>j.getStok())valid=false;
            }
            else {
                model.addRow(new Object[] {
                    b.getId(),b.getJudul(),"-",entry.getValue(),"Tidak tersedia"
                });
                valid=false;
            }
        }
        try {
            totalValue.setText(Ui.money(context.transaksi.total(cart)));
        }
        catch(StokTidakCukupException ex) {
            totalValue.setText("Periksa stok keranjang");
            valid=false;
        }
        checkoutButton.setEnabled(valid&&!cart.isEmpty());
        selectionChanged();
    }
    private void selectionChanged() {
        boolean selected=Ui.selected(cartTable)!=null;
        removeButton.setEnabled(selected);
        changeButton.setEnabled(selected);
    }
    private void add() {
        try {
            if(!(bookCombo.getSelectedItem() instanceof BukuJual b))throw new IllegalArgumentException("Pilih buku yang tersedia.");
            int qty=Ui.integer(qtyField.getText());
            if(qty<=0||qty>b.getStok()-cart.getOrDefault(b.getId(),0))throw new IllegalArgumentException("Jumlah harus positif dan tidak melebihi stok.");
            cart.merge(b.getId(),qty,Integer::sum);
            loadCart();
        }
        catch(IllegalArgumentException ex) {
            Ui.error(this,ex);
        }
    }
    private void change() {
        String id=Ui.selected(cartTable);
        if(id==null)return;
        String input=JOptionPane.showInputDialog(this,"Jumlah baru:",cart.get(id));
        if(input==null)return;
        try {
            int n=Ui.integer(input);
            Buku b=context.buku.cari(id);
            if(!(b instanceof BukuJual j)||!j.isActive()||n<=0||n>j.getStok())throw new IllegalArgumentException("Jumlah tidak valid atau stok kurang.");
            cart.put(id,n);
            loadCart();
        }
        catch(IllegalArgumentException ex) {
            Ui.error(this,ex);
        }
    }
    private void checkout() {
        try {
            Pembayaran payment=cashRadio.isSelected()?new PembayaranCash(Ui.amount(cashField.getText())):new PembayaranQris(verifiedCheck.isSelected());
            BigDecimal confirmedTotal=context.transaksi.total(cart);
            payment.prosesPembayaran(confirmedTotal);
            if(!Ui.confirm(this,"Simpan transaksi sebesar "+Ui.money(confirmedTotal)+"?"))return;
            Transaksi t=context.transaksi.checkout(cart,buyerField.getText(),payment,confirmedTotal);
            cart.clear();
            cashField.setText("");
            buyerField.setText("");
            verifiedCheck.setSelected(false);
            refresh();
            new InvoiceDialog(Ui.owner(this),t).setVisible(true);
        }
        catch(IllegalArgumentException|StokTidakCukupException ex) {
            Ui.error(this,ex);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        choose = new javax.swing.JPanel();
        bookLabel = new javax.swing.JLabel();
        bookCombo = new javax.swing.JComboBox<>();
        qtyLabel = new javax.swing.JLabel();
        qtyField = new javax.swing.JTextField();
        addButton = new javax.swing.JButton();
        cartScroll = new javax.swing.JScrollPane();
        cartTable = new javax.swing.JTable();
        cartActions = new javax.swing.JPanel();
        changeButton = new javax.swing.JButton();
        removeButton = new javax.swing.JButton();
        clearButton = new javax.swing.JButton();
        historyButton = new javax.swing.JButton();
        payFields = new javax.swing.JPanel();
        payFieldsLabel0 = new javax.swing.JLabel();
        buyerField = new javax.swing.JTextField();
        payFieldsLabel1 = new javax.swing.JLabel();
        methods = new javax.swing.JPanel();
        cashRadio = new javax.swing.JRadioButton();
        qrisRadio = new javax.swing.JRadioButton();
        payFieldsLabel2 = new javax.swing.JLabel();
        cashField = new javax.swing.JTextField();
        payFieldsLabel3 = new javax.swing.JLabel();
        verifiedCheck = new javax.swing.JCheckBox();
        payFieldsLabel4 = new javax.swing.JLabel();
        totalValue = new javax.swing.JLabel();
        actions = new javax.swing.JPanel();
        checkoutButton = new javax.swing.JButton();
        noteLabel = new javax.swing.JLabel();
        titleLabel.setText("Kasir Penjualan (POS)");
        choose.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        choose.add(bookLabel);
        choose.add(bookCombo);
        choose.add(qtyLabel);
        choose.add(qtyField);
        choose.add(addButton);
        bookLabel.setText("Buku:");
        qtyLabel.setText("Jumlah:");
        addButton.setText("Tambah Item");
        cartScroll.setViewportView(cartTable);
        cartTable.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {}, new String[] {"ID Buku", "Judul", "Harga", "Jumlah", "Subtotal"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        cartActions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        cartActions.add(changeButton);
        cartActions.add(removeButton);
        cartActions.add(clearButton);
        cartActions.add(historyButton);
        changeButton.setText("Ubah jumlah");
        changeButton.setEnabled(false);
        removeButton.setText("Hapus item");
        removeButton.setEnabled(false);
        clearButton.setText("Kosongkan");
        historyButton.setText("Riwayat / Invoice");
        payFields.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        payFields.add(payFieldsLabel0);
        payFields.add(buyerField);
        payFields.add(payFieldsLabel1);
        payFields.add(methods);
        payFields.add(payFieldsLabel2);
        payFields.add(cashField);
        payFields.add(payFieldsLabel3);
        payFields.add(verifiedCheck);
        payFields.add(payFieldsLabel4);
        payFields.add(totalValue);
        payFieldsLabel0.setText("Nama pembeli");
        payFieldsLabel1.setText("Metode pembayaran");
        methods.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        methods.add(cashRadio);
        methods.add(qrisRadio);
        cashRadio.setText("Cash");
        qrisRadio.setText("QRIS manual");
        payFieldsLabel2.setText("Uang tunai (Rp)");
        payFieldsLabel3.setText("Konfirmasi QRIS");
        verifiedCheck.setText("Bukti dan nominal sudah diperiksa");
        payFieldsLabel4.setText("Total");
        totalValue.setText("Rp0");
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(checkoutButton);
        actions.add(noteLabel);
        checkoutButton.setText("Checkout");
        noteLabel.setText("QRIS diproses manual oleh kasir.");
        cashRadio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cashRadioActionPerformed(evt);
            }
        });
        qrisRadio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                qrisRadioActionPerformed(evt);
            }
        });
        addButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addButtonActionPerformed(evt);
            }
        });
        changeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                changeButtonActionPerformed(evt);
            }
        });
        removeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                removeButtonActionPerformed(evt);
            }
        });
        clearButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearButtonActionPerformed(evt);
            }
        });
        historyButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                historyButtonActionPerformed(evt);
            }
        });
        checkoutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                checkoutButtonActionPerformed(evt);
            }
        });
        qtyField.setColumns(4);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(choose, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(cartScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(cartActions, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(payFields, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(choose, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(cartScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(cartActions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(payFields, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
    }// </editor-fold>//GEN-END:initComponents

    private void cashRadioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cashRadioActionPerformed
        paymentMode();
    }//GEN-LAST:event_cashRadioActionPerformed

    private void qrisRadioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_qrisRadioActionPerformed
        paymentMode();
    }//GEN-LAST:event_qrisRadioActionPerformed

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addButtonActionPerformed
        add();
    }//GEN-LAST:event_addButtonActionPerformed

    private void changeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_changeButtonActionPerformed
        change();
    }//GEN-LAST:event_changeButtonActionPerformed

    private void removeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeButtonActionPerformed
        String id=Ui.selected(cartTable);
        if(id!=null) {
            cart.remove(id);
            loadCart();
        }
    }//GEN-LAST:event_removeButtonActionPerformed

    private void clearButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearButtonActionPerformed
        if(!cart.isEmpty()&&Ui.confirm(this,"Kosongkan keranjang?")) {
            cart.clear();
            loadCart();
        }
    }//GEN-LAST:event_clearButtonActionPerformed

    private void historyButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_historyButtonActionPerformed
        new RiwayatDialog(Ui.owner(this),context).setVisible(true);
    }//GEN-LAST:event_historyButtonActionPerformed

    private void checkoutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_checkoutButtonActionPerformed
        checkout();
    }//GEN-LAST:event_checkoutButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JPanel choose;
    private javax.swing.JLabel bookLabel;
    private javax.swing.JComboBox<Object> bookCombo;
    private javax.swing.JLabel qtyLabel;
    private javax.swing.JTextField qtyField;
    private javax.swing.JButton addButton;
    private javax.swing.JScrollPane cartScroll;
    private javax.swing.JTable cartTable;
    private javax.swing.JPanel cartActions;
    private javax.swing.JButton changeButton;
    private javax.swing.JButton removeButton;
    private javax.swing.JButton clearButton;
    private javax.swing.JButton historyButton;
    private javax.swing.JPanel payFields;
    private javax.swing.JLabel payFieldsLabel0;
    private javax.swing.JTextField buyerField;
    private javax.swing.JLabel payFieldsLabel1;
    private javax.swing.JPanel methods;
    private javax.swing.JRadioButton cashRadio;
    private javax.swing.JRadioButton qrisRadio;
    private javax.swing.JLabel payFieldsLabel2;
    private javax.swing.JTextField cashField;
    private javax.swing.JLabel payFieldsLabel3;
    private javax.swing.JCheckBox verifiedCheck;
    private javax.swing.JLabel payFieldsLabel4;
    private javax.swing.JLabel totalValue;
    private javax.swing.JPanel actions;
    private javax.swing.JButton checkoutButton;
    private javax.swing.JLabel noteLabel;
    // End of variables declaration//GEN-END:variables
}
