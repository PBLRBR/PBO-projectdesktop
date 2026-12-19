package id.ac.polinema.simart.model;
import java.time.LocalDateTime;
import java.util.Objects;
public record Kunjungan(String id,Pengunjung pengunjung,LocalDateTime waktu,String keperluan) implements Identified {
    public Kunjungan {
        Objects.requireNonNull(pengunjung);
        Objects.requireNonNull(waktu);
        if(keperluan==null||keperluan.isBlank())throw new IllegalArgumentException("Keperluan kunjungan wajib diisi.");
        keperluan=keperluan.trim();
    }
    public String getId() {
        return id;
    }
}
