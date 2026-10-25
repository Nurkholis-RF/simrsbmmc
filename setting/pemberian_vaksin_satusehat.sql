CREATE TABLE IF NOT EXISTS satu_sehat_pemberian_vaksin (
    no_rawat VARCHAR(17) NOT NULL,
    tgl_perawatan DATE NOT NULL,
    jam TIME NOT NULL,
    kode_brng VARCHAR(15) NOT NULL,
    no_batch VARCHAR(100) NOT NULL,
    no_faktur VARCHAR(100) NOT NULL,
    tgl_kadaluarsa DATE DEFAULT NULL,
    dibuat_oleh VARCHAR(20) NOT NULL,
    PRIMARY KEY (no_rawat, tgl_perawatan, jam, kode_brng, no_batch, no_faktur),
    KEY idx_vaksin_batch (kode_brng, no_batch, no_faktur)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;
