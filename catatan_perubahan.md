# Catatan Perubahan Aplikasi

Dokumen ini merangkum perubahan penting pada aplikasi SIMRS Khanza. Isinya difokuskan pada fitur baru, perbaikan besar, dan integrasi yang berdampak pada penggunaan sehari-hari.

## Gambaran Singkat

Pembaruan periode 13 November sampai 3 Desember 2026 berfokus pada:

- peningkatan integrasi **SatuSehat**;
- penambahan modul pelayanan klinis, rekam medis, dan pengendalian infeksi;
- peningkatan fitur **live chat**, registrasi, rawat jalan, rawat inap, dan IGD;
- penambahan pemantauan **Task ID Mobile JKN**;
- pembaruan hak akses pengguna dan tampilan menu aplikasi.

## Modul dan Fitur Baru

### Modul PCRA / ICRA

Ditambahkan rangkaian modul untuk pengendalian risiko infeksi dan keselamatan:

- Kelas kewaspadaan ICRA;
- Matriks kelas kewaspadaan ICRA;
- Pengkajian risiko pengendalian infeksi;
- Item monitoring ICRA;
- Monitoring pengendalian infeksi.

Menu modul ini tersedia pada halaman utama dan pengaturan hak akses pengguna.

### Dokumen dan Layanan Klinis Baru

Penambahan formulir serta laporan untuk memperlengkap dokumentasi pelayanan:

- Resume hasil persalinan TOLAC;
- Laporan reaksi transfusi;
- Penilaian **GRACE Score**;
- Penilaian **BISHOP Score**;
- Profil ringkas rawat jalan;
- Hasil USG kepala;
- Hasil USG mammae;
- Hasil USG testis;
- Hasil pemeriksaan spirometri;
- Penilaian awal medis rawat jalan gigi dan mulut;
- Laporan monitoring efek samping obat (MESO);
- Surat kesediaan menunggu di IGD/UGD;
- Surat pernyataan bersedia dirujuk;
- Panel odontogram.

Modul-modul tersebut telah dihubungkan ke menu utama serta halaman rawat jalan dan rawat inap sesuai kebutuhan.

### Modul Integrasi SatuSehat

Integrasi SatuSehat semakin lengkap, antara lain untuk:

- pengiriman dan pemantauan klaim;
- pengiriman DICOM berkas dan router;
- pengiriman Composition RME;
- pengiriman observation TTV dan hasil pemeriksaan;
- pemetaan diet;
- pemetaan KPTL untuk tindakan dan kamar;
- pemetaan practitioner dan organisasi;
- pemantauan pengiriman data.

Bagian ini mencakup penambahan hak akses khusus agar proses integrasi dapat dibatasi per pengguna.

## Peningkatan Modul Utama

### Rawat Jalan

- Penambahan menu formulir klinis baru pada halaman rawat jalan;
- Integrasi USG, spirometri, MESO, skor GRACE, skor BISHOP, reaksi transfusi, dan profil ringkas;
- Penyempurnaan pencarian formulir berdasarkan hak akses pengguna.

### Rawat Inap

- Penambahan menu hasil pemeriksaan klinis untuk layanan rawat inap;
- Integrasi formulir persalinan TOLAC, reaksi transfusi, USG, spirometri, dan MESO;
- Penyesuaian akses menu agar hanya muncul bagi pengguna yang berwenang.

### Registrasi dan IGD

- Penambahan pemantauan Task ID Mobile JKN;
- Perbaikan alur penampilan dan pencatatan Task ID;
- Penambahan dan pembaruan formulir penilaian IGD;
- Perbaikan tampilan serta ukuran menu pada beberapa dialog layanan.

### Live Chat

- Perbaikan tampilan dan alur live chat petugas;
- Perbaikan pesan yang tidak tampil;
- Perbaikan pemrosesan dan pembaruan percakapan;
- Penyempurnaan tampilan agar lebih mudah digunakan.

### Manajemen Pengguna

- Penambahan hak akses untuk modul PCRA/ICRA;
- Penambahan hak akses untuk formulir klinis, surat, USG, spirometri, MESO, dan integrasi SatuSehat;
- Penyempurnaan penyalinan hak akses antar pengguna;
- Pengaturan pengiriman klaim dan pemetaan data SatuSehat dapat dilakukan secara terpisah.

## Perbaikan dan Pembaruan Lain

- Perbaikan penampilan dan cetak SEP;
- Perbaikan alur `BPJSTaskIDMobileJKN`;
- Perbaikan pemindahan ikon menu dan pemantauan task;
- Penyempurnaan laporan per ruang rawat inap;
- Pembaruan akses IGD, kamar inap, kasir rawat jalan, dan registrasi;
- Pembaruan tema serta tampilan komponen antarmuka;
- Penyempurnaan wallpaper dan ikon aplikasi;
- Pembersihan serta pembaruan aset gambar ikon;
- Pembaruan `Update Database` pada struktur dan data pendukung aplikasi.

## Pembaruan Belum Selesai atau Perlu Verifikasi

Beberapa perbaikan pada riwayat pengembangan masih memiliki catatan yang perlu diverifikasi saat pengujian:

- Integrasi SSRME pada bagian organisasi;
- Tata letak atau tampilan modul baru pada resolusi layar tertentu;
- Kesesuaian hak akses setiap modul dengan peran pengguna;
- Sinkronisasi database dengan modul dan tabel baru yang telah ditambahkan.

## Dampak yang Perlu Diperhatikan

Sebelum versi ini dipakai penuh, sebaiknya dilakukan pemeriksaan:

1. Jalankan pembaruan database yang sesuai;
2. Pastikan hak akses pengguna sudah dikonfigurasi ulang jika perlu;
3. Uji modul rawat jalan dan rawat inap;
4. Uji formulir USG, spirometri, MESO, TOLAC, GRACE, dan BISHOP;
5. Uji pengiriman dan pemantauan data SatuSehat;
6. Uji live chat dan pemantauan Task ID Mobile JKN.
