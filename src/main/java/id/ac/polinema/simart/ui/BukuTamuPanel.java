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
public class BukuTamuPanel extends javax.swing.JPanel implements Refreshable {
    private final AppContext context;
    private DefaultTableModel model;
    public BukuTamuPanel() {
        this(new AppContext());
    }
    public BukuTamuPanel(AppContext context) {
        this.context=context;
        initComponents();


        model=Ui.table(visitTable);
        for(String s:new String[] {
            "Semua","Member","Nonmember"
        })typeCombo.addItem(s);
        visitTable.getSelectionModel().addListSelectionListener(e->detailButton.setEnabled(Ui.selected(visitTable)!=null));
        refresh();
    }
    public void refresh() {
        model.setRowCount(0);
        for(Kunjungan k:context.kunjungan.semua()) {
            Pengunjung p=k.pengunjung();
            if(!"Semua".equals(typeCombo.getSelectedItem())&&!p.getJenis().equals(typeCombo.getSelectedItem()))continue;
            if(todayCheck.isSelected()&&!k.waktu().toLocalDate().equals(LocalDate.now()))continue;
            model.addRow(new Object[] {
                k.id(),p.getNama(),p.getNoHp(),p.getJenis(),k.waktu().toLocalDate(),k.waktu().toLocalTime().withNano(0),k.keperluan()
            });
        }
        detailButton.setEnabled(false);
    }
    private void detail() {
        String id=Ui.selected(visitTable);
        if(id==null)return;
        for (Kunjungan k : context.kunjungan.semua()) {
            if (k.id().equals(id)) {
                Pengunjung p = k.pengunjung();
                String pesan = p.getNama() + "\n" + p.getNoHp() + "\n"
                        + p.getJenis() + "\n" + k.waktu().withNano(0)
                        + "\nKeperluan: " + k.keperluan();
                JOptionPane.showMessageDialog(this, pesan,
                        "Detail kunjungan", JOptionPane.INFORMATION_MESSAGE);
                break;
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        filters = new javax.swing.JPanel();
        typeLabel = new javax.swing.JLabel();
        typeCombo = new javax.swing.JComboBox<>();
        todayCheck = new javax.swing.JCheckBox();
        filterButton = new javax.swing.JButton();
        visitScroll = new javax.swing.JScrollPane();
        visitTable = new javax.swing.JTable();
        actions = new javax.swing.JPanel();
        addButton = new javax.swing.JButton();
        detailButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        titleLabel.setText("Buku Tamu");
        filters.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        filters.add(typeLabel);
        filters.add(typeCombo);
        filters.add(todayCheck);
        filters.add(filterButton);
        typeLabel.setText("Jenis:");
        todayCheck.setText("Hari ini");
        filterButton.setText("Terapkan");
        visitScroll.setViewportView(visitTable);
        visitTable.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {}, new String[] {"ID", "Nama", "Nomor HP", "Jenis", "Tanggal", "Jam", "Keperluan"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(addButton);
        actions.add(detailButton);
        actions.add(refreshButton);
        addButton.setText("Catat Kunjungan");
        detailButton.setText("Detail");
        detailButton.setEnabled(false);
        refreshButton.setText("Muat ulang");
        filterButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                filterButtonActionPerformed(evt);
            }
        });
        todayCheck.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                todayCheckActionPerformed(evt);
            }
        });
        refreshButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshButtonActionPerformed(evt);
            }
        });
        addButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addButtonActionPerformed(evt);
            }
        });
        detailButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                detailButtonActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(filters, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(visitScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(filters, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(visitScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
    }// </editor-fold>//GEN-END:initComponents

    private void filterButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_filterButtonActionPerformed
        refresh();
    }//GEN-LAST:event_filterButtonActionPerformed

    private void todayCheckActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_todayCheckActionPerformed
        refresh();
    }//GEN-LAST:event_todayCheckActionPerformed

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshButtonActionPerformed
        refresh();
    }//GEN-LAST:event_refreshButtonActionPerformed

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addButtonActionPerformed
        new KunjunganDialog(Ui.owner(this),context).setVisible(true);
        refresh();
    }//GEN-LAST:event_addButtonActionPerformed

    private void detailButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_detailButtonActionPerformed
        detail();
    }//GEN-LAST:event_detailButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JPanel filters;
    private javax.swing.JLabel typeLabel;
    private javax.swing.JComboBox<Object> typeCombo;
    private javax.swing.JCheckBox todayCheck;
    private javax.swing.JButton filterButton;
    private javax.swing.JScrollPane visitScroll;
    private javax.swing.JTable visitTable;
    private javax.swing.JPanel actions;
    private javax.swing.JButton addButton;
    private javax.swing.JButton detailButton;
    private javax.swing.JButton refreshButton;
    // End of variables declaration//GEN-END:variables
}
