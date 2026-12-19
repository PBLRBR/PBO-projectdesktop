package id.ac.polinema.simart.model;
public record Ruangan(String id,String nama,int kapasitas) implements Identified {
    public Ruangan {
        if(nama==null||nama.isBlank()||kapasitas<=0)throw new IllegalArgumentException("Ruangan tidak valid.");
    }
    public String getId() {
        return id;
    }
    @Override public String toString() {
        return nama+" ("+kapasitas+" orang)";
    }
}
