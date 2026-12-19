-- SIMART Desktop: database khusus lokal. Setup dijalankan oleh Java, bukan DBeaver.
-- Jangan jalankan di database PBL/Supabase. Tidak mengandung DROP/TRUNCATE.
CREATE TABLE public.simart_meta (
    app varchar(50) PRIMARY KEY,
    version integer NOT NULL CHECK (version > 0)
);
CREATE SEQUENCE public.simart_id_seq START WITH 1000;
CREATE TABLE public.users (
    username varchar(50) PRIMARY KEY,
    nama varchar(100) NOT NULL,
    password_hash varchar(255) NOT NULL,
    role varchar(20) NOT NULL DEFAULT 'admin' CHECK (role = 'admin'),
    active boolean NOT NULL DEFAULT true
);
CREATE TABLE public.kategori (
    id_kategori varchar(40) PRIMARY KEY,
    nama_kategori varchar(100) NOT NULL CHECK (btrim(nama_kategori) <> '')
);
CREATE UNIQUE INDEX uq_kategori_nama ON public.kategori (lower(nama_kategori));
CREATE TABLE public.buku (
    id_buku varchar(40) PRIMARY KEY,
    id_kategori varchar(40) NOT NULL REFERENCES public.kategori(id_kategori),
    judul varchar(200) NOT NULL CHECK (btrim(judul) <> ''),
    penulis varchar(150) NOT NULL CHECK (btrim(penulis) <> ''),
    bisa_dijual boolean NOT NULL,
    harga numeric(16,2), stok integer, kondisi varchar(10), active boolean NOT NULL DEFAULT true,
    CHECK ((bisa_dijual AND harga IS NOT NULL AND harga >= 0 AND stok IS NOT NULL AND stok >= 0 AND kondisi IS NOT NULL AND kondisi IN ('Baru','Bekas'))
        OR (NOT bisa_dijual AND harga IS NULL AND stok IS NULL AND kondisi IS NULL))
);
CREATE TABLE public.tempat (
    id_tempat varchar(40) PRIMARY KEY,
    nama_tempat varchar(100) NOT NULL UNIQUE,
    kapasitas integer NOT NULL CHECK (kapasitas > 0)
);
CREATE TABLE public.reservasi (
    id_reservasi varchar(40) PRIMARY KEY,
    id_tempat varchar(40) NOT NULL REFERENCES public.tempat(id_tempat),
    nama_acara varchar(150) NOT NULL,
    penanggung_jawab varchar(100) NOT NULL,
    kontak_wa varchar(20) NOT NULL CHECK (kontak_wa ~ '^08[0-9]{8,11}$'),
    tanggal_acara date NOT NULL, jam_mulai time NOT NULL, jam_selesai time NOT NULL,
    status_reservasi varchar(20) NOT NULL DEFAULT 'MENUNGGU' CHECK (status_reservasi IN ('MENUNGGU','DISETUJUI','DITOLAK')),
    alasan_penolakan text NOT NULL DEFAULT '',
    CHECK (jam_selesai > jam_mulai),
    CHECK (status_reservasi <> 'DITOLAK' OR btrim(alasan_penolakan) <> '')
);
-- Index mendukung pemeriksaan bentrok reservasi.
-- Use an application transaction/advisory lock for approval and automatic rejection.
CREATE INDEX idx_reservasi_jadwal ON public.reservasi (id_tempat,tanggal_acara,jam_mulai,jam_selesai) WHERE status_reservasi='DISETUJUI';
CREATE TABLE public.pengunjung (
    id_pengunjung varchar(40) PRIMARY KEY,
    nama_pengunjung varchar(100) NOT NULL CHECK (btrim(nama_pengunjung) <> ''),
    no_hp varchar(20) NOT NULL UNIQUE CHECK (no_hp ~ '^08[0-9]{8,11}$'),
    jenis varchar(20) NOT NULL CHECK (jenis IN ('Member','Nonmember'))
);
CREATE TABLE public.buku_tamu (
    id_buku_tamu varchar(40) PRIMARY KEY,
    id_pengunjung varchar(40) NOT NULL REFERENCES public.pengunjung(id_pengunjung),
    waktu timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
    keperluan text NOT NULL CHECK (btrim(keperluan) <> '')
);
CREATE TABLE public.transaksi_penjualan (
    id_transaksi varchar(40) PRIMARY KEY,
    kasir_username varchar(50) NOT NULL REFERENCES public.users(username),
    nama_pembeli varchar(100) NOT NULL,
    metode_transaksi varchar(20) NOT NULL CHECK (metode_transaksi IN ('Cash','QRIS manual')),
    tanggal_transaksi timestamp NOT NULL,
    total_bayar numeric(18,2) NOT NULL CHECK (total_bayar >= 0),
    kembalian numeric(18,2) NOT NULL CHECK (kembalian >= 0)
);
CREATE TABLE public.detail_transaksi_penjualan (
    id_transaksi varchar(40) NOT NULL REFERENCES public.transaksi_penjualan(id_transaksi),
    id_buku varchar(40) NOT NULL REFERENCES public.buku(id_buku),
    judul_snapshot varchar(200) NOT NULL,
    harga_satuan numeric(16,2) NOT NULL CHECK (harga_satuan >= 0),
    jumlah_beli integer NOT NULL CHECK (jumlah_beli > 0),
    PRIMARY KEY (id_transaksi,id_buku)
);
CREATE INDEX idx_buku_kategori ON public.buku(id_kategori);
CREATE INDEX idx_kunjungan_waktu ON public.buku_tamu(waktu);
CREATE INDEX idx_transaksi_waktu ON public.transaksi_penjualan(tanggal_transaksi);
