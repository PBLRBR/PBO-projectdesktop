package id.ac.polinema.simart;

import id.ac.polinema.simart.repository.InMemoryRepository;
import id.ac.polinema.simart.service.BukuService;

public final class AppContext {
    public final BukuService buku;

    public AppContext() {
        buku = new BukuService(
                new InMemoryRepository<>(),
                new InMemoryRepository<>()
        );

        buku.tambahKategori("Sastra");
        buku.tambahKategori("Budaya");
        buku.tambahKategori("Puisi");
    }
}