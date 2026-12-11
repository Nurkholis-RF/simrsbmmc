-- Schema prerequisites for upstream commit 7931d332bb006ac1c06906bd0e0fe4a41608aad1.

ALTER TABLE `penilaian_medis_ralan_anak`
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_spo` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_fisik` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_ket_fisik` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_lokalis` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_careplan_tata` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_observation_konsul` varchar(40) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT NULL;

-- PCRA/ICRA table definitions from sik.sql at commit 7931d332bb006ac1c06906bd0e0fe4a41608aad1.
-- IF NOT EXISTS keeps this upgrade rerunnable; column definitions and constraints match upstream.

CREATE TABLE IF NOT EXISTS `pcra_icra_identifkasi_risiko_infeksi` (
  `kode_risiko` varchar(5) NOT NULL,
  `nama_risiko` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`kode_risiko`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_identifkasi_risiko_kebakaran` (
  `kode_risiko` varchar(5) NOT NULL,
  `nama_risiko` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`kode_risiko`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_identifkasi_risiko_keselamatan` (
  `kode_risiko` varchar(5) NOT NULL,
  `nama_risiko` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`kode_risiko`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_identifkasi_risiko_utilitas` (
  `kode_risiko` varchar(5) NOT NULL,
  `nama_risiko` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`kode_risiko`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_item_evaluasi` (
  `kode_item` varchar(5) NOT NULL,
  `nama_item` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`kode_item`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_item_evaluasi_konstruksi` (
  `kode_item` varchar(5) NOT NULL,
  `nama_item` varchar(200) NOT NULL,
  PRIMARY KEY (`kode_item`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_item_monitoring_infeksi` (
  `kode_item` varchar(5) NOT NULL,
  `nama_item` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`kode_item`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_item_monitoring_konstruksi` (
  `kode_item` varchar(5) NOT NULL,
  `nama_item` varchar(150) NOT NULL,
  PRIMARY KEY (`kode_item`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_jenis_aktivitas_proyek` (
  `kode_aktivitas` varchar(5) NOT NULL,
  `nama_aktivitas` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`kode_aktivitas`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_kelas_kewaspadaan` (
  `kode_kewaspadaan` varchar(3) NOT NULL,
  `nama_kewaspadaan` varchar(30) DEFAULT NULL,
  `perlu_izin` enum('Ya','Tidak') DEFAULT NULL,
  PRIMARY KEY (`kode_kewaspadaan`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_kelas_risiko_pencegahan` (
  `kode_kelas` varchar(3) NOT NULL,
  `nama_kelas` varchar(30) DEFAULT NULL,
  PRIMARY KEY (`kode_kelas`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_lokasi_kelompok_risiko_area` (
  `kode_area` varchar(4) NOT NULL,
  `nama_area` varchar(40) DEFAULT NULL,
  PRIMARY KEY (`kode_area`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_persyaratan_harus_dipenuhi` (
  `kode_persyaratan` varchar(5) NOT NULL,
  `nama_persyaratan` varchar(300) DEFAULT NULL,
  PRIMARY KEY (`kode_persyaratan`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_tindakan_pengendalian` (
  `kode_pengendalian` varchar(5) NOT NULL,
  `nama_pengendalian` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`kode_pengendalian`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_matriks_kelas_kewaspadaan` (
  `kode_aktivitas` varchar(5) NOT NULL,
  `kode_kelas` varchar(3) NOT NULL,
  `kode_kewaspadaan` varchar(3) DEFAULT NULL,
  PRIMARY KEY (`kode_aktivitas`,`kode_kelas`),
  KEY `kode_kelas` (`kode_kelas`),
  KEY `kode_kewaspadaan` (`kode_kewaspadaan`),
  CONSTRAINT `pcra_icra_matriks_kelas_kewaspadaan_ibfk_1` FOREIGN KEY (`kode_aktivitas`) REFERENCES `pcra_icra_jenis_aktivitas_proyek` (`kode_aktivitas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_matriks_kelas_kewaspadaan_ibfk_2` FOREIGN KEY (`kode_kelas`) REFERENCES `pcra_icra_kelas_risiko_pencegahan` (`kode_kelas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_matriks_kelas_kewaspadaan_ibfk_3` FOREIGN KEY (`kode_kewaspadaan`) REFERENCES `pcra_icra_kelas_kewaspadaan` (`kode_kewaspadaan`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi` (
  `no_proyek` varchar(20) NOT NULL,
  `nama_proyek` varchar(150) DEFAULT NULL,
  `lokasi_proyek` varchar(150) DEFAULT NULL,
  `mulai_proyek` date NOT NULL,
  `perkiraan_selesai` date NOT NULL,
  `deskripsi_pekerjaan` varchar(250) DEFAULT NULL,
  `penangung_jawab_proyek` varchar(70) DEFAULT NULL,
  `pelaksana_proyek` varchar(70) DEFAULT NULL,
  `kode_aktivitas` varchar(5) DEFAULT NULL,
  `deskripsi_lokasi_proyek` varchar(1000) DEFAULT NULL,
  `penyebab_risiko_lainnya` varchar(500) DEFAULT NULL,
  `kode_kelas_risiko` varchar(3) DEFAULT NULL,
  `dibutuhkan_icra` enum('Tidak','Ya') DEFAULT NULL,
  `rekomendasi_selama_pengerjaan` varchar(300) DEFAULT NULL,
  `rekomendasi_setelah_pengerjaan` varchar(300) DEFAULT NULL,
  `hal_yang_perlu_dimonitor` varchar(500) DEFAULT NULL,
  `catatan_tim_ppi_k3_lainnya` varchar(500) DEFAULT NULL,
  `nik_timk3` varchar(20) DEFAULT NULL,
  `nik_pjproyek` varchar(20) DEFAULT NULL,
  `nik_manajer` varchar(20) DEFAULT NULL,
  `nik_direktur` varchar(20) DEFAULT NULL,
  `tanggal_pengkajian` datetime DEFAULT NULL,
  `no_pcra` varchar(20) NOT NULL,
  PRIMARY KEY (`no_pcra`),
  KEY `kode_aktivitas` (`kode_aktivitas`),
  KEY `kode_kelas_risiko` (`kode_kelas_risiko`),
  KEY `nik_timk3` (`nik_timk3`),
  KEY `nik_pjproyek` (`nik_pjproyek`),
  KEY `nik_manajer` (`nik_manajer`),
  KEY `nik_direktur` (`nik_direktur`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_ibfk_1` FOREIGN KEY (`kode_aktivitas`) REFERENCES `pcra_icra_jenis_aktivitas_proyek` (`kode_aktivitas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_ibfk_2` FOREIGN KEY (`kode_kelas_risiko`) REFERENCES `pcra_icra_kelas_risiko_pencegahan` (`kode_kelas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_ibfk_3` FOREIGN KEY (`nik_timk3`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_ibfk_4` FOREIGN KEY (`nik_pjproyek`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_ibfk_5` FOREIGN KEY (`nik_manajer`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_ibfk_6` FOREIGN KEY (`nik_direktur`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_evaluasi_konstruksi` (
  `no_evaluasi` varchar(20) NOT NULL,
  `no_pcra` varchar(20) NOT NULL,
  `tanggal_evaluasi` datetime NOT NULL,
  `keputusan` enum('Layak Digunakan','Layak Dengan Catatan','Belum Layak Digunakan') NOT NULL,
  `catatan` varchar(250) NOT NULL,
  `nik_petugas` varchar(20) NOT NULL,
  `nik_k3rs` varchar(20) NOT NULL,
  `nik_ppi` varchar(20) NOT NULL,
  `pengawas_kontraktor` varchar(50) NOT NULL,
  PRIMARY KEY (`no_evaluasi`),
  KEY `no_pcra` (`no_pcra`),
  KEY `nik_petugas` (`nik_petugas`),
  KEY `nik_k3rs` (`nik_k3rs`),
  KEY `nik_ppi` (`nik_ppi`),
  CONSTRAINT `pcra_icra_evaluasi_konstruksi_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_konstruksi_ibfk_2` FOREIGN KEY (`nik_petugas`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_konstruksi_ibfk_3` FOREIGN KEY (`nik_k3rs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_konstruksi_ibfk_4` FOREIGN KEY (`nik_ppi`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_monitoring_konstruksi` (
  `no_monitoring` varchar(20) NOT NULL,
  `no_pcra` varchar(20) NOT NULL,
  `tanggal_monitoring` datetime NOT NULL,
  `tahap_pekerjaan` enum('Persiapan / Mobilisasi','Pembongkaran / Bobok','Struktur / Pondasi','Instalasi MEP','Finishing','Pembersihan akhir','Lain-lain') NOT NULL,
  `keterangan_tahap` varchar(100) DEFAULT NULL,
  `kesimpulan` enum('Sesuai','Perlu Perbaikan','Tidak Aman') NOT NULL,
  `keputusan` enum('Lanjut','Lanjut Dengan Perbaikan','Hentikan Sementara') NOT NULL,
  `alasan` varchar(250) DEFAULT NULL,
  `nik_petugas` varchar(20) NOT NULL,
  `pengawas_kontraktor` varchar(50) NOT NULL,
  PRIMARY KEY (`no_monitoring`),
  KEY `no_pcra` (`no_pcra`),
  KEY `nik_petugas` (`nik_petugas`),
  CONSTRAINT `pcra_icra_monitoring_konstruksi_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_monitoring_konstruksi_ibfk_2` FOREIGN KEY (`nik_petugas`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_infeksi` (
  `no_icra` varchar(20) NOT NULL,
  `no_pcra` varchar(20) NOT NULL,
  `tanggal_pengkajian` datetime NOT NULL,
  `lokasi_sekitar` varchar(100) DEFAULT NULL,
  `rute_pekerja` varchar(150) DEFAULT NULL,
  `jam_mulai` time DEFAULT NULL,
  `jam_selesai` time DEFAULT NULL,
  `waktu_kerja` enum('Siang','Malam','24 Jam') DEFAULT NULL,
  `area_tetap_beroperasi` enum('Ya','Tidak','Sebagian') DEFAULT NULL,
  `keterangan_operasi` varchar(100) DEFAULT NULL,
  `kode_kelas_risiko` varchar(3) DEFAULT NULL,
  `kode_aktivitas` varchar(5) DEFAULT NULL,
  `kode_kewaspadaan` varchar(3) DEFAULT NULL,
  `alasan_kelas` varchar(250) DEFAULT NULL,
  `keputusan` enum('Disetujui','Disetujui Dengan Persyaratan','Ditunda') DEFAULT NULL,
  `persyaratan` varchar(250) DEFAULT NULL,
  `nik_pemohon` varchar(20) DEFAULT NULL,
  `nik_ipsrs` varchar(20) DEFAULT NULL,
  `nik_k3rs` varchar(20) DEFAULT NULL,
  `nik_ppi` varchar(20) DEFAULT NULL,
  `nik_manajemen` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`no_icra`),
  KEY `no_pcra` (`no_pcra`),
  KEY `kode_kelas_risiko` (`kode_kelas_risiko`),
  KEY `kode_aktivitas` (`kode_aktivitas`),
  KEY `kode_kewaspadaan` (`kode_kewaspadaan`),
  KEY `nik_pemohon` (`nik_pemohon`),
  KEY `nik_ipsrs` (`nik_ipsrs`),
  KEY `nik_k3rs` (`nik_k3rs`),
  KEY `nik_ppi` (`nik_ppi`),
  KEY `nik_manajemen` (`nik_manajemen`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_2` FOREIGN KEY (`kode_kelas_risiko`) REFERENCES `pcra_icra_kelas_risiko_pencegahan` (`kode_kelas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_3` FOREIGN KEY (`kode_aktivitas`) REFERENCES `pcra_icra_jenis_aktivitas_proyek` (`kode_aktivitas`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_4` FOREIGN KEY (`kode_kewaspadaan`) REFERENCES `pcra_icra_kelas_kewaspadaan` (`kode_kewaspadaan`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_5` FOREIGN KEY (`nik_pemohon`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_6` FOREIGN KEY (`nik_ipsrs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_7` FOREIGN KEY (`nik_k3rs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_8` FOREIGN KEY (`nik_ppi`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_ibfk_9` FOREIGN KEY (`nik_manajemen`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi_infeksi` (
  `no_pcra` varchar(20) NOT NULL,
  `kode_risiko` varchar(5) NOT NULL,
  PRIMARY KEY (`no_pcra`,`kode_risiko`),
  KEY `kode_risiko` (`kode_risiko`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_infeksi_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_infeksi_ibfk_2` FOREIGN KEY (`kode_risiko`) REFERENCES `pcra_icra_identifkasi_risiko_infeksi` (`kode_risiko`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran` (
  `no_pcra` varchar(20) NOT NULL,
  `kode_risiko` varchar(5) NOT NULL,
  PRIMARY KEY (`no_pcra`,`kode_risiko`),
  KEY `kode_risiko` (`kode_risiko`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_kebakaran_ibfk_2` FOREIGN KEY (`kode_risiko`) REFERENCES `pcra_icra_identifkasi_risiko_kebakaran` (`kode_risiko`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area` (
  `no_pcra` varchar(20) NOT NULL,
  `kode_area` varchar(4) NOT NULL,
  PRIMARY KEY (`no_pcra`,`kode_area`),
  KEY `kode_area` (`kode_area`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_kelompok_area_ibfk_2` FOREIGN KEY (`kode_area`) REFERENCES `pcra_icra_lokasi_kelompok_risiko_area` (`kode_area`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan` (
  `no_pcra` varchar(20) NOT NULL,
  `kode_risiko` varchar(5) NOT NULL,
  PRIMARY KEY (`no_pcra`,`kode_risiko`),
  KEY `kode_risiko` (`kode_risiko`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_keselamatan_ibfk_2` FOREIGN KEY (`kode_risiko`) REFERENCES `pcra_icra_identifkasi_risiko_keselamatan` (`kode_risiko`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian` (
  `no_pcra` varchar(20) NOT NULL,
  `kode_pengendalian` varchar(5) NOT NULL,
  PRIMARY KEY (`no_pcra`,`kode_pengendalian`),
  KEY `kode_pengendalian` (`kode_pengendalian`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_pengendalian_ibfk_2` FOREIGN KEY (`kode_pengendalian`) REFERENCES `pcra_icra_tindakan_pengendalian` (`kode_pengendalian`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan` (
  `no_pcra` varchar(20) NOT NULL,
  `kode_persyaratan` varchar(5) NOT NULL,
  PRIMARY KEY (`no_pcra`,`kode_persyaratan`),
  KEY `kode_persyaratan` (`kode_persyaratan`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_persyaratan_ibfk_2` FOREIGN KEY (`kode_persyaratan`) REFERENCES `pcra_icra_persyaratan_harus_dipenuhi` (`kode_persyaratan`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_prakonstruksi_utilitas` (
  `no_pcra` varchar(20) NOT NULL,
  `kode_risiko` varchar(5) NOT NULL,
  PRIMARY KEY (`no_pcra`,`kode_risiko`),
  KEY `kode_risiko` (`kode_risiko`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_utilitas_ibfk_1` FOREIGN KEY (`no_pcra`) REFERENCES `pcra_icra_pengkajian_risiko_prakonstruksi` (`no_pcra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_prakonstruksi_utilitas_ibfk_2` FOREIGN KEY (`kode_risiko`) REFERENCES `pcra_icra_identifkasi_risiko_utilitas` (`kode_risiko`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_evaluasi_akhir` (
  `no_evaluasi` varchar(20) NOT NULL,
  `no_icra` varchar(20) NOT NULL,
  `tanggal_evaluasi` datetime NOT NULL,
  `jenis_sampel` varchar(50) DEFAULT NULL,
  `hasil_sampel` varchar(100) DEFAULT NULL,
  `temuan` varchar(250) DEFAULT NULL,
  `rekomendasi` varchar(250) DEFAULT NULL,
  `kesimpulan` enum('Layak Dibuka Kembali','Layak Dengan Catatan','Belum Layak') NOT NULL,
  `pengawas_pelaksana` varchar(50) DEFAULT NULL,
  `nik_ppi` varchar(20) NOT NULL,
  `nik_ipsrs` varchar(20) NOT NULL,
  `nik_k3rs` varchar(20) NOT NULL,
  PRIMARY KEY (`no_evaluasi`),
  KEY `no_icra` (`no_icra`),
  KEY `nik_ppi` (`nik_ppi`),
  KEY `nik_ipsrs` (`nik_ipsrs`),
  KEY `nik_k3rs` (`nik_k3rs`),
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_2` FOREIGN KEY (`nik_ppi`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_3` FOREIGN KEY (`nik_ipsrs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_ibfk_4` FOREIGN KEY (`nik_k3rs`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_evaluasi_konstruksi_item` (
  `no_evaluasi` varchar(20) NOT NULL,
  `kode_item` varchar(5) NOT NULL,
  `hasil` enum('Sesuai','Tidak Sesuai','Tidak Berlaku') NOT NULL,
  `keterangan` varchar(150) NOT NULL,
  `tindakan_koreksi` varchar(150) NOT NULL,
  `pic` varchar(50) NOT NULL,
  PRIMARY KEY (`no_evaluasi`,`kode_item`),
  KEY `kode_item` (`kode_item`),
  CONSTRAINT `pcra_icra_evaluasi_konstruksi_item_ibfk_1` FOREIGN KEY (`no_evaluasi`) REFERENCES `pcra_icra_evaluasi_konstruksi` (`no_evaluasi`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_konstruksi_item_ibfk_2` FOREIGN KEY (`kode_item`) REFERENCES `pcra_icra_item_evaluasi_konstruksi` (`kode_item`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_monitoring_infeksi` (
  `no_monitoring` varchar(20) NOT NULL,
  `no_icra` varchar(20) NOT NULL,
  `tanggal_monitoring` datetime NOT NULL,
  `lokasi_pengukuran` varchar(100) DEFAULT NULL,
  `partikel` varchar(10) DEFAULT NULL,
  `tekanan_diferensial` varchar(10) DEFAULT NULL,
  `suhu` varchar(10) DEFAULT NULL,
  `kelembapan` varchar(10) DEFAULT NULL,
  `temuan` varchar(250) DEFAULT NULL,
  `tindak_lanjut` varchar(250) DEFAULT NULL,
  `kesimpulan` enum('Patuh','Perlu Perbaikan','Pekerjaan Dihentikan') NOT NULL,
  `pengawas_pelaksana` varchar(50) DEFAULT NULL,
  `nik_ppi` varchar(20) NOT NULL,
  PRIMARY KEY (`no_monitoring`),
  KEY `no_icra` (`no_icra`),
  KEY `nik_ppi` (`nik_ppi`),
  CONSTRAINT `pcra_icra_monitoring_infeksi_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_monitoring_infeksi_ibfk_2` FOREIGN KEY (`nik_ppi`) REFERENCES `pegawai` (`nik`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_monitoring_konstruksi_item` (
  `no_monitoring` varchar(20) NOT NULL,
  `kode_item` varchar(5) NOT NULL,
  `hasil` enum('Sesuai','Tidak Sesuai','Tidak Berlaku') NOT NULL,
  `keterangan` varchar(150) DEFAULT NULL,
  `tindakan_koreksi` varchar(150) DEFAULT NULL,
  `pic` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`no_monitoring`,`kode_item`),
  KEY `kode_item` (`kode_item`),
  CONSTRAINT `pcra_icra_monitoring_konstruksi_item_ibfk_1` FOREIGN KEY (`no_monitoring`) REFERENCES `pcra_icra_monitoring_konstruksi` (`no_monitoring`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_monitoring_konstruksi_item_ibfk_2` FOREIGN KEY (`kode_item`) REFERENCES `pcra_icra_item_monitoring_konstruksi` (`kode_item`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_infeksi_area` (
  `no_icra` varchar(20) NOT NULL,
  `kode_area` varchar(4) NOT NULL,
  `keterangan` varchar(150) DEFAULT NULL,
  PRIMARY KEY (`no_icra`,`kode_area`),
  KEY `kode_area` (`kode_area`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_area_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_area_ibfk_2` FOREIGN KEY (`kode_area`) REFERENCES `pcra_icra_lokasi_kelompok_risiko_area` (`kode_area`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_pengkajian_risiko_infeksi_pengendalian` (
  `no_icra` varchar(20) NOT NULL,
  `kode_pengendalian` varchar(5) NOT NULL,
  `rencana` varchar(200) DEFAULT NULL,
  `pic` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`no_icra`,`kode_pengendalian`),
  KEY `kode_pengendalian` (`kode_pengendalian`),
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_pengendalian_ibfk_1` FOREIGN KEY (`no_icra`) REFERENCES `pcra_icra_pengkajian_risiko_infeksi` (`no_icra`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_pengkajian_risiko_infeksi_pengendalian_ibfk_2` FOREIGN KEY (`kode_pengendalian`) REFERENCES `pcra_icra_tindakan_pengendalian` (`kode_pengendalian`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_evaluasi_akhir_item` (
  `no_evaluasi` varchar(20) NOT NULL,
  `kode_item` varchar(5) NOT NULL,
  `hasil` enum('Sesuai','Tidak Sesuai','Tidak Berlaku') NOT NULL,
  `keterangan` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`no_evaluasi`,`kode_item`),
  KEY `kode_item` (`kode_item`),
  CONSTRAINT `pcra_icra_evaluasi_akhir_item_ibfk_1` FOREIGN KEY (`no_evaluasi`) REFERENCES `pcra_icra_evaluasi_akhir` (`no_evaluasi`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_evaluasi_akhir_item_ibfk_2` FOREIGN KEY (`kode_item`) REFERENCES `pcra_icra_item_evaluasi` (`kode_item`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_monitoring_infeksi_item` (
  `no_monitoring` varchar(20) NOT NULL,
  `kode_item` varchar(5) NOT NULL,
  `hasil` enum('Sesuai','Tidak Sesuai','Tidak Berlaku') NOT NULL,
  `keterangan` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`no_monitoring`,`kode_item`),
  KEY `kode_item` (`kode_item`),
  CONSTRAINT `pcra_icra_monitoring_infeksi_item_ibfk_1` FOREIGN KEY (`no_monitoring`) REFERENCES `pcra_icra_monitoring_infeksi` (`no_monitoring`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `pcra_icra_monitoring_infeksi_item_ibfk_2` FOREIGN KEY (`kode_item`) REFERENCES `pcra_icra_item_monitoring_infeksi` (`kode_item`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

INSERT IGNORE INTO `pcra_icra_item_evaluasi` VALUES
('IE001','Area kerja dibersihkan menyeluruh (pembersihan terminal)'),
('IE002','Sisa material dan sampah konstruksi sudah dikeluarkan'),
('IE003','Barrier/partisi dibongkar bertahap dengan debu terkendali'),
('IE004','Permukaan dan lantai dibersihkan basah dan didisinfeksi'),
('IE005','Filter HVAC area kerja diperiksa/diganti'),
('IE006','Saluran air dialirkan (flushing) sebelum digunakan kembali'),
('IE007','Tidak ada kebocoran, genangan air, atau jamur'),
('IE008','Instalasi dan peralatan berfungsi baik dan aman'),
('IE009','Tekanan ruangan dan ventilasi sesuai standar'),
('IE010','Area pasien di sekitar pekerjaan bebas debu dan kontaminasi');

INSERT IGNORE INTO `pcra_icra_item_evaluasi_konstruksi` VALUES
('E01','Struktur dan elemen bangunan (lantai, dinding, plafon, pintu, jendela, railing) selesai, kokoh, tanpa bagian lepas atau tajam.'),
('E02','Akses pasien, staf, brankar, pemadam, dan jalur evakuasi aman serta tidak terhalang.'),
('E03','Proteksi kebakaran (alarm, detektor, sprinkler, hidran/APAR, pintu tahan api) dipulihkan dan diuji.'),
('E04','Kelistrikan (panel, kabel, stopkontak, grounding) diperiksa dan diuji; tidak ada kabel atau sambungan sementara tersisa.'),
('E05','Air bersih, drainase, sanitasi, dan plumbing berfungsi tanpa kebocoran; pembilasan atau pengujian bila dipersyaratkan.'),
('E06','HVAC dan ventilasi berfungsi; filter, grille, duct, suhu, kelembapan, dan tekanan ruang sesuai fungsi ruang.'),
('E07','Gas medis dan alarmnya diuji dan diserahterimakan (bila terdampak).'),
('E08','Lift, nurse call, dan sistem atau alat tetap lain yang terdampak diuji fungsi (bila terdampak).'),
('E09','Sumber debu, kebisingan, getaran, dan bau konstruksi telah berhenti; tidak ada dampak sisa pada layanan.'),
('E10','Bahan kimia/B3, limbah konstruksi, dan benda tajam telah dikeluarkan dan dikelola sesuai prosedur.'),
('E11','Pembersihan akhir selesai; permukaan, plafon, dan grille bersih dari debu dan sisa material.'),
('E12','Barrier atau sekat penahan debu dilepas dengan aman setelah pembersihan akhir.'),
('E13','Pagar, bukaan, scaffolding, dan alat kerja diamankan atau dibongkar; tidak ada bahaya tersisa.'),
('E14','Rambu sementara proyek dilepas dan diganti rambu keselamatan permanen RS.'),
('E15','Dokumen teknis tersedia: as-built, hasil uji/commissioning, manual, garansi, berita acara serah terima.'),
('E16','Seluruh temuan monitoring selama konstruksi telah ditindaklanjuti dan ditutup.'),
('E17','Unit pengguna telah memeriksa fungsi ruang, alur kerja, dan kesiapan operasional.'),
('E18','Persetujuan PPI/ICRA terpenuhi bila PCRA mengidentifikasi risiko infeksi (pembersihan terminal, persetujuan PPI).');

INSERT IGNORE INTO `pcra_icra_item_monitoring_infeksi` VALUES
('IM001','Barrier/partisi terpasang utuh dan tanpa celah'),
('IM002','Pintu akses kerja tertutup dan terkunci'),
('IM003','Matras perekat (sticky mat) terpasang dan bersih'),
('IM004','Pekerja memakai APD dan penutup sepatu sesuai ketentuan'),
('IM005','Debu terkendali (penyemprotan/vakum HEPA saat bekerja)'),
('IM006','Tekanan negatif area kerja terjaga'),
('IM007','Jalur pekerja dan material sesuai rute yang ditetapkan'),
('IM008','Material dan sampah konstruksi diangkut dalam wadah tertutup'),
('IM009','Area kerja dan jalur dibersihkan setiap hari'),
('IM010','Saluran/filter HVAC area kerja terlindungi'),
('IM011','Tidak ada kebocoran atau genangan air'),
('IM012','Area pasien di sekitar pekerjaan bebas debu');

INSERT IGNORE INTO `pcra_icra_item_monitoring_konstruksi` VALUES
('P01','Pagar/partisi proyek kokoh dan tertutup rapat.'),
('P02','Rambu peringatan K3 terpasang jelas.'),
('P03','Akses dibatasi; ID card/badge pekerja terkontrol dan lapor ke keamanan.'),
('P04','Penerangan serta pengamanan lubang, tepi, dan benda jatuh tersedia.'),
('P05','Pekerja memakai APD wajib (helm, sepatu safety, rompi).'),
('P06','Kerja di ketinggian (>1,8 m) memakai full body harness dan perancah aman.'),
('P07','Kotak P3K tersedia, lengkap, dan tidak kedaluwarsa.'),
('P08','Izin kerja berisiko (ketinggian, ruang terbatas, galian, isolasi energi) tersedia.'),
('P09','APAR tersedia di titik kerja, mudah dijangkau, siap pakai.'),
('P10','Izin kerja panas ada; area bebas bahan mudah terbakar; fire watch bila perlu.'),
('P11','Area bebas puntung rokok dan api terbuka.'),
('P12','Deteksi/alarm/sprinkler tidak dinonaktifkan tanpa persetujuan dan pengaman alternatif.'),
('P13','Listrik dan kabel sementara aman, terisolasi, tidak melintang di jalur lalu lintas.'),
('P14','Air, sanitasi, dan HVAC berfungsi atau ada pengaman alternatif.'),
('P15','Gas medis dan utilitas kritis terlindungi; pemutusan hanya dengan izin dan jadwal RS.'),
('P16','Penyiraman/penyekatan fisik mencegah debu menyebar ke koridor/unit sekitar.'),
('P17','Lubang ventilasi/ducting AC eksisting ditutup rapat.'),
('P18','HVAC dan tekanan udara area terdampak dikelola sesuai rencana.'),
('P19','Pekerjaan bising sesuai jam yang disepakati dengan unit sekitar.'),
('P20','Dampak kebisingan terhadap pasien dan pelayanan dikendalikan.'),
('P21','Getaran terkendali; tidak mengganggu pelayanan, alat medis sensitif, atau bangunan.'),
('P22','Limbah konstruksi dipilah, ditampung tertutup, dan diangkut lewat rute yang ditetapkan.'),
('P23','Bahan kimia/B3 berlabel dan tertutup rapat.'),
('P24','LDKB/MSDS tersedia di lokasi penyimpanan.'),
('P25','Jalur evakuasi, pintu darurat, hidran, dan akses petugas tidak terhalang.'),
('P26','Prosedur komunikasi dan respons darurat diketahui petugas dan kontraktor.'),
('P27','Area bersih dan rapi (5R); puing tidak menumpuk.'),
('P28','Risiko terhadap pasien, pengunjung, staf, dan kelangsungan layanan terkendali.');

-- SatuSehat RME ID columns used by the synchronized composition uploader.
ALTER TABLE `penatalaksanaan_terapi_okupasi`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana_intervensi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesa_general` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_aset_limitasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan_okupasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spesialisasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tanda_vital` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_geriatri`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adl` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alat_bantu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_budaya` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi_kebutuhan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekonomi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_frailty` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hubungan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_prothesa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_psikologis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_skrining_gizi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tinggal_dengan` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_masalah_geriatri`
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_masalah_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_condition_masalah` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adl` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_aktivitas` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bunuh_diri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fp` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kopi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_merokok` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_napza` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rh_keluarga` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rkd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_sk_kognitif` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_sk_penampilan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_sk_persepsi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_skrining_gizi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_rencana_geriatri`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_awal_keperawatan_ralan_rencana_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_bayi_baru_lahir`
  ADD COLUMN IF NOT EXISTS `id_careplan_tatalaksana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_antenatal` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_apgar_1` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_apgar_10` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_apgar_5` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb_lahir` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisik_1` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisik_2` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisik_lainnya` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan_bayi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kehamilan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ketuban` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ld_lahir` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lk_lahir` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_maternal_lain` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_obat_kehamilan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pb_lahir` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penyakit_ibu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penyulit_kehamilan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_persalinan` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_fisioterapi`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana_terapi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_adl` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alat_bantu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_deformitas` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_informasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ket_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan_fisio` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pengukuran` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_prothesa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_resiko_jatuh` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_mcu`
  ADD COLUMN IF NOT EXISTS `id_careplan_anjuran` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_kesimpulan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_abdomen` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekg` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekstrimitas` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gaya_hidup` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_genitalia` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hidung` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_jantung` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_klasifikasi_bmi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kulit` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lab` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_leher` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lingkar_pinggang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_mamae` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_mata` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_mulut` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_paru` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang_lain` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_punggung` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rad` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_risiko_pinggang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spirometri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_telinga` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_umum` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_medis_igd`
  ADD COLUMN IF NOT EXISTS `id_careplan_tata` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekg` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ket_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lab` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lokalis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rad` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_medis_ralan`
  ADD COLUMN IF NOT EXISTS `id_careplan_tata` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ket_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_konsul_rujuk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lokalis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_medis_ralan_gawat_darurat_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana_target` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ekg` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_faktor` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gejala` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_instruksi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kesadaran` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kondisi_pulang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lab` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lokalis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_permasalahan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_psikiatrik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pulang_lain` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rad` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_riwayat_kehamilan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_sosial` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_status_kelainan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_status_nutrisi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tindak_lanjut` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_medis_ralan_kandungan`
  ADD COLUMN IF NOT EXISTS `id_careplan_tata` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_djj` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kardio` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ket_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_konsul` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lab` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_obstetri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan_obstetri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpk` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_spo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tfu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ultra` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_psikologi`
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_kesimpulan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_ciri_menyolok` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_hasil_psikotes` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kepribadian` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_observasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_psikodinamika` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_psikologi_klinis`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana_intervensi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_dinamika` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_evaluasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kondisi_patologis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kondisi_psikologis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_manifestasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pelaksanaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_permasalahan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_psikotes` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_riwayat_hidup` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_riwayat_keluhan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_riwayat_penyakit` varchar(40) DEFAULT '';
ALTER TABLE `penilaian_terapi_wicara`
  ADD COLUMN IF NOT EXISTS `id_careplan_rencana_terapi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosa_medis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosa_wicara` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_aktifitas_oral` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anatomis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_artikulasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bahasa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_edukasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisiologis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_komunikasi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_menelan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_perilaku` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suara` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tindak_lanjut` varchar(40) DEFAULT '';

-- PCRA/ICRA monitoring schedules and reminder permissions from upstream f118721.
CREATE TABLE IF NOT EXISTS `pcra_icra_jadwal_monitoring_infeksi` (
  `kode_kewaspadaan` varchar(3) NOT NULL,
  `interval_hari` int(11) NOT NULL,
  PRIMARY KEY (`kode_kewaspadaan`),
  CONSTRAINT `pcra_icra_jadwal_monitoring_infeksi_ibfk_1`
    FOREIGN KEY (`kode_kewaspadaan`) REFERENCES `pcra_icra_kelas_kewaspadaan` (`kode_kewaspadaan`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE IF NOT EXISTS `pcra_icra_jadwal_monitoring_konstruksi` (
  `kode_kelas` varchar(3) NOT NULL,
  `interval_hari` int(11) NOT NULL,
  PRIMARY KEY (`kode_kelas`),
  CONSTRAINT `pcra_icra_jadwal_monitoring_konstruksi_ibfk_1`
    FOREIGN KEY (`kode_kelas`) REFERENCES `pcra_icra_kelas_risiko_pencegahan` (`kode_kelas`) ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

INSERT IGNORE INTO `pcra_icra_jadwal_monitoring_infeksi` (`kode_kewaspadaan`, `interval_hari`)
SELECT `kode_kewaspadaan`,
       CASE `kode_kewaspadaan` WHEN 'K01' THEN 7 WHEN 'K02' THEN 4 END
FROM `pcra_icra_kelas_kewaspadaan`
WHERE `kode_kewaspadaan` IN ('K01', 'K02');

INSERT IGNORE INTO `pcra_icra_jadwal_monitoring_konstruksi` (`kode_kelas`, `interval_hari`)
SELECT `kode_kelas`,
       CASE `kode_kelas` WHEN 'R02' THEN 7 WHEN 'R03' THEN 5 WHEN 'R04' THEN 3 END
FROM `pcra_icra_kelas_risiko_pencegahan`
WHERE `kode_kelas` IN ('R02', 'R03', 'R04');

ALTER TABLE `user`
  ADD COLUMN IF NOT EXISTS `pcra_icra_jadwal_monitoring_konstruksi` enum('true','false') NOT NULL DEFAULT 'false',
  ADD COLUMN IF NOT EXISTS `pcra_icra_jadwal_monitoring_infeksi` enum('true','false') NOT NULL DEFAULT 'false',
  ADD COLUMN IF NOT EXISTS `pcra_icra_pengingat_monitoring_konstruksi` enum('true','false') NOT NULL DEFAULT 'false',
  ADD COLUMN IF NOT EXISTS `pcra_icra_pengingat_monitoring_infeksi` enum('true','false') NOT NULL DEFAULT 'false';

-- Keep existing FHIR IDs while migrating the medical-record fields to Communication.
ALTER TABLE `penilaian_medis_ralan_gawat_darurat_psikiatri`
  ADD COLUMN IF NOT EXISTS `id_communication_edukasi` varchar(40) DEFAULT '';

ALTER TABLE `penilaian_medis_ralan_mata`
  ADD COLUMN IF NOT EXISTS `id_careplan_terapi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosisbdg` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_cc` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_coa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_con` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_cornea` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fundus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lensa` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_makula` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_mbo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pal` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_papil` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pemeriksaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_permasalahan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_pupil` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_retina` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tes` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tindakan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tio` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_visus` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_communication_edukasi` varchar(40) DEFAULT '';

ALTER TABLE `penilaian_medis_ralan_penyakit_dalam`
  ADD COLUMN IF NOT EXISTS `id_careplan_terapi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis2` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_fisik` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_gcs` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keadaan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lainnya` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_permasalahan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tindakan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_communication_edukasi` varchar(40) DEFAULT '';

ALTER TABLE `penilaian_medis_ralan_tht`
  ADD COLUMN IF NOT EXISTS `id_careplan_tatalaksana` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_composition` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_condition_diagnosis_banding` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_alergi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_anamnesis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_bb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_keluhan_utama` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_kondisi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lab` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_lokalis` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nadi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_nyeri` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_penunjang` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_permasalahan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rad` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpd` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rpo` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rps` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_rr` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_status_nutrisi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_suhu` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tb` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_td` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_terapi` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tes_pendengaran` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_observation_tindakan` varchar(40) DEFAULT '',
  ADD COLUMN IF NOT EXISTS `id_communication_edukasi` varchar(40) DEFAULT '';

SET @copy_education_id_sql = IF(
  EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'penilaian_medis_ralan_gawat_darurat_psikiatri' AND column_name = 'id_observation_edukasi'),
  'UPDATE `penilaian_medis_ralan_gawat_darurat_psikiatri` SET `id_communication_edukasi` = `id_observation_edukasi` WHERE (`id_communication_edukasi` IS NULL OR LENGTH(`id_communication_edukasi`) = 0) AND `id_observation_edukasi` IS NOT NULL AND LENGTH(`id_observation_edukasi`) > 0',
  'SET @copy_education_id_noop = 1'
);
PREPARE copy_education_id_stmt FROM @copy_education_id_sql;
EXECUTE copy_education_id_stmt;
DEALLOCATE PREPARE copy_education_id_stmt;

SET @copy_education_id_sql = IF(
  EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'penilaian_medis_ralan_mata' AND column_name = 'id_observation_edukasi'),
  'UPDATE `penilaian_medis_ralan_mata` SET `id_communication_edukasi` = `id_observation_edukasi` WHERE (`id_communication_edukasi` IS NULL OR LENGTH(`id_communication_edukasi`) = 0) AND `id_observation_edukasi` IS NOT NULL AND LENGTH(`id_observation_edukasi`) > 0',
  'SET @copy_education_id_noop = 1'
);
PREPARE copy_education_id_stmt FROM @copy_education_id_sql;
EXECUTE copy_education_id_stmt;
DEALLOCATE PREPARE copy_education_id_stmt;

SET @copy_education_id_sql = IF(
  EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'penilaian_medis_ralan_penyakit_dalam' AND column_name = 'id_observation_edukasi'),
  'UPDATE `penilaian_medis_ralan_penyakit_dalam` SET `id_communication_edukasi` = `id_observation_edukasi` WHERE (`id_communication_edukasi` IS NULL OR LENGTH(`id_communication_edukasi`) = 0) AND `id_observation_edukasi` IS NOT NULL AND LENGTH(`id_observation_edukasi`) > 0',
  'SET @copy_education_id_noop = 1'
);
PREPARE copy_education_id_stmt FROM @copy_education_id_sql;
EXECUTE copy_education_id_stmt;
DEALLOCATE PREPARE copy_education_id_stmt;

SET @copy_education_id_sql = IF(
  EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'penilaian_medis_ralan_tht' AND column_name = 'id_observation_edukasi'),
  'UPDATE `penilaian_medis_ralan_tht` SET `id_communication_edukasi` = `id_observation_edukasi` WHERE (`id_communication_edukasi` IS NULL OR LENGTH(`id_communication_edukasi`) = 0) AND `id_observation_edukasi` IS NOT NULL AND LENGTH(`id_observation_edukasi`) > 0',
  'SET @copy_education_id_noop = 1'
);
PREPARE copy_education_id_stmt FROM @copy_education_id_sql;
EXECUTE copy_education_id_stmt;
DEALLOCATE PREPARE copy_education_id_stmt;

