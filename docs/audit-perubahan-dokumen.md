# Audit perubahan dokumen

Menu **Audit Trail** menampilkan riwayat login dan perubahan dokumen. Tab **Perubahan Dokumen** membaca perubahan yang ditulis melalui koneksi database utama aplikasi. Pencatatan dilakukan di lapisan JDBC Java dan tidak memasang trigger, prosedur, atau sintaks khusus versi MariaDB. Pelacakan SQL dan login selalu aktif; keduanya tidak bergantung pada nilai `AKTIFKANTRACKSQL` di `database.xml`, sehingga perubahan konfigurasi oleh pengguna tidak dapat menonaktifkannya.

Untuk tabel yang memiliki kolom `no_rawat` atau `no_rkm_medis`, aplikasi mencatat waktu, ID pengguna aktif, jenis aksi (INSERT/UPSERT/REPLACE/UPDATE/DELETE), nama tabel, dan nilai identitas dokumen jika dapat diuraikan dari primary key atau kondisi SQL. Pengguna yang belum teridentifikasi dicatat sebagai `UNKNOWN`. Audit ditulis ke tabel `trackersql` yang sudah dipakai aplikasi. Log pada tab ini tidak bisa dihapus dari menu.

Perubahan SQL langsung melalui objek `Connection` dari `koneksiDB.condb()` tercakup selama tabel dan identitasnya dapat dibaca oleh JDBC metadata. Log lama tetap ditampilkan, tetapi identitas dokumen tidak bisa dipulihkan jika tidak disimpan saat perubahan terjadi.

Audit ini mencatat identitas aksi, bukan snapshot nilai sebelum/sesudah atau versi dokumen. Belum mencakup perubahan file yang tidak disimpan di database, koneksi database integrasi yang berdiri sendiri, perubahan di luar aplikasi, prosedur database, atau operasi multi-tabel/berbasis trigger yang tidak tampak sebagai DML langsung pada koneksi Java. Operasi yang identitas dokumennya tidak terurai ditampilkan sebagai `IDENTITAS_TIDAK_TERURAI`; karena itu log ini membantu penelusuran, tetapi belum boleh dianggap bukti bahwa seluruh perubahan dan versi dokumen telah terekam. Sebagian tabel medis menggunakan MyISAM, yang tidak dapat membatalkan perubahan data melalui rollback jika pencatatan audit gagal.

Tabel `trackersql` mengandung informasi sensitif. Batasi akses database dan menu penelusuran, tetapkan retensi serta backup, dan atur hak database agar akun aplikasi tidak dapat menghapus log secara langsung.
