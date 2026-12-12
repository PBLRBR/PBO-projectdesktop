package id.ac.polinema.simart.model;
public record Kategori(String id, String nama) implements Identified {
    public Kategori {
        if (id == null || id.isBlank() || nama == null || nama.isBlank()) throw new IllegalArgumentException("Kategori wajib diisi.");
    }
    public String getId() {
        return id;
    }
    @Override public String toString() {
        return nama;
    }
}
