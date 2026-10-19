SET @has_skrining_tolac = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'skrining_tolac'
);

SET @add_skrining_tolac_sql = IF(
    @has_skrining_tolac = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `skrining_tolac` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    'SELECT 1'
);

PREPARE add_skrining_tolac_stmt FROM @add_skrining_tolac_sql;
EXECUTE add_skrining_tolac_stmt;
DEALLOCATE PREPARE add_skrining_tolac_stmt;

SET @has_admisi_skoring_tolac = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'admisi_skoring_tolac'
);

SET @add_admisi_skoring_tolac_sql = IF(
    @has_admisi_skoring_tolac = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `admisi_skoring_tolac` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    'SELECT 1'
);

PREPARE add_admisi_skoring_tolac_stmt FROM @add_admisi_skoring_tolac_sql;
EXECUTE add_admisi_skoring_tolac_stmt;
DEALLOCATE PREPARE add_admisi_skoring_tolac_stmt;

SET @has_monitoring_tolac = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'monitoring_tolac'
);

SET @add_monitoring_tolac_sql = IF(
    @has_monitoring_tolac = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `monitoring_tolac` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    'SELECT 1'
);

PREPARE add_monitoring_tolac_stmt FROM @add_monitoring_tolac_sql;
EXECUTE add_monitoring_tolac_stmt;
DEALLOCATE PREPARE add_monitoring_tolac_stmt;

SET @has_satu_sehat_kirim_klaim = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'satu_sehat_kirim_klaim'
);

SET @add_satu_sehat_kirim_klaim_sql = IF(
    @has_satu_sehat_kirim_klaim = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `satu_sehat_kirim_klaim` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    'SELECT 1'
);

PREPARE add_satu_sehat_kirim_klaim_stmt FROM @add_satu_sehat_kirim_klaim_sql;
EXECUTE add_satu_sehat_kirim_klaim_stmt;
DEALLOCATE PREPARE add_satu_sehat_kirim_klaim_stmt;

SET @has_ssrme_chl = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'ssrme_chl'
);

SET @ssrme_chl_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'ssrme_chl'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'YES'
          OR column_default IS NOT NULL
      )
);

SET @add_ssrme_chl_sql = IF(
    @has_ssrme_chl = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `ssrme_chl` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
    ),
    IF(
        @ssrme_chl_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `ssrme_chl` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
        ),
        'SELECT 1'
    )
);

PREPARE add_ssrme_chl_stmt FROM @add_ssrme_chl_sql;
EXECUTE add_ssrme_chl_stmt;
DEALLOCATE PREPARE add_ssrme_chl_stmt;

SET @has_ssrme_shl = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'ssrme_shl'
);

SET @ssrme_shl_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'ssrme_shl'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'YES'
          OR column_default IS NOT NULL
      )
);

SET @add_ssrme_shl_sql = IF(
    @has_ssrme_shl = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `ssrme_shl` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
    ),
    IF(
        @ssrme_shl_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `ssrme_shl` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
        ),
        'SELECT 1'
    )
);

PREPARE add_ssrme_shl_stmt FROM @add_ssrme_shl_sql;
EXECUTE add_ssrme_shl_stmt;
DEALLOCATE PREPARE add_ssrme_shl_stmt;

SET @has_satu_sehat_mapping_practitioner = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'satu_sehat_mapping_practitioner'
);

SET @add_satu_sehat_mapping_practitioner_sql = IF(
    @has_satu_sehat_mapping_practitioner = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `satu_sehat_mapping_practitioner` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    'SELECT 1'
);

PREPARE add_satu_sehat_mapping_practitioner_stmt FROM @add_satu_sehat_mapping_practitioner_sql;
EXECUTE add_satu_sehat_mapping_practitioner_stmt;
DEALLOCATE PREPARE add_satu_sehat_mapping_practitioner_stmt;
