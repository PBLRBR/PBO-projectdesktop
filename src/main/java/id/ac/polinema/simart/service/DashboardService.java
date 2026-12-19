package id.ac.polinema.simart.service;
import java.math.BigDecimal;
import id.ac.polinema.simart.model.*;
public final class DashboardService {
    private final BukuService buku;
    private final TransaksiService transaksi;
    private final ReservasiService reservasi;
    private final KunjunganService kunjungan;
    public DashboardService(BukuService b,TransaksiService t,ReservasiService r,KunjunganService k) {
        buku=b;
        transaksi=t;
        reservasi=r;
        kunjungan=k;
    }
    public long totalBuku() {
        long jumlah = 0;
        for (Buku b : buku.semua()) {
            if (b.isActive()) {
                jumlah++;
            }
        }
        return jumlah;
    }
    public long totalKunjungan() {
        return kunjungan.semua().size();
    }
    public long menunggu() {
        long jumlah = 0;
        for (Reservasi r : reservasi.semua()) {
            if (r.getStatus() == StatusReservasi.MENUNGGU) {
                jumlah++;
            }
        }
        return jumlah;
    }
    public BigDecimal pendapatan() {
        BigDecimal total = BigDecimal.ZERO;
        for (Transaksi t : transaksi.semua()) {
            total = total.add(t.getTotal());
        }
        return total;
    }
}
