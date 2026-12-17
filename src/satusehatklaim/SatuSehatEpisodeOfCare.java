/*
  by Ananda Widitomo,S.Kom.
 */
package satusehatklaim;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

/**
 * Pengelola EpisodeOfCare khusus untuk flow SatuSehatBundle.
 *
 * Relasi EpisodeOfCare hanya menggunakan tabel mapping bawaan
 * satu_sehat_episode_of_care.
 */
public class SatuSehatEpisodeOfCare {

    private final Connection koneksi = koneksiDB.condb();
    private final ApiSatuSehat_v2 api = new ApiSatuSehat_v2();
    private final SatuSehatCekNIK_v2 cek = new SatuSehatCekNIK_v2();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String link;

    public SatuSehatEpisodeOfCare() {
        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            throw new IllegalStateException("URL FHIR SATUSEHAT tidak dapat dibaca.", e);
        }
    }

    public static final class HasilEpisode {
        public String idEpisode = "";
        public String idCondition = "";
        public String idEncounter = "";
        public String noRawat = "";
        public String kodePenyakit = "";
        public String namaPenyakit = "";
        public String statusLanjut = "";
        public String jenisEpisode = "";
        public String statusEpisode = "";
        public String tanggalMulai = "";
        public boolean tutupSetelahEncounter;
        public boolean dilewati;
        public boolean dibatalkan;
    }

    private static final class Konteks {
        String noRawat = "";
        String noRkmMedis = "";
        String namaPasien = "";
        String namaPoli = "";
        String kodePoli = "";
        String ktpPasien = "";
        String namaDokter = "";
        String ktpDokter = "";
        String idPasien = "";
        String idDokter = "";
        String idOrg = "";
        String kodePenyakit = "";
        String namaPenyakit = "";
        String statusLanjut = "";
        String tanggalMulai = "";
        String tanggalSelesai = "";
        String laterality = "unknown";
    }

    private static final class Episode {
        String idEpisode = "";
        String idCondition = "";
        String kodePenyakit = "";
        String namaPenyakit = "";
        String laterality = "unknown";
        String status = "";
        String tanggalMulai = "";
        boolean kunjunganSaatIni;
        boolean conditionBaru;
        boolean episodeBaru;
    }

    private static final class OpsiEpisode {
        static final int PILIH = 0;
        static final int GUNAKAN = 1;
        static final int BUAT_BARU = 2;
        static final int LEWATI = 3;

        final int aksi;
        final Episode episode;
        final String label;

        OpsiEpisode(int aksi, Episode episode, String label) {
            this.aksi = aksi;
            this.episode = episode;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final class Keputusan {
        OpsiEpisode opsi;
        String laterality = "unknown";
        boolean tutup;
        boolean dibatalkan;
    }

    /**
     * Sarankan episode aktif yang cocok, lalu minta konfirmasi sebelum membuat/memakai episode.
     * Episode baru disertakan dalam transaction Encounter agar referensi Condition.encounter valid.
     */
    public HasilEpisode siapkan(String noRawat, String jenisEpisode, String kodePenyakit,
            String namaPenyakit, boolean updateEncounter, Component parent) throws Exception {
        Konteks k = ambilKonteks(noRawat);
        if (k == null) {
            throw new IllegalStateException("Data kunjungan tidak ditemukan untuk No. Rawat " + noRawat + ".");
        }
        k.kodePenyakit = nz(kodePenyakit);
        k.namaPenyakit = nz(namaPenyakit).equals("") ? k.kodePenyakit : nz(namaPenyakit);
        if (k.idPasien.equals("")) {
            throw new IllegalStateException("ID pasien SATUSEHAT belum ditemukan untuk No. Rawat " + noRawat + ".");
        }
        if (k.kodePenyakit.equals("")) {
            throw new IllegalStateException("EpisodeOfCare memerlukan diagnosis; diagnosis utama belum ada untuk No. Rawat "
                    + noRawat + ".");
        }
        if (k.tanggalMulai.equals("")) {
            throw new IllegalStateException("Tanggal mulai EpisodeOfCare tidak valid untuk No. Rawat " + noRawat + ".");
        }
        if (!jenisEpisode.equals("ANC") && !jenisEpisode.equals("MATA")) {
            throw new IllegalArgumentException("Jenis EpisodeOfCare tidak didukung: " + jenisEpisode);
        }
        k.laterality = jenisEpisode.equals("MATA")
                ? tebakLaterality(k.kodePenyakit, k.namaPenyakit) : "not-applicable";

        List<Episode> kandidat = cariKandidat(k, jenisEpisode, updateEncounter);
        Keputusan keputusan = mintaKonfirmasi(k, jenisEpisode, kandidat, parent);
        HasilEpisode hasil = new HasilEpisode();
        hasil.noRawat = k.noRawat;
        hasil.kodePenyakit = k.kodePenyakit;
        hasil.namaPenyakit = k.namaPenyakit;
        hasil.statusLanjut = k.statusLanjut;
        hasil.jenisEpisode = jenisEpisode;
        hasil.tanggalMulai = k.tanggalMulai;
        if (keputusan.dibatalkan) {
            hasil.dibatalkan = true;
            return hasil;
        }
        k.laterality = keputusan.laterality;
        if (keputusan.opsi.aksi == OpsiEpisode.LEWATI) {
            hasil.dilewati = true;
            return hasil;
        }

        Episode episode = keputusan.opsi.episode;
        if (keputusan.opsi.aksi == OpsiEpisode.BUAT_BARU) {
            episode = new Episode();
            episode.idEpisode = UUID.randomUUID().toString();
            episode.idCondition = stableResourceId("ConditionEpisode", episode.idEpisode);
            episode.kodePenyakit = k.kodePenyakit;
            episode.namaPenyakit = k.namaPenyakit;
            episode.laterality = k.laterality;
            episode.status = "pending";
            episode.tanggalMulai = k.tanggalMulai;
            simpanPending(k, jenisEpisode, episode);
        } else if (episode.idCondition.equals("")) {
            episode.idCondition = stableResourceId("ConditionEpisode", episode.idEpisode);
        }

        hasil.idEpisode = episode.idEpisode;
        hasil.idCondition = episode.idCondition;
        hasil.statusEpisode = episode.status;
        hasil.tutupSetelahEncounter = keputusan.tutup
                && (episode.status.equals("active") || episode.status.equals("pending"));
        return hasil;
    }

    /**
     * Kirim EpisodeOfCare dan Condition mandiri untuk satu kunjungan.
     * Diagnosis utama diambil otomatis dari diagnosa_pasien dengan prioritas terendah.
     */
    public HasilEpisode kirimMandiri(String noRawat, String idEncounter, Component parent) throws Exception {
        Konteks k = ambilKonteks(noRawat);
        if (k == null) {
            throw new IllegalStateException("Data kunjungan tidak ditemukan untuk No. Rawat " + noRawat + ".");
        }
        if (idEncounter == null || idEncounter.trim().equals("")) {
            throw new IllegalStateException("ID Encounter SATUSEHAT belum tersedia untuk No. Rawat " + noRawat + ".");
        }
        String jenisEpisode = deteksiJenisEpisode(k.kodePoli, k.namaPoli);
        if (jenisEpisode.equals("")) {
            throw new IllegalStateException("EpisodeOfCare mandiri hanya tersedia untuk poli ANC atau mata.");
        }

        String[] diagnosis = ambilDiagnosisUtama(noRawat, k.statusLanjut);
        if (diagnosis[0].equals("")) {
            throw new IllegalStateException("Diagnosis utama belum tersedia untuk No. Rawat " + noRawat + ".");
        }
        HasilEpisode hasil = siapkan(noRawat, jenisEpisode, diagnosis[0], diagnosis[1], true, parent);
        if (hasil.dibatalkan || hasil.dilewati) {
            return hasil;
        }

        Episode episode = new Episode();
        episode.idEpisode = hasil.idEpisode;
        episode.idCondition = hasil.idCondition;
        episode.kodePenyakit = hasil.kodePenyakit;
        episode.namaPenyakit = hasil.namaPenyakit;
        episode.laterality = jenisEpisode.equals("MATA") ? "unknown" : "not-applicable";
        episode.status = "active";
        episode.tanggalMulai = hasil.tanggalMulai;
        String referensiEncounter = idEncounter.trim();
        if (!referensiEncounter.startsWith("Encounter/")) {
            referensiEncounter = "Encounter/" + referensiEncounter;
        }
        hasil.idEncounter = referensiEncounter;

        kirimBundle(k, jenisEpisode, episode, "active", "", referensiEncounter,
                hasil.statusEpisode.equals("pending"));
        tandaiAktif(hasil);
        simpanKunjungan(hasil);
        return hasil;
    }

    /** Kirim langkah otomatis EpisodeOfCare sesuai urutan Bundle tanpa dialog interaktif. */
    public void kirimOtomatisBundle(String noRawat, String idEncounter) throws Exception {
        if (idEncounter == null || idEncounter.trim().equals("")) {
            throw new IllegalStateException("ID Encounter SATUSEHAT belum tersedia untuk No. Rawat " + noRawat + ".");
        }
        Konteks k = ambilKonteks(noRawat);
        if (k == null) {
            throw new IllegalStateException("Data kunjungan tidak ditemukan untuk No. Rawat " + noRawat + ".");
        }
        if (k.idPasien.equals("") || k.idOrg.equals("")) {
            throw new IllegalStateException("IHS Patient atau Organization belum tersedia untuk No. Rawat " + noRawat + ".");
        }
        String[] diagnosis = ambilDiagnosisUtama(noRawat, k.statusLanjut);
        if (diagnosis[0].equals("")) {
            System.out.println("EpisodeOfCare dilewati: diagnosis utama belum tersedia untuk No. Rawat " + noRawat + ".");
            return;
        }

        String statusMapping;
        if (k.statusLanjut.equalsIgnoreCase("Ranap")) {
            statusMapping = "Ranap";
        } else if (k.statusLanjut.equalsIgnoreCase("Ralan")) {
            statusMapping = "Ralan";
        } else {
            throw new IllegalStateException("Status rawat tidak dikenali untuk EpisodeOfCare: " + k.statusLanjut);
        }
        Episode episode = new Episode();
        String conditionSystem = "http://sys-ids.kemkes.go.id/condition/" + k.idOrg;
        String conditionValue = noRawat + "-" + diagnosis[0];
        String idCondition = cariIdServerByIdentifier("Condition", conditionSystem, conditionValue);
        episode.conditionBaru = idCondition.equals("");
        if (episode.conditionBaru) idCondition = UUID.randomUUID().toString();

        String episodeSystem = "http://sys-ids.kemkes.go.id/episode-of-care/" + k.idOrg;
        String idEpisode = cariIdServerByIdentifier("EpisodeOfCare", episodeSystem, noRawat);
        episode.episodeBaru = idEpisode.equals("");
        if (episode.episodeBaru) idEpisode = UUID.randomUUID().toString();

        episode.idEpisode = idEpisode;
        episode.idCondition = idCondition;
        episode.kodePenyakit = diagnosis[0];
        episode.namaPenyakit = diagnosis[1];
        episode.tanggalMulai = k.tanggalMulai;

        String referensiEncounter = idEncounter.trim();
        if (!referensiEncounter.startsWith("Encounter/")) {
            referensiEncounter = "Encounter/" + referensiEncounter;
        }
        ObjectNode bundle = mapper.createObjectNode();
        bundle.put("resourceType", "Bundle");
        bundle.put("type", "transaction");
        ArrayNode entries = bundle.putArray("entry");
        String idConditionServer = cariIdServerByIdentifier("Condition",
                "http://sys-ids.kemkes.go.id/condition/" + k.idOrg,
                noRawat + "-" + diagnosis[0]);
        tambahEntryIdempotent(entries, "Condition", episode.idCondition,
                "http://sys-ids.kemkes.go.id/condition/" + k.idOrg,
                noRawat + "-" + diagnosis[0],
                buatConditionBundle(k, episode, referensiEncounter), idConditionServer);

        String idEpisodeServer = cariIdServerByIdentifier("EpisodeOfCare",
                "http://sys-ids.kemkes.go.id/episode-of-care/" + k.idOrg, noRawat);
        tambahEntryIdempotent(entries, "EpisodeOfCare", episode.idEpisode,
                "http://sys-ids.kemkes.go.id/episode-of-care/" + k.idOrg,
                noRawat, buatEpisodeOfCareBundle(k, episode), idEpisodeServer);

        String payload = mapper.writeValueAsString(bundle);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        SatuSehatHttpLogger_v2.Konteks.set("EpisodeOfCare", noRawat);
        try {
            String body = api.getRest().exchange(link, HttpMethod.POST,
                    new HttpEntity<>(payload, headers), String.class).getBody();
            validasiResponseBundle(body);
        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            System.out.println("Error EpisodeOfCare Status Code: " + ex.getStatusCode());
            System.out.println("Error EpisodeOfCare Body: " + ex.getResponseBodyAsString());
            throw ex;
        } finally {
            SatuSehatHttpLogger_v2.Konteks.bersihkan();
        }
        simpanEpisodeTersimpan(noRawat, diagnosis[0], statusMapping, episode.idEpisode);
    }

    private void simpanEpisodeTersimpan(String noRawat, String kodePenyakit, String status, String idEpisode)
            throws SQLException {
        try (PreparedStatement p = koneksi.prepareStatement(
                "insert into satu_sehat_episode_of_care (no_rawat,kd_penyakit,status,id_episode_of_care) "
                + "values (?,?,?,?) on duplicate key update id_episode_of_care=values(id_episode_of_care)")) {
            p.setString(1, noRawat);
            p.setString(2, kodePenyakit);
            p.setString(3, status);
            p.setString(4, idEpisode);
            p.executeUpdate();
        }
    }

    private ObjectNode buatConditionBundle(Konteks k, Episode e, String encounterReference) {
        ObjectNode condition = mapper.createObjectNode();
        condition.put("resourceType", "Condition");
        condition.put("id", e.idCondition);
        ObjectNode identifier = condition.putArray("identifier").addObject();
        identifier.put("use", "official");
        identifier.put("system", "http://sys-ids.kemkes.go.id/condition/" + k.idOrg);
        identifier.put("value", k.noRawat + "-" + e.kodePenyakit);
        ObjectNode clinical = condition.putObject("clinicalStatus").putArray("coding").addObject();
        clinical.put("system", "http://terminology.hl7.org/CodeSystem/condition-clinical");
        clinical.put("code", "active");
        clinical.put("display", "Active");
        ObjectNode category = condition.putArray("category").addObject().putArray("coding").addObject();
        category.put("system", "http://terminology.hl7.org/CodeSystem/condition-category");
        category.put("code", "encounter-diagnosis");
        category.put("display", "Encounter Diagnosis");
        ObjectNode code = condition.putObject("code");
        ObjectNode coding = code.putArray("coding").addObject();
        coding.put("system", "http://hl7.org/fhir/sid/icd-10");
        coding.put("code", e.kodePenyakit);
        coding.put("display", e.namaPenyakit);
        code.put("text", e.namaPenyakit);
        ObjectNode subject = condition.putObject("subject");
        subject.put("reference", "Patient/" + k.idPasien);
        subject.put("display", k.namaPasien);
        condition.putObject("encounter").put("reference", encounterReference);
        if (!e.tanggalMulai.equals("")) {
            condition.put("recordedDate", e.tanggalMulai);
        }
        return condition;
    }

    private ObjectNode buatEpisodeOfCareBundle(Konteks k, Episode e) {
        ObjectNode episode = mapper.createObjectNode();
        episode.put("resourceType", "EpisodeOfCare");
        episode.put("id", e.idEpisode);
        ObjectNode identifier = episode.putArray("identifier").addObject();
        identifier.put("use", "official");
        identifier.put("system", "http://sys-ids.kemkes.go.id/episode-of-care/" + k.idOrg);
        identifier.put("value", k.noRawat);
        boolean selesai = !k.tanggalSelesai.equals("");
        String statusEpisode = selesai ? "finished" : "active";
        episode.put("status", statusEpisode);
        ObjectNode status = episode.putArray("statusHistory").addObject();
        status.put("status", statusEpisode);
        ObjectNode statusPeriod = status.putObject("period");
        if (!e.tanggalMulai.equals("")) {
            statusPeriod.put("start", e.tanggalMulai);
        }
        if (selesai) {
            statusPeriod.put("end", k.tanggalSelesai);
        }
        ObjectNode diagnosis = episode.putArray("diagnosis").addObject();
        String conditionReference = e.conditionBaru
                ? "urn:uuid:" + e.idCondition
                : "Condition/" + e.idCondition;
        diagnosis.putObject("condition").put("reference", conditionReference);
        ObjectNode role = diagnosis.putObject("role").putArray("coding").addObject();
        role.put("system", "http://terminology.hl7.org/CodeSystem/diagnosis-role");
        role.put("code", "AD");
        role.put("display", "Admission diagnosis");
        diagnosis.put("rank", 1);
        ObjectNode patient = episode.putObject("patient");
        patient.put("reference", "Patient/" + k.idPasien);
        patient.put("display", k.namaPasien);
        episode.putObject("managingOrganization").put("reference", "Organization/" + k.idOrg);
        ObjectNode period = episode.putObject("period");
        if (!e.tanggalMulai.equals("")) {
            period.put("start", e.tanggalMulai);
        }
        if (selesai) {
            period.put("end", k.tanggalSelesai);
        }
        if (!k.idDokter.equals("")) {
            ObjectNode careManager = episode.putObject("careManager");
            careManager.put("reference", "Practitioner/" + k.idDokter);
            careManager.put("display", k.namaDokter);
        }
        return episode;
    }

    private String[] ambilDiagnosisUtama(String noRawat, String statusLanjut) throws SQLException {
        String status = statusLanjut == null ? "" : statusLanjut.trim();
        String sql = "select dp.kd_penyakit,ifnull(p.nm_penyakit,dp.kd_penyakit) as nm_penyakit "
                + "from diagnosa_pasien dp left join penyakit p on p.kd_penyakit=dp.kd_penyakit "
                + "where dp.no_rawat=? ";
        if (!status.equals("")) {
            sql += "and dp.status=? ";
        }
        sql += "order by dp.prioritas asc limit 1";
        String[] hasil = ambilDiagnosisDenganSql(noRawat, status, sql);
        if (hasil[0].equals("") && !status.equals("")) {
            String sqlFallback = "select dp.kd_penyakit,ifnull(p.nm_penyakit,dp.kd_penyakit) as nm_penyakit "
                    + "from diagnosa_pasien dp left join penyakit p on p.kd_penyakit=dp.kd_penyakit "
                    + "where dp.no_rawat=? order by dp.prioritas asc limit 1";
            hasil = ambilDiagnosisDenganSql(noRawat, "", sqlFallback);
        }
        return hasil;
    }

    private String[] ambilDiagnosisDenganSql(String noRawat, String status, String sql) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            ps.setString(1, noRawat);
            if (!status.equals("")) {
                ps.setString(2, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        nz(rs.getString("kd_penyakit")),
                        nz(rs.getString("nm_penyakit"))
                    };
                }
            }
        }
        return new String[]{"", ""};
    }

    /** Preview transaction Bundle tanpa mengirim atau mengubah database. */
    public JsonNode bangun(String noRawat, String idEncounter, String kodePenyakit,
            String namaPenyakit) throws Exception {
        Konteks k = ambilKonteks(noRawat);
        if (k == null || kodePenyakit == null || kodePenyakit.equals("") || k.idPasien.equals("")) {
            return null;
        }
        k.kodePenyakit = kodePenyakit;
        k.namaPenyakit = namaPenyakit == null || namaPenyakit.equals("") ? kodePenyakit : namaPenyakit;
        if (idEncounter == null || idEncounter.trim().equals("")) {
            return null;
        }
        Episode episode = new Episode();
        episode.idEpisode = stableResourceId("EpisodeOfCare", noRawat);
        episode.idCondition = stableResourceId("ConditionEpisode", noRawat);
        episode.kodePenyakit = k.kodePenyakit;
        episode.namaPenyakit = k.namaPenyakit;
        episode.tanggalMulai = k.tanggalMulai;
        String referensiEncounter = idEncounter.trim();
        if (!referensiEncounter.startsWith("Encounter/")) {
            referensiEncounter = "Encounter/" + referensiEncounter;
        }
        ObjectNode bundle = mapper.createObjectNode();
        bundle.put("resourceType", "Bundle");
        bundle.put("type", "transaction");
        ArrayNode entries = bundle.putArray("entry");
        tambahEntry(entries, "Condition", episode.idCondition,
                buatConditionBundle(k, episode, referensiEncounter));
        tambahEntry(entries, "EpisodeOfCare", episode.idEpisode, buatEpisodeOfCareBundle(k, episode));
        return bundle;
    }

    /** Tambahkan EpisodeOfCare baru ke transaction yang sama dengan Encounter kunjungannya. */
    public void tambahkanKeBundle(ObjectNode bundle, HasilEpisode hasil, String encounterReference)
            throws Exception {
        if (hasil == null || !hasil.statusEpisode.equals("pending")) {
            return;
        }
        if (encounterReference == null || encounterReference.trim().equals("")) {
            throw new IllegalArgumentException("EpisodeOfCare memerlukan referensi Encounter.");
        }
        Konteks k = ambilKonteks(hasil.noRawat);
        if (k == null) {
            throw new IllegalStateException("Data kunjungan tidak ditemukan untuk No. Rawat " + hasil.noRawat + ".");
        }
        Episode episode = new Episode();
        episode.idEpisode = hasil.idEpisode;
        episode.idCondition = hasil.idCondition;
        episode.kodePenyakit = hasil.kodePenyakit;
        episode.namaPenyakit = hasil.namaPenyakit;
        episode.status = "active";
        episode.tanggalMulai = hasil.tanggalMulai;

        ArrayNode entries = (ArrayNode) bundle.get("entry");
        ObjectNode condition = buatCondition(k, episode, encounterReference);
        condition.remove("id");
        String conditionFullUrl = "urn:uuid:" + episode.idCondition;
        ObjectNode conditionEntry = entries.addObject();
        conditionEntry.put("fullUrl", conditionFullUrl);
        conditionEntry.set("resource", condition);
        ObjectNode conditionRequest = conditionEntry.putObject("request");
        conditionRequest.put("method", "POST");
        conditionRequest.put("url", "Condition");

        ObjectNode episodeResource = buatEpisodeOfCare(k, hasil.jenisEpisode, episode, "active", "");
        episodeResource.remove("id");
        episodeResource.putArray("diagnosis").removeAll();
        ObjectNode diagnosis = episodeResource.putArray("diagnosis").addObject();
        diagnosis.putObject("condition").put("reference", conditionFullUrl);
        String episodeFullUrl = "urn:uuid:" + episode.idEpisode;
        ObjectNode episodeEntry = entries.addObject();
        episodeEntry.put("fullUrl", episodeFullUrl);
        episodeEntry.set("resource", episodeResource);
        ObjectNode episodeRequest = episodeEntry.putObject("request");
        episodeRequest.put("method", "POST");
        episodeRequest.put("url", "EpisodeOfCare");
    }

    public void tandaiAktif(HasilEpisode hasil) {
        if (hasil != null && hasil.statusEpisode.equals("pending")) {
            hasil.statusEpisode = "active";
        }
    }

    /** Simpan relasi kunjungan-diagnosis memakai tabel mapping yang sudah ada. */
    public void simpanKunjungan(HasilEpisode hasil) throws SQLException {
        if (hasil == null || hasil.idEpisode.equals("") || hasil.dilewati || hasil.dibatalkan) {
            return;
        }
        String status = hasil.statusLanjut.equalsIgnoreCase("Ranap") ? "Ranap" : "Ralan";
        try (Connection transaksi = koneksiDB.newConnection()) {
            transaksi.setAutoCommit(false);
            try {
                try (PreparedStatement p = transaksi.prepareStatement(
                        "insert into satu_sehat_episode_of_care "
                        + "(no_rawat,kd_penyakit,status,id_episode_of_care) values (?,?,?,?) "
                        + "on duplicate key update id_episode_of_care=values(id_episode_of_care)")) {
                    p.setString(1, hasil.noRawat);
                    p.setString(2, hasil.kodePenyakit);
                    p.setString(3, status);
                    p.setString(4, hasil.idEpisode);
                    p.executeUpdate();
                }
                transaksi.commit();
            } catch (SQLException e) {
                try {
                    transaksi.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }

    /** Tutup episode hanya setelah user menyetujui tindakan ini dan Encounter sukses dikirim. */
    public void tutup(HasilEpisode hasil, String tanggalSelesai) throws Exception {
        if (hasil == null || !hasil.tutupSetelahEncounter || hasil.idEpisode.equals("")) {
            return;
        }
        Konteks k = ambilKonteks(hasil.noRawat);
        if (k == null) {
            throw new IllegalStateException("Data EpisodeOfCare tidak dapat dimuat saat penutupan.");
        }
        Episode episode = ambilEpisode(hasil.idEpisode);
        if (episode == null) {
            throw new IllegalStateException("EpisodeOfCare " + hasil.idEpisode + " tidak ditemukan di tabel mapping.");
        }
        String akhir = waktuFhir(tanggalSelesai);
        if (akhir.equals("")) {
            akhir = k.tanggalMulai;
        }
        if (!episode.tanggalMulai.equals("") && akhir.compareTo(episode.tanggalMulai) < 0) {
            throw new IllegalArgumentException("Tanggal selesai EpisodeOfCare tidak boleh sebelum tanggal mulai.");
        }
        String referensiEncounter = hasil.idEncounter == null ? "" : hasil.idEncounter.trim();
        if (!referensiEncounter.equals("") && !referensiEncounter.startsWith("Encounter/")) {
            referensiEncounter = "Encounter/" + referensiEncounter;
        }
        if (referensiEncounter.equals("")) {
            throw new IllegalStateException("Condition EpisodeOfCare memerlukan ID Encounter SATUSEHAT.");
        }
        kirimBundle(k, hasil.jenisEpisode, episode, "finished", akhir, referensiEncounter, false);
        ubahStatus(episode.idEpisode, "finished", akhir);
        hasil.statusEpisode = "finished";
    }

    private Keputusan mintaKonfirmasi(Konteks k, String jenis, List<Episode> kandidat, Component parent)
            throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Konfirmasi EpisodeOfCare memerlukan aplikasi desktop.");
        }
        final Keputusan keputusan = new Keputusan();
        Runnable tampilkan = () -> {
            List<OpsiEpisode> opsi = new ArrayList<>();
            opsi.add(new OpsiEpisode(OpsiEpisode.PILIH, null, "Pilih tindakan..."));
            int pilihanCocok = -1;
            int jumlahCocok = 0;
            int pilihanKunjunganSaatIni = -1;
            int jumlahKunjunganSaatIni = 0;
            for (Episode e : kandidat) {
                opsi.add(new OpsiEpisode(OpsiEpisode.GUNAKAN, e, labelEpisode(e)));
                if (e.kunjunganSaatIni) {
                    pilihanKunjunganSaatIni = opsi.size() - 1;
                    jumlahKunjunganSaatIni++;
                }
                if (cocokTepat(k, e, jenis)) {
                    jumlahCocok++;
                    pilihanCocok = opsi.size() - 1;
                }
            }
            opsi.add(new OpsiEpisode(OpsiEpisode.BUAT_BARU, null, "Buat EpisodeOfCare baru"));
            opsi.add(new OpsiEpisode(OpsiEpisode.LEWATI, null, "Kirim tanpa EpisodeOfCare"));

            JComboBox<OpsiEpisode> pilihEpisode = new JComboBox<>(opsi.toArray(new OpsiEpisode[0]));
            if (jumlahKunjunganSaatIni == 1) {
                pilihEpisode.setSelectedIndex(pilihanKunjunganSaatIni);
            } else if (jumlahKunjunganSaatIni == 0 && jumlahCocok == 1) {
                pilihEpisode.setSelectedIndex(pilihanCocok);
            } else if (kandidat.isEmpty()) {
                pilihEpisode.setSelectedIndex(opsi.size() - 2);
            }
            JCheckBox tutup = new JCheckBox("Tutup episode setelah Encounter ini berhasil dikirim");
            OpsiEpisode opsiAwal = (OpsiEpisode) pilihEpisode.getSelectedItem();
            tutup.setEnabled(bisaDitutup(opsiAwal));
            pilihEpisode.addActionListener(event -> {
                OpsiEpisode terpilih = (OpsiEpisode) pilihEpisode.getSelectedItem();
                tutup.setEnabled(bisaDitutup(terpilih));
                if (!tutup.isEnabled()) {
                    tutup.setSelected(false);
                }
            });
            JLabel pasien = new JLabel("Pasien: " + k.namaPasien + "  |  Diagnosis: "
                    + k.kodePenyakit + " - " + k.namaPenyakit);
            JLabel tipe = new JLabel(jenis.equals("ANC")
                    ? "Jenis: ANC"
                    : "Jenis: Perawatan mata  |  Laterality diagnosis: " + k.laterality);
            JPanel panel = new JPanel(new BorderLayout(0, 8));
            JPanel informasi = new JPanel(new GridLayout(0, 1, 0, 4));
            informasi.add(pasien);
            informasi.add(tipe);
            JComboBox<String> laterality = null;
            if (jenis.equals("MATA")) {
                laterality = new JComboBox<>(new String[]{"unknown", "left", "right", "bilateral"});
                laterality.setSelectedItem(k.laterality);
                informasi.add(new JLabel("Sisi perawatan mata:"));
                informasi.add(laterality);
            }
            informasi.add(new JLabel("Gunakan saran episode, buat baru, atau lanjutkan tanpa episode:"));
            panel.add(informasi, BorderLayout.NORTH);
            panel.add(pilihEpisode, BorderLayout.CENTER);
            panel.add(tutup, BorderLayout.SOUTH);

            while (true) {
                int hasil = JOptionPane.showConfirmDialog(parent, panel, "Konfirmasi EpisodeOfCare",
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (hasil != JOptionPane.OK_OPTION) {
                    keputusan.dibatalkan = true;
                    return;
                }
                keputusan.opsi = (OpsiEpisode) pilihEpisode.getSelectedItem();
                if (keputusan.opsi != null && keputusan.opsi.aksi != OpsiEpisode.PILIH) {
                    break;
                }
                JOptionPane.showMessageDialog(parent, "Pilih episode, buat episode baru, atau lanjutkan tanpa episode.");
            }
            keputusan.laterality = laterality == null
                    ? "not-applicable" : String.valueOf(laterality.getSelectedItem());
            keputusan.tutup = tutup.isSelected() && bisaDitutup(keputusan.opsi);
        };
        if (SwingUtilities.isEventDispatchThread()) {
            tampilkan.run();
        } else {
            SwingUtilities.invokeAndWait(tampilkan);
        }
        if (!keputusan.dibatalkan && keputusan.opsi == null) {
            throw new IllegalStateException("Pilihan EpisodeOfCare tidak terbaca.");
        }
        return keputusan;
    }

    private List<Episode> cariKandidat(Konteks k, String jenis, boolean updateEncounter) throws SQLException {
        List<Episode> hasil = new ArrayList<>();
        String sql = "select distinct m.id_episode_of_care,m.kd_penyakit,"
                + "ifnull(p.nm_penyakit,m.kd_penyakit) as nama_penyakit,"
                + "case when m.no_rawat=? then 1 else 0 end as kunjungan_saat_ini,"
                + "concat(rp.tgl_registrasi,' ',rp.jam_reg) as waktu_mulai "
                + "from satu_sehat_episode_of_care m "
                + "inner join reg_periksa rp on rp.no_rawat=m.no_rawat "
                + "left join penyakit p on p.kd_penyakit=m.kd_penyakit "
                + "where rp.no_rkm_medis=? and m.id_episode_of_care is not null "
                + "and m.kd_penyakit=? "
                + "order by rp.tgl_registrasi desc";
        try (PreparedStatement p = koneksi.prepareStatement(sql)) {
            p.setString(1, updateEncounter ? k.noRawat : "");
            p.setString(2, k.noRkmMedis);
            p.setString(3, k.kodePenyakit);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Episode e = new Episode();
                    e.idEpisode = nz(r.getString("id_episode_of_care"));
                    e.idCondition = stableResourceId("ConditionEpisode", e.idEpisode);
                    e.kodePenyakit = nz(r.getString("kd_penyakit"));
                    e.namaPenyakit = nz(r.getString("nama_penyakit"));
                    e.laterality = jenis.equals("MATA") ? "unknown" : "not-applicable";
                    e.status = "active";
                    e.tanggalMulai = waktuDariDatabase(nz(r.getString("waktu_mulai")));
                    e.kunjunganSaatIni = r.getInt("kunjungan_saat_ini") == 1;
                    hasil.add(e);
                }
            }
        }
        return hasil;
    }

    private Konteks ambilKonteks(String noRawat) throws Exception {
        String sql = "select rp.no_rawat,rp.no_rkm_medis,rp.status_lanjut,rp.tgl_registrasi,rp.jam_reg,"
                + "rp.kd_poli,concat(rp.tgl_registrasi,' ',rp.jam_reg) as waktu_mulai,"
                + "ifnull((select max(concat(ki.tgl_keluar,' ',ki.jam_keluar)) from kamar_inap ki "
                + "where ki.no_rawat=rp.no_rawat and ki.tgl_keluar<>'0000-00-00'),'') as waktu_selesai,"
                + "p.no_ktp as ktp_pasien,p.nm_pasien,ifnull(d.nm_dokter,'') as nm_dokter,"
                + "ifnull(po.nm_poli,'') as nm_poli,"
                + "ifnull(pg.no_ktp,'') as ktp_dokter "
                + "from reg_periksa rp inner join pasien p on p.no_rkm_medis=rp.no_rkm_medis "
                + "left join dokter d on d.kd_dokter=rp.kd_dokter "
                + "left join poliklinik po on po.kd_poli=rp.kd_poli "
                + "left join pegawai pg on pg.nik=rp.kd_dokter where rp.no_rawat=? limit 1";
        try (PreparedStatement p = koneksi.prepareStatement(sql)) {
            p.setString(1, noRawat);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) {
                    return null;
                }
                Konteks k = new Konteks();
                k.noRawat = nz(r.getString("no_rawat"));
                k.noRkmMedis = nz(r.getString("no_rkm_medis"));
                k.kodePoli = nz(r.getString("kd_poli"));
                k.namaPasien = nz(r.getString("nm_pasien"));
                k.namaPoli = nz(r.getString("nm_poli"));
                k.ktpPasien = nz(r.getString("ktp_pasien"));
                k.namaDokter = nz(r.getString("nm_dokter"));
                k.ktpDokter = nz(r.getString("ktp_dokter"));
                k.statusLanjut = nz(r.getString("status_lanjut"));
                k.tanggalMulai = waktuDariDatabase(nz(r.getString("waktu_mulai")));
                k.tanggalSelesai = waktuDariDatabase(nz(r.getString("waktu_selesai")));
                k.idPasien = nz(cek.tampilIDPasien(k.ktpPasien));
                k.idDokter = nz(cek.tampilIDParktisi(k.ktpDokter));
                k.idOrg = koneksiDB.IDSATUSEHAT();
                return k;
            }
        }
    }

    private void simpanPending(Konteks k, String jenis, Episode e) throws SQLException {
        // Episode disimpan ke satu_sehat_episode_of_care setelah Bundle server berhasil.
        // Tidak ada tabel registry EpisodeOfCare tambahan.
    }

    private Episode ambilEpisode(String idEpisode) throws SQLException {
        String sql = "select m.id_episode_of_care,m.kd_penyakit,"
                + "ifnull(p.nm_penyakit,m.kd_penyakit) as nama_penyakit,"
                + "min(concat(rp.tgl_registrasi,' ',rp.jam_reg)) as waktu_mulai "
                + "from satu_sehat_episode_of_care m "
                + "inner join reg_periksa rp on rp.no_rawat=m.no_rawat "
                + "left join penyakit p on p.kd_penyakit=m.kd_penyakit "
                + "where m.id_episode_of_care=? "
                + "group by m.id_episode_of_care,m.kd_penyakit,p.nm_penyakit limit 1";
        try (PreparedStatement p = koneksi.prepareStatement(sql)) {
            p.setString(1, idEpisode);
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) {
                    return null;
                }
                Episode e = new Episode();
                e.idEpisode = nz(r.getString("id_episode_of_care"));
                e.idCondition = stableResourceId("ConditionEpisode", e.idEpisode);
                e.kodePenyakit = nz(r.getString("kd_penyakit"));
                e.namaPenyakit = nz(r.getString("nama_penyakit"));
                e.laterality = "unknown";
                e.status = "active";
                e.tanggalMulai = waktuDariDatabase(nz(r.getString("waktu_mulai")));
                return e;
            }
        }
    }

    private void ubahStatus(String idEpisode, String status, String tanggalSelesai) throws SQLException {
        // Status episode dimiliki SATUSEHAT melalui resource EpisodeOfCare.
        // Tabel mapping hanya menyimpan relasi kunjungan-diagnosis ke ID episode.
    }

    private void kirimBundle(Konteks k, String jenis, Episode e, String status, String tanggalSelesai,
            String encounterReference, boolean buatBaru)
            throws Exception {
        ObjectNode bundle = buatBundle(k, jenis, e, status, tanggalSelesai, encounterReference, buatBaru);
        String payload = mapper.writeValueAsString(bundle);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        try {
            String hasil = api.getRest().exchange(link, HttpMethod.POST,
                    new HttpEntity<>(payload, headers), String.class).getBody();
            validasiResponseBundle(hasil);
        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            System.out.println("Error EpisodeOfCare Status Code: " + ex.getStatusCode());
            System.out.println("Error EpisodeOfCare Body: " + ex.getResponseBodyAsString());
            throw ex;
        }
    }

    private ObjectNode buatBundle(Konteks k, String jenis, Episode e, String status, String tanggalSelesai,
            String encounterReference, boolean buatBaru) {
        if (encounterReference == null || encounterReference.trim().equals("")) {
            throw new IllegalArgumentException("Condition EpisodeOfCare memerlukan referensi Encounter.");
        }
        ObjectNode bundle = mapper.createObjectNode();
        bundle.put("resourceType", "Bundle");
        bundle.put("type", "transaction");
        ArrayNode entries = bundle.putArray("entry");

        if (buatBaru) {
            tambahEntryPost(entries, "urn:uuid:" + e.idCondition, "Condition",
                    buatCondition(k, e, encounterReference));
            ObjectNode episode = buatEpisodeOfCare(k, jenis, e, status, tanggalSelesai);
            tambahEntryPost(entries, "urn:uuid:" + e.idEpisode, "EpisodeOfCare", episode);
        } else {
            tambahEntry(entries, "Condition", e.idCondition, buatCondition(k, e, encounterReference));
            tambahEntry(entries, "EpisodeOfCare", e.idEpisode,
                    buatEpisodeOfCare(k, jenis, e, status, tanggalSelesai));
        }
        return bundle;
    }

    private ObjectNode buatCondition(Konteks k, Episode e, String encounterReference) {
        ObjectNode condition = mapper.createObjectNode();
        condition.put("resourceType", "Condition");
        condition.put("id", e.idCondition);
        ObjectNode clinical = condition.putObject("clinicalStatus").putArray("coding").addObject();
        clinical.put("system", "http://terminology.hl7.org/CodeSystem/condition-clinical");
        clinical.put("code", "active");
        clinical.put("display", "Active");
        ObjectNode category = condition.putArray("category").addObject().putArray("coding").addObject();
        category.put("system", "http://terminology.hl7.org/CodeSystem/condition-category");
        category.put("code", "problem-list-item");
        category.put("display", "Problem List Item");
        ObjectNode code = condition.putObject("code");
        ObjectNode coding = code.putArray("coding").addObject();
        coding.put("system", "http://hl7.org/fhir/sid/icd-10");
        coding.put("code", e.kodePenyakit);
        coding.put("display", e.namaPenyakit);
        code.put("text", e.namaPenyakit);
        ObjectNode subject = condition.putObject("subject");
        subject.put("reference", "Patient/" + k.idPasien);
        subject.put("display", k.namaPasien);
        condition.putObject("encounter").put("reference", encounterReference.trim());
        if (!e.tanggalMulai.equals("")) {
            condition.put("recordedDate", e.tanggalMulai);
        }
        return condition;
    }

    private ObjectNode buatEpisodeOfCare(Konteks k, String jenis, Episode e, String status,
            String tanggalSelesai) {
        ObjectNode episode = mapper.createObjectNode();
        episode.put("resourceType", "EpisodeOfCare");
        episode.put("id", e.idEpisode);
        episode.put("status", status);

        ObjectNode identifier = episode.putArray("identifier").addObject();
        identifier.put("use", "official");
        identifier.put("system", "http://sys-ids.kemkes.go.id/episode-of-care/" + k.idOrg);
        identifier.put("value", k.noRawat);

        ArrayNode statusHistory = episode.putArray("statusHistory");
        ObjectNode active = statusHistory.addObject();
        active.put("status", "active");
        ObjectNode activePeriod = active.putObject("period");
        if (!e.tanggalMulai.equals("")) {
            activePeriod.put("start", e.tanggalMulai);
        }
        if (status.equals("finished") && !tanggalSelesai.equals("")) {
            activePeriod.put("end", tanggalSelesai);
            ObjectNode finished = statusHistory.addObject();
            finished.put("status", "finished");
            finished.putObject("period").put("start", tanggalSelesai);
        }

        ObjectNode diagnosis = episode.putArray("diagnosis").addObject();
        String conditionReference = e.conditionBaru
                ? "urn:uuid:" + e.idCondition
                : "Condition/" + e.idCondition;
        diagnosis.putObject("condition").put("reference", conditionReference);
        diagnosis.put("rank", 1);

        if (jenis.equals("ANC")) {
            ObjectNode typeCoding = episode.putArray("type").addObject().putArray("coding").addObject();
            typeCoding.put("system", "https://terminology.kemkes.go.id/CodeSystem/episodeofcare-type");
            typeCoding.put("code", "ANC");
            typeCoding.put("display", "Antenatal Care");
        } else {
            episode.putArray("type").addObject().put("text", "Perawatan mata");
        }

        ObjectNode patient = episode.putObject("patient");
        patient.put("reference", "Patient/" + k.idPasien);
        patient.put("display", k.namaPasien);
        episode.putObject("managingOrganization").put("reference", "Organization/" + k.idOrg);
        ObjectNode period = episode.putObject("period");
        if (!e.tanggalMulai.equals("")) {
            period.put("start", e.tanggalMulai);
        }
        if (status.equals("finished") && !tanggalSelesai.equals("")) {
            period.put("end", tanggalSelesai);
        }
        if (!k.idDokter.equals("")) {
            ObjectNode careManager = episode.putObject("careManager");
            careManager.put("reference", "Practitioner/" + k.idDokter);
            careManager.put("display", k.namaDokter);
        }
        return episode;
    }

    private void tambahEntry(ArrayNode entries, String resourceType, String id, ObjectNode resource) {
        ObjectNode entry = entries.addObject();
        entry.put("fullUrl", resourceType + "/" + id);
        entry.set("resource", resource);
        ObjectNode request = entry.putObject("request");
        request.put("method", "PUT");
        request.put("url", resourceType + "/" + id);
    }

    private void tambahEntryIdempotent(ArrayNode entries, String resourceType, String candidateId,
            String identifierSystem, String identifierValue, ObjectNode resource, String existingId) {
        ObjectNode entry = entries.addObject();
        if (!existingId.equals("")) {
            resource.put("id", existingId);
            entry.put("fullUrl", resourceType + "/" + existingId);
        } else {
            resource.remove("id");
            entry.put("fullUrl", "urn:uuid:" + candidateId);
        }
        entry.set("resource", resource);
        ObjectNode request = entry.putObject("request");
        if (!existingId.equals("")) {
            request.put("method", "PUT");
            request.put("url", resourceType + "/" + existingId);
        } else {
            request.put("method", "POST");
            request.put("url", resourceType);
            request.put("ifNoneExist", "identifier=" + identifierSystem + "|" + identifierValue);
        }
    }

    private String cariIdServerByIdentifier(String resourceType, String identifierSystem, String identifierValue) {
        if (identifierSystem == null || identifierSystem.equals("")
                || identifierValue == null || identifierValue.equals("")) return "";
        try {
            HttpHeaders h = new HttpHeaders();
            h.add("Authorization", "Bearer " + api.TokenSatuSehat());
            HttpEntity req = new HttpEntity(h);
            String token = java.net.URLEncoder.encode(identifierSystem + "|" + identifierValue, "UTF-8");
            java.net.URI uri = java.net.URI.create(link + "/" + resourceType + "?identifier=" + token + "&_count=1");
            JsonNode r = mapper.readTree(api.getRest().exchange(uri, HttpMethod.GET, req, String.class).getBody());
            if (r.path("total").asInt(0) > 0) {
                JsonNode entries = r.path("entry");
                if (entries.isArray() && entries.size() > 0) {
                    String id = entries.get(0).path("resource").path("id").asText();
                    if (!id.equals("")) return id;
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Episode cariIdServerByIdentifier (" + resourceType + ") : " + e);
        }
        return "";
    }

    private void tambahEntryPost(ArrayNode entries, String fullUrl, String resourceType,
            ObjectNode resource) {
        ObjectNode entry = entries.addObject();
        entry.put("fullUrl", fullUrl);
        entry.set("resource", resource);
        ObjectNode request = entry.putObject("request");
        request.put("method", "POST");
        request.put("url", resourceType);
    }

    private void validasiResponseBundle(String body) throws Exception {
        if (body == null || body.trim().equals("")) {
            throw new IllegalStateException("Response Bundle EpisodeOfCare kosong.");
        }
        JsonNode root = mapper.readTree(body);
        if (!root.path("type").asText().equals("transaction-response")) {
            throw new IllegalStateException("Response bukan transaction-response: " + body);
        }
        JsonNode entries = root.path("entry");
        if (!entries.isArray() || entries.size() != 2) {
            throw new IllegalStateException("Response Bundle EpisodeOfCare tidak berisi dua entry: " + body);
        }
        for (JsonNode entry : entries) {
            String status = entry.path("response").path("status").asText();
            if (!status.matches("2[0-9][0-9]( .*)?")) {
                throw new IllegalStateException("Entry Bundle EpisodeOfCare gagal: " + status + " | " + body);
            }
        }
    }

    private boolean cocokTepat(Konteks k, Episode e, String jenis) {
        if (e.kunjunganSaatIni) {
            return true;
        }
        if (e.status.equals("finished") || e.status.equals("cancelled")) {
            return false;
        }
        if (jenis.equals("ANC")) {
            return true;
        }
        return e.kodePenyakit.equalsIgnoreCase(k.kodePenyakit)
                && e.laterality.equalsIgnoreCase(k.laterality);
    }

    private boolean bisaDitutup(OpsiEpisode opsi) {
        return opsi != null && (opsi.aksi == OpsiEpisode.BUAT_BARU
                || (opsi.aksi == OpsiEpisode.GUNAKAN
                && (opsi.episode.status.equals("active") || opsi.episode.status.equals("pending"))));
    }

    private String labelEpisode(Episode e) {
        String status = e.status.equals("pending") ? "menunggu kirim" : e.status;
        String laterality = e.laterality.equals("not-applicable") ? "" : " | " + e.laterality;
        return e.tanggalMulai + " | " + e.kodePenyakit + " - " + e.namaPenyakit
                + laterality + " | " + status + " | " + e.idEpisode;
    }

    private String tebakLaterality(String kode, String nama) {
        String nilai = (nz(kode) + " " + nz(nama)).toLowerCase(java.util.Locale.ROOT);
        boolean kiri = nilai.matches(".*\\b(kiri|left|sinistra)\\b.*");
        boolean kanan = nilai.matches(".*\\b(kanan|right|dextra|dexter)\\b.*");
        if (kiri && kanan) {
            return "bilateral";
        }
        if (kiri) {
            return "left";
        }
        if (kanan) {
            return "right";
        }
        if (nilai.matches(".*\\b(bilateral|kedua mata)\\b.*")) {
            return "bilateral";
        }
        return "unknown";
    }

    private String deteksiJenisEpisode(String kodePoli, String namaPoli) {
        String kode = nz(kodePoli).toLowerCase(java.util.Locale.ROOT);
        String nama = nz(namaPoli).toLowerCase(java.util.Locale.ROOT);
        if (nama.contains("anc")) {
            return "ANC";
        }
        if (kode.contains("mata") || kode.contains("oft") || kode.contains("oph")
                || nama.contains("mata") || nama.contains("oftalm") || nama.contains("ophthalm")) {
            return "MATA";
        }
        return "";
    }

    private String waktuDariDatabase(String nilai) {
        if (nilai == null || nilai.trim().equals("") || nilai.trim().startsWith("0000-00-00")) {
            return "";
        }
        String waktu = nilai.trim();
        if (waktu.contains(".")) {
            waktu = waktu.substring(0, waktu.indexOf('.'));
        }
        if (waktu.contains(" ")) {
            waktu = waktu.replace(" ", "T");
        }
        if (waktu.length() == 10) {
            waktu += "T00:00:00";
        }
        if (!waktu.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")) {
            return "";
        }
        return waktu + "+07:00";
    }

    private String waktuFhir(String nilai) {
        if (nilai == null || nilai.trim().equals("") || nilai.trim().startsWith("0000-00-00")) {
            return "";
        }
        String waktu = nilai.trim();
        if (waktu.contains(".")) {
            int pecahan = waktu.indexOf('.');
            int zona = waktu.indexOf('+', pecahan);
            if (zona < 0) {
                zona = waktu.indexOf('-', pecahan);
            }
            if (zona < 0) {
                zona = waktu.indexOf('Z', pecahan);
            }
            waktu = zona < 0 ? waktu.substring(0, pecahan)
                    : waktu.substring(0, pecahan) + waktu.substring(zona);
        }
        if (waktu.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return waktu + "T00:00:00+07:00";
        }
        if (waktu.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
            waktu = waktu.replace(' ', 'T');
        }
        if (waktu.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")) {
            return waktu + "+07:00";
        }
        return waktu.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(Z|[+-]\\d{2}:\\d{2})")
                ? waktu : "";
    }

    private String stableResourceId(String resourceType, String key) {
        return UUID.nameUUIDFromBytes((resourceType + "|" + nz(key).trim())
                .getBytes(StandardCharsets.UTF_8)).toString();
    }

    private String nz(String s) {
        return s == null ? "" : s;
    }
}
