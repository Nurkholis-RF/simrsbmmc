# Integrasi SSRME SATUSEHAT

## Alur CHLink (persetujuan pasien)

Menu **Persetujuan RME Satu Sehat** di registrasi hanya meminta dan menampilkan CHLink; klik menu
belum berarti pasien sudah memberi persetujuan. Pasien harus membuka atau memindai tautan tersebut
dan menyelesaikan persetujuan di layanan SATUSEHAT.

Alur di aplikasi:

1. Menu mengambil `no_rawat` dari baris registrasi yang dipilih.
2. `bridging.SSRMEAccess` membaca kunjungan. NIK pasien berasal dari `pasien.no_ktp` dan harus
   tepat 16 digit. Kode dokter penanggung jawab berasal dari `reg_periksa.kd_dokter`.
3. Aplikasi mencari mapping `DOKTER` berdasarkan kode dokter DPJP pada tabel
   `mapping_practitioner_satusehat`. Mapping yang disimpan menyediakan `practitioner_id` dan
   `practitioner_name` untuk request SSRME. Jika mapping belum ada atau datanya tidak lengkap,
   proses dihentikan dengan petunjuk mengisi menu Mapping Practitioner Satu Sehat; aplikasi tidak
   mencari Practitioner otomatis dan tidak meminta token atau mengirim request SSRME.
4. Jika mapping tersedia, aplikasi meminta token OAuth dan mencari resource FHIR `Patient` berdasarkan
   identifier NIK pasien. `patient_id` berasal dari `Patient.id` dan harus memiliki identifier
   `ihs-number`; hasil kosong, Patient provisional tanpa IHS, hasil ambigu, atau pagination yang
   belum lengkap menghentikan proses sebelum request SSRME.
5. Aplikasi meminta CHLink ke SSRME.
6. Setelah tautan valid diterima, aplikasi menampilkan QR, tautan untuk disalin, dan opsi membuka
   tautan. Validasi format NIK pasien dan ketersediaan mapping dilakukan sebelum OAuth. Jika NIK
   valid tetapi pencarian Patient FHIR gagal, token OAuth sudah diminta tetapi request CHL/SHL belum
   dikirim.

Request `POST /ssrme/v2/ntl/chl` menggunakan JSON dengan enam properti sesuai panduan SSRME:

```json
{
  "patient_id": "<IHS Patient>",
  "patient_name": "<nama pasien SIMRS>",
  "practitioner_id": "<IHS Practitioner DPJP>",
  "practitioner_name": "<nama dokter DPJP>",
  "organization_id": "<IDSATUSEHAT>",
  "organization_name": "<setting.nama_instansi>"
}
```

`organization_id` diambil lewat `koneksiDB.IDSATUSEHAT()`. Getter tersebut membaca properti
`IDSATUSEHAT` dari `setting/database.xml` dan mendekripsinya dengan `EnkripsiAES`; jangan kirim nilai
terenkripsi mentah dari XML atau menggantinya dengan nama organisasi. Nilai ini harus merupakan ID
Organization SATUSEHAT. `organization_name` berasal dari `setting.nama_instansi`.

PDF menampilkan enam properti pada contoh body dan rincian struktur request. Parameter tambahan
`type_medical_summary: "EMERGENCY"` ditujukan untuk konteks prosedur darurat/bypass persetujuan,
bukan untuk permintaan CHLink dan SHLink rutin yang tersedia pada menu SIMRS ini.

`patient_id` diambil dari `Patient.id` pada hasil pencarian FHIR SATUSEHAT yang unik berdasarkan
NIK dan memiliki identifier `ihs-number`. `practitioner_id` dan `practitioner_name` diambil dari
mapping dokter DPJP yang tersimpan di tabel `mapping_practitioner_satusehat`. Isi dan verifikasi
mapping melalui menu **Mapping Practitioner Satu Sehat**; cari Practitioner berdasarkan NIK dokter
dan simpan untuk kode dokter lokal yang sesuai. ID Practitioner yang dipakai SSRME tidak dicari
otomatis pada saat permintaan CHL/SHL.

Tabel mapping hanya menyimpan jenis SDM, ID dan nama SDM lokal, ID Practitioner SATUSEHAT, serta
nama praktisi. Kombinasi jenis SDM dan ID lokal menjadi kunci mapping; satu ID Practitioner hanya
boleh digunakan oleh satu mapping. Nama/NIK lokal selain nama yang dipakai untuk tampilan bukan
data sumber mapping dan tidak perlu diduplikasi dalam tabel.

Response CHL menyediakan `data.verificationUrl`; response SHL menyediakan `data.shlinkUrl`.
Keduanya bukan nama field yang dapat dipertukarkan. Aplikasi memvalidasi host dan path tautan CHL
atau SHL sebelum menampilkannya.

Bila validasi gagal, periksa NIK pasien pada `pasien.no_ktp` dan pastikan berisi 16 digit angka.
Pastikan pula dokter DPJP kunjungan sudah memiliki mapping jenis `DOKTER` yang benar di menu
**Mapping Practitioner Satu Sehat**. Saat membuat atau memperbaiki mapping, cari Practitioner
SATUSEHAT berdasarkan NIK dokter dan pastikan mapping disimpan pada kode dokter lokal yang tepat.
Jika SATUSEHAT menolak pasangan Practitioner dan Organization, periksa relasi dokter dengan fasilitas
di SATUSEHAT serta nilai `IDSATUSEHAT`; mengganti mapping saja tidak memperbaiki relasi organisasi
yang belum terdaftar.

**SHLink** (riwayat perawatan) adalah aksi terpisah di rawat jalan/rawat inap dan mensyaratkan
pengguna aktif merupakan dokter penanggung jawab kunjungan. Akun Admin Utama dapat menjalankan
SHLink tanpa hak `ssrme_shl` atau role dokter; permintaan menggunakan Practitioner DPJP yang
tercatat pada kunjungan terpilih, setelah admin menyetujui konfirmasi di aplikasi.

Hak akses SSRME diberikan per pengguna melalui menu **Setting > User**:

- `ssrme_chl` mengizinkan permintaan persetujuan CHLink dari registrasi.
- `ssrme_shl` mengizinkan permintaan akses riwayat SHLink dari rawat jalan/rawat inap.

Kedua izin harus aktif bersama role SIMRS terkait (petugas dan registrasi untuk CHLink; dokter untuk
SHLink) bagi akun biasa. Akun Admin Utama dikecualikan dari pemeriksaan izin SHLink karena
bertindak menggunakan DPJP kunjungan; CHLink tetap mengikuti pemeriksaan izin seperti biasa.
Kolom mengikuti skema tabel `user`: `ENUM('true','false') DEFAULT NULL`; nilai `NULL` dibaca
sebagai tidak berizin. Jalankan `setting/update_user_permissions.sql` pada database SIMRS sebelum
membuka pengaturan user dengan versi aplikasi yang memuat fitur ini.

## Konfigurasi

Alur CHLink dan SHLink dijalankan langsung oleh aplikasi Java. Tidak diperlukan endpoint PHP lokal.

Konfigurasi di `setting/database.xml`:

- `CLIENTIDSATUSEHAT`, `SECRETKEYSATUSEHAT`, dan `IDSATUSEHAT` dibaca melalui getter `koneksiDB` yang mendekripsi nilai konfigurasi.
- `URLAUTHSATUSEHAT` dibaca melalui `koneksiDB.URLAUTHSATUSEHAT()` untuk OAuth; Production memakai `https://api-satusehat.kemkes.go.id/oauth2/v1` dan kode menambahkan `/accesstoken?grant_type=client_credentials`. Staging memakai host `api-satusehat-stg.dto.kemkes.go.id`. POST mengirim `client_id` dan `client_secret` sebagai form-urlencoded; access token yang diterima tidak dicatat ke log. Masa berlaku dibaca dari `expires_in` response OAuth dan kode meminta token baru untuk setiap operasi SSRME. Uji Production pada 18 Oktober 2026 mengembalikan `expires_in=14399` detik; gunakan nilai response sebagai acuan karena masa berlaku yang dikonfigurasi provider dapat berbeda.
- `URLFHIRSATUSEHAT` dibaca melalui `koneksiDB.URLFHIRSATUSEHAT()` untuk pencarian Patient dan Practitioner; Production memakai `https://api-satusehat.kemkes.go.id/fhir-r4/v1`, sedangkan Staging memakai host `api-satusehat-stg.dto.kemkes.go.id` dengan path FHIR yang sama.
- `URLSSRMEAPI` dibaca melalui `koneksiDB.URLSSRMEAPI()` dan berisi origin API SSRME saja, misalnya `https://api-satusehat.kemkes.go.id` untuk Production atau host Staging yang sesuai. Kode menambahkan `/ssrme/v2/ntl/chl` atau `/ssrme/v2/ntl/shl`. Jika key ini belum ada pada konfigurasi runtime, aplikasi menurunkan origin hanya dari `URLAUTHSATUSEHAT` yang memakai host SATUSEHAT Production atau Staging resmi dengan path `/oauth2/v1`; fallback dicatat sebagai warning dan tidak memilih environment secara default.

Ketiga URL mengikuti pola getter konfigurasi URL SATUSEHAT lain di `koneksiDB` (dibaca langsung dari XML); path endpoint tetap berada di kode seperti pada integrasi Encounter/ServiceRequest. Konfigurasi saat ini diarahkan ke endpoint Production resmi untuk OAuth, FHIR, dan SSRME agar token serta ID resource berasal dari environment yang sama. Untuk Sandbox, ketiga base URL harus diganti bersama-sama ke host Staging; jangan mencampur token Sandbox dengan endpoint Production. Kredensial client dan `IDSATUSEHAT` mengikuti pola konfigurasi terenkripsi dan harus selalu diambil melalui getter—jangan membaca atau mengirim ciphertext XML secara langsung. Bila `URLSSRMEAPI` belum disalin ke instalasi, fallback hanya mengikuti origin OAuth SATUSEHAT valid yang sudah dikonfigurasi dan tidak memakai Production sebagai default.

Modul lain mengirim resource klinis FHIR, sedangkan TTE berada pada alur berbeda: `SatuSehatProvenance`
membuat placeholder tanda tangan dan `SatuSehatTask` membuat Task untuk proses penandatanganan. Alur
Provenance/Task tersebut bukan bagian dari permintaan CHLink pasien.

Sertifikat TLS untuk permintaan SSRME diverifikasi oleh koneksi HTTPS standar Java.

Perhatian: karena permintaan API sekarang berjalan pada workstation, client secret harus didekripsi di proses Java dan tersedia di workstation. Enkripsi `database.xml` tidak mencegah pengguna yang dapat mengakses aplikasi atau workstation untuk mengambil secret saat runtime. Batasi akses workstation dan file konfigurasi; untuk pemisahan secret yang lebih kuat, gunakan backend terpusat.
