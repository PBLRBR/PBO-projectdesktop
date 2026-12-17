package id.ac.polinema.simart.ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
public final class Ui {
    private Ui() {
    }
    public static DefaultTableModel table(JTable t) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        return m;
    }
    public static String selected(JTable t) {
        int row=t.getSelectedRow();
        return row<0?null:String.valueOf(t.getModel().getValueAt(t.convertRowIndexToModel(row),0));
    }
    public static void error(Component p,Exception e) {
        JOptionPane.showMessageDialog(p,e.getMessage()==null?"Input tidak valid.":e.getMessage(),"Perhatian",JOptionPane.ERROR_MESSAGE);
    }
    public static boolean confirm(Component p,String msg) {
        return JOptionPane.showConfirmDialog(p,msg,"Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
    }
    public static String money(BigDecimal v) {
        return NumberFormat.getCurrencyInstance(new Locale("id","ID")).format(v);
    }
    public static BigDecimal amount(String s) {
        try {
            BigDecimal v=new BigDecimal(s.trim());
            if(v.signum()<0||v.scale()>2||v.compareTo(new BigDecimal("999999999999"))>0)throw new NumberFormatException();
            return v;
        }
        catch(NumberFormatException e) {
            throw new IllegalArgumentException("Masukkan nominal angka nonnegatif tanpa pemisah ribuan.");
        }
    }
    public static int integer(String s) {
        try {
            return Integer.parseInt(s.trim());
        }
        catch(NumberFormatException e) {
            throw new IllegalArgumentException("Jumlah harus bilangan bulat.");
        }
    }
    public static JFrame owner(Component c) {
        return (JFrame)SwingUtilities.getWindowAncestor(c);
    }
}
