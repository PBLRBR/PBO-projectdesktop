package id.ac.polinema.simart.model;
public final class BukuKoleksi extends Buku {
    public BukuKoleksi(String id,String judul,String penulis,Kategori kategori) {
        super(id,judul,penulis,kategori);
    }
    @Override public String getJenisBuku() {
        return "Koleksi";
    }
}
