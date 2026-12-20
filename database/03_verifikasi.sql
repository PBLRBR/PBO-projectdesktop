-- OPSIONAL, untuk demo/live query. Tidak perlu dijalankan agar aplikasi bekerja.
SELECT current_database();
SELECT id_buku, judul, stok, active FROM public.buku ORDER BY id_buku;
SELECT v.id_buku_tamu, p.nama_pengunjung, p.jenis, v.waktu, v.keperluan
FROM public.buku_tamu v JOIN public.pengunjung p USING(id_pengunjung);
SELECT r.id_reservasi,r.nama_acara,t.nama_tempat,r.tanggal_acara,r.jam_mulai,r.jam_selesai,r.status_reservasi
FROM public.reservasi r JOIN public.tempat t USING(id_tempat);
SELECT t.id_transaksi,t.nama_pembeli,t.total_bayar, SUM(d.harga_satuan*d.jumlah_beli) AS total_detail
FROM public.transaksi_penjualan t JOIN public.detail_transaksi_penjualan d USING(id_transaksi)
GROUP BY t.id_transaksi,t.nama_pembeli,t.total_bayar;
-- Hasil yang diharapkan: 0 baris.
SELECT * FROM public.buku WHERE stok < 0;
SELECT a.id_reservasi,b.id_reservasi FROM public.reservasi a JOIN public.reservasi b
ON a.id_tempat=b.id_tempat AND a.tanggal_acara=b.tanggal_acara AND a.id_reservasi<b.id_reservasi
AND a.jam_mulai<b.jam_selesai AND a.jam_selesai>b.jam_mulai
WHERE a.status_reservasi='DISETUJUI' AND b.status_reservasi='DISETUJUI';
