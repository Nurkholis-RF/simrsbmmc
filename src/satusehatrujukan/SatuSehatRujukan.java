/*
 * Modul dikembangkan Oleh m.Nurkholis
 */

package satusehatrujukan;

import bridging.ApiSatuSehat;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.koneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class SatuSehatRujukan {
    private final ApiSatuSehat api = new ApiSatuSehat();
    private final ObjectMapper mapper = new ObjectMapper();
    private String link;

    public SatuSehatRujukan() {
        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            link = "";
        }
    }

    public static class RujukanRalan {
        public String noRawat;
        public String nomorRujukanPcare;
        public String nomorKartuAsuransi;
        public String patientIhs;
        public String practitionerIhs;
        public String requesterOrgIhs;
        public String performerOrgIhs;
        public String encounterId;
        public String conditionId;
        public String deskripsiRencana;
    }

    public JsonNode kirimTaskRujukan(ObjectNode task, String noRawat, String jenis) throws Exception {
        JsonNode response = kirimResource(task, "/Task");
        simpanJejak(noRawat, jenis, "", "", "", "", "", mapper.writeValueAsString(task),
            mapper.writeValueAsString(response), cariEntryId(response, "Task").asText());
        return response;
    }

    public JsonNode kirimBundleRujukanRalan(RujukanRalan data) throws Exception {
        ObjectNode carePlan = mapper.createObjectNode();
        carePlan.put("resourceType", "CarePlan");
        carePlan.put("status", "active");
        carePlan.put("intent", "plan");
        carePlan.put("title", "Rencana Rujukan Rawat Jalan");
        carePlan.put("description", data.deskripsiRencana);

        ArrayNode identifiers = carePlan.putArray("identifier");
        identifiers.addObject().put("system", "http://sys-ids.kemkes.go.id/careplan/" + koneksiDB.IDSATUSEHAT())
            .put("value", data.noRawat);
        carePlan.putObject("subject").put("reference", "Patient/" + data.patientIhs);
        carePlan.putObject("encounter").put("reference", "Encounter/" + data.encounterId);
        carePlan.putObject("author").put("reference", "Practitioner/" + data.practitionerIhs);
        carePlan.putArray("contributor").addObject()
            .put("reference", "Organization/" + data.requesterOrgIhs);
        if (data.conditionId != null && !data.conditionId.trim().isEmpty()) {
            carePlan.putArray("addresses").addObject()
                .put("reference", "Condition/" + data.conditionId);
        }

        ObjectNode serviceRequest = mapper.createObjectNode();
        serviceRequest.put("resourceType", "ServiceRequest");
        serviceRequest.put("status", "active");
        serviceRequest.put("intent", "order");
        ArrayNode serviceIdentifiers = serviceRequest.putArray("identifier");
        if (data.nomorRujukanPcare != null && !data.nomorRujukanPcare.trim().isEmpty()) {
            serviceIdentifiers.addObject()
                .put("system", "http://sys-ids.kemkes.go.id/servicerequest/" + koneksiDB.IDSATUSEHAT())
                .put("value", data.nomorRujukanPcare);
        }
        if (data.nomorKartuAsuransi != null && !data.nomorKartuAsuransi.trim().isEmpty()) {
            serviceIdentifiers.addObject()
                .put("system", "http://sys-ids.kemkes.go.id/insurance")
                .put("value", data.nomorKartuAsuransi);
        }
        serviceRequest.putObject("subject").put("reference", "Patient/" + data.patientIhs);
        serviceRequest.putObject("encounter").put("reference", "Encounter/" + data.encounterId);
        serviceRequest.putObject("requester").put("reference", "Organization/" + data.requesterOrgIhs);
        serviceRequest.putObject("performer").put("reference", "Organization/" + data.performerOrgIhs);
        serviceRequest.putObject("basedOn").put("reference", "urn:uuid:careplan");
        if (data.conditionId != null && !data.conditionId.trim().isEmpty()) {
            serviceRequest.putArray("reasonReference").addObject()
                .put("reference", "Condition/" + data.conditionId);
        }

        ObjectNode bundle = mapper.createObjectNode();
        bundle.put("resourceType", "Bundle");
        bundle.put("type", "transaction");
        ArrayNode entries = bundle.putArray("entry");

        ObjectNode carePlanEntry = entries.addObject();
        carePlanEntry.put("fullUrl", "urn:uuid:careplan");
        carePlanEntry.put("resource", carePlan);
        carePlanEntry.putObject("request").put("method", "POST").put("url", "CarePlan");

        ObjectNode serviceRequestEntry = entries.addObject();
        serviceRequestEntry.put("fullUrl", "urn:uuid:servicerequest");
        serviceRequestEntry.put("resource", serviceRequest);
        serviceRequestEntry.putObject("request").put("method", "POST").put("url", "ServiceRequest");

        JsonNode response = kirimResource(bundle, "");
        String carePlanId = cariEntryId(response, "CarePlan").asText();
        String serviceRequestId = cariEntryId(response, "ServiceRequest").asText();
        simpanJejak(data.noRawat, "rawat_jalan", data.nomorRujukanPcare,
            data.nomorKartuAsuransi, carePlanId, serviceRequestId,
            "", mapper.writeValueAsString(bundle), mapper.writeValueAsString(response), "");
        return response;
    }

    public ObjectNode bangunTaskPraRujukan(String noRawat, String patientIhs,
                                           String requesterOrgIhs, String diagnosisCode,
                                           String diagnosisDisplay) {
        ObjectNode task = mapper.createObjectNode();
        task.put("resourceType", "Task");
        task.put("status", "requested");
        task.put("intent", "proposal");
        task.putObject("for").put("reference", "Patient/" + patientIhs);
        task.putObject("requester").put("reference", "Organization/" + requesterOrgIhs);
        task.put("authoredOn", java.time.OffsetDateTime.now(java.time.ZoneOffset.ofHours(7)).format(
            java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        task.putArray("input").addObject()
            .putObject("type").putArray("coding").addObject()
            .put("system", "http://terminology.kemkes.go.id/CodeSystem/icd-10")
            .put("code", diagnosisCode)
            .put("display", diagnosisDisplay);
        task.put("id", "");
        return task;
    }

    private JsonNode kirimResource(JsonNode body, String path) throws Exception {
        if (link == null || link.trim().isEmpty()) {
            throw new IllegalStateException("URLFHIRSATUSEHAT belum dikonfigurasi");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity<String> request = new HttpEntity<>(mapper.writeValueAsString(body), headers);
        String response = api.getRest().exchange(link + path, HttpMethod.POST, request, String.class).getBody();
        return mapper.readTree(response);
    }

    private JsonNode cariEntryId(JsonNode response, String resourceType) {
        for (JsonNode entry : response.path("entry")) {
            String location = entry.path("response").path("location").asText();
            String marker = "/" + resourceType + "/";
            int index = location.indexOf(marker);
            if (index >= 0) {
                return mapper.getNodeFactory().textNode(location.substring(index + marker.length()).split("/")[0]);
            }
            JsonNode resource = entry.path("resource");
            if (resourceType.equals(resource.path("resourceType").asText())) {
                String id = resource.path("id").asText();
                if (!id.isEmpty()) return mapper.getNodeFactory().textNode(id);
            }
        }
        return response.path("id");
    }

    private void simpanJejak(String noRawat, String jenis, String nomorPcare,
                             String nomorKartu, String carePlanId, String serviceRequestId,
                             String nomorNasional, String request, String response,
                             String taskPraId) throws Exception {
        String sql = "INSERT INTO satu_sehat_rujukan "
            + "(no_rawat,jenis_rujukan,nomor_rujukan_pcare,nomor_kartu_asuransi,"
            + "task_pra_id,careplan_id,servicerequest_id,nomor_rujukan_nasional,status,tanggal,payload_request,payload_response) "
            + "VALUES (?,?,?,?,?,?,?,?,? ,NOW(),?,?) "
            + "ON DUPLICATE KEY UPDATE nomor_rujukan_pcare=VALUES(nomor_rujukan_pcare),"
            + "nomor_kartu_asuransi=VALUES(nomor_kartu_asuransi),task_pra_id=COALESCE(NULLIF(VALUES(task_pra_id),''),task_pra_id),"
            + "careplan_id=VALUES(careplan_id),servicerequest_id=VALUES(servicerequest_id),"
            + "nomor_rujukan_nasional=VALUES(nomor_rujukan_nasional),"
            + "payload_request=VALUES(payload_request),payload_response=VALUES(payload_response),tanggal=NOW(),status='sent'";
        try (Connection connection = koneksiDB.condb();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            statement.setString(2, jenis);
            statement.setString(3, nomorPcare);
            statement.setString(4, nomorKartu);
            statement.setString(5, taskPraId);
            statement.setString(6, carePlanId);
            statement.setString(7, serviceRequestId);
            statement.setString(8, nomorNasional);
            statement.setString(9, "sent");
            statement.setString(10, request);
            statement.setString(11, response);
            statement.executeUpdate();
        }
    }

    public String cariNomorRujukanNasional(String noRawat) {
        try (Connection connection = koneksiDB.condb();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT ifnull(nomor_rujukan_nasional,'') FROM satu_sehat_rujukan "
                 + "WHERE no_rawat=? AND jenis_rujukan='rawat_jalan'")) {
            statement.setString(1, noRawat);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1) : "";
            }
        } catch (Exception e) {
            return "";
        }
    }
}
