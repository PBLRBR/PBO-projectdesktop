package id.ac.polinema.simart.model;
import java.math.BigDecimal;
public final class PembayaranCash extends Pembayaran {
    private final BigDecimal nominal;
    public PembayaranCash(BigDecimal nominal) {
        this.nominal=nominal;
    }
    public String getMetode() {
        return "Cash";
    }
    public BigDecimal prosesPembayaran(BigDecimal total) {
        if(nominal==null||nominal.compareTo(total)<0)throw new IllegalArgumentException("Uang pembayaran kurang.");
        return nominal.subtract(total);
    }
}
