package id.ac.polinema.simart.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
public final class Transaksi implements Identified {
    private final String id,metode,pembeli;
    private final LocalDateTime waktu;
    private final List<DetailTransaksi> detail;
    private final BigDecimal total,kembalian;
    public Transaksi(String id,String pembeli,String metode,List<DetailTransaksi> detail,BigDecimal kembalian) {
        this(id,pembeli,metode,detail,kembalian,LocalDateTime.now());
    }
    public Transaksi(String id,String pembeli,String metode,List<DetailTransaksi> detail,BigDecimal kembalian,LocalDateTime waktu) {
        if(detail.isEmpty())throw new IllegalArgumentException("Keranjang kosong.");
        this.id=id;
        this.pembeli=pembeli;
        this.metode=metode;
        this.detail=List.copyOf(detail);
        this.kembalian=kembalian;
        this.waktu=java.util.Objects.requireNonNull(waktu);
        BigDecimal jumlah = BigDecimal.ZERO;
        for (DetailTransaksi item : detail) {
            jumlah = jumlah.add(item.getSubtotal());
        }
        total = jumlah;
    }
    public String getId() {
        return id;
    }
    public String getPembeli() {
        return pembeli;
    }
    public String getMetode() {
        return metode;
    }
    public LocalDateTime getWaktu() {
        return waktu;
    }
    public List<DetailTransaksi> getDetail() {
        return detail;
    }
    public BigDecimal getTotal() {
        return total;
    }
    public BigDecimal getKembalian() {
        return kembalian;
    }
}
