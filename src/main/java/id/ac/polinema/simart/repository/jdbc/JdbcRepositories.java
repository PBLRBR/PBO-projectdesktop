package id.ac.polinema.simart.repository.jdbc;

import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.repository.Repository;
import java.math.BigDecimal;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.function.Supplier;

/** JDBC mappings for the existing Rumah Budaya Ratna Supabase schema. */
public final class JdbcRepositories {
    private final DatabaseConnection db;
    public JdbcRepositories(DatabaseConnection db) { this.db = db; }

    private static String normalizeWhatsApp(String value) {
        if (value == null) return "";
        String digits = value.replaceAll("\\D", "");
        if (digits.startsWith("62")) return "0" + digits.substring(2);
        if (digits.startsWith("8")) return "0" + digits;
        return digits;
    }

    private static void update(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement p = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) p.setObject(i + 1, args[i]);
            p.executeUpdate();
        }
    }

    public Repository<Kategori> kategori() {
        return new JdbcRepository<>(db, "SELECT * FROM public.kategori", "id_kategori",
            (c, r) -> new Kategori(r.getString("id_kategori"), r.getString("nama_kategori")),
            (c, k) -> update(c, "INSERT INTO public.kategori(id_kategori,nama_kategori) OVERRIDING SYSTEM VALUE VALUES (?::integer,?) "
                    + "ON CONFLICT(id_kategori) DO UPDATE SET nama_kategori=EXCLUDED.nama_kategori", k.id(), k.nama()));
    }

    public Repository<Buku> buku() {
        return new JdbcRepository<>(db, "SELECT b.*,k.nama_kategori FROM public.buku b JOIN public.kategori k USING(id_kategori)", "id_buku",
            (c, r) -> {
                Kategori kategori = new Kategori(r.getString("id_kategori"), r.getString("nama_kategori"));
                String kondisi = r.getString("kondisi");
                if (kondisi != null) kondisi = kondisi.equalsIgnoreCase("baru") ? "Baru" : "Bekas";
                Buku b = r.getBoolean("bisa_dijual")
                        ? new BukuJual(r.getString("id_buku"), r.getString("judul"), r.getString("penulis"),
                                kategori, r.getBigDecimal("harga"), r.getInt("stok"), kondisi)
                        : new BukuKoleksi(r.getString("id_buku"), r.getString("judul"), r.getString("penulis"), kategori);
                b.setActive(r.getBoolean("active"));
                return b;
            },
            (c, b) -> {
                BukuJual jual = b instanceof BukuJual j ? j : null;
                String kondisi = jual == null ? null : jual.getKondisi().toLowerCase(Locale.ROOT);
                update(c, "INSERT INTO public.buku(id_buku,id_kategori,judul,penulis,bisa_dijual,harga,stok,kondisi,active) "
                        + "OVERRIDING SYSTEM VALUE VALUES (?::integer,?::integer,?,?,?,?,?,?,?) "
                        + "ON CONFLICT(id_buku) DO UPDATE SET id_kategori=EXCLUDED.id_kategori,judul=EXCLUDED.judul,"
                        + "penulis=EXCLUDED.penulis,bisa_dijual=EXCLUDED.bisa_dijual,harga=EXCLUDED.harga,"
                        + "stok=EXCLUDED.stok,kondisi=EXCLUDED.kondisi,active=EXCLUDED.active",
                        b.getId(), b.getKategori().id(), b.getJudul(), b.getPenulis(), jual != null,
                        jual == null ? null : jual.getHarga(), jual == null ? null : jual.getStok(), kondisi, b.isActive());
            });
    }

    public Repository<Ruangan> ruangan() {
        return new JdbcRepository<>(db, "SELECT * FROM public.tempat WHERE status='aktif'", "id_tempat",
            (c, r) -> new Ruangan(r.getString("id_tempat"), r.getString("nama_tempat"), r.getInt("kapasitas")),
            (c, t) -> update(c, "INSERT INTO public.tempat(id_tempat,nama_tempat,kapasitas) OVERRIDING SYSTEM VALUE "
                    + "VALUES (?::integer,?,?) ON CONFLICT(id_tempat) DO UPDATE "
                    + "SET nama_tempat=EXCLUDED.nama_tempat,kapasitas=EXCLUDED.kapasitas",
                    t.id(), t.nama(), t.kapasitas()));
    }

    public Repository<Reservasi> reservasi(Supplier<String> adminId) {
        return new JdbcRepository<>(db,
            "SELECT r.*,t.nama_tempat,t.kapasitas FROM public.reservasi r "
                    + "JOIN public.tempat t USING(id_tempat) "
                    + "WHERE btrim(r.nama_acara) <> '' "
                    + "AND btrim(r.penanggung_jawab) <> '' "
                    + "AND regexp_replace(r.kontak_wa, '[^0-9]', '', 'g') "
                    + "~ '^(08[0-9]{8,11}|628[0-9]{8,11}|8[0-9]{8,11})$'",
            "id_reservasi",
            (c, r) -> {
                Ruangan tempat = new Ruangan(r.getString("id_tempat"), r.getString("nama_tempat"), r.getInt("kapasitas"));
                Reservasi reservation = new Reservasi(r.getString("id_reservasi"), r.getString("nama_acara"),
                        r.getString("penanggung_jawab"), normalizeWhatsApp(r.getString("kontak_wa")), tempat,
                        r.getObject("tanggal_acara", LocalDate.class), r.getObject("jam_mulai", LocalTime.class),
                        r.getObject("jam_selesai", LocalTime.class));
                switch (StatusReservasi.valueOf(r.getString("status_reservasi").toUpperCase(Locale.ROOT))) {
                    case DISETUJUI -> reservation.setujui();
                    case DITOLAK -> reservation.tolak(Optional.ofNullable(r.getString("alasan_penolakan")).orElse("Ditolak."));
                    default -> { }
                }
                return reservation;
            },
            (c, r) -> update(c, "INSERT INTO public.reservasi(id_reservasi,id_user,id_tempat,nama_acara,penanggung_jawab,"
                    + "kontak_wa,tanggal_acara,jam_mulai,jam_selesai,status_reservasi,alasan_penolakan) "
                    + "OVERRIDING SYSTEM VALUE VALUES (?::integer,?::integer,?::integer,?,?,?,?,?,?,?,?) "
                    + "ON CONFLICT(id_reservasi) DO UPDATE SET status_reservasi=EXCLUDED.status_reservasi,"
                    + "alasan_penolakan=EXCLUDED.alasan_penolakan",
                    r.getId(), adminId.get(), r.getRuangan().id(), r.getAcara(), r.getPemohon(), normalizeWhatsApp(r.getKontak()),
                    r.getTanggal(), r.getMulai(), r.getSelesai(), r.getStatus().name().toLowerCase(Locale.ROOT),
                    r.getAlasan().isBlank() ? null : r.getAlasan()));
    }

    private static Pengunjung visitor(ResultSet r) throws SQLException {
        String id = r.getString("id_pengunjung");
        String nama = r.getString("nama_pengunjung");
        String hp = r.getString("no_hp");
        if (nama == null || hp == null) throw new SQLException("Data pengunjung belum memiliki nama dan nomor HP.");
        return r.getObject("id_user") == null
                ? new PengunjungNonMember(id, nama, hp)
                : new PengunjungMember(id, nama, hp);
    }

    public Repository<Pengunjung> pengunjung() {
    return new JdbcRepository<>(
        db,
        "SELECT id_pengunjung,id_user,nama_pengunjung,no_hp "
                + "FROM public.pengunjung "
                + "WHERE nama_pengunjung IS NOT NULL "
                + "AND btrim(nama_pengunjung) <> '' "
                + "AND no_hp IS NOT NULL",
        "id_pengunjung",
        (c, r) -> visitor(r),
        (c, p) -> {
            if (p instanceof PengunjungMember) {
                return;
            }

            update(c,
                "INSERT INTO public.pengunjung(id_pengunjung,id_user,nama_pengunjung,no_hp) "
                        + "OVERRIDING SYSTEM VALUE VALUES (?::integer,NULL,?,?) "
                        + "ON CONFLICT(id_pengunjung) DO UPDATE "
                        + "SET nama_pengunjung=EXCLUDED.nama_pengunjung,"
                        + "no_hp=EXCLUDED.no_hp",
                p.getId(), p.getNama(), p.getNoHp());
        });
}

    public Repository<Kunjungan> kunjungan() {
        return new JdbcRepository<>(
            db,
            "SELECT v.*,p.id_user,p.nama_pengunjung,p.no_hp "
                    + "FROM public.buku_tamu v "
                    + "JOIN public.pengunjung p USING(id_pengunjung) "
                    + "WHERE p.nama_pengunjung IS NOT NULL "
                    + "AND btrim(p.nama_pengunjung) <> '' "
                    + "AND p.no_hp IS NOT NULL",
            "id_buku_tamu",
            (c, r) -> new Kunjungan(
                r.getString("id_buku_tamu"),
                visitor(r),
                LocalDateTime.of(
                    r.getObject("tanggal_kunjungan", LocalDate.class),
                    r.getObject("jam_masuk", LocalTime.class)
                ),
                Optional.ofNullable(r.getString("keperluan")).orElse("Kunjungan")
            ),
            (c, v) -> update(
                c,
                "INSERT INTO public.buku_tamu"
                        + "(id_buku_tamu,id_pengunjung,tanggal_kunjungan,jam_masuk,keperluan) "
                        + "OVERRIDING SYSTEM VALUE VALUES (?::integer,?::integer,?,?,?)",
                v.id(),
                v.pengunjung().getId(),
                v.waktu().toLocalDate(),
                v.waktu().toLocalTime(),
                v.keperluan()
            )
        );
    }

    public Repository<Transaksi> transaksi(Supplier<String> adminId) {
        return new JdbcRepository<>(db, "SELECT * FROM public.transaksi_penjualan", "id_transaksi",
            (c, r) -> {
                List<DetailTransaksi> details = new ArrayList<>();
                try (PreparedStatement p = c.prepareStatement(
                        "SELECT id_buku,judul_buku_snapshot,jumlah_beli,subtotal FROM public.detail_transaksi_penjualan "
                                + "WHERE id_transaksi=?::integer ORDER BY id_detail")) {
                    p.setString(1, r.getString("id_transaksi"));
                    try (ResultSet d = p.executeQuery()) {
                        while (d.next()) {
                            int quantity = d.getInt("jumlah_beli");
                            BigDecimal price = d.getBigDecimal("subtotal").divide(BigDecimal.valueOf(quantity), 2, java.math.RoundingMode.HALF_UP);
                            details.add(new DetailTransaksi(d.getString("id_buku"), d.getString("judul_buku_snapshot"), price, quantity));
                        }
                    }
                }
                String method = "qris".equalsIgnoreCase(r.getString("metode_transaksi")) ? "QRIS manual" : "Cash";
                return new Transaksi(r.getString("id_transaksi"), r.getString("nama_pembeli"), method,
                        details, BigDecimal.ZERO, r.getObject("tanggal_transaksi", LocalDateTime.class));
            },
            (c, t) -> {
                String method = t.getMetode().toLowerCase(Locale.ROOT).contains("qris") ? "qris" : "cash";
                update(c, "INSERT INTO public.transaksi_penjualan(id_transaksi,id_user,kode_invoice,nama_pembeli,"
                        + "metode_transaksi,tanggal_transaksi,total_bayar) OVERRIDING SYSTEM VALUE "
                        + "VALUES (?::integer,?::integer,?,?,?,?,?)",
                        t.getId(), adminId.get(), "INV-" + t.getId(), t.getPembeli(), method, t.getWaktu(), t.getTotal());
                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO public.detail_transaksi_penjualan(id_transaksi,id_buku,jumlah_beli,subtotal,judul_buku_snapshot) "
                                + "VALUES (?::integer,?::integer,?,?,?)")) {
                    for (DetailTransaksi d : t.getDetail()) {
                        p.setString(1, t.getId());
                        p.setString(2, d.idBuku());
                        p.setInt(3, d.jumlah());
                        p.setBigDecimal(4, d.getSubtotal());
                        p.setString(5, d.judul());
                        p.addBatch();
                    }
                    p.executeBatch();
                }
            });
    }
}
