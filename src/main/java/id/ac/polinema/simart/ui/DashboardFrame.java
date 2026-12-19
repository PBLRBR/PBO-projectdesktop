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
public class DashboardFrame extends javax.swing.JFrame {
    private final AppContext context;
    private DashboardPanel dashboard;
    private BukuPanel books;
    private KasirPanel pos;
    private ReservasiPanel reservations;
    private BukuTamuPanel visits;
    public DashboardFrame() {
        this(new AppContext(),new Admin("Administrator","admin"));
    }
    public DashboardFrame(AppContext context,Admin admin) {
        this.context=context;
        initComponents();
        adminLabel.setText(admin.nama());
        setTitle(getTitle()+(context.persistent?" [PostgreSQL lokal]":" [Demo memori]"));


        content.setLayout(new BorderLayout());
        dashboard=new DashboardPanel(context);
        books=new BukuPanel(context);
        pos=new KasirPanel(context);
        reservations=new ReservasiPanel(context);
        visits=new BukuTamuPanel(context);
        setSize(1120,720);
        setMinimumSize(new Dimension(980,650));
        setLocationRelativeTo(null);
        openPage("dashboard");
    }
    private void showPage(JPanel page) {
        content.removeAll();
        content.add(page,BorderLayout.CENTER);
        if(page instanceof Refreshable r)r.refresh();
        content.revalidate();
        content.repaint();
    }
    public void openPage(String key) {
        try { switch(key) {
            case "buku"->showPage(books);
            case "pos"->showPage(pos);
            case "reservasi"->showPage(reservations);
            case "kunjungan"->showPage(visits);
            default->showPage(dashboard);
        } } catch(IllegalArgumentException ex){Ui.error(this,ex);}
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        sidebar = new javax.swing.JPanel();
        brand = new javax.swing.JLabel();
        adminLabel = new javax.swing.JLabel();
        homeButton = new javax.swing.JButton();
        bookButton = new javax.swing.JButton();
        posButton = new javax.swing.JButton();
        reservationButton = new javax.swing.JButton();
        visitButton = new javax.swing.JButton();
        logoutButton = new javax.swing.JButton();
        content = new javax.swing.JPanel();
        sidebar.setLayout(new java.awt.GridLayout(0, 1, 8, 8));
        sidebar.add(brand);
        sidebar.add(adminLabel);
        sidebar.add(homeButton);
        sidebar.add(bookButton);
        sidebar.add(posButton);
        sidebar.add(reservationButton);
        sidebar.add(visitButton);
        sidebar.add(logoutButton);
        brand.setText("SIMART");
        adminLabel.setText("Administrator");
        homeButton.setText("Dashboard");
        bookButton.setText("Master Buku");
        posButton.setText("Kasir Penjualan");
        reservationButton.setText("Reservasi");
        visitButton.setText("Buku Tamu");
        logoutButton.setText("Keluar");
        content.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIMART Desktop - Rumah Budaya Ratna");
        homeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                homeButtonActionPerformed(evt);
            }
        });
        bookButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                bookButtonActionPerformed(evt);
            }
        });
        posButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                posButtonActionPerformed(evt);
            }
        });
        reservationButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                reservationButtonActionPerformed(evt);
            }
        });
        visitButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                visitButtonActionPerformed(evt);
            }
        });
        logoutButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                logoutButtonActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addComponent(sidebar, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(content, javax.swing.GroupLayout.DEFAULT_SIZE, 880, Short.MAX_VALUE).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(sidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addComponent(content, javax.swing.GroupLayout.DEFAULT_SIZE, 636, Short.MAX_VALUE)).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void homeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_homeButtonActionPerformed
        openPage("dashboard");
    }//GEN-LAST:event_homeButtonActionPerformed

    private void bookButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_bookButtonActionPerformed
        openPage("buku");
    }//GEN-LAST:event_bookButtonActionPerformed

    private void posButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_posButtonActionPerformed
        openPage("pos");
    }//GEN-LAST:event_posButtonActionPerformed

    private void reservationButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_reservationButtonActionPerformed
        openPage("reservasi");
    }//GEN-LAST:event_reservationButtonActionPerformed

    private void visitButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_visitButtonActionPerformed
        openPage("kunjungan");
    }//GEN-LAST:event_visitButtonActionPerformed

    private void logoutButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_logoutButtonActionPerformed
        if(Ui.confirm(this,"Keluar dari akun admin?")) {
            context.auth.logout();
            new LoginFrame(context).setVisible(true);
            dispose();
        }
    }//GEN-LAST:event_logoutButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel sidebar;
    private javax.swing.JLabel brand;
    private javax.swing.JLabel adminLabel;
    private javax.swing.JButton homeButton;
    private javax.swing.JButton bookButton;
    private javax.swing.JButton posButton;
    private javax.swing.JButton reservationButton;
    private javax.swing.JButton visitButton;
    private javax.swing.JButton logoutButton;
    private javax.swing.JPanel content;
    // End of variables declaration//GEN-END:variables
}
