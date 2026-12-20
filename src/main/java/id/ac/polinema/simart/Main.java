package id.ac.polinema.simart;

import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.ui.LoginFrame;
import java.awt.Frame;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::setup);
    }

    private static void setup() {
        JDialog progress = new JDialog((Frame) null, "Koneksi Supabase", true);
        progress.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        progress.add(new JLabel("  Menghubungkan ke Supabase...  "));
        progress.pack();
        progress.setLocationRelativeTo(null);

        SwingWorker<AppContext, Void> worker = new SwingWorker<>() {
            @Override
            protected AppContext doInBackground() {
                DatabaseConnection db = DatabaseConnection.fromProperties();
                return new AppContext(db);
            }

            @Override
            protected void done() {
                progress.dispose();
                try {
                    new LoginFrame(get()).setVisible(true);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(null, "Proses koneksi terhenti.");
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String message = cause == null ? e.getMessage() : cause.getMessage();
                    JOptionPane.showMessageDialog(
                            null, message, "Koneksi Supabase gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
        progress.setVisible(true);
    }
}