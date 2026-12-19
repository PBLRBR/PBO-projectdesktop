package id.ac.polinema.simart;

import id.ac.polinema.simart.exception.*;
import id.ac.polinema.simart.model.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Dependency-free regression tests: run with java after compiling. */
public class BusinessFlowTest {
    private static int passed;
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        System.out.println("PASS: " + name); passed++;
    }
    private interface Action { void run() throws Exception; }
    private static void rejects(Class<? extends Exception> type, Action action, String name) throws Exception {
        try { action.run(); } catch (Exception ex) { check(type.isInstance(ex), name); return; }
        throw new AssertionError("Expected rejection: " + name);
    }
    public static void main(String[] args) throws Exception {
        AppContext c = new AppContext();
        check(c.auth.login("admin", "admin123".toCharArray()).username().equals("admin"), "Login valid");
        rejects(IllegalArgumentException.class, () -> c.auth.login("admin", "wrong".toCharArray()), "Login salah ditolak");
        Kategori k = c.buku.tambahKategori("Novel");
        rejects(IllegalArgumentException.class, () -> c.buku.tambahKategori("novel"), "Kategori duplikat");
        rejects(IllegalArgumentException.class, () -> c.buku.simpan(null," ","Penulis",k,false,null,0,null), "Judul kosong");
        rejects(IllegalArgumentException.class, () -> c.buku.simpan(null,"Buku","Penulis",k,true,new BigDecimal("-1"),5,"Baru"), "Harga negatif");
        rejects(IllegalArgumentException.class, () -> c.buku.simpan(null,"Buku","Penulis",k,true,BigDecimal.TEN,-1,"Baru"), "Stok negatif");
        BukuJual b=(BukuJual)c.buku.simpan(null,"Buku Test","Penulis",k,true,new BigDecimal("40000"),5,"Baru");
        check(c.buku.siapJual().contains(b),"Buku baru tersedia di POS");
        Map<String,Integer> cart = new LinkedHashMap<>();cart.put(b.getId(),2);
        rejects(IllegalArgumentException.class, () -> c.transaksi.checkout(cart,"Demo",new PembayaranCash(BigDecimal.ONE)), "Cash kurang ditolak");
        check(b.getStok()==5&&c.transaksi.semua().isEmpty(),"Cash gagal tidak mengubah data");
        rejects(IllegalArgumentException.class, () -> c.transaksi.checkout(cart,"Demo",new PembayaranQris(false)), "QRIS belum diperiksa ditolak");
        Transaksi t=c.transaksi.checkout(cart,"Demo",new PembayaranCash(new BigDecimal("100000")));
        check(t.getTotal().compareTo(new BigDecimal("80000"))==0&&t.getKembalian().compareTo(new BigDecimal("20000"))==0,"Total dan kembalian benar");
        check(b.getStok()==3,"Stok berkurang dua");
        cart.put(b.getId(),4);rejects(StokTidakCukupException.class,()->c.transaksi.checkout(cart,"Demo",new PembayaranQris(true)),"Stok kurang ditolak");
        check(b.getStok()==3&&c.transaksi.semua().size()==1,"Checkout gagal tidak mengubah data");
        cart.put(b.getId(),1);c.transaksi.checkout(cart,"Demo",new PembayaranQris(true));
        check(b.getStok()==2&&c.dashboard.pendapatan().compareTo(new BigDecimal("120000"))==0,"QRIS manual dan dashboard sinkron");
        c.buku.simpan(b.getId(),"Judul Baru","Penulis",k,true,new BigDecimal("50000"),2,"Baru");
        check(t.getDetail().get(0).judul().equals("Buku Test")&&t.getTotal().compareTo(new BigDecimal("80000"))==0,"Snapshot invoice tidak berubah");
        c.buku.ubahAktif(b.getId(),false);rejects(StokTidakCukupException.class,()->c.transaksi.checkout(cart,"Demo",new PembayaranQris(true)),"Buku nonaktif tidak dijual");
        c.buku.ubahAktif(b.getId(),true);check(c.buku.siapJual().stream().anyMatch(x->x.getId().equals(b.getId())),"Buku dipulihkan");
        Buku koleksi=c.buku.semua().stream().filter(BukuKoleksi.class::isInstance).findFirst().orElseThrow();
        rejects(StokTidakCukupException.class,()->c.transaksi.checkout(Map.of(koleksi.getId(),1),"Demo",new PembayaranQris(true)),"Buku koleksi tidak dijual");
        rejects(IllegalArgumentException.class,()->c.transaksi.checkout(Map.of(),"Demo",new PembayaranQris(true)),"Keranjang kosong");
        Reservasi r=c.reservasi.semua().get(0),s=c.reservasi.semua().get(1);
        c.reservasi.setujui(r.getId());check(r.getStatus()==StatusReservasi.DISETUJUI&&s.getStatus()==StatusReservasi.DITOLAK&&!s.getAlasan().isBlank(),"Persetujuan menolak bentrok menunggu");
        Reservasi later=c.reservasi.tambah("Bentrok","Demo","081234567890",r.getRuangan(),r.getTanggal(),r.getMulai(),r.getSelesai());
        rejects(JadwalBentrokException.class,()->c.reservasi.setujui(later.getId()),"Double booking ditolak");
        rejects(IllegalArgumentException.class,()->c.reservasi.tolak(later.getId(),""),"Alasan penolakan wajib");
        c.reservasi.tolak(later.getId(),"Tidak tersedia");check(later.getStatus()==StatusReservasi.DITOLAK,"Penolakan manual");
        rejects(IllegalArgumentException.class,()->c.reservasi.tambah("Acara","Demo","081234567890",r.getRuangan(),LocalDate.now().minusDays(1),LocalTime.of(9,0),LocalTime.of(11,0)),"Tanggal lampau ditolak");
        rejects(IllegalArgumentException.class,()->c.reservasi.tambah("Acara","Demo","081234567890",r.getRuangan(),r.getTanggal(),LocalTime.of(12,0),LocalTime.of(11,0)),"Jam terbalik ditolak");
        long n=c.dashboard.totalKunjungan();
        c.kunjungan.catatMember(c.kunjungan.members().get(0),"Baca");
        Kunjungan v=c.kunjungan.catatNonmember("Demo","081234567899","Diskusi"),w=c.kunjungan.catatNonmember("Demo","081234567899","Kembali");
        check(v.pengunjung()==w.pengunjung()&&c.dashboard.totalKunjungan()==n+3,"Kunjungan ulang identitas sama dan statistik sinkron");
        rejects(IllegalArgumentException.class,()->c.kunjungan.catatNonmember("Nama lain","081234567899","Uji"),"HP milik identitas lain ditolak");
        rejects(IllegalArgumentException.class,()->c.kunjungan.catatNonmember("Demo","abc","Uji"),"HP invalid");
        rejects(IllegalArgumentException.class,()->c.kunjungan.catatMember(c.kunjungan.members().get(0),""),"Keperluan kosong");
        System.out.println("TOTAL: "+passed+" PASS");
    }
}
