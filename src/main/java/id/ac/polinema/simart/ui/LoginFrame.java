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
public class LoginFrame extends javax.swing.JFrame {
    private final AppContext context;
    public LoginFrame() {
        this(new AppContext());
    }
    public LoginFrame(AppContext context) {
        this.context=context;
        initComponents();

        demoLabel.setText(context.persistent?"PostgreSQL lokal":"Mode demo: admin / admin123");
        usernameField.setToolTipText("Masukkan username");
        passwordField.setEchoChar('*');
        loginButton.setMnemonic('M');
        getRootPane().setDefaultButton(loginButton);
        setSize(460,300);
        setResizable(false);
        setLocationRelativeTo(null);
    }
    private void login() {
        try {
            Admin admin=context.auth.login(usernameField.getText(),passwordField.getPassword());
            new DashboardFrame(context,admin).setVisible(true);
            dispose();
        }
        catch(IllegalArgumentException ex) {
            Ui.error(this,ex);
            passwordField.setText("");
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        titleLabel = new javax.swing.JLabel();
        hintLabel = new javax.swing.JLabel();
        loginFields = new javax.swing.JPanel();
        loginFieldsLabel0 = new javax.swing.JLabel();
        usernameField = new javax.swing.JTextField();
        loginFieldsLabel1 = new javax.swing.JLabel();
        passwordField = new javax.swing.JPasswordField();
        demoLabel = new javax.swing.JLabel();
        actions = new javax.swing.JPanel();
        loginButton = new javax.swing.JButton();
        titleLabel.setText("SIMART Desktop");
        hintLabel.setText("Rumah Budaya Ratna | Masuk sebagai administrator");
        loginFields.setLayout(new java.awt.GridLayout(0, 2, 8, 8));
        loginFields.add(loginFieldsLabel0);
        loginFields.add(usernameField);
        loginFields.add(loginFieldsLabel1);
        loginFields.add(passwordField);
        loginFieldsLabel0.setText("Username");
        loginFieldsLabel1.setText("Password");
        demoLabel.setText("Akun demo: admin / admin123");
        actions.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 5));
        actions.add(loginButton);
        loginButton.setText("Masuk");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIMART Desktop - Login");
        loginButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                loginButtonActionPerformed(evt);
            }
        });
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING).addComponent(titleLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 406, Short.MAX_VALUE).addComponent(hintLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 406, Short.MAX_VALUE).addComponent(loginFields, javax.swing.GroupLayout.DEFAULT_SIZE, 406, Short.MAX_VALUE).addComponent(demoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 406, Short.MAX_VALUE).addComponent(actions, javax.swing.GroupLayout.DEFAULT_SIZE, 406, Short.MAX_VALUE)).addContainerGap());
        layout.setVerticalGroup(layout.createSequentialGroup().addContainerGap().addComponent(titleLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(hintLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(loginFields, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(demoLabel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED).addComponent(actions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE).addContainerGap());
        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void loginButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_loginButtonActionPerformed
        login();
    }//GEN-LAST:event_loginButtonActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel titleLabel;
    private javax.swing.JLabel hintLabel;
    private javax.swing.JPanel loginFields;
    private javax.swing.JLabel loginFieldsLabel0;
    private javax.swing.JTextField usernameField;
    private javax.swing.JLabel loginFieldsLabel1;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JLabel demoLabel;
    private javax.swing.JPanel actions;
    private javax.swing.JButton loginButton;
    // End of variables declaration//GEN-END:variables
}
