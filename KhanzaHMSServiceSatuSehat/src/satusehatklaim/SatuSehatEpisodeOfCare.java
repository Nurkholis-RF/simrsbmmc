/*
 * Modul dikembangkan Oleh m.Nurkholis
 */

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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
 * Pengelola EpisodeOfCare untuk flow mandiri dan SatuSehatBundle.
 *
 * Relasi kunjungan-ke-episode disimpan di satu_sehat_episode_of_care;
 * map_episode_of_care hanya dipakai untuk routing diagnosis ANC/diab.
 */
public class SatuSehatEpisodeOfCare {

    private final Connection koneksi = koneksiDB.condb();
    private final fungsi.ApiSatuSehat api = new fungsi.ApiSatuSehat();
    private final fungsi.SatuSehatCekNIK cek = new fungsi.SatuSehatCekNIK();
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
        public String pesan = "";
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
     * Pilih otomatis bila hanya ada satu kandidat yang aman; minta konfirmasi bila ambigu.
     * Episode yang dipilih disiapkan untuk alur kirim mandiri setelah Encounter tersedia.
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
        if (!jenisEpisode.equals("ANC") && !jenisEpisode.equals("MATA") && !jenisEpisode.equals("diab")) {
            throw new IllegalArgumentException("Jenis EpisodeOfCare tidak didukung: " + jenisEpisode);
        }
        k.laterality = jenisEpisode.equals("MATA")
                ? tebakLaterality(k.kodePenyakit, k.namaPenyakit) : "not-applicable";

        List<Episode> kandidat = cariKandidat(k, jenisEpisode, updateEncounter);
        Keputusan keputusan = keputusanOtomatis(k, jenisEpisode, kandidat);
        if (keputusan == null) {
            keputusan = mintaKonfirmasi(k, jenisEpisode, kandidat, parent);
        }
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

    private Keputusan keputusanOtomatis(Konteks k, String jenis, List<Episode> kandidat) {
        Episode terpilih = null;
        int jumlahKunjunganSaatIni = 0;
        for (Episode episode : kandidat) {
            if (episode.kunjunganSaatIni) {
                terpilih = episode;
                jumlahKunjunganSaatIni++;
            }
        }
        if (jumlahKunjunganSaatIni > 1) {
            return null;
        }
        if (jumlahKunjunganSaatIni == 0) {
            int jumlahCocok = 0;
            for (Episode episode : kandidat) {
                if (cocokTepat(k, episode, jenis)) {
                    terpilih = episode;
                    jumlahCocok++;
                }
            }
            if (jumlahCocok > 1 || (jumlahCocok == 0 && !kandidat.isEmpty())) {
                return null;
            }
        }

        Keputusan keputusan = new Keputusan();
        keputusan.laterality = k.laterality;
        keputusan.opsi = terpilih == null
                ? new OpsiEpisode(OpsiEpisode.BUAT_BARU, null, "Buat EpisodeOfCare baru")
                : new OpsiEpisode(OpsiEpisode.GUNAKAN, terpilih, labelEpisode(terpilih));
        return keputusan;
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
        if (k.idOrg == null || k.idOrg.trim().equals("")) {
            throw new IllegalStateException("ID Organization SATUSEHAT belum tersedia untuk No. Rawat " + noRawat + ".");
        }
        String[] diagnosis = ambilDiagnosisUtama(noRawat, k.statusLanjut);
        if (diagnosis[0].equals("")) {
            HasilEpisode dilewati = new HasilEpisode();
            dilewati.noRawat = noRawat;
            dilewati.statusLanjut = k.statusLanjut;
            dilewati.dilewati = true;
            dilewati.pesan = "Diagnosis utama belum tersedia untuk No. Rawat " + noRawat + ".";
            return dilewati;
        }
        String jenisEpisode = deteksiJenisEpisode(k.kodePoli, k.namaPoli, diagnosis[0]);
        if (jenisEpisode.equals("")) {
            throw new IllegalStateException("Diagnosis utama tidak termasuk mapping ANC/diab dan poli bukan poli mata.");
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
        episode.conditionBaru = hasil.statusEpisode.equals("pending");
        String referensiEncounter = idEncounter.trim();
        if (!referensiEncounter.startsWith("Encounter/")) {
            referensiEncounter = "Encounter/" + referensiEncounter;
        }
        hasil.idEncounter = referensiEncounter;

        SatuSehatHttpLogger_v2.Konteks.set("EpisodeOfCare", noRawat);
        try {
            boolean episodeDipilih = !hasil.statusEpisode.equals("pending");
            JsonNode episodeServer = episodeDipilih
                    ? ambilResourceById("EpisodeOfCare", hasil.idEpisode)
                    : cariResourceByIdentifier("EpisodeOfCare",
                            "http://sys-ids.kemkes.go.id/episode-of-care/" + k.idOrg, noRawat);
            if (episodeDipilih && episodeServer == null) {
                throw new IllegalStateException("EpisodeOfCare " + hasil.idEpisode
                        + " dari mapping lokal tidak ditemukan di SATUSEHAT.");
            }

            JsonNode conditionServer = cariResourceByIdentifier("Condition",
                    "http://sys-ids.kemkes.go.id/condition/" + k.idOrg,
                    noRawat + "-" + episode.kodePenyakit);
            if (conditionServer == null) {
                ObjectNode condition = buatConditionMandiri(k, episode, referensiEncounter);
                String payloadCondition = mapper.writeValueAsString(condition);
                String conditionBody = api.getRest().exchange(link + "/Condition", HttpMethod.POST,
                        new HttpEntity<>(payloadCondition, headersJson()), String.class).getBody();
                String idCondition = idDariResourceResponse(conditionBody, "Condition");
                conditionServer = mapper.createObjectNode().put("id", idCondition);
            }
            episode.idCondition = conditionServer.path("id").asText();
            if (episode.idCondition.equals("")) {
                throw new IllegalStateException("ID Condition SATUSEHAT tidak ditemukan setelah POST.");
            }
            episode.conditionBaru = false;

            if (episodeServer == null) {
                ObjectNode resource = buatEpisodeOfCare(k, jenisEpisode, episode, "waitlist", "");
                resource.remove("id");
                resource.put("status", "waitlist");
                ArrayNode statusHistory = resource.putArray("statusHistory");
                ObjectNode waitlist = statusHistory.addObject();
                waitlist.put("status", "waitlist");
                if (!episode.tanggalMulai.equals("")) {
                    waitlist.putObject("period").put("start", episode.tanggalMulai);
                }
                if (jenisEpisode.equals("MATA")) {
                    ObjectNode typeCoding = resource.putArray("type").addObject().putArray("coding").addObject();
                    typeCoding.put("system", "http://terminology.kemkes.go.id");
                    typeCoding.put("code", "EMC");
                    typeCoding.put("display", "Eye Management Care");
                } else if (jenisEpisode.equals("ANC")) {
                    ObjectNode typeCoding = resource.putArray("type").addObject().putArray("coding").addObject();
                    typeCoding.put("system", "https://terminology.kemkes.go.id/CodeSystem/episodeofcare-type");
                    typeCoding.put("code", "ANC");
                    typeCoding.put("display", "Antenatal Care");
                } else {
                    resource.remove("type");
                }
                String payloadEpisode = mapper.writeValueAsString(resource);
                String episodeBody = api.getRest().exchange(link + "/EpisodeOfCare", HttpMethod.POST,
                        new HttpEntity<>(payloadEpisode, headersJson()), String.class).getBody();
                String idEpisode = idDariResourceResponse(episodeBody, "EpisodeOfCare");
                episodeServer = mapper.createObjectNode().put("id", idEpisode).put("status", "waitlist");
            } else {
                String statusServer = episodeServer.path("status").asText();
                if (statusServer.equals("") || statusServer.equals("finished")
                        || statusServer.equals("cancelled") || statusServer.equals("entered-in-error")) {
                    throw new IllegalStateException("EpisodeOfCare " + hasil.idEpisode
                            + " berstatus " + statusServer + " dan tidak dapat dilanjutkan.");
                }
                if (statusServer.equals("planned") || statusServer.equals("waitlist")
                        || statusServer.equals("onhold")) {
                    ubahStatusEpisodeServer(episodeServer.path("id").asText(), "active", "");
                }
                tambahkanDiagnosisEpisode(episodeServer.path("id").asText(), episode.idCondition);
            }
            hasil.idEpisode = episodeServer.path("id").asText();
            JsonNode statusEpisode = episodeServer.path("status");
            hasil.statusEpisode = statusEpisode.isMissingNode() || statusEpisode.isNull()
                    ? "waitlist" : statusEpisode.asText();
            if (hasil.idEpisode.equals("")) {
                throw new IllegalStateException("ID EpisodeOfCare SATUSEHAT tidak ditemukan.");
            }
            perbaruiTanggalMulaiEpisode(hasil.idEpisode, k.tanggalMulai);
            tautkanEncounter(referensiEncounter, hasil.idEpisode);
        } finally {
            SatuSehatHttpLogger_v2.Konteks.bersihkan();
        }
        simpanKunjungan(hasil);
        return hasil;
    }

    /**
     * Ubah status EpisodeOfCare mandiri memakai JSON Patch seperti contoh PATCH SATUSEHAT.
     * Encounter yang sudah ada tetap ditautkan, dan referensi sebelumnya tidak dihapus.
     */
    public void ubahStatusMandiri(String idEpisode, String idEncounter, String status) throws Exception {
        if (!"active".equals(status) && !"finished".equals(status)) {
            throw new IllegalArgumentException("Status EpisodeOfCare mandiri tidak didukung: " + status);
        }
        String id = idEpisode == null ? "" : idEpisode.trim();
        if (id.startsWith("EpisodeOfCare/")) {
            id = id.substring("EpisodeOfCare/".length());
        }
        if (id.equals("") || id.contains("/")) {
            throw new IllegalArgumentException("ID EpisodeOfCare SATUSEHAT tidak valid.");
        }
        String encounter = idEncounter == null ? "" : idEncounter.trim();
        if (encounter.equals("")) {
            throw new IllegalArgumentException("ID Encounter SATUSEHAT belum tersedia.");
        }
        if (encounter.startsWith("Encounter/")) {
            encounter = encounter.substring("Encounter/".length());
        }
        if (encounter.contains("/")) {
            throw new IllegalArgumentException("ID Encounter SATUSEHAT tidak valid.");
        }
        SatuSehatHttpLogger_v2.Konteks.set("EpisodeOfCare PATCH", "");
        try {
            tautkanEncounter("Encounter/" + encounter, id);
            String tanggalSelesai = status.equals("finished")
                    ? waktuFhir(java.time.LocalDateTime.now()
                            .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    : "";
            ubahStatusEpisodeServer(id, status, tanggalSelesai);
        } finally {
            SatuSehatHttpLogger_v2.Konteks.bersihkan();
        }
    }

    private void ubahStatusEpisodeServer(String idEpisode, String statusBaru,
            String tanggalSelesai) throws Exception {
        String url = link + "/EpisodeOfCare/" + idEpisode;
        JsonNode episode = mapper.readTree(api.getRest().exchange(url, HttpMethod.GET,
                new HttpEntity<>(headersJson()), String.class).getBody());
        String statusLama = episode.path("status").asText();
        if (statusLama.equals(statusBaru)) {
            return;
        }

        ArrayNode statusHistory = mapper.createArrayNode();
        JsonNode historyServer = episode.path("statusHistory");
        if (historyServer.isArray()) {
            for (JsonNode history : historyServer) {
                statusHistory.add(history.deepCopy());
            }
        }
        boolean sudahAdaStatus = false;
        for (JsonNode history : statusHistory) {
            if (history.path("status").asText().equals(statusBaru)) {
                sudahAdaStatus = true;
                break;
            }
        }
        if (!sudahAdaStatus) {
            ObjectNode historyBaru = statusHistory.addObject();
            historyBaru.put("status", statusBaru);
            ObjectNode period = historyBaru.putObject("period");
            String mulai = episode.path("period").path("start").asText();
            if (!mulai.equals("")) {
                period.put("start", mulai);
            } else {
                period.put("start", waktuFhir(java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            }
            if (statusBaru.equals("finished") && !tanggalSelesai.equals("")) {
                period.put("end", tanggalSelesai);
            }
        }

        ArrayNode patchBody = mapper.createArrayNode();
        ObjectNode statusPatch = patchBody.addObject();
        statusPatch.put("op", "replace");
        statusPatch.put("path", "/status");
        statusPatch.put("value", statusBaru);
        ObjectNode historyPatch = patchBody.addObject();
        historyPatch.put("op", "replace");
        historyPatch.put("path", "/statusHistory");
        historyPatch.set("value", statusHistory);

        if (statusBaru.equals("finished") && !tanggalSelesai.equals("")) {
            ObjectNode periodPatch = patchBody.addObject();
            periodPatch.put("op", "replace");
            periodPatch.put("path", "/period");
            ObjectNode periodValue = periodPatch.putObject("value");
            periodValue.put("start", episode.path("period").path("start").asText());
            periodValue.put("end", tanggalSelesai);
        }
        jalankanPatch(url, mapper.writeValueAsString(patchBody),
                "EpisodeOfCare Status/StatusHistory PATCH");
    }

    private HttpHeaders headersJson() throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        return headers;
    }

    private ObjectNode buatConditionMandiri(Konteks k, Episode e, String encounterReference) {
        ObjectNode condition = mapper.createObjectNode();
        condition.put("resourceType", "Condition");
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

    private JsonNode cariResourceByIdentifier(String resourceType, String identifierSystem,
            String identifierValue) throws Exception {
        String identifier = java.net.URLEncoder.encode(identifierSystem + "|" + identifierValue, "UTF-8");
        java.net.URI uri = java.net.URI.create(link + "/" + resourceType + "?identifier=" + identifier + "&_count=1");
        JsonNode bundle = mapper.readTree(api.getRest().exchange(uri, HttpMethod.GET,
                new HttpEntity<>(headersJson()), String.class).getBody());
        JsonNode entries = bundle.path("entry");
        if (entries.isArray() && entries.size() > 0) {
            JsonNode resource = entries.get(0).path("resource");
            if (resource.path("id").asText().equals("")) {
                throw new IllegalStateException("Pencarian " + resourceType
                        + " mengembalikan resource tanpa ID untuk identifier " + identifierValue + ".");
            }
            return resource;
        }
        if (bundle.path("total").asInt(0) > 0) {
            throw new IllegalStateException("Pencarian " + resourceType
                    + " menemukan data tetapi tidak mengembalikan resource untuk identifier "
                    + identifierValue + ".");
        }
        return null;
    }

    private JsonNode ambilResourceById(String resourceType, String id) throws Exception {
        String resourceId = id == null ? "" : id.trim();
        if (resourceId.startsWith(resourceType + "/")) {
            resourceId = resourceId.substring((resourceType + "/").length());
        }
        if (resourceId.equals("") || resourceId.contains("/")) {
            throw new IllegalArgumentException("ID " + resourceType + " SATUSEHAT tidak valid.");
        }
        JsonNode resource = mapper.readTree(api.getRest().exchange(link + "/" + resourceType + "/" + resourceId,
                HttpMethod.GET, new HttpEntity<>(headersJson()), String.class).getBody());
        if (!resourceType.equals(resource.path("resourceType").asText())
                || !resourceId.equals(resource.path("id").asText())) {
            throw new IllegalStateException("Response SATUSEHAT bukan " + resourceType + "/" + resourceId + ".");
        }
        return resource;
    }

    private void tambahkanDiagnosisEpisode(String idEpisode, String idCondition) throws Exception {
        JsonNode episode = ambilResourceById("EpisodeOfCare", idEpisode);
        JsonNode diagnosis = episode.path("diagnosis");
        if (diagnosis.isArray()) {
            for (JsonNode item : diagnosis) {
                if (item.path("condition").path("reference").asText().equals("Condition/" + idCondition)) {
                    return;
                }
            }
        } else if (!diagnosis.isMissingNode() && !diagnosis.isNull()) {
            throw new IllegalStateException("EpisodeOfCare.diagnosis bukan array pada " + idEpisode + ".");
        }

        ArrayNode patchBody = mapper.createArrayNode();
        ObjectNode operation = patchBody.addObject();
        operation.put("op", "add");
        ObjectNode diagnosisBaru;
        if (diagnosis.isArray()) {
            operation.put("path", "/diagnosis/-");
            diagnosisBaru = operation.putObject("value");
        } else {
            operation.put("path", "/diagnosis");
            diagnosisBaru = operation.putArray("value").addObject();
        }
        diagnosisBaru.putObject("condition").put("reference", "Condition/" + idCondition);
        diagnosisBaru.put("rank", 1);
        jalankanPatch(link + "/EpisodeOfCare/" + idEpisode,
                mapper.writeValueAsString(patchBody), "EpisodeOfCare Diagnosis PATCH");
    }

    private String idDariResourceResponse(String body, String resourceType) throws Exception {
        if (body == null || body.trim().equals("")) {
            throw new IllegalStateException("Response POST " + resourceType + " SATUSEHAT kosong.");
        }
        JsonNode resource = mapper.readTree(body);
        if (!resourceType.equals(resource.path("resourceType").asText())) {
            throw new IllegalStateException("Response POST " + resourceType
                    + " SATUSEHAT berisi resource type yang tidak sesuai: " + body);
        }
        String id = resource.path("id").asText();
        if (id.equals("")) {
            throw new IllegalStateException("Response POST " + resourceType
                    + " SATUSEHAT tidak memuat ID: " + body);
        }
        return id;
    }

    private void tautkanEncounter(String encounterReference, String idEpisode) throws Exception {
        String idEncounter = encounterReference.trim();
        if (idEncounter.startsWith("Encounter/")) {
            idEncounter = idEncounter.substring("Encounter/".length());
        }
        if (idEncounter.equals("") || idEncounter.contains("/")) {
            throw new IllegalArgumentException("ID Encounter SATUSEHAT tidak valid.");
        }
        String url = link + "/Encounter/" + idEncounter;
        JsonNode encounter = mapper.readTree(api.getRest().exchange(url, HttpMethod.GET,
                new HttpEntity<>(headersJson()), String.class).getBody());
        if (!encounter.path("resourceType").asText().equals("Encounter")) {
            throw new IllegalStateException("Response SATUSEHAT bukan resource Encounter: " + url);
        }
        JsonNode existing = encounter.path("episodeOfCare");
        if (existing.isArray()) {
            for (JsonNode reference : existing) {
                if (reference.path("reference").asText().equals("EpisodeOfCare/" + idEpisode)) {
                    return;
                }
            }
        } else if (!existing.isMissingNode() && !existing.isNull()) {
            throw new IllegalStateException("Encounter.episodeOfCare bukan array pada " + url);
        }

        ArrayNode patchBody = mapper.createArrayNode();
        ObjectNode operation = patchBody.addObject();
        operation.put("op", "add");
        if (existing.isArray()) {
            operation.put("path", "/episodeOfCare/-");
            operation.putObject("value").put("reference", "EpisodeOfCare/" + idEpisode);
        } else {
            operation.put("path", "/episodeOfCare");
            ArrayNode references = operation.putArray("value");
            references.addObject().put("reference", "EpisodeOfCare/" + idEpisode);
        }
        jalankanPatch(url, mapper.writeValueAsString(patchBody), "EpisodeOfCare Encounter PATCH");
    }

    private void perbaruiTanggalMulaiEpisode(String idEpisode, String tanggalKunjungan) throws Exception {
        if (tanggalKunjungan == null || tanggalKunjungan.trim().equals("")) {
            return;
        }
        java.time.Instant tanggalDiminta = instantDariFhir(tanggalKunjungan.trim());
        String url = link + "/EpisodeOfCare/" + idEpisode;
        JsonNode episode = mapper.readTree(api.getRest().exchange(url, HttpMethod.GET,
                new HttpEntity<>(headersJson()), String.class).getBody());
        if (!episode.path("resourceType").asText().equals("EpisodeOfCare")) {
            throw new IllegalStateException("Response SATUSEHAT bukan EpisodeOfCare/" + idEpisode + ".");
        }

        JsonNode periodServer = episode.path("period");
        ObjectNode period = periodServer.isObject()
                ? (ObjectNode) periodServer.deepCopy() : mapper.createObjectNode();
        String mulaiServer = period.path("start").asText();
        if (!mulaiServer.equals("")
                && !instantDariFhir(mulaiServer).isAfter(tanggalDiminta)) {
            return;
        }
        period.put("start", tanggalKunjungan.trim());

        JsonNode historyServer = episode.path("statusHistory");
        ArrayNode statusHistory = mapper.createArrayNode();
        if (historyServer.isArray()) {
            for (JsonNode history : historyServer) {
                statusHistory.add(history.deepCopy());
            }
        }
        int historyPalingAwal = -1;
        java.time.Instant tanggalHistoryPalingAwal = null;
        for (int i = 0; i < statusHistory.size(); i++) {
            String mulaiHistory = statusHistory.get(i).path("period").path("start").asText();
            if (mulaiHistory.equals("")) {
                continue;
            }
            java.time.Instant tanggalHistory = instantDariFhir(mulaiHistory);
            if (tanggalHistoryPalingAwal == null || tanggalHistory.isBefore(tanggalHistoryPalingAwal)) {
                historyPalingAwal = i;
                tanggalHistoryPalingAwal = tanggalHistory;
            }
        }
        if (historyPalingAwal < 0) {
            String status = episode.path("status").asText();
            if (status.equals("")) {
                throw new IllegalStateException("Status EpisodeOfCare " + idEpisode + " tidak tersedia.");
            }
            ObjectNode historyBaru = statusHistory.addObject();
            historyBaru.put("status", status);
            historyBaru.putObject("period").put("start", tanggalKunjungan.trim());
        } else if (tanggalHistoryPalingAwal.isAfter(tanggalDiminta)) {
            ObjectNode historyAwal = (ObjectNode) statusHistory.get(historyPalingAwal);
            ObjectNode periodHistory = historyAwal.path("period").isObject()
                    ? (ObjectNode) historyAwal.path("period").deepCopy() : mapper.createObjectNode();
            periodHistory.put("start", tanggalKunjungan.trim());
            historyAwal.set("period", periodHistory);
        }

        ArrayNode patchBody = mapper.createArrayNode();
        ObjectNode periodPatch = patchBody.addObject();
        periodPatch.put("op", periodServer.isObject() ? "replace" : "add");
        periodPatch.put("path", "/period");
        periodPatch.set("value", period);
        ObjectNode historyPatch = patchBody.addObject();
        historyPatch.put("op", historyServer.isArray() ? "replace" : "add");
        historyPatch.put("path", "/statusHistory");
        historyPatch.set("value", statusHistory);
        jalankanPatch(url, mapper.writeValueAsString(patchBody), "EpisodeOfCare Period PATCH");
    }

    private java.time.Instant instantDariFhir(String nilai) {
        try {
            return java.time.OffsetDateTime.parse(nilai).toInstant();
        } catch (java.time.format.DateTimeParseException e) {
            try {
                return java.time.LocalDate.parse(nilai)
                        .atStartOfDay(java.time.ZoneOffset.ofHours(7)).toInstant();
            } catch (java.time.format.DateTimeParseException dateError) {
                dateError.addSuppressed(e);
                throw new IllegalArgumentException("Tanggal FHIR tidak valid: " + nilai, dateError);
            }
        }
    }

    private void jalankanPatch(String url, String body, String serviceName) throws Exception {
        long mulai = System.currentTimeMillis();
        Integer kode = null;
        String respon = "";
        String error = null;
        String status = "FAILED";
        try {
            org.apache.http.client.methods.HttpPatch patch =
                    new org.apache.http.client.methods.HttpPatch(url);
            patch.setHeader("Authorization", "Bearer " + api.TokenSatuSehat());
            patch.setHeader("Content-Type", "application/json-patch+json");
            patch.setEntity(new org.apache.http.entity.StringEntity(body, "UTF-8"));
            org.apache.http.HttpResponse response = api.getHttpClient().execute(patch);
            kode = response.getStatusLine().getStatusCode();
            if (response.getEntity() != null) {
                respon = org.apache.http.util.EntityUtils.toString(response.getEntity(), "UTF-8");
            }
            if (kode < 200 || kode >= 300) {
                throw new IllegalStateException("PATCH SATUSEHAT gagal, HTTP " + kode + ": " + respon);
            }
            status = "SUCCESS";
        } catch (Exception e) {
            error = String.valueOf(e);
            System.err.println("Gagal " + serviceName + " " + url + " : " + e);
            throw e;
        } finally {
            SatuSehatHttpLogger_v2.catatManual(serviceName, "", url, body, kode, respon,
                    status, error, (int) (System.currentTimeMillis() - mulai));
        }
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
        String jenisEpisode = deteksiJenisEpisode(k.kodePoli, k.namaPoli, diagnosis[0]);
        if (jenisEpisode.equals("")) {
            System.out.println("EpisodeOfCare dilewati: diagnosis/poli tidak termasuk ANC, diabetes, atau mata untuk No. Rawat "
                    + noRawat + ".");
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
                noRawat, buatEpisodeOfCareBundle(k, episode, jenisEpisode), idEpisodeServer);

        String payload = mapper.writeValueAsString(bundle);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        SatuSehatHttpLogger_v2.Konteks.set("EpisodeOfCare", noRawat);
        try {
            String body = api.getRest().exchange(link, HttpMethod.POST,
                    new HttpEntity<>(payload, headers), String.class).getBody();
            validasiResponseBundle(body);
            JsonNode response = mapper.readTree(body);
            JsonNode responseEntries = response.path("entry");
            if (responseEntries.isArray() && responseEntries.size() == 2) {
                String idConditionServerResponse =
                        idDariTransactionEntry(responseEntries.get(0), "Condition");
                String idEpisodeServerResponse =
                        idDariTransactionEntry(responseEntries.get(1), "EpisodeOfCare");
                if (!idConditionServerResponse.equals("")) {
                    episode.idCondition = idConditionServerResponse;
                }
                if (!idEpisodeServerResponse.equals("")) {
                    episode.idEpisode = idEpisodeServerResponse;
                }
            }
            if (episode.idEpisode.equals("")) {
                throw new IllegalStateException("ID EpisodeOfCare hasil transaction response kosong.");
            }
            tautkanEncounter(referensiEncounter, episode.idEpisode);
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
        return buatEpisodeOfCareBundle(k, e, "");
    }

    private ObjectNode buatEpisodeOfCareBundle(Konteks k, Episode e, String jenisEpisode) {
        ObjectNode episode = mapper.createObjectNode();
        episode.put("resourceType", "EpisodeOfCare");
        episode.put("id", e.idEpisode);
        ObjectNode identifier = episode.putArray("identifier").addObject();
        identifier.put("use", "official");
        identifier.put("system", "http://sys-ids.kemkes.go.id/episode-of-care/" + k.idOrg);
        identifier.put("value", k.noRawat);
        if (jenisEpisode.equals("ANC")) {
            ObjectNode typeCoding = episode.putArray("type").addObject().putArray("coding").addObject();
            typeCoding.put("system", "https://terminology.kemkes.go.id/CodeSystem/episodeofcare-type");
            typeCoding.put("code", "ANC");
            typeCoding.put("display", "Antenatal Care");
        } else if (jenisEpisode.equals("MATA")) {
            ObjectNode typeCoding = episode.putArray("type").addObject().putArray("coding").addObject();
            typeCoding.put("system", "http://terminology.kemkes.go.id");
            typeCoding.put("code", "EMC");
            typeCoding.put("display", "Eye Management Care");
        }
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
            String tipeEpisode = jenis.equals("ANC") ? "ANC"
                    : jenis.equals("diab") ? "Diabetes (mapping lokal)" : "Perawatan mata";
            JLabel tipe = new JLabel(jenis.equals("MATA")
                    ? "Jenis: " + tipeEpisode + "  |  Laterality diagnosis: " + k.laterality
                    : "Jenis: " + tipeEpisode);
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

    private List<Episode> cariKandidatServer(Konteks k, String jenis) throws Exception {
        List<Episode> hasil = new ArrayList<>();
        if (k.idPasien.equals("") || k.idOrg.equals("")) {
            return hasil;
        }
        String query = "patient=Patient/" + k.idPasien
                + "&organization=Organization/" + k.idOrg
                + "&status=planned,waitlist,active,onhold"
                + "&_count=100";
        try {
            HttpHeaders headers = headersJson();
            HttpEntity<?> request = new HttpEntity<>(headers);
            java.net.URI uri = java.net.URI.create(link + "/EpisodeOfCare?" + query);
            JsonNode bundle = mapper.readTree(api.getRest().exchange(uri,
                    HttpMethod.GET, request, String.class).getBody());
            JsonNode entries = bundle.path("entry");
            if (!entries.isArray()) {
                return hasil;
            }
            for (JsonNode entry : entries) {
                JsonNode resource = entry.path("resource");
                if (!resource.path("resourceType").asText().equals("EpisodeOfCare")) {
                    continue;
                }
                String id = resource.path("id").asText();
                if (id.equals("")) {
                    continue;
                }
                if (!cocokEpisodeServer(k, jenis, resource)) {
                    continue;
                }
                Episode episode = new Episode();
                episode.idEpisode = id;
                episode.idCondition = stableResourceId("ConditionEpisode", id);
                episode.kodePenyakit = k.kodePenyakit;
                episode.namaPenyakit = k.namaPenyakit;
                episode.laterality = jenis.equals("MATA") ? k.laterality : "not-applicable";
                episode.status = resource.path("status").asText();
                episode.tanggalMulai = nz(resource.path("period").path("start").asText());
                episode.kunjunganSaatIni = identifierMengacuNoRawat(resource, k.noRawat);
                hasil.add(episode);
            }
        } catch (Exception e) {
            System.out.println("Gagal mencari EpisodeOfCare server untuk "
                    + k.noRawat + ": " + e);
        }
        return hasil;
    }

    private boolean cocokEpisodeServer(Konteks k, String jenis, JsonNode episode) throws Exception {
        JsonNode managing = episode.path("managingOrganization").path("reference");
        if (!managing.isMissingNode() && !managing.asText().equals("Organization/" + k.idOrg)) {
            return false;
        }
        JsonNode types = episode.path("type");
        String typeCode = "";
        if (types.isArray() && types.size() > 0) {
            JsonNode codings = types.get(0).path("coding");
            if (codings.isArray() && codings.size() > 0) {
                typeCode = codings.get(0).path("code").asText();
            }
        }

        if (jenis.equals("ANC")) {
            return typeCode.equals("") || typeCode.equals("ANC");
        }
        if (jenis.equals("MATA")) {
            if (!typeCode.equals("") && !typeCode.equals("EMC")) {
                return false;
            }
            JsonNode diagnoses = episode.path("diagnosis");
            if (!diagnoses.isArray()) {
                return false;
            }
            for (JsonNode diagnosis : diagnoses) {
                String kode = kodePenyakitDariCondition(
                        diagnosis.path("condition").path("reference").asText());
                if (k.kodePenyakit.equalsIgnoreCase(kode)) {
                    return true;
                }
            }
            return false;
        }
        JsonNode diagnoses = episode.path("diagnosis");
        if (!diagnoses.isArray()) {
            return false;
        }
        for (JsonNode diagnosis : diagnoses) {
            String kode = kodePenyakitDariCondition(
                    diagnosis.path("condition").path("reference").asText());
            if (!kode.equals("")) {
                try (PreparedStatement p = koneksi.prepareStatement(
                        "select 1 from map_episode_of_care where icd10_code=? and eoc_code=? limit 1")) {
                    p.setString(1, kode);
                    p.setString(2, "diab");
                    try (ResultSet r = p.executeQuery()) {
                        if (r.next()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private String kodePenyakitDariCondition(String conditionReference) throws Exception {
        if (conditionReference == null || conditionReference.trim().equals("")) {
            return "";
        }
        String id = conditionReference.trim();
        if (id.startsWith("Condition/")) {
            id = id.substring("Condition/".length());
        }
        if (id.equals("") || id.contains("/")) {
            return "";
        }
        JsonNode condition = mapper.readTree(api.getRest().exchange(link + "/Condition/" + id,
                HttpMethod.GET, new HttpEntity<>(headersJson()), String.class).getBody());
        JsonNode codings = condition.path("code").path("coding");
        if (codings.isArray()) {
            for (JsonNode coding : codings) {
                String system = coding.path("system").asText();
                if (system.contains("icd-10") || system.contains("icd")) {
                    return nz(coding.path("code").asText());
                }
            }
        }
        return "";
    }

    private boolean identifierMengacuNoRawat(JsonNode episode, String noRawat) {
        JsonNode identifiers = episode.path("identifier");
        if (!identifiers.isArray()) {
            return false;
        }
        for (JsonNode identifier : identifiers) {
            if (nz(identifier.path("value").asText()).equals(noRawat)) {
                return true;
            }
        }
        return false;
    }

    private List<Episode> cariKandidat(Konteks k, String jenis, boolean updateEncounter) throws Exception {
        List<Episode> hasil = new ArrayList<>();
        String sql = "select distinct m.id_episode_of_care,m.kd_penyakit,"
                + "ifnull(p.nm_penyakit,m.kd_penyakit) as nama_penyakit,"
                + "case when m.no_rawat=? then 1 else 0 end as kunjungan_saat_ini,"
                + "concat(rp.tgl_registrasi,' ',rp.jam_reg) as waktu_mulai "
                + "from satu_sehat_episode_of_care m "
                + "inner join reg_periksa rp on rp.no_rawat=m.no_rawat "
                + "left join penyakit p on p.kd_penyakit=m.kd_penyakit "
                + "where rp.no_rkm_medis=? and m.id_episode_of_care is not null ";
        if (jenis.equals("MATA")) {
            sql += "and m.kd_penyakit=? ";
        } else {
            sql += "and exists (select 1 from map_episode_of_care map "
                    + "where map.icd10_code=m.kd_penyakit and map.eoc_code=?) ";
        }
        sql += "order by rp.tgl_registrasi desc";
        Set<String> episodeDitemukan = new HashSet<>();
        try (PreparedStatement p = koneksi.prepareStatement(sql)) {
            p.setString(1, updateEncounter ? k.noRawat : "");
            p.setString(2, k.noRkmMedis);
            p.setString(3, jenis.equals("MATA") ? k.kodePenyakit : jenis);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    Episode e = new Episode();
                    e.idEpisode = nz(r.getString("id_episode_of_care"));
                    if (!episodeDitemukan.add(e.idEpisode)) {
                        continue;
                    }
                    e.idCondition = stableResourceId("ConditionEpisode", e.idEpisode);
                    e.kodePenyakit = nz(r.getString("kd_penyakit"));
                    e.namaPenyakit = nz(r.getString("nama_penyakit"));
                    e.laterality = jenis.equals("MATA") ? "unknown" : "not-applicable";
                    e.tanggalMulai = waktuDariDatabase(nz(r.getString("waktu_mulai")));
                    e.kunjunganSaatIni = r.getInt("kunjungan_saat_ini") == 1;
                    hasil.add(e);
                }
            }
        }
        for (Episode serverEpisode : cariKandidatServer(k, jenis)) {
            if (episodeDitemukan.add(serverEpisode.idEpisode)) {
                hasil.add(serverEpisode);
            }
        }
        SatuSehatHttpLogger_v2.Konteks.set("EpisodeOfCare candidate", k.noRawat);
        try {
            List<Episode> masihTerbuka = new ArrayList<>();
            for (Episode e : hasil) {
                JsonNode resource;
                try {
                    resource = ambilResourceById("EpisodeOfCare", e.idEpisode);
                } catch (HttpClientErrorException ex) {
                    if (ex.getStatusCode().value() == 404) {
                        continue;
                    }
                    throw ex;
                }
                e.status = resource.path("status").asText();
                if (e.status.equals("") || e.status.equals("finished")
                        || e.status.equals("cancelled") || e.status.equals("entered-in-error")) {
                    continue;
                }
                masihTerbuka.add(e);
            }
            hasil = masihTerbuka;
        } finally {
            SatuSehatHttpLogger_v2.Konteks.bersihkan();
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

    private String idDariTransactionEntry(JsonNode entry, String resourceType) {
        if (entry == null) {
            return "";
        }
        String id = entry.path("response").path("resourceID").asText();
        if (id.equals("")) {
            id = entry.path("resource").path("id").asText();
        }
        if (id.equals("")) {
            String location = entry.path("response").path("location").asText();
            String prefix = "/" + resourceType + "/";
            int index = location.indexOf(prefix);
            if (index >= 0) {
                id = location.substring(index + prefix.length());
                int query = id.indexOf('?');
                if (query >= 0) {
                    id = id.substring(0, query);
                }
                int slash = id.indexOf('/');
                if (slash >= 0) {
                    id = id.substring(0, slash);
                }
            }
        }
        return nz(id);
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
        if (e.status.equals("finished") || e.status.equals("cancelled")
                || e.status.equals("entered-in-error")) {
            return false;
        }
        if (jenis.equals("ANC") || jenis.equals("diab")) {
            return true;
        }
        return e.kodePenyakit.equalsIgnoreCase(k.kodePenyakit)
                && (e.laterality.equals("unknown") || e.laterality.equals("not-applicable")
                || e.laterality.equalsIgnoreCase(k.laterality));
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

    private String deteksiJenisEpisode(String kodePoli, String namaPoli, String kodePenyakit) throws SQLException {
        String kode = nz(kodePoli).toLowerCase(java.util.Locale.ROOT);
        String nama = nz(namaPoli).toLowerCase(java.util.Locale.ROOT);
        if (nama.contains("anc")) {
            return "ANC";
        }
        if (kode.contains("mata") || kode.contains("oft") || kode.contains("oph")
                || nama.contains("mata") || nama.contains("oftalm") || nama.contains("ophthalm")) {
            return "MATA";
        }
        try (PreparedStatement p = koneksi.prepareStatement(
                "select eoc_code from map_episode_of_care where icd10_code=? "
                + "and eoc_code in ('ANC','diab') "
                + "order by case eoc_code when 'ANC' then 0 else 1 end limit 1")) {
            p.setString(1, nz(kodePenyakit));
            try (ResultSet r = p.executeQuery()) {
                if (r.next()) {
                    return nz(r.getString("eoc_code"));
                }
            }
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
