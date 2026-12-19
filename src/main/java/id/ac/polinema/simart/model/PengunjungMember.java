package id.ac.polinema.simart.model;
public final class PengunjungMember extends Pengunjung {
    public PengunjungMember(String id,String nama,String hp) {
        super(id,nama,hp);
    }
    public String getJenis() {
        return "Member";
    }
}
