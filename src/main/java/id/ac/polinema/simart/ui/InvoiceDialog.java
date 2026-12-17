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
public class InvoiceDialog extends javax.swing.JDialog {
    public InvoiceDialog() {
        this(null,null);
    }
    public InvoiceDialog(Frame parent,Transaksi transaksi) {
        super(parent,true);
        initComponents();

        invoiceText.setFont(new Font(Font.MONOSPACED,Font.PLAIN,invoiceText.getFont().getSize()));
        if(transaksi!=null)invoiceText.setText(format(transaksi));
        invoiceText.setCaretPosition(0);
        setSize(500,500);
        setLocationRelativeTo(parent);
    }
    private String format(Transaksi t) {
        StringBuilder b=new StringBuilder("RUMAH BUDAYA RATNA\nSIMART DESKTOP\n\nInvoice: "+t.getId()+"\nWaktu: "+t.getWaktu().withNano(0)+"\nPembeli: "+t.getPembeli()+"\nMetode: "+t.getMetode()+"\n\n");
        for(DetailTransaksi d:t.getDetail())b.append(d.judul()).append("\n  ").append(d.jumlah()).append(" x ").append(Ui.money(d.harga())).append(" = ").append(Ui.money(d.getSubtotal())).append('\n');
        return b.append("\nTOTAL: ").append(Ui.money(t.getTotal())).append("\nKembalian: ").append(Ui.money(t.getKembalian())).append("\n\nTerima kasih.").toString();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        invoiceScroll = new javax.swing.JScrollPane();
        invoiceText = new javax.swing.JTextArea();
        actions = new javax.swing.JPanel();
        closeButton = new javax.swing.JButton();
        titleLabel.setText("Invoice Penjualan");
        invoiceScroll.setViewportView(invoiceText);
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(closeButton);
        closeButton.setText("Tutup");
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Invoice SIMART");
        closeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                closeButtonActionPerformed(evt);
            }
        });
        invoiceText.setEditable(false);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 446, Short.MAX_VALUE).addComponent(invoiceScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 446, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 446, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(invoiceScroll, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void closeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_closeButtonActionPerformed
        dispose();
    }//GEN-LAST:event_closeButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JScrollPane invoiceScroll;
    private javax.swing.JTextArea invoiceText;
    private javax.swing.JPanel actions;
    private javax.swing.JButton closeButton;
    // End of variables declaration//GEN-END:variables
}
