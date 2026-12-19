package id.ac.polinema.simart.service;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.repository.Repository;
import id.ac.polinema.simart.repository.UnitOfWork;
import java.time.*;
import java.util.*;
public final class KunjunganService {
    private final Repository<Pengunjung> pengunjung;
    private final Repository<Kunjungan> kunjungan;
    private final UnitOfWork work;
    private int sequence=1,visitorSequence=1;
    public KunjunganService(Repository<Pengunjung> p,Repository<Kunjungan> k) {
        this(p,k,UnitOfWork.MEMORY);
    }
    public KunjunganService(Repository<Pengunjung> p,Repository<Kunjungan> k,UnitOfWork work) {
        this.work=work;
        pengunjung=p;
        kunjungan=k;
    }
    public List<Kunjungan> semua() {
        return kunjungan.findAll();
    }
    public List<PengunjungMember> members() {
        List<PengunjungMember> hasil = new ArrayList<>();
        for (Pengunjung p : pengunjung.findAll()) {
            if (p instanceof PengunjungMember) {
                hasil.add((PengunjungMember) p);
            }
        }
        return Collections.unmodifiableList(hasil);
    }
    public Kunjungan catatMember(PengunjungMember p,String keperluan) {
        return work.execute(()->{
            Pengunjung stored=p==null?null:pengunjung.findById(p.getId());
            if(!(stored instanceof PengunjungMember))throw new IllegalArgumentException("Pilih member.");
            return catat(stored,keperluan);
        });
    }
    public Kunjungan catatNonmember(String nama,String hp,String keperluan) {
        return work.execute(()->catatNonmemberInternal(nama,hp,keperluan));
    }
    private Kunjungan catatNonmemberInternal(String nama,String hp,String keperluan) {
        if(keperluan==null||keperluan.isBlank())throw new IllegalArgumentException("Keperluan wajib diisi.");
        PengunjungNonMember calon=new PengunjungNonMember(pengunjung.allocateId("P","P"+visitorSequence),nama,hp);
        Pengunjung p = null;
        for (Pengunjung data : pengunjung.findAll()) {
            if (data.getNoHp().equals(hp)) {
                p = data;
                break;
            }
        }
        if(p!=null&&(!(p instanceof PengunjungNonMember)||!p.getNama().equalsIgnoreCase(calon.getNama())))throw new IllegalArgumentException("Nomor HP sudah digunakan identitas lain.");
        if(p==null) {
            p=calon;
            pengunjung.save(p);
            visitorSequence++;
        }
        return catat(p,keperluan);
    }
    private Kunjungan catat(Pengunjung p,String keperluan) {
        Kunjungan k=new Kunjungan(kunjungan.allocateId("V",String.format("V%03d",sequence)),p,LocalDateTime.now(),keperluan);
        kunjungan.save(k);
        sequence++;
        return k;
    }
}
