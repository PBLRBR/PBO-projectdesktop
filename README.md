# SIMART Desktop

SIMART Desktop adalah aplikasi Java Swing untuk membantu pengelolaan Rumah Budaya Ratna. Aplikasi ini dibuat sebagai proyek kelompok mata kuliah PBO.

## Fitur

- Login admin
- Pengelolaan buku dan kategori
- Transaksi penjualan dan invoice
- Reservasi ruangan
- Pencatatan kunjungan
- Dashboard ringkasan data

## Teknologi

- Java 17
- Java Swing dan NetBeans
- Maven
- PostgreSQL dan JDBC

## Menjalankan aplikasi

1. Pastikan JDK 17, PostgreSQL, dan NetBeans sudah terpasang.
2. Pastikan layanan PostgreSQL sedang berjalan.
3. Salin `config/database.properties.example` menjadi `config/database.properties`.
4. Isi password PostgreSQL di `config/database.properties`.
5. Buka folder proyek yang berisi `pom.xml` di NetBeans.
6. Pilih **Clean and Build**, lalu **Run Project**.

Saat pertama dijalankan, aplikasi menyiapkan database dan tabel SIMART jika belum tersedia. Jangan jalankan konfigurasi ini pada database yang sudah berisi data lain.

Login awal:

- Username: `admin`
- Password: `admin123`

File `config/database.properties` berisi pengaturan lokal dan tidak boleh diunggah ke GitHub. File `.java` dan `.form` yang memiliki nama sama digunakan bersama untuk kode dan desain form NetBeans.