package id.ac.polinema.simart.service;
import id.ac.polinema.simart.model.*;
import id.ac.polinema.simart.repository.Repository;
import id.ac.polinema.simart.repository.UnitOfWork;
import id.ac.polinema.simart.exception.JadwalBentrokException;
import java.time.*;
import java.util.*;
public final class ReservasiService {
    private final Repository<Reservasi> reservasi;
    private final Repository<Ruangan> ruangan;
    private final UnitOfWork work;
    private int sequence=1;
    public ReservasiService(Repository<Reservasi> r,Repository<Ruangan> t) {
        this(r,t,UnitOfWork.MEMORY);
    }
    public ReservasiService(Repository<Reservasi> r,Repository<Ruangan> t,UnitOfWork work) {
        this.work=work;
        reservasi=r;
        ruangan=t;
    }
    public List<Ruangan> ruangan() {
        return ruangan.findAll();
    }
    public List<Reservasi> semua() {
        return reservasi.findAll();
    }
    public Reservasi cari(String id) {
        Reservasi r=reservasi.findById(id);
        if(r==null)throw new IllegalArgumentException("Reservasi tidak ditemukan.");
        return r;
    }
    public String nextId() {
        return reservasi.persistent()?"Otomatis saat simpan":String.format("R%03d",sequence);
    }
    public Reservasi tambah(String acara,String pemohon,String kontak,Ruangan ruang,LocalDate tanggal,LocalTime mulai,LocalTime selesai) {
        return work.execute(()->tambahInternal(acara,pemohon,kontak,ruang,tanggal,mulai,selesai));
    }
    private Reservasi tambahInternal(String acara,String pemohon,String kontak,Ruangan ruang,LocalDate tanggal,LocalTime mulai,LocalTime selesai) {
        if(ruang==null||ruangan.findById(ruang.id())==null)throw new IllegalArgumentException("Pilih ruangan.");
        Reservasi r=new Reservasi(reservasi.allocateId("R",String.format("R%03d",sequence)),acara,pemohon,kontak,ruang,tanggal,mulai,selesai);
        wajibMasaDepan(r);
        reservasi.save(r);
        sequence++;
        return r;
    }
    private void wajibMasaDepan(Reservasi r) {
        if(!LocalDateTime.of(r.getTanggal(),r.getMulai()).isAfter(LocalDateTime.now()))throw new IllegalArgumentException("Jadwal mulai harus di masa depan.");
    }
    public void setujui(String id)throws JadwalBentrokException {
        work.execute(()->{setujuiInternal(id);return null;});
    }
    private void setujuiInternal(String id)throws JadwalBentrokException {
        Reservasi r=cari(id);
        wajibMasaDepan(r);
        for(Reservasi x:semua())if(!x.getId().equals(id)&&x.getStatus()==StatusReservasi.DISETUJUI&&r.bentrok(x))throw new JadwalBentrokException("Jadwal bentrok dengan "+x.getAcara());
        r.setujui(); reservasi.save(r);
        for(Reservasi x:semua())if(x.getStatus()==StatusReservasi.MENUNGGU&&r.bentrok(x)){
            x.tolak("Bentrok dengan reservasi "+r.getId()+" yang disetujui."); reservasi.save(x);
        }
    }
    public void tolak(String id,String alasan) {
        work.execute(()->{Reservasi r=cari(id);r.tolak(alasan);reservasi.save(r);return null;});
    }
}
