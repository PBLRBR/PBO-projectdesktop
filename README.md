# SIMART Desktop 2.0 — NetBeans Matisse dan PostgreSQL lokal

Aplikasi tugas kelompok PBO Rumah Budaya Ratna. Java 17+, Swing, NetBeans Matisse, Maven, JDBC, dan PostgreSQL. Menggunakan database terpisah dari SIMART web/Supabase. Empat modul dipertahankan. GUI disederhanakan memakai tampilan standar Java Swing seperti starter Bank Mini, tanpa tema warna atau font khusus.

## Cara menjalankan (tanpa DBeaver)

1. Ekstrak ZIP. Instal JDK 17+ dan PostgreSQL lokal, pastikan service aktif.
2. Buka `config/database.properties` di sebelah pom.xml. Isi db.password dengan password PostgreSQL sendiri (bukan password admin SIMART). Jika file tidak ada setelah clone Git, salin database.properties.example menjadi database.properties. Untuk karakter backslash dalam password, tulis dua backslash sesuai format Java Properties.
3. Buka project di NetBeans, Clean and Build, lalu Run Project. Alternatif: Jalankan.bat menggunakan JAR yang sudah dibangun dan menyiapkan driver (internet untuk unduhan awal).
4. Aplikasi langsung menghubungkan PostgreSQL lokal dan menampilkan LoginFrame jika berhasil. Database simart_desktop dan tabel dibuat otomatis jika belum ada; akun DB perlu izin yang sesuai. Data lama tidak di-reset.
5. Login awal: admin / admin123. Tidak ada dialog input koneksi atau mode demo pada startup. Repository memori dipertahankan untuk tes yang sudah ada.

Jangan commit config/database.properties. File ini menyimpan password dalam teks biasa secara lokal. Jangan gunakan database produksi.

## Buka di NetBeans

- File > Open Project > pilih folder SIMART-Desktop yang berisi pom.xml.
- Run Project (F6), main class `id.ac.polinema.simart.Main`. Maven mengambil dependency pgJDBC saat pertama build. Untuk CLI: `mvn clean package` dan `mvn exec:java`.
- File `.form` dan `.java` berpasangan. Buka tab Design untuk layout, Source untuk logika. Jangan edit bagian Generated Code manual. GUI tetap mengikuti starter.
- Buka `LoginFrame.java`, `BukuPanel.java`, `KasirPanel.java`, `ReservasiPanel.java` atau `BukuTamuPanel.java` pada package `id.ac.polinema.simart.ui`. DashboardFrame adalah kerangka; panel isinya dipasang lewat kode saat aplikasi berjalan. Untuk mendesain isi dashboard, buka `DashboardPanel.java` tersendiri.
- Semua 48 aksi komponen kini terdaftar pada Events > actionPerformed dan method `...ActionPerformed` seperti starter. Klik ganda tombol di Design untuk menuju handler. Listener seleksi tabel dan pengisian data dinamis tetap melalui kode.
- Metadata layout FlowLayout/GridLayout sudah diperbaiki ke format Matisse. Header tabel dan beberapa properti statis mengikuti file form. Data tabel/combobox tetap berasal dari service. Jika mengubah jumlah atau urutan kolom tabel, sesuaikan kode pengisian baris dan pemilihan ID.
- Uji tab Design pertama: buka KasirPanel, ganti teks tombol melalui Properties, simpan, Clean and Build, lalu Run Project. Kembalikan teks bila perlu. Jika muncul peringatan Form Loaded With Errors, pilih Cancel (jangan Allow Editing), lalu lihat Show Exceptions. NetBeans 31 belum tersedia untuk pengujian langsung.
- `Jalankan.bat` menjalankan JAR di folder dist, bukan source terbaru. Setelah mengubah source, gunakan Run Project NetBeans atau `Build-dan-Uji.bat` untuk membangun ulang JAR. JDK harus tersedia pada PATH.
- Driver: `org.postgresql:postgresql:42.7.15` (rilis keamanan 23 November 2026, https://jdbc.postgresql.org/). Tidak ada library GUI eksternal, ORM, atau framework web.

## File SQL di dalam ZIP

`database/01_schema.sql`: 9 tabel bisnis, 1 tabel metadata setup dan 1 sequence. PK, FK, unique, check dan index.
`database/02_seed.sql`: akun admin hash PBKDF2-HMAC-SHA256, 4 buku, 3 kategori, 3 ruang, 2 pengajuan, dan contoh kunjungan.
`database/03_verifikasi.sql`: query read-only opsional untuk live query/pemeriksaan.

Schema dan seed juga ada di `src/main/resources/database/` dan dikemas dalam JAR. **Aplikasi menjalankan salinan resource itu**, bukan file di folder database luar. Kedua salinan identik pada distribusi ini. Jika mengubah SQL saat pengembangan, perbarui resource dan salinan dokumentasinya. Setup versi 1 dijalankan dalam satu transaction setelah CREATE DATABASE dan hanya sekali; tidak menerapkan perubahan schema secara otomatis setelah versi 1 terpasang. Jangan menjalankan file 01/02 pada DB yang sudah diinisialisasi.

## Arsitektur PBO

`Main -> LoginFrame -> DashboardFrame -> Panel/Dialog -> Service -> Repository<T> -> Model`

`AppContext` menginjeksikan `JdbcRepository<T>` pada mode PostgreSQL dan `InMemoryRepository<T>` pada pengujian. `JdbcRepositories` mendefinisikan mapper dan query tiap entitas. `DatabaseConnection` mengimplementasikan `UnitOfWork` untuk menyatukan operasi bisnis dalam transaksi; `PreparedStatement` digunakan untuk nilai input. ID baru berasal dari sequence database. Checkout menyimpan header/detail invoice dan stok dalam satu transaksi; persetujuan reservasi serta penolakan otomatis juga atomik. PostgreSQL advisory transaction lock menyerialisasi mutasi aplikasi desktop agar checkout/approval melalui aplikasi tidak saling bertabrakan. Constraint DB menjaga FK, nominal dan stok. Ini bukan pengganti constraint exclusion untuk penulis data lain yang tidak menggunakan lock tersebut.

Empat pilar OOP tetap dipakai: abstract class Buku/Pembayaran/Pengunjung, inheritance, method overriding/polymorphism, encapsulation stok dan status, interface Repository dan UnitOfWork. Tidak ada perubahan pada tujuan tugas empat anggota. Model reservasi admin mencatat pemohon secara manual, pengunjung member disimpan sebagai data anggota pada tabel pengunjung; tabel users khusus login admin. Tidak menggunakan skema web persis atau data asli klien.

## Uji yang bisa dilakukan di laptop

1. Jalankan `Jalankan.bat`, login, tambah buku harga 40.000 stok 5, lalu checkout 2 buku bayar 100.000. Hasil: total 80.000, kembalian 20.000, stok 3.
2. Keluar dari aplikasi, jalankan kembali. Pastikan buku, stok, riwayat invoice dan statistik tetap ada.
3. Buat dua reservasi ruang/tanggal/jam bertabrakan, setujui salah satu, periksa yang lain ditolak. Buat pengajuan bentrok susulan, persetujuan harus ditolak.
4. Catat kunjungan member dan nonmember, buka dashboard, restart dan cek riwayat.
5. Jalankan `Uji-PostgreSQL.bat` dari terminal untuk uji integrasi otomatis (password DB diketik dengan input tersembunyi). Skrip membuat/menggunakan **simart_desktop_test**, BUKAN simart_desktop, menambah data uji unik, dan tidak menghapus data. Menguji login database, restart konteks, rollback setelah error SQL, invoice, stok, reservasi dan kunjungan.
6. `Build-dan-Uji.bat` membangun ulang source/JAR dan menjalankan tes regresi memori bisnis dan GUI, tidak menjalankan tes PostgreSQL tanpa persetujuan.

## Batasan dan status verifikasi

- Ditujukan untuk tugas PBO lokal/satu operator. Akun admin awal bersifat demo. DB password disimpan di config/database.properties lokal yang diabaikan Git, bukan source Java. Untuk distribusi production gunakan akun DB terbatas, akun aplikasi individual, autentikasi lebih lengkap dan backend API, bukan koneksi superuser langsung.
- QRIS manual, invoice hanya tampil/riwayat, tidak ada CMS, registrasi, reset email atau pencetakan fisik. Operasi GUI setelah setup masih sinkron di Swing EDT untuk scope akademik lokal; koneksi lambat bisa membuat GUI menunggu. Pengeditan stok master dari beberapa aplikasi secara bersamaan belum memakai optimistic locking; jangan menggunakannya sebagai POS multi-kasir production. Tidak ada idempotency untuk retry setelah gangguan jaringan pada commit.
- Hasil versi sebelumnya: Javac `--release 17`, pengujian bisnis memori 30/30 dan GUI Swing 14 pemeriksaan lulus. Lihat docs/HASIL-UJI.txt untuk catatan revisi. JAR baru sudah dibangun. Hash seed dan struktur file diperiksa. Ke-13 file `.form` telah diperbaiki; kesesuaian komponen, field, layout, generics dan 48 event handler telah diperiksa statis. Tab Design dan regenerasi kode langsung oleh NetBeans belum diuji. Screenshot di docs/screenshots telah diambil ulang setelah revisi GUI sederhana, dalam mode memori, bukan bukti koneksi database.
- PostgreSQL server, Maven, dan driver pgJDBC tidak tersedia pada lingkungan pembuatan. Unduhan driver dari container terhalang akses jaringan. Oleh karena itu **setup SQL, operasi JDBC end-to-end, tes integrasi PostgreSQL dan skrip Windows belum diuji secara langsung**. Tes tersebut disediakan untuk dijalankan pada laptop yang mempunyai PostgreSQL. Jangan menyatakan koneksi DB sudah lulus sebelum hasil uji lokal.

## Revisi Java dasar

Perhitungan, pencarian, dan filter yang sebelumnya memakai Stream API kini menggunakan for, if dan ArrayList. Struktur package, API model, JDBC, transaksi, SQL, autentikasi, dan form NetBeans dipertahankan. Isi config/database.properties dengan password PostgreSQL lokal sebelum Run Project.
