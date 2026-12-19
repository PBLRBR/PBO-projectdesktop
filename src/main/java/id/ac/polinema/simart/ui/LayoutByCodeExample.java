package id.ac.polinema.simart.ui;
import javax.swing.*;
import java.awt.*;
public class LayoutByCodeExample extends JFrame {
    public LayoutByCodeExample() {
        super("Latihan tata letak - Kode");
        JPanel panel=new JPanel(new GridLayout(2,2,8,8));
        panel.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        panel.add(new JLabel("Nama pengunjung"));
        panel.add(new JTextField());
        panel.add(new JLabel("Keperluan"));
        panel.add(new JTextField());
        add(panel);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(380,160);
        setLocationRelativeTo(null);
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->new LayoutByCodeExample().setVisible(true));
    }
}
