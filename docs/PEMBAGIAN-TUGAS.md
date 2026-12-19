# Pembagian tugas kelompok (4 anggota)

| Anggota | Modul | File utama | Skenario presentasi |
|---|---|---|---|
| 1 | Master Buku dan Kategori | Buku, BukuKoleksi, BukuJual, Kategori, BukuService, BukuPanel, BukuDialog | Tambah buku jual, edit, pencarian, soft delete/pulihkan, validasi stok negatif |
| 2 | Kasir Penjualan | Transaksi, DetailTransaksi, Pembayaran, PembayaranCash, PembayaranQris, TransaksiService, KasirPanel, InvoiceDialog, RiwayatDialog | Cash, QRIS, kurang bayar, stok berkurang, buka invoice lama |
| 3 | Reservasi | Ruangan, Reservasi, StatusReservasi, ReservasiService, JadwalBentrokException, ReservasiPanel, ReservasiDialog | Tambah pengajuan, tolak jam salah, setujui, bentrok, alasan penolakan |
| 4 | Buku Tamu, Login, Dashboard | Pengunjung dan subclass, Kunjungan, Admin, KunjunganService, AuthService, DashboardService, LoginFrame, BukuTamuPanel, KunjunganDialog, DashboardPanel | Login, catat member/nonmember, filter, identitas duplikat, statistik terbaru |

Bersama: Main, AppContext, Identified, Repository, InMemoryRepository, JdbcRepository, JdbcRepositories, UnitOfWork, DatabaseConnection, schema/seed SQL, DashboardFrame, Ui, Refreshable, integrasi dan pengujian. Setiap anggota juga memahami query repository untuk modulnya. Masing-masing anggota harus memahami dan dapat menjelaskan kode model, service, GUI dan validasi modulnya. Pembagian ini adalah rencana belajar dan kontribusi berikutnya, bukan klaim empat orang telah mengerjakan file secara independen.

## Alur demo terintegrasi
1. Login sebagai admin.
2. Tambah buku jual dengan harga Rp40.000 dan stok 5 melalui Master Buku.
3. Pilih buku tadi di Kasir, beli 2, bayar tunai Rp100.000. Total Rp80.000, kembali Rp20.000, stok menjadi 3.
4. Buka Master Buku dan lihat stok terbaru; buka riwayat transaksi dan lihat invoice.
5. Buka Reservasi. Dua contoh pengajuan bentrok telah disediakan untuk besok. Setujui salah satu, lihat pengajuan lain ditolak otomatis. Tambah pengajuan dengan jam salah dan pastikan ditolak.
6. Catat kunjungan member dan nonmember, lalu kembali ke Dashboard. Pendapatan, kunjungan, buku, dan jumlah pengajuan menunggu berubah mengikuti data.
