package id.ac.polinema.simart.service;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.repository.Repository;
import id.ac.polinema.simart.repository.UnitOfWork;
import id.ac.polinema.simart.exception.StokTidakCukupException;
import java.util.*;
import java.math.BigDecimal;
public final class BukuService {
    private final Repository<Buku> buku;
    private final Repository<Kategori> kategori;
    private final UnitOfWork work;
    private int sequence=1,categorySequence=1;
    public BukuService(Repository<Buku> buku,Repository<Kategori> kategori) {
        this(buku,kategori,UnitOfWork.MEMORY);
    }
    public BukuService(Repository<Buku> buku,Repository<Kategori> kategori,UnitOfWork work) {
        this.work=work;
        this.buku=buku;
        this.kategori=kategori;
    }
    public String nextId() {
        return buku.persistent()?"Otomatis saat simpan":String.format("B%03d",sequence);
    }
    public List<Kategori> kategori() {
        return kategori.findAll();
    }
    public Kategori tambahKategori(String nama) {
        return work.execute(()->tambahKategoriInternal(nama));
    }
    private Kategori tambahKategoriInternal(String nama) {
        if(nama==null||nama.isBlank())throw new IllegalArgumentException("Nama kategori wajib diisi.");
        String n=nama.trim();
        for (Kategori data : kategori.findAll()) {
            if (data.nama().equalsIgnoreCase(n)) {
                throw new IllegalArgumentException("Kategori sudah tersedia.");
            }
        }
        Kategori k=new Kategori(kategori.allocateId("K","K"+categorySequence++),n);
        kategori.save(k);
        return k;
    }
    public Buku simpan(String id,String judul,String penulis,Kategori k,boolean jual,BigDecimal harga,int stok,String kondisi) {
        return work.execute(()->simpanInternal(id,judul,penulis,k,jual,harga,stok,kondisi));
    }
    private Buku simpanInternal(String id,String judul,String penulis,Kategori k,boolean jual,BigDecimal harga,int stok,String kondisi) {
        if(k==null||kategori.findById(k.id())==null)throw new IllegalArgumentException("Pilih kategori yang tersedia.");
        boolean baru=id==null;
        Buku lama=baru?null:buku.findById(id);
        if(!baru&&lama==null)throw new IllegalArgumentException("Buku tidak ditemukan.");
        if(lama!=null&&(lama instanceof BukuJual)!=jual)throw new IllegalArgumentException("Jenis buku lama tidak dapat diubah.");
        String key=baru?buku.allocateId("B",String.format("B%03d",sequence)):id;
        Buku b=jual?new BukuJual(key,judul,penulis,k,harga,stok,kondisi):new BukuKoleksi(key,judul,penulis,k);
        if(lama!=null)b.setActive(lama.isActive());
        buku.save(b);
        if(baru)sequence++;
        return b;
    }
    public Buku cari(String id) {
        Buku b=buku.findById(id);
        if(b==null)throw new IllegalArgumentException("Buku tidak ditemukan.");
        return b;
    }
    public List<Buku> semua() {
        return buku.findAll();
    }
    public List<Buku> cariBuku(String query) {
        return cariBuku(query,null,false);
    }
    public List<Buku> cariBuku(String query,Kategori k,boolean nonaktif) {
        String q=query.trim().toLowerCase(Locale.ROOT);
        List<Buku> hasil = new ArrayList<>();
        for (Buku b : semua()) {
            if (!nonaktif && !b.isActive()) {
                continue;
            }
            if (k != null && !k.id().equals(b.getKategori().id())) {
                continue;
            }
            String data = b.getJudul() + " " + b.getPenulis() + " " + b.getId();
            if (data.toLowerCase(Locale.ROOT).contains(q)) {
                hasil.add(b);
            }
        }
        return Collections.unmodifiableList(hasil);
    }
    public List<BukuJual> siapJual() {
        List<BukuJual> hasil = new ArrayList<>();
        for (Buku b : semua()) {
            if (b.isActive() && b instanceof BukuJual) {
                BukuJual jual = (BukuJual) b;
                if (jual.getStok() > 0) {
                    hasil.add(jual);
                }
            }
        }
        return Collections.unmodifiableList(hasil);
    }
    // Called inside checkout unit of work. SQL persistence is explicit.
    void kurangiStok(String id,int jumlah) throws StokTidakCukupException {
        Buku b=cari(id);
        if(!(b instanceof BukuJual j))throw new StokTidakCukupException("Buku tidak dijual.");
        j.kurangiStok(jumlah); buku.save(j);
    }
    public void ubahAktif(String id,boolean aktif) {
        work.execute(()->{Buku b=cari(id);b.setActive(aktif);buku.save(b);return null;});
    }
}
