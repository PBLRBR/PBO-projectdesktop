package id.ac.polinema.simart.model;
import java.util.Objects;
public abstract class Buku implements Identified {
    private final String id;
    private final String judul, penulis;
    private final Kategori kategori;
    private boolean active = true;
    protected Buku(String id, String judul, String penulis, Kategori kategori) {
        if (id == null || id.isBlank() || judul == null || judul.isBlank() || penulis == null || penulis.isBlank()) throw new IllegalArgumentException("ID, judul dan penulis wajib diisi.");
        this.id=id;
        this.judul=judul.trim();
        this.penulis=penulis.trim();
        this.kategori=Objects.requireNonNull(kategori,"Kategori wajib dipilih.");
    }
    public String getId() {
        return id;
    }
    public String getJudul() {
        return judul;
    }
    public String getPenulis() {
        return penulis;
    }
    public Kategori getKategori() {
        return kategori;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean value) {
        active=value;
    }
    public abstract String getJenisBuku();
    @Override public String toString() {
        return judul + " (" + id + ")";
    }
}
