# Konsep PBO dan Jobsheet 14

## Pemetaan konsep
| Konsep | Implementasi |
|---|---|
| Class / Object | Buku, Reservasi, Ruangan, Kunjungan, Transaksi |
| Encapsulation | Field private; stok dikurangi lewat kurangiStok; status reservasi lewat setujui/tolak |
| Abstraction | Buku, Pembayaran, Pengunjung adalah abstract class |
| Inheritance | BukuJual/BukuKoleksi; PembayaranCash/PembayaranQris; PengunjungMember/PengunjungNonMember |
| Polymorphism / overriding | Pembayaran.prosesPembayaran dipanggil oleh TransaksiService; getJenisBuku dan getJenis oleh tabel |
| Interface | Repository<T>, Identified, Refreshable |
| Overloading | BukuService.cariBuku(String) dan cariBuku(String,Kategori,boolean) |
| Association | Reservasi memiliki Ruangan, Kunjungan memiliki Pengunjung |
| Composition | Transaksi memiliki List<DetailTransaksi> immutable |
| Exception | StokTidakCukupException, JadwalBentrokException, IllegalArgumentException |
| Collection | LinkedHashMap repository, Map keranjang, List transaksi |

## Class diagram konseptual (Mermaid)
```mermaid
classDiagram
Buku <|-- BukuKoleksi
Buku <|-- BukuJual
Buku --> Kategori
Pembayaran <|-- PembayaranCash
Pembayaran <|-- PembayaranQris
Pengunjung <|-- PengunjungMember
Pengunjung <|-- PengunjungNonMember
Transaksi "1" *-- "1..*" DetailTransaksi
Kunjungan --> Pengunjung
Reservasi --> Ruangan
Reservasi --> StatusReservasi
Repository <|.. InMemoryRepository
Repository <|.. JdbcRepository
UnitOfWork <|.. DatabaseConnection
JdbcRepository --> DatabaseConnection
BukuService --> Repository
TransaksiService --> BukuService
TransaksiService --> Repository
ReservasiService --> Repository
KunjunganService --> Repository
DashboardService --> BukuService
DashboardService --> TransaksiService
DashboardService --> ReservasiService
DashboardService --> KunjunganService
```

## Pengembangan PostgreSQL

`JdbcRepository<T>` dan `InMemoryRepository<T>` mengimplementasikan kontrak yang sama. Service menerima interface melalui constructor. `UnitOfWork` mengatur commit/rollback checkout dan persetujuan reservasi. Mapper membentuk subclass Buku dan Pengunjung dari data tabel. Query aktual berada di `repository/jdbc/JdbcRepositories.java`, `service/AuthService.java`, dan `config/DatabaseConnection.java`.

## Kartu studi kasus
| Isian | Studi kasus SIMART |
|---|---|
| Pilihan terbatas | Kategori buku, status, jenis pengunjung, metode pembayaran |
| Data banyak | Buku, keranjang, daftar reservasi, daftar kunjungan, riwayat transaksi |
| Aksi pada data terpilih | Edit/nonaktifkan buku, ubah/hapus item, setujui/tolak reservasi, detail kunjungan |
| Isian wajib | Judul/penulis, nominal dan jumlah, nama acara/jadwal, identitas/keperluan kunjungan |
| Validasi | Harga/stok nonnegatif, jumlah tidak melebihi stok, pembayaran cukup, tanggal/jam valid, alasan penolakan wajib, HP valid |

## Jawaban singkat jobsheet (sesuaikan setelah pengujian sendiri)
1. JComboBox dipilih untuk kategori, ruangan, dan status karena data memiliki pilihan terbatas. Radio button dikelompokkan untuk metode pembayaran dan jenis pengunjung; JTable menampilkan data dengan beberapa kolom.
2. Teks label, struktur tabel dan enabled awal ditentukan pada form. Pilihan awal, model data, dan enabled setelah seleksi diatur lewat kode karena mengikuti kondisi objek selama aplikasi berjalan.
3. Jumlah pembelian tidak boleh melebihi stok. Jika tidak valid, service/handler menampilkan JOptionPane dan transaksi tidak disimpan atau mengurangi stok.

## Daftar periksa untuk diverifikasi sendiri
- [ ] JComboBox dan JCheckBox/JRadioButton dengan ButtonGroup berfungsi.
- [ ] JDialog modal terbuka, data valid masuk, Cancel tidak mengubah data.
- [ ] JTable di ScrollPane diisi lewat DefaultTableModel, tombol aksi nonaktif hingga memilih baris.
- [ ] LayoutMatisseExample dan LayoutByCodeExample berjalan; bandingkan cara menyusun.
- [ ] Minimal tiga validasi dan konfirmasi sebelum tindakan penting.
- [ ] Screenshot layar dan dialog validasi diperiksa, ambil ulang screenshot NetBeans jika dosen meminta tab Design.
- [ ] Contoh terpandu Bank Mini tetap dikerjakan terpisah jika masih menjadi syarat jobsheet.
