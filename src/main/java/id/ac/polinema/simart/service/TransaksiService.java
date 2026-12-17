package id.ac.polinema.simart.service;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.repository.Repository;
import id.ac.polinema.simart.repository.UnitOfWork;
import id.ac.polinema.simart.exception.StokTidakCukupException;
import java.math.BigDecimal;
import java.util.*;
public final class TransaksiService {
    private final BukuService buku;
    private final Repository<Transaksi> transaksi;
    private final UnitOfWork work;
    private int sequence=1;
    public TransaksiService(BukuService buku,Repository<Transaksi> transaksi) {
        this(buku,transaksi,UnitOfWork.MEMORY);
    }
    public TransaksiService(BukuService buku,Repository<Transaksi> transaksi,UnitOfWork work) {
        this.work=work;
        this.buku=buku;
        this.transaksi=transaksi;
    }
    public List<Transaksi> semua() {
        return transaksi.findAll();
    }
    public List<DetailTransaksi> rincian(Map<String,Integer> cart) throws StokTidakCukupException {
        List<DetailTransaksi> hasil=new ArrayList<>();
        for (Map.Entry<String, Integer> item : cart.entrySet()) {
            Buku b=buku.cari(item.getKey());
            int qty=item.getValue();
            if(!(b instanceof BukuJual j)||!b.isActive()||qty<=0||qty>j.getStok())throw new StokTidakCukupException("Buku tidak tersedia atau stok kurang: "+b.getJudul());
            hasil.add(new DetailTransaksi(b.getId(),b.getJudul(),j.getHarga(),qty));
        }
        return hasil;
    }
    public BigDecimal total(Map<String,Integer> cart) throws StokTidakCukupException {
        return hitungTotal(rincian(cart));
    }
    private BigDecimal hitungTotal(List<DetailTransaksi> detail) {
        BigDecimal total = BigDecimal.ZERO;
        for (DetailTransaksi item : detail) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }
    // Re-read stock and prices within the same database transaction.
    public Transaksi checkout(Map<String,Integer> cart,String pembeli,Pembayaran pembayaran) throws StokTidakCukupException {
        return checkout(cart,pembeli,pembayaran,null);
    }
    public Transaksi checkout(Map<String,Integer> cart,String pembeli,Pembayaran pembayaran,BigDecimal expectedTotal) throws StokTidakCukupException {
        Map<String,Integer> items=new LinkedHashMap<>(cart);
        return work.execute(()->checkoutInternal(items,pembeli,pembayaran,expectedTotal));
    }
    private Transaksi checkoutInternal(Map<String,Integer> cart,String pembeli,Pembayaran pembayaran,BigDecimal expectedTotal) throws StokTidakCukupException {
        if(cart.isEmpty())throw new IllegalArgumentException("Keranjang kosong.");
        List<DetailTransaksi> detail=rincian(cart);
        BigDecimal total = hitungTotal(detail);
        if(expectedTotal!=null&&total.compareTo(expectedTotal)!=0)throw new IllegalArgumentException("Harga berubah. Periksa keranjang dan konfirmasi kembali.");
        BigDecimal kembalian=pembayaran.prosesPembayaran(total);
        Transaksi t=new Transaksi(transaksi.allocateId("INV-",String.format("INV-%04d",sequence)),pembeli==null||pembeli.isBlank()?"Umum":pembeli.trim(),pembayaran.getMetode(),detail,kembalian);
        for(DetailTransaksi d:detail)buku.kurangiStok(d.idBuku(),d.jumlah());
        transaksi.save(t);
        sequence++;
        return t;
    }
}
