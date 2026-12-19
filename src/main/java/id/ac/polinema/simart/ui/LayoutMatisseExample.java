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
public class LayoutMatisseExample extends javax.swing.JFrame {
    public LayoutMatisseExample() {
        initComponents();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(380,160);
        setLocationRelativeTo(null);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->new LayoutMatisseExample().setVisible(true));
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        practice = new javax.swing.JPanel();
        practiceLabel0 = new javax.swing.JLabel();
        nameField = new javax.swing.JTextField();
        practiceLabel1 = new javax.swing.JLabel();
        purposeField = new javax.swing.JTextField();
        practice.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        practice.add(practiceLabel0);
        practice.add(nameField);
        practice.add(practiceLabel1);
        practice.add(purposeField);
        practiceLabel0.setText("Nama pengunjung");
        practiceLabel1.setText("Keperluan");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Latihan tata letak - Matisse");
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(practice, javax.swing.GroupLayout.DEFAULT_SIZE, 336, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(practice, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel practice;
    private javax.swing.JLabel practiceLabel0;
    private javax.swing.JTextField nameField;
    private javax.swing.JLabel practiceLabel1;
    private javax.swing.JTextField purposeField;
    // End of variables declaration//GEN-END:variables
}
