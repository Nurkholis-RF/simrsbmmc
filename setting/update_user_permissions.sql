-- Sinkronisasi kolom hak akses pada tabel `user` dengan skema di
-- `src contoh/user.sql` dan field yang digunakan modul Java.
--
-- Perubahan yang dilakukan:
--   * Menambahkan atau menyelaraskan definisi izin TOLAC:
--     skrining_tolac, admisi_skoring_tolac, hasil_persalinan_tolac,
--     dan monitoring_tolac.
--   * Menambahkan atau menyelaraskan izin Satu Sehat:
--     satu_sehat_kirim_klaim dan satu_sehat_mapping_practitioner.
--   * Menambahkan atau menyelaraskan izin SSRME: ssrme_chl dan ssrme_shl.
--   * Kolom yang seharusnya NOT NULL diisi 'false' untuk baris yang masih
--     bernilai NULL sebelum definisi kolom diubah.
--   * Kolom yang sudah ada dan definisinya sudah sesuai tidak diubah.
--
-- Skrip ini dapat dijalankan ulang. Skrip hanya memeriksa dan mengubah kolom
-- yang disebutkan di atas; tidak mengubah charset/collation tabel atau kolom
-- izin lainnya.
--
-- Petunjuk penerapan:
--   1. Pastikan database yang dipilih adalah database aplikasi SIMRS yang benar.
--   2. Buat backup database terlebih dahulu, terutama tabel `user`.
--   3. Buka file ini di MySQL Workbench, pilih database aplikasi sebagai
--      default schema, lalu jalankan seluruh isi skrip dalam satu sesi.
--      DBeaver atau klien SQL lain dapat digunakan dengan cara serupa.
--   4. Jika berhasil, periksa definisi kolom dengan:
--      SHOW COLUMNS FROM `user` WHERE Field IN
--      ('skrining_tolac','admisi_skoring_tolac','hasil_persalinan_tolac',
--       'monitoring_tolac','satu_sehat_kirim_klaim',
--       'satu_sehat_mapping_practitioner','ssrme_chl','ssrme_shl');
--
-- Catatan: perubahan tabel bersifat langsung. Pastikan backup tersedia dan
-- hindari menjalankan skrip pada database produksi saat aplikasi sedang aktif.

SET @has_skrining_tolac = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'skrining_tolac'
);

SET @skrining_tolac_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'skrining_tolac'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'YES'
          OR column_default IS NOT NULL
      )
);

SET @add_skrining_tolac_sql = IF(
    @has_skrining_tolac = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `skrining_tolac` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
    ),
    IF(
        @skrining_tolac_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `skrining_tolac` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
        ),
        'SELECT 1'
    )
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

SET @admisi_skoring_tolac_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'admisi_skoring_tolac'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'YES'
          OR column_default IS NOT NULL
      )
);

SET @add_admisi_skoring_tolac_sql = IF(
    @has_admisi_skoring_tolac = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `admisi_skoring_tolac` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
    ),
    IF(
        @admisi_skoring_tolac_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `admisi_skoring_tolac` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
        ),
        'SELECT 1'
    )
);

PREPARE add_admisi_skoring_tolac_stmt FROM @add_admisi_skoring_tolac_sql;
EXECUTE add_admisi_skoring_tolac_stmt;
DEALLOCATE PREPARE add_admisi_skoring_tolac_stmt;

SET @has_hasil_persalinan_tolac = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'hasil_persalinan_tolac'
);

SET @hasil_persalinan_tolac_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'hasil_persalinan_tolac'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'YES'
          OR column_default IS NOT NULL
      )
);

SET @add_hasil_persalinan_tolac_sql = IF(
    @has_hasil_persalinan_tolac = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `hasil_persalinan_tolac` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
    ),
    IF(
        @hasil_persalinan_tolac_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `hasil_persalinan_tolac` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') DEFAULT NULL'
        ),
        'SELECT 1'
    )
);

PREPARE add_hasil_persalinan_tolac_stmt FROM @add_hasil_persalinan_tolac_sql;
EXECUTE add_hasil_persalinan_tolac_stmt;
DEALLOCATE PREPARE add_hasil_persalinan_tolac_stmt;

SET @has_monitoring_tolac = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'monitoring_tolac'
);

SET @monitoring_tolac_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'monitoring_tolac'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'NO'
          OR column_default IS NULL
          OR column_default <> 'false'
      )
);

SET @normalize_monitoring_tolac_sql = IF(
    @has_monitoring_tolac > 0,
    CONCAT(
        'UPDATE `user` SET `monitoring_tolac` = ', QUOTE('false'),
        ' WHERE `monitoring_tolac` IS NULL'
    ),
    'SELECT 1'
);

PREPARE normalize_monitoring_tolac_stmt FROM @normalize_monitoring_tolac_sql;
EXECUTE normalize_monitoring_tolac_stmt;
DEALLOCATE PREPARE normalize_monitoring_tolac_stmt;

SET @add_monitoring_tolac_sql = IF(
    @has_monitoring_tolac = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `monitoring_tolac` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    IF(
        @monitoring_tolac_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `monitoring_tolac` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
        ),
        'SELECT 1'
    )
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

SET @satu_sehat_kirim_klaim_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'satu_sehat_kirim_klaim'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'NO'
          OR column_default IS NULL
          OR column_default <> 'false'
      )
);

SET @normalize_satu_sehat_kirim_klaim_sql = IF(
    @has_satu_sehat_kirim_klaim > 0,
    CONCAT(
        'UPDATE `user` SET `satu_sehat_kirim_klaim` = ', QUOTE('false'),
        ' WHERE `satu_sehat_kirim_klaim` IS NULL'
    ),
    'SELECT 1'
);

PREPARE normalize_satu_sehat_kirim_klaim_stmt FROM @normalize_satu_sehat_kirim_klaim_sql;
EXECUTE normalize_satu_sehat_kirim_klaim_stmt;
DEALLOCATE PREPARE normalize_satu_sehat_kirim_klaim_stmt;

SET @add_satu_sehat_kirim_klaim_sql = IF(
    @has_satu_sehat_kirim_klaim = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `satu_sehat_kirim_klaim` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    IF(
        @satu_sehat_kirim_klaim_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `satu_sehat_kirim_klaim` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
        ),
        'SELECT 1'
    )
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

SET @satu_sehat_mapping_practitioner_needs_schema_update = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'satu_sehat_mapping_practitioner'
      AND (
          column_type <> 'enum(''true'',''false'')'
          OR is_nullable <> 'NO'
          OR column_default IS NULL
          OR column_default <> 'false'
      )
);

SET @normalize_satu_sehat_mapping_practitioner_sql = IF(
    @has_satu_sehat_mapping_practitioner > 0,
    CONCAT(
        'UPDATE `user` SET `satu_sehat_mapping_practitioner` = ', QUOTE('false'),
        ' WHERE `satu_sehat_mapping_practitioner` IS NULL'
    ),
    'SELECT 1'
);

PREPARE normalize_satu_sehat_mapping_practitioner_stmt FROM @normalize_satu_sehat_mapping_practitioner_sql;
EXECUTE normalize_satu_sehat_mapping_practitioner_stmt;
DEALLOCATE PREPARE normalize_satu_sehat_mapping_practitioner_stmt;

SET @add_satu_sehat_mapping_practitioner_sql = IF(
    @has_satu_sehat_mapping_practitioner = 0,
    CONCAT(
        'ALTER TABLE `user` ADD COLUMN `satu_sehat_mapping_practitioner` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
    ),
    IF(
        @satu_sehat_mapping_practitioner_needs_schema_update > 0,
        CONCAT(
            'ALTER TABLE `user` MODIFY COLUMN `satu_sehat_mapping_practitioner` ENUM(',
            QUOTE('true'), ',', QUOTE('false'), ') NOT NULL DEFAULT ', QUOTE('false')
        ),
        'SELECT 1'
    )
);

PREPARE add_satu_sehat_mapping_practitioner_stmt FROM @add_satu_sehat_mapping_practitioner_sql;
EXECUTE add_satu_sehat_mapping_practitioner_stmt;
DEALLOCATE PREPARE add_satu_sehat_mapping_practitioner_stmt;
