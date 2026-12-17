package id.ac.polinema.simart.model;
import java.math.BigDecimal;
public record DetailTransaksi(String idBuku,String judul,BigDecimal harga,int jumlah) {
    public DetailTransaksi {
        if(jumlah<=0||harga==null||harga.signum()<0)throw new IllegalArgumentException("Item transaksi tidak valid.");
    }
    public BigDecimal getSubtotal() {
        return harga.multiply(BigDecimal.valueOf(jumlah));
    }
}
