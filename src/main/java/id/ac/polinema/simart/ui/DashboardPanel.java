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
public class DashboardPanel extends javax.swing.JPanel implements Refreshable {
    private final AppContext context;
    private DefaultTableModel model;
    public DashboardPanel() {
        this(new AppContext());
    }
    public DashboardPanel(AppContext context) {
        this.context=context;
        initComponents();


        model=Ui.table(historyTable);
        refresh();
    }
    public void refresh() {
        booksValue.setText(String.valueOf(context.dashboard.totalBuku()));
        incomeValue.setText(Ui.money(context.dashboard.pendapatan()));
        visitsValue.setText(String.valueOf(context.dashboard.totalKunjungan()));
        reservationValue.setText(String.valueOf(context.dashboard.menunggu()));
        model.setRowCount(0);
        var all=context.transaksi.semua();
        for(int i=all.size()-1; i>=Math.max(0,all.size()-10); i--) {
            Transaksi t=all.get(i);
            model.addRow(new Object[] {
                t.getId(),t.getPembeli(),t.getMetode(),Ui.money(t.getTotal())
            });
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        subtitle = new javax.swing.JLabel();
        stats = new javax.swing.JPanel();
        booksLabel = new javax.swing.JLabel();
        incomeLabel = new javax.swing.JLabel();
        visitsLabel = new javax.swing.JLabel();
        reservationLabel = new javax.swing.JLabel();
        booksValue = new javax.swing.JLabel();
        incomeValue = new javax.swing.JLabel();
        visitsValue = new javax.swing.JLabel();
        reservationValue = new javax.swing.JLabel();
        historyTitle = new javax.swing.JLabel();
        historyScroll = new javax.swing.JScrollPane();
        historyTable = new javax.swing.JTable();
        actions = new javax.swing.JPanel();
        refreshButton = new javax.swing.JButton();
        titleLabel.setText("Dashboard Operasional");
        subtitle.setText("Ringkasan data selama aplikasi berjalan");
        stats.setLayout(new java.awt.GridLayout(0, 4, 8, 8));
        stats.add(booksLabel);
        stats.add(incomeLabel);
        stats.add(visitsLabel);
        stats.add(reservationLabel);
        stats.add(booksValue);
        stats.add(incomeValue);
        stats.add(visitsValue);
        stats.add(reservationValue);
        booksLabel.setText("Buku aktif");
        incomeLabel.setText("Pendapatan");
        visitsLabel.setText("Kunjungan");
        reservationLabel.setText("Reservasi menunggu");
        booksValue.setText("0");
        incomeValue.setText("Rp0");
        visitsValue.setText("0");
        reservationValue.setText("0");
        historyTitle.setText("Transaksi terbaru");
        historyScroll.setViewportView(historyTable);
        historyTable.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {}, new String[] {"Invoice", "Pembeli", "Metode", "Total"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(refreshButton);
        refreshButton.setText("Muat ulang");
        refreshButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshButtonActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 806, Short.MAX_VALUE).addComponent(subtitle, javax.swing.GroupLayout.DEFAULT_SIZE, 806, Short.MAX_VALUE).addComponent(stats, javax.swing.GroupLayout.DEFAULT_SIZE, 806, Short.MAX_VALUE).addComponent(historyTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 806, Short.MAX_VALUE).addComponent(historyScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 806, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 806, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(subtitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(stats, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(historyTitle, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(historyScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
    }// </editor-fold>//GEN-END:initComponents

    private void refreshButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshButtonActionPerformed
        refresh();
    }//GEN-LAST:event_refreshButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel subtitle;
    private javax.swing.JPanel stats;
    private javax.swing.JLabel booksLabel;
    private javax.swing.JLabel incomeLabel;
    private javax.swing.JLabel visitsLabel;
    private javax.swing.JLabel reservationLabel;
    private javax.swing.JLabel booksValue;
    private javax.swing.JLabel incomeValue;
    private javax.swing.JLabel visitsValue;
    private javax.swing.JLabel reservationValue;
    private javax.swing.JLabel historyTitle;
    private javax.swing.JScrollPane historyScroll;
    private javax.swing.JTable historyTable;
    private javax.swing.JPanel actions;
    private javax.swing.JButton refreshButton;
    // End of variables declaration//GEN-END:variables
}
