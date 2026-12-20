package id.ac.polinema.simart;

import id.ac.polinema.simart.ui.*;
import id.ac.polinema.simart.model.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Runs real Swing windows and checks navigation and model binding. */
public class GuiSmokeTest {
    static Object field(Object owner, String name) throws Exception {
        Field f=owner.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(owner);
    }
    static void check(boolean result,String message){if(!result)throw new AssertionError(message);System.out.println("PASS: "+message);}
    static void capture(Window w,String name)throws Exception{
        if(System.getProperty("screenshots")==null)return;
        boolean temporary=!w.isShowing();
        if(temporary && w instanceof JDialog d){d.setModal(false);d.setVisible(true);}
        w.validate();
        File dir=new File(System.getProperty("screenshots"));dir.mkdirs();
        BufferedImage image=new BufferedImage(w.getWidth(),w.getHeight(),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();w.paintAll(g);g.dispose();ImageIO.write(image,"png",new File(dir,name+".png"));
        if(temporary && w instanceof JDialog d){d.setVisible(false);d.setModal(true);}
    }
    public static void main(String[] args)throws Exception{
        final Throwable[] failure=new Throwable[1];
        SwingUtilities.invokeAndWait(()->{try{
            AppContext c=new AppContext();LoginFrame login=new LoginFrame(c);login.setVisible(true);capture(login,"01-login");
            ((JTextField)field(login,"usernameField")).setText("admin");((JPasswordField)field(login,"passwordField")).setText("admin123");((JButton)field(login,"loginButton")).doClick();
            DashboardFrame frame=null;for(Window w:Window.getWindows())if(w instanceof DashboardFrame f&&f.isVisible())frame=f;
            check(frame!=null&&!login.isDisplayable(),"Login membuka dashboard");capture(frame,"02-dashboard");
            frame.openPage("buku");BukuPanel buku=(BukuPanel)field(frame,"books");JTable table=(JTable)field(buku,"bookTable");JButton edit=(JButton)field(buku,"editButton");
            check(table.getRowCount()==4&&!edit.isEnabled(),"Daftar buku dan tombol awal");table.setRowSelectionInterval(0,0);check(edit.isEnabled(),"Tombol edit aktif saat baris dipilih");capture(frame,"03-master-buku");
            BukuDialog dialog=new BukuDialog(frame,c,null);check(dialog.isModal(),"Dialog buku modal");((JTextField)field(dialog,"titleField")).setText("Buku Uji GUI");((JTextField)field(dialog,"authorField")).setText("Penulis GUI");((JCheckBox)field(dialog,"saleCheck")).doClick();((JTextField)field(dialog,"priceField")).setText("10000");((JTextField)field(dialog,"stockField")).setText("5");capture(dialog,"04-tambah-buku");((JButton)field(dialog,"saveButton")).doClick();buku.refresh();check(table.getRowCount()==5,"Form tambah buku mengubah repository");
            frame.openPage("pos");KasirPanel pos=(KasirPanel)field(frame,"pos");JComboBox<?> combo=(JComboBox<?>)field(pos,"bookCombo");check(combo.getItemCount()==4,"POS membaca buku baru");combo.setSelectedIndex(3);((JTextField)field(pos,"qtyField")).setText("2");((JButton)field(pos,"addButton")).doClick();check(((JTable)field(pos,"cartTable")).getRowCount()==1&&((JButton)field(pos,"checkoutButton")).isEnabled(),"Keranjang GUI");((JTextField)field(pos,"cashField")).setText("25000");capture(frame,"05-kasir");
            // Close confirmation and invoice through Swing timers while modal dialogs run.
            Timer accept=new Timer(100,e->{for(Window w:Window.getWindows())if(w.isShowing()&&w instanceof JDialog d&&!(d instanceof InvoiceDialog)){for(Component x:d.getContentPane().getComponents())if(x instanceof JOptionPane p&&p.getOptionType()==JOptionPane.YES_NO_OPTION)p.setValue(JOptionPane.YES_OPTION);}else if(w.isShowing()&&w instanceof InvoiceDialog d){try{capture(d,"06-invoice");}catch(Exception ex){throw new RuntimeException(ex);}d.dispose();}});accept.start();((JButton)field(pos,"checkoutButton")).doClick();accept.stop();check(c.transaksi.semua().size()==1&&((BukuJual)c.buku.cari("B005")).getStok()==3,"Checkout GUI simpan transaksi dan kurangi stok");
            frame.openPage("reservasi");ReservasiPanel rp=(ReservasiPanel)field(frame,"reservations");JTable rt=(JTable)field(rp,"reservationTable");check(rt.getRowCount()==2&&!((JButton)field(rp,"approveButton")).isEnabled(),"Reservasi terisi, aksi awal nonaktif");rt.setRowSelectionInterval(0,0);check(((JButton)field(rp,"approveButton")).isEnabled(),"Aksi reservasi aktif saat dipilih");capture(frame,"07-reservasi");
            Timer yes=new Timer(100,e->{for(Window w:Window.getWindows())if(w.isShowing()&&w instanceof JDialog d){for(Component x:d.getContentPane().getComponents())if(x instanceof JOptionPane p)p.setValue(JOptionPane.YES_OPTION);}});yes.start();((JButton)field(rp,"approveButton")).doClick();yes.stop();check(c.reservasi.semua().get(0).getStatus()==StatusReservasi.DISETUJUI&&c.reservasi.semua().get(1).getStatus()==StatusReservasi.DITOLAK,"Persetujuan reservasi melalui GUI");
            ReservasiDialog rd=new ReservasiDialog(frame,c);capture(rd,"08-tambah-reservasi");rd.dispose();
            frame.openPage("kunjungan");BukuTamuPanel vp=(BukuTamuPanel)field(frame,"visits");capture(frame,"09-buku-tamu");KunjunganDialog vd=new KunjunganDialog(frame,c);((JTextField)field(vd,"nameField")).setText("Pengunjung GUI");((JTextField)field(vd,"phoneField")).setText("081234567881");((JTextField)field(vd,"purposeField")).setText("Uji coba");capture(vd,"10-catat-kunjungan");((JButton)field(vd,"saveButton")).doClick();vp.refresh();check(((JTable)field(vp,"visitTable")).getRowCount()==3,"Form kunjungan menyimpan data");
            frame.openPage("dashboard");DashboardPanel dash=(DashboardPanel)field(frame,"dashboard");check(((JLabel)field(dash,"visitsValue")).getText().equals("3"),"Dashboard membaca kunjungan terbaru");capture(frame,"11-dashboard-setelah-transaksi");
            BukuDialog invalid=new BukuDialog(frame,c,null);
            Timer errorTimer=new Timer(100,e->{for(Window w:Window.getWindows())if(w.isShowing()&&w instanceof JDialog d){for(Component x:d.getContentPane().getComponents())if(x instanceof JOptionPane p&&p.getMessageType()==JOptionPane.ERROR_MESSAGE){try{capture(d,"12-dialog-validasi");}catch(Exception ex){throw new RuntimeException(ex);}p.setValue(JOptionPane.OK_OPTION);}}});errorTimer.start();((JButton)field(invalid,"saveButton")).doClick();errorTimer.stop();invalid.dispose();check(c.buku.semua().size()==5,"Input kosong pada GUI tidak menambah buku");
            frame.dispose();
        }catch(Throwable ex){failure[0]=ex;}finally{for(Window w:Window.getWindows())w.dispose();}});
        if(failure[0]!=null)throw new AssertionError(failure[0]);System.out.println("GUI SMOKE PASS");
    }
}
