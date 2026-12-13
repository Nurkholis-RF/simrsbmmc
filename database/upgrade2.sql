-- Upgrade NutritionOrder storage for Satu Sehat.
-- This file is intentionally separate from database/sik_migas.sql.

CREATE TABLE IF NOT EXISTS `satu_sehat_nutrition_order` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `waktu` varchar(15) NOT NULL DEFAULT 'Pagi',
  `id_nutrition_order` varchar(100) NOT NULL,
  PRIMARY KEY (`no_rawat`,`tanggal`,`waktu`) USING BTREE,
  CONSTRAINT `satu_sehat_nutrition_order_ibfk_1`
    FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci ROW_FORMAT=DYNAMIC;

ALTER TABLE `satu_sehat_nutrition_order`
  ADD COLUMN IF NOT EXISTS `waktu` varchar(15) NOT NULL DEFAULT 'Pagi';

ALTER TABLE `satu_sehat_nutrition_order`
  DROP PRIMARY KEY,
  DROP COLUMN IF EXISTS `kd_kamar`,
  ADD PRIMARY KEY (`no_rawat`,`tanggal`,`waktu`) USING BTREE;

-- SatuSehat Composition RME identifiers.
-- Keep these changes in upgrade2.sql so existing databases can be upgraded safely.

ALTER TABLE `catatan_observasi_ranap`
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spo2` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';

ALTER TABLE `catatan_observasi_ranap_kebidanan`
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spo2` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_his` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_djj` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ppv` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_vt` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';

ALTER TABLE `catatan_observasi_ranap_postpartum`
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spo2` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tfu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kontraksi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_perdarahan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keterangan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';

ALTER TABLE `pemeriksaan_ginekologi_ranap`
  ADD COLUMN IF NOT EXISTS `id_observation_inspeksi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_vagina` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fluxus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fluor` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_portio` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_uterus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adnexa_kanan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adnexa_kiri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_cavum_douglas` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';

ALTER TABLE `pemeriksaan_obstetri_ralan`
  ADD COLUMN IF NOT EXISTS `id_observation_tfu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_janin` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_letak` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_panggul` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_djj` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_his` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fluksus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_albus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pembukaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penurunan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tebal` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_konsistensi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_arah` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan_dalam` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_portio` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_denominator` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ketuban` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_feto` varchar(40) DEFAULT '';

ALTER TABLE `pemeriksaan_obstetri_ranap`
  ADD COLUMN IF NOT EXISTS `id_observation_tfu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_janin` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_letak` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_panggul` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_djj` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_his` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fluksus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_albus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pembukaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penurunan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tebal` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_konsistensi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_arah` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_vulva` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_portio` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_denominator` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ketuban` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_feto` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '';
