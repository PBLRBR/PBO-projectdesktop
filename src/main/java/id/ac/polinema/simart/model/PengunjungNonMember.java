package id.ac.polinema.simart.model;
public final class PengunjungNonMember extends Pengunjung {
    public PengunjungNonMember(String id,String nama,String hp) {
        super(id,nama,hp);
    }
    public String getJenis() {
        return "Nonmember";
    }
}
