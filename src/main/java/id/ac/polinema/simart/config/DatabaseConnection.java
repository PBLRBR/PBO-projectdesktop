package id.ac.polinema.simart.config;

import id.ac.polinema.simart.repository.UnitOfWork;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/** JDBC connection to the existing SIMART Supabase PostgreSQL database. */
public final class DatabaseConnection implements UnitOfWork {
    private final String host, user, password, database, sslMode;
    private final int port;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public DatabaseConnection(String host, int port, String user, String password,
                              String database, String sslMode) {
        if (host == null || host.isBlank() || user == null || user.isBlank()
                || database == null || database.isBlank()) {
            throw new IllegalArgumentException("Host, username, dan nama database Supabase wajib diisi.");
        }
        if (port < 1 || port > 65535) throw new IllegalArgumentException("Port database tidak valid.");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password database wajib diisi.");
        this.host = host.trim();
        this.port = port;
        this.user = user.trim();
        this.password = password;
        this.database = database.trim();
        this.sslMode = sslMode == null || sslMode.isBlank() ? "require" : sslMode.trim();
    }

    public static DatabaseConnection fromProperties() {
        Path path = Path.of("config", "database.properties").toAbsolutePath();
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            config.load(reader);
        } catch (Exception e) {
            throw new IllegalArgumentException("Tidak dapat membaca " + path, e);
        }
        String password = config.getProperty("db.password", "");
        if (password.isBlank() || password.startsWith("ISI_")) {
            throw new IllegalArgumentException("Isi db.password di config/database.properties terlebih dahulu.");
        }
        int port;
        try {
            port = Integer.parseInt(config.getProperty("db.port", "5432").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Port database harus berupa angka.", e);
        }
        return new DatabaseConnection(config.getProperty("db.host", ""), port,
                config.getProperty("db.user", ""), password,
                config.getProperty("db.name", "postgres"),
                config.getProperty("db.sslmode", "require"));
    }

    private Connection open() throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", password);
        props.setProperty("connectTimeout", "10");
        props.setProperty("socketTimeout", "30");
        props.setProperty("sslmode", sslMode);
        props.setProperty("currentSchema", "public");
        return DriverManager.getConnection(
                "jdbc:postgresql://" + host + ":" + port + "/" + database, props);
    }

    public interface SqlWork<T> { T run(Connection connection) throws SQLException; }

    public <T> T read(SqlWork<T> work) {
        Connection connection = current.get();
        try {
            if (connection != null) return work.run(connection);
            try (Connection own = open()) { return work.run(own); }
        } catch (SQLException e) {
            throw failure(e);
        }
    }

    public <T, E extends Exception> T execute(Work<T, E> work) throws E {
        if (current.get() != null) return work.run();
        try (Connection c = open()) {
            c.setAutoCommit(false);
            current.set(c);
            try {
                try (Statement s = c.createStatement()) {
                    s.execute("SET LOCAL lock_timeout = '5s'");
                    s.execute("SELECT pg_advisory_xact_lock(63480215)");
                }
                T result = work.run();
                c.commit();
                return result;
            } catch (SQLException e) {
                rollback(c, e);
                throw failure(e);
            } catch (RuntimeException | Error e) {
                rollback(c, e);
                throw e;
            } catch (Exception e) {
                rollback(c, e);
                @SuppressWarnings("unchecked") E business = (E) e;
                throw business;
            } finally {
                current.remove();
            }
        } catch (SQLException e) {
            throw failure(e);
        }
    }

    private static void rollback(Connection c, Throwable cause) {
        try { c.rollback(); } catch (SQLException e) { cause.addSuppressed(e); }
    }

    /** Checks connectivity only. The existing Supabase schema is never created or altered here. */
    public void initialize() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Driver PostgreSQL belum tersedia. Jalankan project melalui Maven/NetBeans.", e);
        }
        read(c -> {
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT 1")) {
                if (!r.next()) throw new SQLException("Koneksi database tidak memberi hasil.");
            }
            return null;
        });
    }

    /** Supabase table identity sequences provide numeric IDs represented as strings in the current models. */
    public String nextId(String prefix) {
        String table;
        String column;
        switch (prefix) {
            case "K" -> { table = "kategori"; column = "id_kategori"; }
            case "B" -> { table = "buku"; column = "id_buku"; }
            case "T" -> { table = "tempat"; column = "id_tempat"; }
            case "R" -> { table = "reservasi"; column = "id_reservasi"; }
            case "P" -> { table = "pengunjung"; column = "id_pengunjung"; }
            case "V" -> { table = "buku_tamu"; column = "id_buku_tamu"; }
            case "INV-" -> { table = "transaksi_penjualan"; column = "id_transaksi"; }
            default -> throw new IllegalArgumentException("Jenis ID Supabase tidak dikenal.");
        }
        final String sequenceTable = table;
        final String sequenceColumn = column;
        return read(c -> {
            try (var p = c.prepareStatement(
                    "SELECT nextval(pg_get_serial_sequence(?, ?))")) {
                p.setString(1, "public." + sequenceTable);
                p.setString(2, sequenceColumn);
                try (ResultSet r = p.executeQuery()) {
                    if (!r.next()) throw new SQLException("ID baru tidak tersedia.");
                    return Long.toString(r.getLong(1));
                }
            }
        });
    }

    public static IllegalArgumentException failure(SQLException e) {
        String state = e.getSQLState();
        System.err.println("DB error class: " + e.getClass().getName());
        System.err.println("DB SQLSTATE: " + state);
        System.err.println("DB error message: " + e.getMessage());
        String message = switch (state == null ? "" : state) {
            case "28P01", "28000" -> "Username atau password Supabase salah.";
            case "42501" -> "Role database tidak memiliki izin yang diperlukan.";
            case "42P01", "42703" -> "Tabel atau kolom tidak cocok dengan skema Supabase.";
            case "23505" -> "Data sudah ada atau duplikat.";
            case "23503", "23514", "23502" -> "Data melanggar aturan integritas database.";
            case "55P03", "57014" -> "Database sedang sibuk. Coba lagi.";
            default -> "Operasi PostgreSQL gagal. Periksa host, port, SSL, jaringan, dan konfigurasi (SQLSTATE: " + state + ").";
        };
        return new IllegalArgumentException(message, e);
    }
}
