package id.ac.polinema.simart.model;
public abstract class Pengunjung implements Identified {
    private final String id,nama,noHp;
    protected Pengunjung(String id,String nama,String noHp) {
        if(nama==null||nama.isBlank()||noHp==null||!noHp.matches("08[0-9]{8,11}"))throw new IllegalArgumentException("Nama dan nomor HP 08... yang valid wajib diisi.");
        this.id=id;
        this.nama=nama.trim();
        this.noHp=noHp;
    }
    public String getId() {
        return id;
    }
    public String getNama() {
        return nama;
    }
    public String getNoHp() {
        return noHp;
    }
    public abstract String getJenis();
    public String toString() {
        return nama+" ("+noHp+")";
    }
}
