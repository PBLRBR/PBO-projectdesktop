package id.ac.polinema.simart.config;

import id.ac.polinema.simart.repository.UnitOfWork;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Local PostgreSQL only. Credentials are read from a private local configuration file. */
public final class DatabaseConnection implements UnitOfWork {
    private final int port;
    private final String user, password, database;
    private final ThreadLocal<Connection> current = new ThreadLocal<>();

    public DatabaseConnection(int port, String user, String password, String database) {
        if (port < 1 || port > 65535 || user == null || user.isBlank())
            throw new IllegalArgumentException("Port atau username PostgreSQL tidak valid.");
        if (!"simart_desktop".equals(database) && !"simart_desktop_test".equals(database))
            throw new IllegalArgumentException("Hanya database lokal khusus SIMART Desktop yang diizinkan.");
        this.port = port; this.user = user; this.password = password; this.database = database;
    }
    public static DatabaseConnection fromProperties() {
        Path path = Path.of("config", "database.properties").toAbsolutePath();
        Properties config = new Properties();
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            config.load(reader);
        } catch (IOException e) {
            throw new IllegalArgumentException("Tidak dapat membaca " + path, e);
        }
        String password = config.getProperty("db.password", "");
        if (password.isBlank() || password.equals("ISI_PASSWORD_POSTGRES_KAMU")) {
            throw new IllegalArgumentException("Isi db.password di config/database.properties terlebih dahulu.");
        }
        int port;
        try {
            port = Integer.parseInt(config.getProperty("db.port", "5432").trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Port PostgreSQL harus berupa angka.", e);
        }
        return new DatabaseConnection(port, config.getProperty("db.user", "postgres").trim(),
                password, config.getProperty("db.name", "simart_desktop").trim());
    }

    private Connection open(String name) throws SQLException {
        Properties props = new Properties();
        props.setProperty("user", user); props.setProperty("password", password);
        props.setProperty("connectTimeout", "5"); props.setProperty("socketTimeout", "15");
        props.setProperty("sslmode", "disable"); // Localhost only.
        props.setProperty("currentSchema", "public");
        return DriverManager.getConnection("jdbc:postgresql://127.0.0.1:" + port + "/" + name, props);
    }
    public interface SqlWork<T> { T run(Connection connection) throws SQLException; }
    public <T> T read(SqlWork<T> work) {
        Connection connection = current.get();
        try {
            if (connection != null) return work.run(connection);
            try (Connection own = open(database)) { return work.run(own); }
        } catch (SQLException e) { throw failure(e); }
    }
    public <T, E extends Exception> T execute(Work<T,E> work) throws E {
        if (current.get() != null) return work.run();
        try (Connection c = open(database)) {
            c.setAutoCommit(false);
            current.set(c);
            try {
                // Serialize desktop write operations (small local multi-window application).
                // Lock is held until commit/rollback and released automatically by PostgreSQL.
                try (Statement s = c.createStatement()) {
                    s.execute("SET LOCAL lock_timeout = '5s'");
                    s.execute("SELECT pg_advisory_xact_lock(63480215)");
                }
                T result = work.run(); c.commit(); return result;
            } catch (SQLException e) {
                rollback(c,e); throw failure(e);
            } catch (RuntimeException | Error e) {
                rollback(c,e); throw e;
            } catch (Exception e) {
                rollback(c,e);
                // Checked exceptions originate from Work<T,E> only.
                @SuppressWarnings("unchecked") E business = (E)e;
                throw business;
            } finally { current.remove(); }
        } catch (SQLException e) { throw failure(e); }
    }
    private static void rollback(Connection c, Throwable cause) {
        try { c.rollback(); } catch (SQLException e) { cause.addSuppressed(e); }
    }
    public void initialize() {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalArgumentException("Driver PostgreSQL belum tersedia. Jalankan Jalankan.bat atau Run Project melalui Maven/NetBeans.", e);
        }
        // Create a dedicated database only if it does not exist; never reset existing data.
        try (Connection ignored = open(database)) { }
        catch (SQLException e) {
            if (!"3D000".equals(e.getSQLState())) throw failure(e);
            try (Connection c = open("postgres"); Statement s = c.createStatement()) {
                s.executeUpdate("CREATE DATABASE " + database);
            } catch (SQLException create) {
                if (!"42P04".equals(create.getSQLState())) throw failure(create);
            }
        }
        execute(() -> read(c -> {
            try (Statement s = c.createStatement(); ResultSet r = s.executeQuery("SELECT to_regclass('public.simart_meta') IS NOT NULL")) {
                r.next();
                if (r.getBoolean(1)) {
                    try (Statement v=c.createStatement(); ResultSet version=v.executeQuery("SELECT version FROM public.simart_meta WHERE app='SIMART Desktop'")) {
                        if (!version.next() || version.getInt(1)!=1) throw new IllegalArgumentException("Versi schema SIMART Desktop tidak sesuai.");
                    }
                    return null;
                }
            }
            try (Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT count(*) FROM pg_catalog.pg_tables WHERE schemaname='public'")) {
                r.next(); if (r.getLong(1)!=0) throw new IllegalArgumentException("Database bernama " + database + " sudah berisi tabel lain. Setup dibatalkan agar data tidak tertimpa.");
            }
            runScript(c,"/database/01_schema.sql");
            runScript(c,"/database/02_seed.sql");
            return null;
        }));
    }
    private void runScript(Connection c,String path) throws SQLException {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(path)) {
            if (in==null) throw new IOException("Resource tidak ditemukan: " + path);
            String sql = new String(in.readAllBytes(),StandardCharsets.UTF_8);
            // These bundled scripts contain ordinary SQL statements, no procedural blocks.
            try (Statement s=c.createStatement()) { s.execute(sql); }
        } catch (IOException e) { throw new IllegalArgumentException("Gagal membaca SQL bawaan.",e); }
    }
    public String nextId(String prefix) {
        return read(c -> {
            try (Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT nextval('public.simart_id_seq')")) {
                r.next(); return prefix + String.format(java.util.Locale.ROOT,"%04d",r.getLong(1));
            }
        });
    }
    public static IllegalArgumentException failure(SQLException e) {
        String state=e.getSQLState();
        String message = switch (state==null?"":state) {
            case "28P01", "28000" -> "Username atau password PostgreSQL salah.";
            case "42501" -> "Role PostgreSQL tidak memiliki izin setup/akses database.";
            case "23505" -> "Data sudah ada atau duplikat.";
            case "23503", "23514", "23502" -> "Data melanggar aturan integritas database.";
            case "55P03", "57014" -> "Database sedang sibuk. Muat ulang data dan coba lagi.";
            default -> "Operasi PostgreSQL gagal. Periksa service, port dan koneksi lokal (SQLSTATE: " + state + ").";
        };
        // Avoid displaying credential-bearing URLs or SQL values in the GUI.
        return new IllegalArgumentException(message,e);
    }
}
