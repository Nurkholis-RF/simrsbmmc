-- Migrasi khusus integrasi SatuSehat Rujukan Pasien.
-- Jalankan setelah backup database.

CREATE TABLE IF NOT EXISTS `satu_sehat_rujukan` (
  `no_rawat` varchar(17) NOT NULL,
  `jenis_rujukan` enum('rawat_jalan','rawat_inap','rawat_darurat','rujuk_balik') NOT NULL,
  `nomor_rujukan_pcare` varchar(40) DEFAULT NULL,
  `nomor_kartu_asuransi` varchar(25) DEFAULT NULL,
  `task_pra_id` varchar(64) DEFAULT NULL,
  `task_kandidat_id` varchar(64) DEFAULT NULL,
  `careplan_id` varchar(64) DEFAULT NULL,
  `servicerequest_id` varchar(64) DEFAULT NULL,
  `nomor_rujukan_nasional` varchar(64) DEFAULT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'draft',
  `tanggal` datetime DEFAULT NULL,
  `payload_request` longtext,
  `payload_response` longtext,
  PRIMARY KEY (`no_rawat`,`jenis_rujukan`) USING BTREE,
  KEY `nomor_rujukan_pcare` (`nomor_rujukan_pcare`),
  KEY `task_pra_id` (`task_pra_id`),
  KEY `task_kandidat_id` (`task_kandidat_id`),
  KEY `servicerequest_id` (`servicerequest_id`),
  CONSTRAINT `satu_sehat_rujukan_ibfk_1`
    FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

ALTER TABLE `satu_sehat_rujukan`
  ADD COLUMN IF NOT EXISTS `encounter_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `praktisi_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `organisasi_perujuk_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `organisasi_tujuan_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `organisasi_asuransi_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `task_pra_response_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `task_rekomendasi_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `task_persetujuan_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `questionnaire_response` longtext,
  ADD COLUMN IF NOT EXISTS `nomor_rujukan_bpjs` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `condition_id` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `service_code` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `service_display` varchar(255) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `transport_code` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `transport_display` varchar(255) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `ambulance_number` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `performer_type_code` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `performer_type_display` varchar(255) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `kelompok_layanan_code` varchar(64) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `kelompok_layanan_display` varchar(255) DEFAULT NULL;

