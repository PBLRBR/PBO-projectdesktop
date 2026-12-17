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
public class RiwayatDialog extends javax.swing.JDialog {
    private final AppContext context;
    public RiwayatDialog() {
        this(null,new AppContext());
    }
    public RiwayatDialog(Frame parent,AppContext context) {
        super(parent,true);
        this.context=context;
        initComponents();

        DefaultTableModel model=Ui.table(historyTable);
        for(Transaksi t:context.transaksi.semua())model.addRow(new Object[] {
            t.getId(),t.getWaktu().withNano(0),t.getPembeli(),t.getMetode(),Ui.money(t.getTotal())
        });
        historyTable.getSelectionModel().addListSelectionListener(e->detailButton.setEnabled(Ui.selected(historyTable)!=null));
        setSize(760,430);
        setLocationRelativeTo(parent);
    }
    private void detail() {
        String id=Ui.selected(historyTable);
        if(id==null)return;
        for (Transaksi t : context.transaksi.semua()) {
            if (t.getId().equals(id)) {
                new InvoiceDialog((Frame) getOwner(), t).setVisible(true);
                break;
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        historyScroll = new javax.swing.JScrollPane();
        historyTable = new javax.swing.JTable();
        actions = new javax.swing.JPanel();
        detailButton = new javax.swing.JButton();
        closeButton = new javax.swing.JButton();
        titleLabel.setText("Riwayat Transaksi");
        historyScroll.setViewportView(historyTable);
        historyTable.setModel(new javax.swing.table.DefaultTableModel(new Object[][] {}, new String[] {"Invoice", "Waktu", "Pembeli", "Metode", "Total"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        });
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(detailButton);
        actions.add(closeButton);
        detailButton.setText("Lihat invoice");
        detailButton.setEnabled(false);
        closeButton.setText("Tutup");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Riwayat Penjualan");
        detailButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                detailButtonActionPerformed(evt);
            }
        });
        closeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                closeButtonActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 716, Short.MAX_VALUE).addComponent(historyScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 716, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 716, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(historyScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void detailButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_detailButtonActionPerformed
        detail();
    }//GEN-LAST:event_detailButtonActionPerformed

    private void closeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_closeButtonActionPerformed
        dispose();
    }//GEN-LAST:event_closeButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JScrollPane historyScroll;
    private javax.swing.JTable historyTable;
    private javax.swing.JPanel actions;
    private javax.swing.JButton detailButton;
    private javax.swing.JButton closeButton;
    // End of variables declaration//GEN-END:variables
}
