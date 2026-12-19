package id.ac.polinema.simart.model;
import java.time.*;
import java.util.Objects;
public final class Reservasi implements Identified {
    private final String id, acara, pemohon, kontak;
    private final Ruangan ruangan;
    private final LocalDate tanggal;
    private final LocalTime mulai, selesai;
    private StatusReservasi status=StatusReservasi.MENUNGGU;
    private String alasan="";
    public Reservasi(String id,String acara,String pemohon,String kontak,Ruangan ruangan,LocalDate tanggal,LocalTime mulai,LocalTime selesai) {
        if(acara==null||acara.isBlank()||pemohon==null||pemohon.isBlank()||kontak==null||!kontak.matches("08[0-9]{8,11}"))throw new IllegalArgumentException("Nama acara, pemohon dan nomor HP 08... yang valid wajib diisi.");
        if(tanggal==null||mulai==null||selesai==null||!selesai.isAfter(mulai))throw new IllegalArgumentException("Jam selesai harus sesudah jam mulai.");
        this.id=id;
        this.acara=acara.trim();
        this.pemohon=pemohon.trim();
        this.kontak=kontak;
        this.ruangan=Objects.requireNonNull(ruangan);
        this.tanggal=tanggal;
        this.mulai=mulai;
        this.selesai=selesai;
    }
    public String getId() {
        return id;
    }
    public String getAcara() {
        return acara;
    }
    public String getPemohon() {
        return pemohon;
    }
    public String getKontak() {
        return kontak;
    }
    public Ruangan getRuangan() {
        return ruangan;
    }
    public LocalDate getTanggal() {
        return tanggal;
    }
    public LocalTime getMulai() {
        return mulai;
    }
    public LocalTime getSelesai() {
        return selesai;
    }
    public StatusReservasi getStatus() {
        return status;
    }
    public String getAlasan() {
        return alasan;
    }
    public boolean bentrok(Reservasi r) {
        return ruangan.id().equals(r.ruangan.id())&&tanggal.equals(r.tanggal)&&mulai.isBefore(r.selesai)&&selesai.isAfter(r.mulai);
    }
    private void wajibMenunggu() {
        if(status!=StatusReservasi.MENUNGGU)throw new IllegalStateException("Reservasi sudah diproses.");
    }
    public void setujui() {
        wajibMenunggu();
        status=StatusReservasi.DISETUJUI;
    }
    public void tolak(String alasan) {
        wajibMenunggu();
        if(alasan==null||alasan.isBlank())throw new IllegalArgumentException("Alasan penolakan wajib diisi.");
        this.alasan=alasan.trim();
        status=StatusReservasi.DITOLAK;
    }
}
