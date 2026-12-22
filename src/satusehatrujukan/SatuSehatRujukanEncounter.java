package satusehatrujukan;

import bridging.ApiSatuSehat;
import bridging.SatuSehatCekNIK;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.koneksiDB;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;

public final class SatuSehatRujukanEncounter {
    public static final class Result {
        public final boolean success;
        public final boolean existed;
        public final String encounterId;
        public final String message;

        private Result(boolean success, boolean existed, String encounterId, String message) {
            this.success = success;
            this.existed = existed;
            this.encounterId = encounterId;
            this.message = message;
        }
    }

    private static final class Visit {
        String patientNik;
        String patientName;
        String doctorNik;
        String doctorName;
        String poliCode;
        String poliName;
        String locationId;
        String statusLanjut;
        String start;
    }

    private final ApiSatuSehat api = new ApiSatuSehat();
    private final ObjectMapper mapper = new ObjectMapper();
    private final SatuSehatCekNIK checkIhs = new SatuSehatCekNIK();
    private final String baseUrl;

    public SatuSehatRujukanEncounter() {
        try {
            baseUrl = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            throw new IllegalStateException("URL FHIR SATUSEHAT belum dikonfigurasi.", e);
        }
    }

    public Result send(String noRawat) {
        if (noRawat == null || noRawat.trim().isEmpty()) {
            return failure("Nomor rawat kosong.");
        }
        noRawat = noRawat.trim();
        try {
            String savedId = findLocalEncounter(noRawat);
            if (!savedId.isEmpty()) {
                return new Result(true, true, savedId,
                    "Encounter sudah tercatat (" + savedId + ").");
            }

            Visit visit = loadVisit(noRawat);
            if (visit == null) {
                return failure("Data kunjungan tidak ditemukan.");
            }
            if (visit.locationId.isEmpty()) {
                return failure("Poli belum dipetakan ke Location SATUSEHAT.");
            }
            if (visit.patientNik.isEmpty() || visit.doctorNik.isEmpty()) {
                return failure("NIK pasien dan dokter harus tersedia.");
            }
            String patientIhs = checkIhs.tampilIDPasien(visit.patientNik);
            if (patientIhs == null || patientIhs.trim().isEmpty()) {
                return failure("IHS pasien tidak ditemukan berdasarkan NIK.");
            }
            String practitionerIhs = checkIhs.tampilIDParktisi(visit.doctorNik);
            if (practitionerIhs == null || practitionerIhs.trim().isEmpty()) {
                return failure("IHS Practitioner dokter tidak ditemukan berdasarkan NIK.");
            }
            String orgIhs = koneksiDB.IDSATUSEHAT();
            if (orgIhs == null || orgIhs.trim().isEmpty()) {
                return failure("IHS Organization fasyankes belum dikonfigurasi.");
            }

            String id = findRemoteEncounter(orgIhs, noRawat);
            if (id.isEmpty()) {
                id = createEncounter(noRawat, visit, patientIhs.trim(),
                    practitionerIhs.trim(), orgIhs.trim());
            }
            if (id.isEmpty()) {
                return failure("Respons SATUSEHAT tidak memuat ID Encounter.");
            }
            saveEncounter(noRawat, id);
            return new Result(true, false, id, "Encounter berhasil dibuat (" + id + ").");
        } catch (HttpClientErrorException e) {
            return failure("SATUSEHAT menolak Encounter (HTTP "
                + e.getStatusCode().value() + "): " + e.getResponseBodyAsString());
        } catch (Exception e) {
            return failure("Gagal mengirim Encounter: " + e.getMessage());
        }
    }

    private Visit loadVisit(String noRawat) throws Exception {
        String sql = "SELECT IFNULL(ps.no_ktp,''),ps.nm_pasien,IFNULL(pg.no_ktp,''),"
            + "IFNULL(pg.nama,''),rp.kd_poli,IFNULL(pk.nm_poli,''),"
            + "IFNULL(ml.id_lokasi_satusehat,''),rp.status_lanjut,"
            + "CONCAT(rp.tgl_registrasi,'T',rp.jam_reg,'+07:00') "
            + "FROM reg_periksa rp "
            + "JOIN pasien ps ON ps.no_rkm_medis=rp.no_rkm_medis "
            + "LEFT JOIN pegawai pg ON pg.nik=rp.kd_dokter "
            + "LEFT JOIN poliklinik pk ON pk.kd_poli=rp.kd_poli "
            + "LEFT JOIN satu_sehat_mapping_lokasi_ralan ml ON ml.kd_poli=rp.kd_poli "
            + "WHERE rp.no_rawat=? LIMIT 1";
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return null;
                Visit visit = new Visit();
                visit.patientNik = trim(rs.getString(1));
                visit.patientName = trim(rs.getString(2));
                visit.doctorNik = trim(rs.getString(3));
                visit.doctorName = trim(rs.getString(4));
                visit.poliCode = trim(rs.getString(5));
                visit.poliName = trim(rs.getString(6));
                visit.locationId = trim(rs.getString(7));
                visit.statusLanjut = trim(rs.getString(8));
                visit.start = trim(rs.getString(9));
                return visit;
            }
        }
    }

    private ObjectNode buildEncounter(String noRawat, Visit visit, String patientIhs,
            String practitionerIhs, String orgIhs) {
        boolean inpatient = "Ranap".equalsIgnoreCase(visit.statusLanjut);
        boolean emergency = visit.poliCode.toUpperCase().contains("IGD")
            || visit.poliCode.toUpperCase().contains("UGD")
            || visit.poliName.toUpperCase().contains("GAWAT DARURAT");
        String classCode = inpatient ? "IMP" : emergency ? "EMER" : "AMB";
        String classDisplay = inpatient ? "inpatient encounter"
            : emergency ? "emergency" : "ambulatory";
        ObjectNode encounter = mapper.createObjectNode();
        encounter.put("resourceType", "Encounter");
        encounter.put("status", "arrived");
        encounter.putObject("class")
            .put("system", "http://terminology.hl7.org/CodeSystem/v3-ActCode")
            .put("code", classCode)
            .put("display", classDisplay);
        encounter.putObject("subject")
            .put("reference", "Patient/" + patientIhs)
            .put("display", visit.patientName);
        ObjectNode participant = encounter.putArray("participant").addObject();
        participant.putArray("type").addObject().putArray("coding").addObject()
            .put("system", "http://terminology.hl7.org/CodeSystem/v3-ParticipationType")
            .put("code", "ATND")
            .put("display", "attender");
        participant.putObject("individual")
            .put("reference", "Practitioner/" + practitionerIhs)
            .put("display", visit.doctorName);
        encounter.putObject("period").put("start", visit.start);
        encounter.putArray("location").addObject().putObject("location")
            .put("reference", "Location/" + visit.locationId)
            .put("display", visit.poliName);
        ObjectNode status = encounter.putArray("statusHistory").addObject();
        status.put("status", "arrived");
        status.putObject("period").put("start", visit.start).put("end", visit.start);
        encounter.putObject("serviceProvider").put("reference", "Organization/" + orgIhs);
        encounter.putArray("identifier").addObject()
            .put("system", "http://sys-ids.kemkes.go.id/encounter/" + orgIhs)
            .put("value", noRawat);
        return encounter;
    }

    private String createEncounter(String noRawat, Visit visit, String patientIhs,
            String practitionerIhs, String orgIhs) throws Exception {
        HttpHeaders headers = headers();
        headers.add("If-None-Exist", "identifier=http://sys-ids.kemkes.go.id/encounter/"
            + orgIhs + "|" + noRawat);
        byte[] body = mapper.writeValueAsString(buildEncounter(noRawat, visit,
            patientIhs, practitionerIhs, orgIhs)).getBytes(StandardCharsets.UTF_8);
        HttpEntity<byte[]> request = new HttpEntity<>(body, headers);
        try {
            ResponseEntity<String> response = api.getRest().exchange(baseUrl + "/Encounter",
                HttpMethod.POST, request, String.class);
            JsonNode id = mapper.readTree(response.getBody()).path("id");
            return id.isNull() ? "" : id.asText();
        } catch (HttpClientErrorException e) {
            String existing = findRemoteEncounter(orgIhs, noRawat);
            if (!existing.isEmpty()) return existing;
            throw e;
        }
    }

    private String findRemoteEncounter(String orgIhs, String noRawat) {
        try {
            String url = baseUrl + "/Encounter?identifier=http://sys-ids.kemkes.go.id/encounter/"
                + orgIhs + "|" + noRawat;
            String response = api.getRest().exchange(url, HttpMethod.GET,
                new HttpEntity<>(headers()), String.class).getBody();
            JsonNode root = mapper.readTree(response);
            for (JsonNode entry : root.path("entry")) {
                JsonNode idNode = entry.path("resource").path("id");
                String id = idNode.isNull() ? "" : idNode.asText();
                if (!id.isEmpty()) return id;
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Rujukan Encounter: gagal mencari Encounter: " + e);
        }
        return "";
    }

    private String findLocalEncounter(String noRawat) throws Exception {
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT IFNULL(id_encounter,'') FROM satu_sehat_encounter WHERE no_rawat=? LIMIT 1")) {
            statement.setString(1, noRawat);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? trim(rs.getString(1)) : "";
            }
        }
    }

    private void saveEncounter(String noRawat, String encounterId) throws Exception {
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO satu_sehat_encounter (no_rawat,id_encounter) VALUES (?,?) "
                     + "ON DUPLICATE KEY UPDATE id_encounter=VALUES(id_encounter)")) {
            statement.setString(1, noRawat);
            statement.setString(2, encounterId);
            statement.executeUpdate();
        }
    }

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        return headers;
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static Result failure(String message) {
        return new Result(false, false, "", message);
    }
}
