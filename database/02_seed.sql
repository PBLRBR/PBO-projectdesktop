-- Data dummy. Hanya dijalankan pada instalasi pertama.
-- Login aplikasi demo: admin / admin123 (PBKDF2-HMAC-SHA256).
INSERT INTO public.users(username,nama,password_hash) VALUES ('admin','Administrator','pbkdf2$600000$jLFNf/3bHa3rJBvACwqG6w==$tFV5sk7paPYritJPg8d1KWU3On8YsKXP/IUpfvnMM48=');
INSERT INTO public.kategori VALUES ('K1','Sastra'),('K2','Budaya'),('K3','Puisi');
INSERT INTO public.buku VALUES
('B001','K1','Kumpulan Cerita Pagi','Penulis Demo',true,45000,15,'Baru',true),
('B002','K3','Puisi di Ruang Hening','Penulis Demo',true,50000,8,'Baru',true),
('B003','K2','Arsip Budaya Malang','Penulis Demo',false,NULL,NULL,NULL,true),
('B004','K1','Kisah dari Masa Silam','Penulis Demo',true,30000,2,'Bekas',true);
INSERT INTO public.tempat VALUES ('T01','Ruang Anno',40),('T02','Ruang Diskusi',20),('T03','Halaman Rumah',60);
INSERT INTO public.reservasi(id_reservasi,id_tempat,nama_acara,penanggung_jawab,kontak_wa,tanggal_acara,jam_mulai,jam_selesai) VALUES
('R001','T01','Diskusi Sastra','Andi Demo','081200000001',CURRENT_DATE+1,'09:00','11:00'),
('R002','T01','Lokakarya Menulis','Sinta Demo','081200000002',CURRENT_DATE+1,'10:00','12:00');
INSERT INTO public.pengunjung VALUES ('M001','Andi Demo','081200000001','Member'),('M002','Sinta Demo','081200000002','Member'),('P001','Budi Demo','081200000003','Nonmember');
INSERT INTO public.buku_tamu VALUES ('V001','M001',CURRENT_TIMESTAMP,'Membaca buku'),('V002','P001',CURRENT_TIMESTAMP,'Melihat koleksi');
INSERT INTO public.simart_meta VALUES ('SIMART Desktop',1);
