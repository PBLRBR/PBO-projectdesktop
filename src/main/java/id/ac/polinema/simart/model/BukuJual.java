package id.ac.polinema.simart.model;
import java.math.BigDecimal;
import id.ac.polinema.simart.exception.StokTidakCukupException;
public final class BukuJual extends Buku {
    private final BigDecimal harga;
    private int stok;
    private final String kondisi;
    public BukuJual(String id,String judul,String penulis,Kategori kategori,BigDecimal harga,int stok,String kondisi) {
        super(id,judul,penulis,kategori);
        if(harga==null || harga.signum()<0 || harga.scale()>2 || stok<0) throw new IllegalArgumentException("Harga dan stok tidak valid.");
        if(!"Baru".equals(kondisi)&&!"Bekas".equals(kondisi)) throw new IllegalArgumentException("Pilih kondisi buku.");
        this.harga=harga;
        this.stok=stok;
        this.kondisi=kondisi;
    }
    public BigDecimal getHarga() {
        return harga;
    }
    public int getStok() {
        return stok;
    }
    public String getKondisi() {
        return kondisi;
    }
    public void kurangiStok(int jumlah) throws StokTidakCukupException {
        if(jumlah<=0||jumlah>stok||!isActive())throw new StokTidakCukupException("Stok tidak cukup: "+getJudul());
        stok-=jumlah;
    }
    @Override public String getJenisBuku() {
        return "Dijual";
    }
}
