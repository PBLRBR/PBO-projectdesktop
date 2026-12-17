package id.ac.polinema.simart.model;
import java.math.BigDecimal;
public abstract class Pembayaran {
    public abstract String getMetode();
    public abstract BigDecimal prosesPembayaran(BigDecimal total);
}
