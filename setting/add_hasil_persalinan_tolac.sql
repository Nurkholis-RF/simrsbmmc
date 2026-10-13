ALTER TABLE user
    ADD COLUMN hasil_persalinan_tolac ENUM('true','false') DEFAULT NULL;

CREATE TABLE IF NOT EXISTS hasil_persalinan_tolac (
    no_rawat VARCHAR(17) NOT NULL,
    tanggal DATETIME NOT NULL,
    awitan_persalinan ENUM('Spontan','Induksi') DEFAULT NULL,
    augmentasi ENUM('Tidak','Ya') DEFAULT NULL,
    ctg_kontinu ENUM('Ya','Tidak') DEFAULT NULL,
    cara_persalinan ENUM('VBAC Berhasil','Gagal TOLAC - SC Ulang') DEFAULT NULL,
    indikasi_gagal VARCHAR(255) DEFAULT NULL,
    lama_kala2_menit VARCHAR(3) DEFAULT NULL,
    ruptur_uteri ENUM('Tidak Ada','Dehisensi','Ruptur Komplit') DEFAULT NULL,
    jumlah_perdarahan_ml VARCHAR(5) DEFAULT NULL,
    transfusi ENUM('Tidak','Ya') DEFAULT NULL,
    histerektomi ENUM('Tidak','Ya') DEFAULT NULL,
    komplikasi_lain VARCHAR(255) DEFAULT NULL,
    luaran_perinatal ENUM('Hidup','Lahir Mati','Meninggal Neonatal') DEFAULT NULL,
    bb_lahir_gram VARCHAR(4) DEFAULT NULL,
    apgar_1 VARCHAR(2) DEFAULT NULL,
    apgar_5 VARCHAR(2) DEFAULT NULL,
    hie ENUM('Tidak','Ya') DEFAULT NULL,
    masuk_nicu ENUM('Tidak','Ya') DEFAULT NULL,
    keterangan VARCHAR(200) DEFAULT NULL,
    kd_dokter VARCHAR(20) NOT NULL,
    PRIMARY KEY (no_rawat),
    KEY kd_dokter (kd_dokter),
    CONSTRAINT hasil_persalinan_tolac_ibfk_1
        FOREIGN KEY (no_rawat) REFERENCES reg_periksa (no_rawat)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT hasil_persalinan_tolac_ibfk_2
        FOREIGN KEY (kd_dokter) REFERENCES dokter (kd_dokter)
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
