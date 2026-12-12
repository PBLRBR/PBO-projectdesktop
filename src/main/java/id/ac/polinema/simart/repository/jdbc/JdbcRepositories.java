package id.ac.polinema.simart.repository.jdbc;

import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.repository.Repository;
import java.sql.*;
import java.time.*;
import java.util.*;
import java.util.function.Supplier;

/** SQL mapping for each of the seven domain repositories (invoice has a detail table). */
public final class JdbcRepositories {
    private final DatabaseConnection db;
    public JdbcRepositories(DatabaseConnection db) { this.db=db; }
    private static void update(Connection c,String sql,Object... args) throws SQLException {
        try(PreparedStatement p=c.prepareStatement(sql)) {
            for(int i=0;i<args.length;i++)p.setObject(i+1,args[i]);
            p.executeUpdate();
        }
    }
    public Repository<Kategori> kategori() {
        return new JdbcRepository<>(db,"SELECT * FROM public.kategori","id_kategori",
            (c,r)->new Kategori(r.getString("id_kategori"),r.getString("nama_kategori")),
            (c,k)->update(c,"INSERT INTO public.kategori(id_kategori,nama_kategori) VALUES (?,?) ON CONFLICT(id_kategori) DO UPDATE SET nama_kategori=EXCLUDED.nama_kategori",k.id(),k.nama()));
    }
    public Repository<Buku> buku() {
        return new JdbcRepository<>(db,"SELECT b.*,k.nama_kategori FROM public.buku b JOIN public.kategori k USING(id_kategori)","id_buku",
            (c,r)->{
                Kategori k=new Kategori(r.getString("id_kategori"),r.getString("nama_kategori"));
                String id=r.getString("id_buku"),judul=r.getString("judul"),penulis=r.getString("penulis");
                Buku b=r.getBoolean("bisa_dijual")?new BukuJual(id,judul,penulis,k,r.getBigDecimal("harga"),r.getInt("stok"),r.getString("kondisi")):new BukuKoleksi(id,judul,penulis,k);
                b.setActive(r.getBoolean("active"));return b;
            },(c,b)->{
                BukuJual j=b instanceof BukuJual jual?jual:null;
                update(c,"INSERT INTO public.buku(id_buku,id_kategori,judul,penulis,bisa_dijual,harga,stok,kondisi,active) VALUES (?,?,?,?,?,?,?,?,?) ON CONFLICT(id_buku) DO UPDATE SET id_kategori=EXCLUDED.id_kategori,judul=EXCLUDED.judul,penulis=EXCLUDED.penulis,bisa_dijual=EXCLUDED.bisa_dijual,harga=EXCLUDED.harga,stok=EXCLUDED.stok,kondisi=EXCLUDED.kondisi,active=EXCLUDED.active",b.getId(),b.getKategori().id(),b.getJudul(),b.getPenulis(),j!=null,j==null?null:j.getHarga(),j==null?null:j.getStok(),j==null?null:j.getKondisi(),b.isActive());
            });
    }
    public Repository<Ruangan> ruangan() {
        return new JdbcRepository<>(db,"SELECT * FROM public.tempat","id_tempat",
            (c,r)->new Ruangan(r.getString("id_tempat"),r.getString("nama_tempat"),r.getInt("kapasitas")),
            (c,t)->update(c,"INSERT INTO public.tempat(id_tempat,nama_tempat,kapasitas) VALUES (?,?,?) ON CONFLICT(id_tempat) DO UPDATE SET nama_tempat=EXCLUDED.nama_tempat,kapasitas=EXCLUDED.kapasitas",t.id(),t.nama(),t.kapasitas()));
    }
    public Repository<Reservasi> reservasi() {
        return new JdbcRepository<>(db,"SELECT r.*,t.nama_tempat,t.kapasitas FROM public.reservasi r JOIN public.tempat t USING(id_tempat)","id_reservasi",
            (c,r)->{
                Ruangan t=new Ruangan(r.getString("id_tempat"),r.getString("nama_tempat"),r.getInt("kapasitas"));
                Reservasi v=new Reservasi(r.getString("id_reservasi"),r.getString("nama_acara"),r.getString("penanggung_jawab"),r.getString("kontak_wa"),t,r.getObject("tanggal_acara",LocalDate.class),r.getObject("jam_mulai",LocalTime.class),r.getObject("jam_selesai",LocalTime.class));
                switch(StatusReservasi.valueOf(r.getString("status_reservasi"))) {
                    case DISETUJUI -> v.setujui();
                    case DITOLAK -> v.tolak(r.getString("alasan_penolakan"));
                    default -> { }
                } return v;
            },(c,r)->update(c,"INSERT INTO public.reservasi(id_reservasi,id_tempat,nama_acara,penanggung_jawab,kontak_wa,tanggal_acara,jam_mulai,jam_selesai,status_reservasi,alasan_penolakan) VALUES (?,?,?,?,?,?,?,?,?,?) ON CONFLICT(id_reservasi) DO UPDATE SET status_reservasi=EXCLUDED.status_reservasi,alasan_penolakan=EXCLUDED.alasan_penolakan",r.getId(),r.getRuangan().id(),r.getAcara(),r.getPemohon(),r.getKontak(),r.getTanggal(),r.getMulai(),r.getSelesai(),r.getStatus().name(),r.getAlasan()));
    }
    private static Pengunjung visitor(ResultSet r) throws SQLException {
        String id=r.getString("id_pengunjung"),nama=r.getString("nama_pengunjung"),hp=r.getString("no_hp");
        return "Member".equals(r.getString("jenis"))?new PengunjungMember(id,nama,hp):new PengunjungNonMember(id,nama,hp);
    }
    public Repository<Pengunjung> pengunjung() {
        return new JdbcRepository<>(db,"SELECT * FROM public.pengunjung","id_pengunjung",(c,r)->visitor(r),
            (c,p)->update(c,"INSERT INTO public.pengunjung(id_pengunjung,nama_pengunjung,no_hp,jenis) VALUES (?,?,?,?) ON CONFLICT(id_pengunjung) DO UPDATE SET nama_pengunjung=EXCLUDED.nama_pengunjung,no_hp=EXCLUDED.no_hp,jenis=EXCLUDED.jenis",p.getId(),p.getNama(),p.getNoHp(),p.getJenis()));
    }
    public Repository<Kunjungan> kunjungan() {
        return new JdbcRepository<>(db,"SELECT v.*,p.nama_pengunjung,p.no_hp,p.jenis FROM public.buku_tamu v JOIN public.pengunjung p USING(id_pengunjung)","id_buku_tamu",
            (c,r)->new Kunjungan(r.getString("id_buku_tamu"),visitor(r),r.getObject("waktu",LocalDateTime.class),r.getString("keperluan")),
            (c,v)->update(c,"INSERT INTO public.buku_tamu(id_buku_tamu,id_pengunjung,waktu,keperluan) VALUES (?,?,?,?)",v.id(),v.pengunjung().getId(),v.waktu(),v.keperluan()));
    }
    public Repository<Transaksi> transaksi(Supplier<String> kasir) {
        return new JdbcRepository<>(db,"SELECT * FROM public.transaksi_penjualan","id_transaksi",
            (c,r)->{
                List<DetailTransaksi> details=new ArrayList<>();
                try(PreparedStatement p=c.prepareStatement("SELECT id_buku,judul_snapshot,harga_satuan,jumlah_beli FROM public.detail_transaksi_penjualan WHERE id_transaksi=? ORDER BY id_buku")) {
                    p.setString(1,r.getString("id_transaksi"));
                    try(ResultSet d=p.executeQuery()) { while(d.next())details.add(new DetailTransaksi(d.getString(1),d.getString(2),d.getBigDecimal(3),d.getInt(4))); }
                }
                Transaksi t=new Transaksi(r.getString("id_transaksi"),r.getString("nama_pembeli"),r.getString("metode_transaksi"),details,r.getBigDecimal("kembalian"),r.getObject("tanggal_transaksi",LocalDateTime.class));
                if(t.getTotal().compareTo(r.getBigDecimal("total_bayar"))!=0)throw new IllegalArgumentException("Total invoice tidak konsisten: "+t.getId());
                return t;
            },(c,t)->{
                update(c,"INSERT INTO public.transaksi_penjualan(id_transaksi,kasir_username,nama_pembeli,metode_transaksi,tanggal_transaksi,total_bayar,kembalian) VALUES (?,?,?,?,?,?,?)",t.getId(),kasir.get(),t.getPembeli(),t.getMetode(),t.getWaktu(),t.getTotal(),t.getKembalian());
                try(PreparedStatement p=c.prepareStatement("INSERT INTO public.detail_transaksi_penjualan(id_transaksi,id_buku,judul_snapshot,harga_satuan,jumlah_beli) VALUES (?,?,?,?,?)")) {
                    for(DetailTransaksi d:t.getDetail()) {
                        p.setString(1,t.getId());p.setString(2,d.idBuku());p.setString(3,d.judul());p.setBigDecimal(4,d.harga());p.setInt(5,d.jumlah());p.addBatch();
                    } p.executeBatch();
                }
            });
    }
}
