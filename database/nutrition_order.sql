-- SatuSehat NutritionOrder feature tables.
-- Import into the existing SIMRS database; diet and reg_periksa must already exist.

CREATE TABLE IF NOT EXISTS `satu_sehat_mapping_diet` (
  `kd_diet` varchar(3) NOT NULL,
  `snomed_code` varchar(20) NOT NULL,
  `snomed_display` varchar(100) NOT NULL,
  PRIMARY KEY (`kd_diet`) USING BTREE,
  CONSTRAINT `satu_sehat_mapping_diet_ibfk_1`
    FOREIGN KEY (`kd_diet`) REFERENCES `diet` (`kd_diet`)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci ROW_FORMAT=DYNAMIC;

CREATE TABLE IF NOT EXISTS `satu_sehat_nutrition_order` (
  `no_rawat` varchar(17) NOT NULL,
  `tanggal` datetime NOT NULL,
  `waktu` varchar(15) NOT NULL DEFAULT 'Pagi',
  `id_nutrition_order` varchar(100) NOT NULL,
  PRIMARY KEY (`no_rawat`, `tanggal`, `waktu`) USING BTREE,
  CONSTRAINT `satu_sehat_nutrition_order_ibfk_1`
    FOREIGN KEY (`no_rawat`) REFERENCES `reg_periksa` (`no_rawat`)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci ROW_FORMAT=DYNAMIC;
