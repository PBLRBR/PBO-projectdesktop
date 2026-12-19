package id.ac.polinema.simart;

import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.exception.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.io.Console;

/** Opt-in integration test. Only simart_desktop_test is used; no table is dropped. */
public final class PostgreSqlIntegrationTest {
    private static int passed;
    private static void check(boolean condition,String description) {
        if(!condition)throw new AssertionError(description);
        System.out.println("PASS: "+description);passed++;
    }
    @FunctionalInterface interface Action {void run() throws Exception;}
    private static void rejects(Class<? extends Exception> type,Action action,String name)throws Exception {
        try {action.run();}catch(Exception e){if(!type.isInstance(e))throw e;check(true,name);return;}
        throw new AssertionError("Expected rejection: "+name);
    }
    public static void main(String[] args)throws Exception {
        Console console=System.console();
        if(console==null)throw new IllegalStateException("Jalankan Uji-PostgreSQL.bat dari terminal (password tidak ditampilkan).");
        String port=console.readLine("Port PostgreSQL [5432]: ");
        String user=console.readLine("User PostgreSQL [postgres]: ");
        char[] password=console.readPassword("Password PostgreSQL: ");
        if(password==null)return;
        DatabaseConnection db;
        try {db=new DatabaseConnection(port.isBlank()?5432:Integer.parseInt(port),user.isBlank()?"postgres":user,new String(password),"simart_desktop_test");}
        finally{Arrays.fill(password,'\0');}
        System.out.println("Database uji: simart_desktop_test (data uji akan ditambah, tidak dihapus).");
        AppContext a=new AppContext(db);
        check(a.auth.login("admin","admin123".toCharArray()).username().equals("admin"),"Login admin dari hash database");
        rejects(IllegalArgumentException.class,()->a.auth.login("admin","wrong".toCharArray()),"Password salah ditolak");
        a.auth.login("admin","admin123".toCharArray());
        String token=UUID.randomUUID().toString().substring(0,8);
        Kategori k=a.buku.tambahKategori("Kategori Uji "+token);
        BukuJual b=(BukuJual)a.buku.simpan(null,"Buku Uji "+token,"Penulis",k,true,new BigDecimal("40000"),5,"Baru");
        AppContext fresh=new AppContext(db);fresh.auth.login("admin","admin123".toCharArray());
        check(fresh.buku.cari(b.getId()).getJudul().equals(b.getJudul()),"Buku dan kategori persisten di konteks baru");
        long transactions=fresh.transaksi.semua().size();
        rejects(IllegalArgumentException.class,()->fresh.transaksi.checkout(Map.of(b.getId(),2),"Uji",new PembayaranCash(BigDecimal.ONE)),"Cash kurang ditolak");
        // SQL error after stock update: buyer exceeds varchar(100), must roll back entire checkout.
        rejects(IllegalArgumentException.class,()->fresh.transaksi.checkout(Map.of(b.getId(),2),"X".repeat(101),new PembayaranQris(true)),"SQL error memicu rollback");
        check(((BukuJual)a.buku.cari(b.getId())).getStok()==5&&a.transaksi.semua().size()==transactions,"Rollback stok dan transaksi");
        Transaksi t=fresh.transaksi.checkout(Map.of(b.getId(),2),"Uji",new PembayaranCash(new BigDecimal("100000")));
        check(t.getKembalian().compareTo(new BigDecimal("20000"))==0&&((BukuJual)a.buku.cari(b.getId())).getStok()==3,"Checkout atomik dan kembalian");
        check(a.transaksi.semua().stream().anyMatch(x->x.getId().equals(t.getId())&&x.getTotal().compareTo(new BigDecimal("80000"))==0),"Invoice header dan detail persisten");
        rejects(StokTidakCukupException.class,()->fresh.transaksi.checkout(Map.of(b.getId(),4),"Uji",new PembayaranQris(true)),"Stok berlebih ditolak");
        a.buku.simpan(b.getId(),"Judul berubah",b.getPenulis(),k,true,new BigDecimal("50000"),3,"Baru");
        check(a.transaksi.semua().stream().filter(x->x.getId().equals(t.getId())).findFirst().orElseThrow().getDetail().get(0).judul().equals(b.getJudul()),"Snapshot judul invoice tetap");
        a.buku.ubahAktif(b.getId(),false);check(!fresh.buku.cari(b.getId()).isActive(),"Nonaktif tersimpan");a.buku.ubahAktif(b.getId(),true);
        LocalDate date=LocalDate.now().plusDays(2+Math.floorMod(token.hashCode(),50000));
        Ruangan room=a.reservasi.ruangan().get(0);
        Reservasi r=a.reservasi.tambah("Acara Uji "+token,"Demo","081234567890",room,date,LocalTime.of(9,0),LocalTime.of(11,0));
        Reservasi s=a.reservasi.tambah("Bentrok Uji "+token,"Demo","081234567891",room,date,LocalTime.of(10,0),LocalTime.of(12,0));
        a.reservasi.setujui(r.getId());
        check(fresh.reservasi.cari(r.getId()).getStatus()==StatusReservasi.DISETUJUI&&fresh.reservasi.cari(s.getId()).getStatus()==StatusReservasi.DITOLAK,"Persetujuan dan penolakan otomatis persisten");
        Reservasi later=fresh.reservasi.tambah("Bentrok susulan "+token,"Demo","081234567892",room,date,LocalTime.of(9,30),LocalTime.of(10,30));
        rejects(JadwalBentrokException.class,()->fresh.reservasi.setujui(later.getId()),"Double booking ditolak");
        long visits=a.dashboard.totalKunjungan();
        fresh.kunjungan.catatMember(fresh.kunjungan.members().get(0),"Uji member "+token);
        String hp="08"+String.format(Locale.ROOT,"%010d",Math.floorMod(UUID.randomUUID().getMostSignificantBits(),10_000_000_000L));
        Kunjungan v=a.kunjungan.catatNonmember("Pengunjung Uji "+token,hp,"Uji pertama");
        Kunjungan w=fresh.kunjungan.catatNonmember("Pengunjung Uji "+token,hp,"Uji kedua");
        check(v.pengunjung().getId().equals(w.pengunjung().getId())&&a.dashboard.totalKunjungan()==visits+3,"Identitas dan kunjungan ulang persisten");
        AppContext restart=new AppContext(db);
        check(restart.buku.cari(b.getId())!=null&&restart.transaksi.semua().stream().anyMatch(x->x.getId().equals(t.getId())),"Setup ulang tidak mengulang seed atau menghapus data");
        System.out.println("TOTAL: "+passed+" PASS PostgreSQL");
    }
}
