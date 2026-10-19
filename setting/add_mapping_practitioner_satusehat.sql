CREATE TABLE IF NOT EXISTS mapping_practitioner_satusehat (
    jenis_sdm ENUM('DOKTER','PETUGAS') NOT NULL,
    id_sdm_lokal VARCHAR(20) NOT NULL,
    nama_sdm_lokal VARCHAR(150) NOT NULL,
    practitioner_id_satusehat VARCHAR(64) NOT NULL,
    nama_praktisi VARCHAR(150) NOT NULL,
    PRIMARY KEY (jenis_sdm, id_sdm_lokal),
    UNIQUE KEY uk_mapping_practitioner_ihs (practitioner_id_satusehat)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;


ALTER TABLE `mapping_practitioner_satusehat`
    DROP PRIMARY KEY,
    DROP INDEX `uk_mapping_practitioner_sdm`,
    DROP INDEX `idx_nik`,
    DROP INDEX `idx_nama_praktisi`,
    DROP COLUMN `id`,
    DROP COLUMN `nik`,
    DROP COLUMN `status_verifikasi`,
    DROP COLUMN `created_at`,
    DROP COLUMN `updated_at`,
    ADD PRIMARY KEY (`jenis_sdm`, `id_sdm_lokal`);

SET @mapping_practitioner_unique_exists = (
    SELECT IF(
        COUNT(*) = 1 AND SUM(column_name = 'practitioner_id_satusehat') = 1,
        1,
        0
    )
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'mapping_practitioner_satusehat'
      AND index_name = 'uk_mapping_practitioner_ihs'
      AND non_unique = 0
);
SET @mapping_practitioner_unique_sql = IF(
    @mapping_practitioner_unique_exists = 0,
    'ALTER TABLE `mapping_practitioner_satusehat` ADD UNIQUE KEY `uk_mapping_practitioner_ihs` (`practitioner_id_satusehat`)',
    'SELECT 1'
);
PREPARE mapping_practitioner_unique_stmt FROM @mapping_practitioner_unique_sql;
EXECUTE mapping_practitioner_unique_stmt;
DEALLOCATE PREPARE mapping_practitioner_unique_stmt;