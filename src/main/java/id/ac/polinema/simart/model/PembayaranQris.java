package id.ac.polinema.simart.model;
import java.math.BigDecimal;
public final class PembayaranQris extends Pembayaran {
    private final boolean terverifikasi;
    public PembayaranQris(boolean terverifikasi) {
        this.terverifikasi=terverifikasi;
    }
    public String getMetode() {
        return "QRIS manual";
    }
    public BigDecimal prosesPembayaran(BigDecimal total) {
        if(!terverifikasi)throw new IllegalArgumentException("Kasir harus memeriksa bukti QRIS dan nominal terlebih dahulu.");
        return BigDecimal.ZERO;
    }
}
