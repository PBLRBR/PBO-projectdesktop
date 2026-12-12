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
public class BukuPanel extends javax.swing.JPanel implements Refreshable {
    private final AppContext context;
    private DefaultTableModel model;
    public BukuPanel() {
        this(new AppContext());
    }
    public BukuPanel(AppContext context) {
        this.context=context;
        initComponents();


        model=Ui.table(bookTable);
        bookTable.getSelectionModel().addListSelectionListener(e->selectionChanged());
        refresh();
    }
    public void refresh() {
        Object selected=categoryCombo.getSelectedItem();
        categoryCombo.removeAllItems();
        categoryCombo.addItem("Semua kategori");
        for(Kategori k:context.buku.kategori())categoryCombo.addItem(k);
        if(selected!=null)categoryCombo.setSelectedItem(selected);
        loadRows();
    }
    private void loadRows() {
        model.setRowCount(0);
        Kategori k=categoryCombo.getSelectedItem() instanceof Kategori cat?cat:null;
        for(Buku b:context.buku.cariBuku(searchField.getText(),k,inactiveCheck.isSelected())) {
            String harga="-",stok="-";
            if(b instanceof BukuJual j) {
                harga=Ui.money(j.getHarga());
                stok=String.valueOf(j.getStok());
            }
            model.addRow(new Object[] {
                b.getId(),b.getJudul(),b.getPenulis(),b.getKategori().nama(),b.getJenisBuku(),harga,stok,b.isActive()?"Ya":"Tidak"
            });
        }
        selectionChanged();
    }
    private void selectionChanged() {
        boolean selected=Ui.selected(bookTable)!=null;
        editButton.setEnabled(selected);
        toggleButton.setEnabled(selected);
    }
    private void dialog(Buku b) {
        new BukuDialog(Ui.owner(this),context,b).setVisible(true);
        refresh();
    }
    private void toggle() {
        String id=Ui.selected(bookTable);
        if(id==null)return;
        Buku b=context.buku.cari(id);
        if(Ui.confirm(this,(b.isActive()?"Nonaktifkan ":"Pulihkan ")+b.getJudul()+"?")) {
            context.buku.ubahAktif(id,!b.isActive());
            loadRows();
        }
    }
    private void category() {
        String n=JOptionPane.showInputDialog(this,"Nama kategori baru:");
        if(n==null)return;
        try {
            context.buku.tambahKategori(n);
            refresh();
        }
        catch(IllegalArgumentException ex) {
            Ui.error(this,ex);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        filters = new javax.swing.JPanel();
        findLabel = new javax.swing.JLabel();
        searchField = new javax.swing.JTextField();
        categoryLabel = new javax.swing.JLabel();
        categoryCombo = new javax.swing.JComboBox<>();
        inactiveCheck = new javax.swing.JCheckBox();
        filterButton = new javax.swing.JButton();
        bookScroll = new javax.swing.JScrollPane();
        bookTable = new javax.swing.JTable();
        actions = new javax.swing.JPanel();
        addButton = new javax.swing.JButton();
        editButton = new javax.swing.JButton();
        toggleButton = new javax.swing.JButton();
        categoryButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        titleLabel.setText("Master Buku");
        filters.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        filters.add(findLabel);
        filters.add(searchField);
        filters.add(categoryLabel);
        filters.add(categoryCombo);
        filters.add(inactiveCheck);
        filters.add(filterButton);
        findLabel.setText("Cari:");
        categoryLabel.setText("Kategori:");
        inactiveCheck.setText("Sertakan nonaktif");
        filterButton.setText("Cari");
        bookScroll.setViewportView(bookTable);
        bookTable.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {}, new String[] {"ID", "Judul", "Penulis", "Kategori", "Jenis", "Harga", "Stok", "Aktif"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(addButton);
        actions.add(editButton);
        actions.add(toggleButton);
        actions.add(categoryButton);
        actions.add(refreshButton);
        addButton.setText("Tambah Buku");
        editButton.setText("Edit");
        editButton.setEnabled(false);
        toggleButton.setText("Nonaktifkan / Pulihkan");
        toggleButton.setEnabled(false);
        categoryButton.setText("Tambah Kategori");
        refreshButton.setText("Muat ulang");
        filterButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                filterButtonActionPerformed(evt);
            }
        });
        searchField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchFieldActionPerformed(evt);
            }
        });
        inactiveCheck.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                inactiveCheckActionPerformed(evt);
            }
        });
        addButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addButtonActionPerformed(evt);
            }
        });
        editButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                editButtonActionPerformed(evt);
            }
        });
        toggleButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                toggleButtonActionPerformed(evt);
            }
        });
        categoryButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                categoryButtonActionPerformed(evt);
            }
        });
        refreshButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshButtonActionPerformed(evt);
            }
        });
        searchField.setColumns(14);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(filters, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(bookScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(filters, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(bookScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
    }// </editor-fold>//GEN-END:initComponents

    private void filterButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_filterButtonActionPerformed
        loadRows();
    }//GEN-LAST:event_filterButtonActionPerformed

    private void searchFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchFieldActionPerformed
        loadRows();
    }//GEN-LAST:event_searchFieldActionPerformed

    private void inactiveCheckActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_inactiveCheckActionPerformed
        loadRows();
    }//GEN-LAST:event_inactiveCheckActionPerformed

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addButtonActionPerformed
        dialog(null);
    }//GEN-LAST:event_addButtonActionPerformed

    private void editButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_editButtonActionPerformed
        String id=Ui.selected(bookTable);
        if(id!=null)dialog(context.buku.cari(id));
    }//GEN-LAST:event_editButtonActionPerformed

    private void toggleButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toggleButtonActionPerformed
        toggle();
    }//GEN-LAST:event_toggleButtonActionPerformed

    private void categoryButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_categoryButtonActionPerformed
        category();
    }//GEN-LAST:event_categoryButtonActionPerformed

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshButtonActionPerformed
        refresh();
    }//GEN-LAST:event_refreshButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JPanel filters;
    private javax.swing.JLabel findLabel;
    private javax.swing.JTextField searchField;
    private javax.swing.JLabel categoryLabel;
    private javax.swing.JComboBox<Object> categoryCombo;
    private javax.swing.JCheckBox inactiveCheck;
    private javax.swing.JButton filterButton;
    private javax.swing.JScrollPane bookScroll;
    private javax.swing.JTable bookTable;
    private javax.swing.JPanel actions;
    private javax.swing.JButton addButton;
    private javax.swing.JButton editButton;
    private javax.swing.JButton toggleButton;
    private javax.swing.JButton categoryButton;
    private javax.swing.JButton refreshButton;
    // End of variables declaration//GEN-END:variables
}
