# SIMART Desktop

Aplikasi Java Swing untuk pengelolaan Rumah Budaya Ratna. Versi ini memakai database PostgreSQL yang sudah ada di Supabase.

## Menjalankan

1. Pastikan JDK 17 dan Maven tersedia.
2. Salin `config/database.properties.example` menjadi `config/database.properties`.
3. Isi host, username, dan password PostgreSQL dari **Supabase Dashboard → Connect → Session pooler**. Gunakan port `5432`, database `postgres`, dan SSL `require`.
4. Pastikan tabel Supabase yang dipakai aplikasi sudah tersedia dan akun admin sudah ada di tabel `public.users` dengan password bcrypt.
5. Buka proyek di NetBeans atau jalankan dari Maven.

Aplikasi hanya mencoba koneksi. Aplikasi tidak membuat, mengubah, atau mengisi tabel Supabase. Jangan menjalankan script setup database lokal pada project Supabase.

Password di `config/database.properties` hanya untuk komputer lokal dan tidak boleh di-commit.
Password tersebut adalah password role PostgreSQL untuk membuka koneksi. Saat login di aplikasi, gunakan email dan password akun admin yang tersimpan di `public.users`.

Skema Supabase yang dipakai tidak menyimpan nilai kembalian transaksi. Nilai kembalian tampil saat transaksi baru selesai, tetapi tidak dapat dipulihkan dari riwayat setelah aplikasi dibuka ulang.

## Teknologi

- Java 17 dan Swing
- Maven
- PostgreSQL JDBC
- Supabase PostgreSQL Session Pooler
