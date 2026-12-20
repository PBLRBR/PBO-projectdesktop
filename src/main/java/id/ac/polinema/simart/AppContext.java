package id.ac.polinema.simart;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.repository.*;
import id.ac.polinema.simart.service.*;
import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.repository.jdbc.JdbcRepositories;
import java.math.BigDecimal;
import java.time.*;
public final class AppContext {
    public final BukuService buku;
    public final TransaksiService transaksi;
    public final ReservasiService reservasi;
    public final KunjunganService kunjungan;
    public final DashboardService dashboard;
    public final AuthService auth;
    public final boolean persistent;
    public AppContext(DatabaseConnection db) {
        db.initialize();
        persistent=true; auth=new AuthService(db);
        JdbcRepositories repos=new JdbcRepositories(db);
        buku=new BukuService(repos.buku(),repos.kategori(),db);
        transaksi=new TransaksiService(buku,repos.transaksi(auth::requireUserId),db);
        reservasi=new ReservasiService(repos.reservasi(auth::requireUserId),repos.ruangan(),db);
        kunjungan=new KunjunganService(repos.pengunjung(),repos.kunjungan(),db);
        dashboard=new DashboardService(buku,transaksi,reservasi,kunjungan);
    }
    public AppContext() {
        persistent=false; auth=new AuthService();
        Repository<Ruangan> ruang=new InMemoryRepository<>();
        Repository<Pengunjung> pengunjung=new InMemoryRepository<>();
        buku=new BukuService(new InMemoryRepository<>(),new InMemoryRepository<>());
        transaksi=new TransaksiService(buku,new InMemoryRepository<>());
        reservasi=new ReservasiService(new InMemoryRepository<>(),ruang);
        kunjungan=new KunjunganService(pengunjung,new InMemoryRepository<>());
        dashboard=new DashboardService(buku,transaksi,reservasi,kunjungan);
        Kategori sastra=buku.tambahKategori("Sastra"),budaya=buku.tambahKategori("Budaya"),puisi=buku.tambahKategori("Puisi");
        buku.simpan(null,"Kumpulan Cerita Pagi","Penulis Demo",sastra,true,new BigDecimal("45000"),15,"Baru");
        buku.simpan(null,"Puisi di Ruang Hening","Penulis Demo",puisi,true,new BigDecimal("50000"),8,"Baru");
        buku.simpan(null,"Arsip Budaya Malang","Penulis Demo",budaya,false,null,0,null);
        buku.simpan(null,"Kisah dari Masa Silam","Penulis Demo",sastra,true,new BigDecimal("30000"),2,"Bekas");
        Ruangan anno=new Ruangan("T01","Ruang Anno",40);
        ruang.save(anno);
        ruang.save(new Ruangan("T02","Ruang Diskusi",20));
        ruang.save(new Ruangan("T03","Halaman Rumah",60));
        LocalDate besok=LocalDate.now().plusDays(1);
        reservasi.tambah("Diskusi Sastra","Andi Demo","081200000001",anno,besok,LocalTime.of(9,0),LocalTime.of(11,0));
        reservasi.tambah("Lokakarya Menulis","Sinta Demo","081200000002",anno,besok,LocalTime.of(10,0),LocalTime.of(12,0));
        PengunjungMember member=new PengunjungMember("M001","Andi Demo","081200000001");
        pengunjung.save(member);
        pengunjung.save(new PengunjungMember("M002","Sinta Demo","081200000002"));
        kunjungan.catatMember(member,"Membaca buku");
        kunjungan.catatNonmember("Budi Demo","081200000003","Melihat koleksi");
    }
}
