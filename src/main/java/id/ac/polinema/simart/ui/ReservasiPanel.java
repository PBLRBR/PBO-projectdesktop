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
public class ReservasiPanel extends javax.swing.JPanel implements Refreshable {
    private final AppContext context;
    private DefaultTableModel model;
    public ReservasiPanel() {
        this(new AppContext());
    }
    public ReservasiPanel(AppContext context) {
        this.context=context;
        initComponents();


        model=Ui.table(reservationTable);
        statusCombo.addItem("Semua");
        for(StatusReservasi s:StatusReservasi.values())statusCombo.addItem(s);
        reservationTable.getSelectionModel().addListSelectionListener(e->selectionChanged());
        refresh();
    }
    public void refresh() {
        model.setRowCount(0);
        Object filter=statusCombo.getSelectedItem();
        for(Reservasi r:context.reservasi.semua()) {
            if(filter instanceof StatusReservasi s&&r.getStatus()!=s)continue;
            model.addRow(new Object[] {
                r.getId(),r.getAcara(),r.getPemohon(),r.getRuangan().nama(),r.getTanggal(),r.getMulai(),r.getSelesai(),r.getStatus()
            });
        }
        selectionChanged();
    }
    private void selectionChanged() {
        String id=Ui.selected(reservationTable);
        detailButton.setEnabled(id!=null);
        boolean pending=id!=null&&context.reservasi.cari(id).getStatus()==StatusReservasi.MENUNGGU;
        approveButton.setEnabled(pending);
        rejectButton.setEnabled(pending);
    }
    private void detail() {
        String id=Ui.selected(reservationTable);
        if(id==null)return;
        Reservasi r=context.reservasi.cari(id);
        JOptionPane.showMessageDialog(this,"Kode: "+r.getId()+"\nAcara: "+r.getAcara()+"\nPemohon: "+r.getPemohon()+"\nHP: "+r.getKontak()+"\nRuangan: "+r.getRuangan().nama()+"\nTanggal: "+r.getTanggal()+"\nJam: "+r.getMulai()+" - "+r.getSelesai()+"\nStatus: "+r.getStatus()+"\nAlasan: "+r.getAlasan(),"Detail reservasi",JOptionPane.INFORMATION_MESSAGE);
    }
    private void approve() {
        String id=Ui.selected(reservationTable);
        if(id==null||!Ui.confirm(this,"Setujui pengajuan? Pengajuan menunggu yang bentrok akan ditolak otomatis."))return;
        try {
            context.reservasi.setujui(id);
            refresh();
        }
        catch(IllegalArgumentException|IllegalStateException|JadwalBentrokException ex) {
            Ui.error(this,ex);
        }
    }
    private void reject() {
        String id=Ui.selected(reservationTable);
        if(id==null)return;
        String reason=JOptionPane.showInputDialog(this,"Alasan penolakan:");
        if(reason==null)return;
        try {
            context.reservasi.tolak(id,reason);
            refresh();
        }
        catch(IllegalArgumentException|IllegalStateException ex) {
            Ui.error(this,ex);
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        filters = new javax.swing.JPanel();
        statusLabel = new javax.swing.JLabel();
        statusCombo = new javax.swing.JComboBox<>();
        filterButton = new javax.swing.JButton();
        roomsButton = new javax.swing.JButton();
        reservationScroll = new javax.swing.JScrollPane();
        reservationTable = new javax.swing.JTable();
        actions = new javax.swing.JPanel();
        addButton = new javax.swing.JButton();
        detailButton = new javax.swing.JButton();
        approveButton = new javax.swing.JButton();
        rejectButton = new javax.swing.JButton();
        refreshButton = new javax.swing.JButton();
        titleLabel.setText("Reservasi Ruangan");
        filters.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        filters.add(statusLabel);
        filters.add(statusCombo);
        filters.add(filterButton);
        filters.add(roomsButton);
        statusLabel.setText("Status:");
        filterButton.setText("Terapkan");
        roomsButton.setText("Daftar ruangan");
        reservationScroll.setViewportView(reservationTable);
        reservationTable.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {}, new String[] {"ID", "Acara", "Pemohon", "Ruangan", "Tanggal", "Mulai", "Selesai", "Status"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(addButton);
        actions.add(detailButton);
        actions.add(approveButton);
        actions.add(rejectButton);
        actions.add(refreshButton);
        addButton.setText("Tambah Pengajuan");
        detailButton.setText("Detail");
        detailButton.setEnabled(false);
        approveButton.setText("Setujui");
        approveButton.setEnabled(false);
        rejectButton.setText("Tolak");
        rejectButton.setEnabled(false);
        refreshButton.setText("Muat ulang");
        filterButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                filterButtonActionPerformed(evt);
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
        approveButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                approveButtonActionPerformed(evt);
            }
        });
        rejectButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rejectButtonActionPerformed(evt);
            }
        });
        roomsButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                roomsButtonActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(filters, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(reservationScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 846, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(filters, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(reservationScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
    }// </editor-fold>//GEN-END:initComponents

    private void filterButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_filterButtonActionPerformed
        refresh();
    }//GEN-LAST:event_filterButtonActionPerformed

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshButtonActionPerformed
        refresh();
    }//GEN-LAST:event_refreshButtonActionPerformed

    private void addButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addButtonActionPerformed
        new ReservasiDialog(Ui.owner(this),context).setVisible(true);
        refresh();
    }//GEN-LAST:event_addButtonActionPerformed

    private void detailButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_detailButtonActionPerformed
        detail();
    }//GEN-LAST:event_detailButtonActionPerformed

    private void approveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_approveButtonActionPerformed
        approve();
    }//GEN-LAST:event_approveButtonActionPerformed

    private void rejectButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rejectButtonActionPerformed
        reject();
    }//GEN-LAST:event_rejectButtonActionPerformed

    private void roomsButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_roomsButtonActionPerformed
        StringBuilder daftar = new StringBuilder();
        for (Ruangan r : context.reservasi.ruangan()) {
            if (daftar.length() > 0) {
                daftar.append("\n");
            }
            daftar.append(r.toString());
        }
        JOptionPane.showMessageDialog(this, daftar.toString(),
                "Daftar Ruangan", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_roomsButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JPanel filters;
    private javax.swing.JLabel statusLabel;
    private javax.swing.JComboBox<Object> statusCombo;
    private javax.swing.JButton filterButton;
    private javax.swing.JButton roomsButton;
    private javax.swing.JScrollPane reservationScroll;
    private javax.swing.JTable reservationTable;
    private javax.swing.JPanel actions;
    private javax.swing.JButton addButton;
    private javax.swing.JButton detailButton;
    private javax.swing.JButton approveButton;
    private javax.swing.JButton rejectButton;
    private javax.swing.JButton refreshButton;
    // End of variables declaration//GEN-END:variables
}
