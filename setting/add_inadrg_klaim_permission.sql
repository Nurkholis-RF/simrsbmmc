SET @has_inadrg = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'inadrg'
);

SET @has_inadrg_klaim = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'inadrg_klaim'
);

SET @migrate_inadrg_sql = IF(
    @has_inadrg > 0 AND @has_inadrg_klaim = 0,
    CONCAT(
        'ALTER TABLE `user` CHANGE COLUMN `inadrg` `inadrg_klaim` ENUM(',
        QUOTE('true'), ',', QUOTE('false'), ') DEFAULT ', QUOTE('false')
    ),
    IF(
        @has_inadrg > 0 AND @has_inadrg_klaim > 0,
        CONCAT(
            'UPDATE `user` SET `inadrg_klaim` = COALESCE(`inadrg`, `inadrg_klaim`, ',
            QUOTE('false'), ')'
        ),
        IF(
            @has_inadrg_klaim = 0,
            CONCAT(
                'ALTER TABLE `user` ADD COLUMN `inadrg_klaim` ENUM(',
                QUOTE('true'), ',', QUOTE('false'), ') DEFAULT ', QUOTE('false')
            ),
            'SELECT 1'
        )
    )
);

PREPARE migrate_inadrg_stmt FROM @migrate_inadrg_sql;
EXECUTE migrate_inadrg_stmt;
DEALLOCATE PREPARE migrate_inadrg_stmt;

SET @drop_legacy_inadrg_sql = IF(
    @has_inadrg > 0 AND @has_inadrg_klaim > 0,
    'ALTER TABLE `user` DROP COLUMN `inadrg`',
    'SELECT 1'
);

PREPARE drop_legacy_inadrg_stmt FROM @drop_legacy_inadrg_sql;
EXECUTE drop_legacy_inadrg_stmt;
DEALLOCATE PREPARE drop_legacy_inadrg_stmt;

SET @has_idrg_klaim = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'user'
      AND column_name = 'idrg_klaim'
);

SET @migrate_idrg_klaim_sql = IF(
    @has_idrg_klaim > 0,
    CONCAT(
        'UPDATE `user` SET `inadrg_klaim` = ', QUOTE('true'),
        ' WHERE `idrg_klaim` <> 0'
    ),
    'SELECT 1'
);

PREPARE migrate_idrg_klaim_stmt FROM @migrate_idrg_klaim_sql;
EXECUTE migrate_idrg_klaim_stmt;
DEALLOCATE PREPARE migrate_idrg_klaim_stmt;

SET @drop_idrg_klaim_sql = IF(
    @has_idrg_klaim > 0,
    'ALTER TABLE `user` DROP COLUMN `idrg_klaim`',
    'SELECT 1'
);

PREPARE drop_idrg_klaim_stmt FROM @drop_idrg_klaim_sql;
EXECUTE drop_idrg_klaim_stmt;
DEALLOCATE PREPARE drop_idrg_klaim_stmt;
