package id.ac.polinema.simart;

import javax.swing.*;
import java.util.concurrent.ExecutionException;
import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.ui.LoginFrame;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::setup);
    }

    private static void setup() {
        SwingWorker<AppContext, Void> worker = new SwingWorker<>() {
            @Override
            protected AppContext doInBackground() {
                return new AppContext(DatabaseConnection.fromProperties());
            }

            @Override
            protected void done() {
                try {
                    new LoginFrame(get()).setVisible(true);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    JOptionPane.showMessageDialog(null, "Koneksi terhenti.");
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(null, e.getCause().getMessage(),
                            "Koneksi PostgreSQL gagal", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
}
