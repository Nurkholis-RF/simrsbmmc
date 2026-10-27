#!/bin/bash
#
# worklist.sh — Generator Modality Worklist (MWL) untuk Orthanc
# Versi: 2.1 (2026-10-27)
#
# Perubahan dari versi sebelumnya:
#   - kd_jenis_prw diambil dari dua sumber:
#       1. periksa_radiologi              (join via no_rawat) -> order SUDAH diperiksa
#       2. permintaan_pemeriksaan_radiologi (join via noorder) -> order BELUM diperiksa
#     Prioritas: periksa_radiologi. Fallback: permintaan_pemeriksaan_radiologi.
#     Ini mencegah worklist hilang untuk order yang sudah diperiksa.
#   - CASE modality dan join jns_perawatan_radiologi memakai kd_final yang sama.
#   - Rumus ACSN TETAP: "${noorder//PR/}${kd_jenis_prw}" (persis WS Java).
#     Tidak ada sanitasi, tidak ada potong 16 karakter — Orthanc menerima
#     ACSN > 16 karakter (terbukti dari study 20261009001CR00001 di Orthanc).
#   - Logging per order menyertakan sumber kd_jenis_prw (periksa / permintaan).
#   - Hitungan total dibuat akurat dengan file sementara.
#

set -u

# ============================================================
# KONFIGURASI
# ============================================================
DB_HOST="localhost"
DB_USER="resepsionis"
DB_PASS="adminbmmc"
DB_NAME="sik_migas"

WL_DIR="/opt/orthancfull/orthanc/worklists"
ORTHANC_REST="http://localhost:8042"
ORTHANC_USER="bhinamigas"
ORTHANC_PASS="bmmc2026"

MYSQL_BIN="/usr/bin/mysql"
DUMP2DCM_BIN="/usr/bin/dump2dcm"
CURL_BIN="/usr/bin/curl"

TODAY=$(date +%Y%m%d)

DEFAULT_STATION_NAME="STATION1"
DEFAULT_ROOM="POLI"

# ============================================================
# PERSIAPAN
# ============================================================
echo ""
echo "=================================================="
echo "Mulai eksekusi: $(date '+%Y-%m-%d %H:%M:%S')"
echo "=================================================="

if [ ! -d "$WL_DIR" ]; then
    echo "ERROR: WL_DIR tidak ada: $WL_DIR"
    exit 1
fi

# Bersihkan file worklist yang lebih lama dari 1 hari
find "$WL_DIR" -name "*.wl" -mtime +1 -delete 2>/dev/null

# ============================================================
# QUERY
# ============================================================
#
# Sumber kd_jenis_prw (prioritas):
#   1. periksa_radiologi (join via no_rawat)             -> order SUDAH diperiksa
#   2. permintaan_pemeriksaan_radiologi (join via noorder) -> order BELUM diperiksa
#
# CASE modality dan join jns_perawatan_radiologi memakai ekspresi yang sama
# (IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw)) agar konsisten.
#
QUERY="
SELECT
  pr.noorder,
  pr.no_rawat,
  DATE_FORMAT(pr.tgl_permintaan,'%Y%m%d') AS tgl_periksa,
  DATE_FORMAT(pr.jam_permintaan,'%H%i%s') AS jam_periksa,
  pr.dokter_perujuk,
  IFNULL(d.nm_dokter,'-') AS nm_dokter,
  pr.informasi_tambahan,
  pr.diagnosa_klinis,
  p.no_rkm_medis,
  p.nm_pasien,
  DATE_FORMAT(p.tgl_lahir,'%Y%m%d') AS tgl_lahir,
  p.jk,
  IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw) AS kd_final,
  CASE
    WHEN pr2.kd_jenis_prw IS NOT NULL THEN 'periksa'
    WHEN ppr.kd_jenis_prw IS NOT NULL THEN 'permintaan'
    ELSE '-'
  END AS sumber_kd,
  IFNULL(jpr.nm_perawatan, pr.informasi_tambahan) AS nm_perawatan,
  CASE
    WHEN IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw) = 'CR000080 BPJS' THEN 'CT'
    WHEN LEFT(IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw), 2) IN ('CR','J0','TH') THEN 'DX'
    WHEN LEFT(IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw), 2) = 'CT' THEN 'CT'
    WHEN LEFT(IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw), 2) = 'US' THEN 'US'
    WHEN LEFT(IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw), 2) = 'MR' THEN 'MR'
    WHEN UPPER(TRIM(pr.informasi_tambahan)) = 'USG' THEN 'US'
    WHEN UPPER(TRIM(pr.informasi_tambahan)) = 'RO'  THEN 'DX'
    WHEN UPPER(TRIM(pr.informasi_tambahan)) = 'CT'  THEN 'CT'
    WHEN UPPER(TRIM(pr.informasi_tambahan)) = 'MRI' THEN 'MR'
    ELSE 'DX'
  END AS modality_code
FROM permintaan_radiologi pr
INNER JOIN reg_periksa rp             ON pr.no_rawat = rp.no_rawat
INNER JOIN pasien p                   ON rp.no_rkm_medis = p.no_rkm_medis
LEFT  JOIN dokter d                   ON pr.dokter_perujuk = d.kd_dokter
LEFT  JOIN periksa_radiologi pr2      ON pr2.no_rawat = pr.no_rawat
LEFT  JOIN permintaan_pemeriksaan_radiologi ppr ON ppr.noorder = pr.noorder
LEFT  JOIN jns_perawatan_radiologi jpr
       ON jpr.kd_jenis_prw = IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw)
WHERE pr.tgl_permintaan = CURDATE()
ORDER BY pr.noorder, IFNULL(pr2.kd_jenis_prw, ppr.kd_jenis_prw)
"

# ============================================================
# PROSES SETIAP ORDER
# ============================================================
TMP_ROWS=$(mktemp /tmp/worklist_rows_XXXXXX.tsv)
trap 'rm -f "$TMP_ROWS"' EXIT

$MYSQL_BIN -h"$DB_HOST" -u"$DB_USER" -p"$DB_PASS" "$DB_NAME" -B -N -e "$QUERY" > "$TMP_ROWS"

TOTAL_DIBUAT=0
TOTAL_DILEWATI=0
TOTAL_GAGAL=0

while IFS=$'\t' read -r \
    noorder no_rawat tgl_periksa jam_periksa kd_dokter nm_dokter \
    info_tambahan diagnosa \
    no_rm nm_pasien tgl_lahir jk \
    kd_final sumber_kd nm_perawatan modality_code
do
    # --- Validasi dasar ---
    if [ -z "$noorder" ] || [ -z "$no_rm" ]; then
        continue
    fi

    # kd_final bisa "-" atau NULL -> anggap kosong
    if [ "$kd_final" = "-" ] || [ -z "$kd_final" ]; then
        echo "Dilewati: tidak ada kd_jenis_prw untuk noorder=${noorder}"
        TOTAL_DILEWATI=$((TOTAL_DILEWATI+1))
        continue
    fi

    if [ "$nm_perawatan" = "-" ]; then
        nm_perawatan=""
    fi

    # --- Jenis kelamin ---
    if [ "$jk" = "L" ]; then SEX="M"; else SEX="F"; fi

    # --- Sanitasi nama file (hanya untuk nama file, bukan ACSN) ---
    SAFE_NOORDER=$(echo "$noorder" | tr -cd 'A-Za-z0-9')
    SAFE_RM=$(echo "$no_rm" | tr -cd 'A-Za-z0-9')
    SAFE_KDPRW=$(echo "$kd_final" | tr -cd 'A-Za-z0-9')
    if [ -z "$SAFE_KDPRW" ]; then
        SAFE_KDPRW="X"
    fi

    # --- Sanitasi nilai teks DICOM ---
    # Hilangkan karakter yang bermakna khusus di dump2dcm: ^ = \
    nm_pasien_clean=$(echo "$nm_pasien" | tr -d '^=\\' | tr -d '\r')
    nm_dokter_clean=$(echo "$nm_dokter" | tr -d '^=\\' | tr -d '\r')
    diagnosa_clean=$(echo "$diagnosa" | tr -d '^=\\' | tr -d '\r' | cut -c1-80)
    info_clean=$(echo "$info_tambahan" | tr -d '^=\\' | tr -d '\r' | cut -c1-60)
    nm_perawatan_clean=$(echo "$nm_perawatan" | tr -d '^=\\' | tr -d '\r' | cut -c1-64)

    if [ -z "$diagnosa_clean" ]; then
        diagnosa_clean="$info_clean"
    fi
    if [ -z "$diagnosa_clean" ]; then
        diagnosa_clean="PEMERIKSAAN RADIOLOGI"
    fi
    if [ -z "$nm_perawatan_clean" ]; then
        nm_perawatan_clean="PEMERIKSAAN RADIOLOGI"
    fi
    if [ -z "$modality_code" ]; then
        modality_code="DX"
    fi

    # --- ACSN: persis WS ---
    # WS Java: noorder.replaceAll("PR", "") + kd_jenis_prw
    # Bash   : "${noorder//PR/}${kd_final}"
    # TIDAK disanitasi, TIDAK dipotong — Orthanc menerima ACSN > 16 karakter.
    ACCESSION="${noorder//PR/}${kd_final}"

    # --- Nama file worklist ---
    WL_FILE="${WL_DIR}/${SAFE_NOORDER}_${SAFE_KDPRW}.wl"
    DUMP_FILE="/tmp/${SAFE_NOORDER}_${SAFE_KDPRW}.dump"

    # --- Tulis dump DICOM ---
    #   (0008,0050) AccessionNumber      = ACSN
    #   (0040,0009) ScheduledProcedureStepID = ACSN (harus sama)
    #   (0040,0100) SQ berisi 1 item ScheduledProcedureStep
    #   (0040,0001) ScheduledStationAETitle kosong ([]), biar modality cocokkan
    #
    cat > "$DUMP_FILE" << EOF
(0008,0005) CS [ISO_IR 192]
(0008,0050) SH [${ACCESSION}]
(0020,000D) UI [1.2.840.10008.1.${TODAY}.${SAFE_NOORDER}.${SAFE_KDPRW}]
(0032,1060) LO [${nm_perawatan_clean}]
(0010,0010) PN [${nm_pasien_clean}]
(0010,0020) LO [${no_rm}]
(0010,0030) DA [${tgl_lahir}]
(0010,0040) CS [${SEX}]
(0040,0100) SQ
(fffe,e000) na
(0008,0060) CS [${modality_code}]
(0040,0001) AE []
(0040,0002) DA [${tgl_periksa}]
(0040,0003) TM [${jam_periksa}]
(0040,0006) PN [${nm_dokter_clean}]
(0040,0007) LO [${diagnosa_clean}]
(0040,0009) SH [${ACCESSION}]
(0040,0010) SH [${DEFAULT_STATION_NAME}]
(0040,0011) SH [${DEFAULT_ROOM}]
(fffe,e00d) na
(fffe,e0dd) na
EOF

    # --- Konversi dump ke .wl ---
    if "$DUMP2DCM_BIN" +te "$DUMP_FILE" "$WL_FILE" 2>/dev/null; then
        chmod 644 "$WL_FILE"
        echo "Dibuat [${modality_code}]: $(basename "$WL_FILE")  ACSN=${ACCESSION}  kd=${kd_final} (${sumber_kd})"
        TOTAL_DIBUAT=$((TOTAL_DIBUAT+1))
    else
        echo "GAGAL dump2dcm untuk noorder=${noorder} (kd=${kd_final})"
        TOTAL_GAGAL=$((TOTAL_GAGAL+1))
    fi

    rm -f "$DUMP_FILE"
done < "$TMP_ROWS"

# ============================================================
# VERIFIKASI
# ============================================================
echo ""
echo "===== RINGKASAN ====="
echo "  Dibuat      : $TOTAL_DIBUAT"
echo "  Dilewati    : $TOTAL_DILEWATI (tanpa kd_jenis_prw)"
echo "  Gagal       : $TOTAL_GAGAL"
echo ""
echo "===== TOTAL FILE .WL ====="
ls -1 "$WL_DIR"/*.wl 2>/dev/null | wc -l
echo ""

# Worklists plugin membaca folder secara real-time — TIDAK perlu restart Orthanc
echo "Verifikasi via REST API..."
$CURL_BIN -s -u "${ORTHANC_USER}:${ORTHANC_PASS}" "${ORTHANC_REST}/worklists" | \
    grep -E '"ID"|PatientName|StartDate'

echo ""
echo "Selesai pada: $(date '+%Y-%m-%d %H:%M:%S')"