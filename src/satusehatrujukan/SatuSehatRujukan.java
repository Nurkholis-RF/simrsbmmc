/*
 * Modul dikembangkan Oleh m.Nurkholis
 */

package satusehatrujukan;

import bridging.ApiSatuSehat;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.koneksiDB;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;

public class SatuSehatRujukan {
    private final ApiSatuSehat api = new ApiSatuSehat();
    private final ObjectMapper mapper = new ObjectMapper();
    private final SatuSehatRujukanResources resources = new SatuSehatRujukanResources(mapper);
    private String link;

    public SatuSehatRujukan() {
        try {
            link = koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            throw new IllegalStateException("URL FHIR SATUSEHAT belum dikonfigurasi.", e);
        }
    }

    public static class RujukanRalan {
        public String noRawat;
        public String nomorRujukanPcare;
        public String nomorRujukanNasional = "";
        public String nomorKartuAsuransi;
        public String patientIhs;
        public String practitionerIhs;
        public String requesterOrgIhs;
        public String performerOrgIhs;
        public String insuranceOrgIhs;
        public String encounterId;
        public String conditionId;
        public String deskripsiRencana;
        public String jenisRujukan = "rawat_jalan";
        public String serviceCode;
        public String serviceDisplay;
        public String transportCode;
        public String transportDisplay;
        public String ambulanceNumber;
        public String performerTypeCode;
        public String performerTypeDisplay;
    }

    public JsonNode kirimTaskRujukan(ObjectNode task, String noRawat, String jenis) throws Exception {
        JsonNode response = kirimResource(task, "/Task");
        String taskId = response.path("id").asText();
        if (taskId.isEmpty()) {
            throw new IllegalStateException("SATUSEHAT tidak mengembalikan ID Task.");
        }
        simpanJejak(noRawat, jenis, "", "", "", "", "",
            taskId, "", "",
            mapper.writeValueAsString(task), mapper.writeValueAsString(response));
        return response;
    }

    public JsonNode kirimBundleRujukanRalan(RujukanRalan data) throws Exception {
        data.jenisRujukan = "rawat_jalan";
        return kirimBundlePermintaanRujukan(data);
    }

    public JsonNode kirimBundlePermintaanRujukan(RujukanRalan data) throws Exception {
        ObjectNode carePlan = resources.carePlan(data.patientIhs, data.encounterId,
            data.practitionerIhs, data.requesterOrgIhs, data.jenisRujukan,
            data.conditionId, data.serviceCode, data.serviceDisplay,
            !"rawat_jalan".equals(data.jenisRujukan));
        ObjectNode serviceRequest = resources.serviceRequest(data.patientIhs, data.encounterId,
            data.requesterOrgIhs, data.performerOrgIhs, data.jenisRujukan,
            data.nomorRujukanPcare, data.nomorKartuAsuransi, data.insuranceOrgIhs,
            "urn:uuid:careplan", data.conditionId, data.transportCode,
            data.transportDisplay, data.ambulanceNumber,
            data.performerTypeCode, data.performerTypeDisplay);
        ObjectNode bundle = resources.referralBundle("referral-request", "Referral request");
        resources.addTransactionEntry(bundle, "urn:uuid:careplan", carePlan, "POST", "CarePlan");
        resources.addTransactionEntry(bundle, "urn:uuid:servicerequest", serviceRequest,
            "POST", "ServiceRequest");
        JsonNode response = kirimResource(bundle, "");
        String carePlanId = cariEntryId(response, "CarePlan").asText();
        String serviceRequestId = cariEntryId(response, "ServiceRequest").asText();
        if (carePlanId.isEmpty() || serviceRequestId.isEmpty()) {
            throw new IllegalStateException("Respons Bundle tidak memuat ID CarePlan dan ServiceRequest.");
        }
        data.nomorRujukanNasional = cariNomorRujukanNasional(response, serviceRequestId);
        if (data.nomorRujukanNasional.isEmpty()) {
            data.nomorRujukanNasional = bacaNomorRujukanNasional(serviceRequestId);
        }
        simpanJejak(data.noRawat, data.jenisRujukan, data.nomorRujukanPcare,
            data.nomorKartuAsuransi, carePlanId, serviceRequestId,
            data.nomorRujukanNasional,
            "", "", data.performerOrgIhs,
            mapper.writeValueAsString(bundle), mapper.writeValueAsString(response));
        return response;
    }

    public JsonNode kirimServiceRequestRujukan(RujukanRalan data, String carePlanId)
            throws Exception {
        if (carePlanId == null || carePlanId.trim().isEmpty()) {
            throw new IllegalArgumentException("CarePlan ID belum tersedia.");
        }
        ObjectNode request = resources.serviceRequest(data.patientIhs, data.encounterId,
            data.requesterOrgIhs, data.performerOrgIhs, data.jenisRujukan,
            data.nomorRujukanPcare, data.nomorKartuAsuransi, data.insuranceOrgIhs,
            "CarePlan/" + carePlanId.trim(), data.conditionId, data.transportCode,
            data.transportDisplay, data.ambulanceNumber,
            data.performerTypeCode, data.performerTypeDisplay);
        JsonNode response = kirimResource(request, "/ServiceRequest");
        String serviceRequestId = response.path("id").asText();
        if (serviceRequestId.isEmpty()) {
            throw new IllegalStateException("SATUSEHAT tidak mengembalikan ID ServiceRequest.");
        }
        data.nomorRujukanNasional = cariNomorRujukanNasional(response, serviceRequestId);
        if (data.nomorRujukanNasional.isEmpty()) {
            data.nomorRujukanNasional = bacaNomorRujukanNasional(serviceRequestId);
        }
        simpanJejak(data.noRawat, data.jenisRujukan, data.nomorRujukanPcare,
            data.nomorKartuAsuransi, carePlanId, serviceRequestId,
            data.nomorRujukanNasional,
            "", "", data.performerOrgIhs,
            mapper.writeValueAsString(request), mapper.writeValueAsString(response));
        return response;
    }

    public JsonNode kirimPraPermintaan(String noRawat, String patientIhs,
            String encounterId, String orgIhs, String diagnosisCode, String diagnosisDisplay,
            String jenis) throws Exception {
        ObjectNode task = resources.taskPraPermintaan(patientIhs, encounterId, orgIhs,
            diagnosisCode, diagnosisDisplay);
        JsonNode response = kirimTaskRujukan(task, noRawat, jenis);
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET task_pra_response_id=NULL,"
                     + "task_kandidat_id=NULL,task_rekomendasi_id=NULL,task_persetujuan_id=NULL,"
                     + "careplan_id=NULL,servicerequest_id=NULL,nomor_rujukan_nasional=NULL "
                     + "WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, noRawat);
            statement.setString(2, jenis);
            statement.executeUpdate();
        }
        return response;
    }

    public JsonNode cariTaskResponsPra(String praTaskId) throws Exception {
        return cariTaskBerbasisOn(praTaskId, "request-referral-candidate");
    }

    public JsonNode cariTaskRekomendasi(String candidateTaskId) throws Exception {
        return cariTaskBerbasisOn(candidateTaskId, "request-referral-candidate");
    }

    private JsonNode cariTaskBerbasisOn(String sourceTaskId, String expectedCode)
            throws Exception {
        if (link == null || link.trim().isEmpty()) {
            throw new IllegalStateException("URLFHIRSATUSEHAT belum dikonfigurasi.");
        }
        if (sourceTaskId == null || sourceTaskId.trim().isEmpty()) {
            throw new IllegalArgumentException("ID Task acuan belum tersedia.");
        }
        String query = java.net.URLEncoder.encode("Task/" + sourceTaskId.trim(), "UTF-8");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity<String> request = new HttpEntity<>("", headers);
        String response = kirimHttp(HttpMethod.GET, link + "/Task?based-on=" + query, request);
        JsonNode bundle = mapper.readTree(response);
        for (JsonNode entry : bundle.path("entry")) {
            JsonNode task = entry.path("resource");
            if ("completed".equals(task.path("status").asText())
                    && "Task".equals(task.path("resourceType").asText())
                    && expectedCode.equals(task.path("code").path("coding").path(0)
                        .path("code").asText())) {
                for (JsonNode basedOn : task.path("basedOn")) {
                    if (("Task/" + sourceTaskId.trim()).equals(
                            basedOn.path("reference").asText())) {
                        return task;
                    }
                }
            }
        }
        throw new IllegalStateException(
            "Task respons yang completed belum tersedia di SATUSEHAT.");
    }

    public void simpanPraResponseId(String noRawat, String jenis, String taskResponseId)
            throws Exception {
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET task_pra_response_id=? "
                     + "WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, taskResponseId);
            statement.setString(2, noRawat);
            statement.setString(3, jenis);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Data pra-rujukan belum tersimpan.");
            }
        }
    }

    public ObjectNode bangunTaskPencarianKandidat(String patientIhs, String encounterId,
            String orgIhs, String praTaskId, String jenis, String diagnosisCode, String diagnosisDisplay,
            JsonNode taskResponsPra, String criteriaResponseJson, String areaResponseJson,
            String kelompokLayananCode, String kelompokLayananDisplay) throws Exception {
        if (!"completed".equals(taskResponsPra.path("status").asText())) {
            throw new IllegalArgumentException(
                "Task respons pra-permintaan SATUSEHAT belum berstatus completed.");
        }
        boolean basedOnPraTask = false;
        for (JsonNode basedOn : taskResponsPra.path("basedOn")) {
            if (("Task/" + praTaskId).equals(basedOn.path("reference").asText())) {
                basedOnPraTask = true;
                break;
            }
        }
        if (!basedOnPraTask) {
            throw new IllegalArgumentException(
                "Task respons pra-permintaan tidak merujuk ke Task pra-permintaan terpilih.");
        }
        JsonNode criteriaResponse = resources.questionnaireResponse(
            criteriaResponseJson, "Kriteria rujukan");
        JsonNode areaResponse = resources.questionnaireResponse(areaResponseJson, "Area");
        return resources.taskPencarianKandidat(patientIhs, encounterId, orgIhs,
            praTaskId, jenis,
            diagnosisCode, diagnosisDisplay, criteriaResponse, areaResponse,
            kelompokLayananCode, kelompokLayananDisplay);
    }

    public JsonNode kirimTaskPencarianKandidat(ObjectNode task, String noRawat,
            String jenis) throws Exception {
        JsonNode response = kirimResource(task, "/Task");
        String taskId = response.path("id").asText();
        if (taskId.isEmpty()) {
            throw new IllegalStateException("SATUSEHAT tidak mengembalikan ID Task kandidat.");
        }
        simpanJejak(noRawat, jenis, "", "", "", "", "",
            "", taskId, "", mapper.writeValueAsString(task), mapper.writeValueAsString(response));
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET task_rekomendasi_id=NULL,"
                     + "task_persetujuan_id=NULL,careplan_id=NULL,servicerequest_id=NULL,"
                     + "nomor_rujukan_nasional=NULL WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, noRawat);
            statement.setString(2, jenis);
            statement.executeUpdate();
        }
        return response;
    }

    public JsonNode kirimBundleTugasRujukan(RujukanRalan data, JsonNode recommendationTask,
            String targetOrganizationName) throws Exception {
        if ("rawat_jalan".equals(data.jenisRujukan)) {
            throw new IllegalArgumentException(
                "Bundle persetujuan hanya digunakan untuk rawat inap/darurat.");
        }
        validasiTaskRekomendasi(recommendationTask, data.performerOrgIhs);
        String recommendationTaskId = recommendationTask.path("id").asText();
        ObjectNode carePlan = resources.carePlan(data.patientIhs, data.encounterId,
            data.practitionerIhs, data.requesterOrgIhs, data.jenisRujukan,
            data.conditionId, data.serviceCode, data.serviceDisplay, true);
        ObjectNode approvalTask = resources.taskApproval(data.patientIhs, data.encounterId,
            data.requesterOrgIhs, data.performerOrgIhs, targetOrganizationName,
            recommendationTaskId, data.conditionId);
        ObjectNode bundle = resources.referralBundle("referral-approval",
            "Referral approval");
        resources.addTransactionEntry(bundle, "urn:uuid:careplan", carePlan,
            "POST", "CarePlan");
        resources.addTransactionEntry(bundle, "urn:uuid:referraltask", approvalTask,
            "POST", "Task");
        resources.addTransactionEntry(bundle, link + "/Task/" + recommendationTaskId,
            recommendationTask, "PUT", "Task/" + recommendationTaskId);
        JsonNode response = kirimResource(bundle, "");
        String carePlanId = cariEntryId(response, "CarePlan").asText();
        String approvalTaskId = cariEntryId(response, "Task").asText();
        if (carePlanId.isEmpty() || approvalTaskId.isEmpty()) {
            throw new IllegalStateException(
                "Respons Bundle persetujuan tidak memuat ID CarePlan dan Task.");
        }
        simpanJejak(data.noRawat, data.jenisRujukan, data.nomorRujukanPcare,
            data.nomorKartuAsuransi, carePlanId, "", "",
            "", "", data.performerOrgIhs,
            mapper.writeValueAsString(bundle), mapper.writeValueAsString(response));
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET servicerequest_id=NULL,"
                     + "nomor_rujukan_nasional=NULL WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, data.noRawat);
            statement.setString(2, data.jenisRujukan);
            statement.executeUpdate();
        }
        simpanTaskRujukanIds(data.noRawat, data.jenisRujukan, approvalTaskId,
            recommendationTaskId);
        return response;
    }

    public void validasiTaskRekomendasi(JsonNode recommendationTask,
            String organizationIhs) {
        if (!"Task".equals(recommendationTask.path("resourceType").asText())
                || recommendationTask.path("id").asText().trim().isEmpty()
                || !"completed".equals(recommendationTask.path("status").asText())
                || !"request-referral-candidate".equals(
                    recommendationTask.path("code").path("coding").path(0)
                        .path("code").asText())) {
            throw new IllegalArgumentException(
                "Task rekomendasi harus berupa Task SATUSEHAT berstatus completed.");
        }
        if (!memuatKandidat(recommendationTask, organizationIhs)) {
            throw new IllegalArgumentException(
                "IHS tujuan tidak tercantum sebagai kandidat pada Task rekomendasi.");
        }
    }

    private boolean memuatKandidat(JsonNode recommendationTask, String organizationIhs) {
        String expected = "Organization/" + organizationIhs;
        for (JsonNode output : recommendationTask.path("output")) {
            if (!"candidate-referral-facility".equals(output.path("type")
                    .path("coding").path(0).path("code").asText())) {
                continue;
            }
            if (expected.equals(output.path("valueReference").path("reference").asText())) {
                return true;
            }
        }
        return false;
    }

    public void simpanTaskRujukanIds(String noRawat, String jenis, String approvalTaskId,
            String recommendationTaskId) throws Exception {
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET task_persetujuan_id=?,task_rekomendasi_id=? "
                     + "WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, approvalTaskId);
            statement.setString(2, recommendationTaskId);
            statement.setString(3, noRawat);
            statement.setString(4, jenis);
            statement.executeUpdate();
        }
    }

    public void simpanResponsPraRujukan(String noRawat, String jenis, String taskResponseId,
            JsonNode taskResponse, String criteriaResponseJson, String areaResponseJson)
            throws Exception {
        String sql = "UPDATE satu_sehat_rujukan SET task_pra_response_id=?,"
            + "questionnaire_response=?,tanggal=NOW() WHERE no_rawat=? AND jenis_rujukan=?";
        ObjectNode storedResponses = mapper.createObjectNode();
        storedResponses.put("criteria", criteriaResponseJson == null ? "" : criteriaResponseJson);
        storedResponses.put("area", areaResponseJson == null ? "" : areaResponseJson);
        storedResponses.set("praResponseTask", taskResponse);
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, taskResponseId);
            statement.setString(2, mapper.writeValueAsString(storedResponses));
            statement.setString(3, noRawat);
            statement.setString(4, jenis);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Data pra-rujukan belum tersimpan.");
            }
        }
    }

    public void simpanRekomendasiRujukan(String noRawat, String jenis,
            String recommendationTaskId) throws Exception {
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET task_rekomendasi_id=? "
                     + "WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, recommendationTaskId);
            statement.setString(2, noRawat);
            statement.setString(3, jenis);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Data pencarian kandidat belum tersimpan.");
            }
        }
    }

    public void simpanQuestionnaireDraft(String noRawat, String jenis, String taskResponseId,
            String criteriaResponseJson, String areaResponseJson) throws Exception {
        ObjectNode storedResponses = mapper.createObjectNode();
        storedResponses.put("criteria", criteriaResponseJson == null ? "" : criteriaResponseJson);
        storedResponses.put("area", areaResponseJson == null ? "" : areaResponseJson);
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET task_pra_response_id=?,"
                     + "questionnaire_response=?,tanggal=NOW() WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, taskResponseId);
            statement.setString(2, mapper.writeValueAsString(storedResponses));
            statement.setString(3, noRawat);
            statement.setString(4, jenis);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Data rujukan belum tersimpan sebagai draft.");
            }
        }
    }

    public void simpanDraftRujukan(String noRawat, String jenis, String nomorPcare,
            String nomorKartu, String organisasiTujuanIhs, String organisasiAsuransiIhs)
            throws Exception {
        String sql = "INSERT INTO satu_sehat_rujukan "
            + "(no_rawat,jenis_rujukan,nomor_rujukan_pcare,nomor_kartu_asuransi,"
            + "organisasi_tujuan_id,organisasi_asuransi_id,status) VALUES (?,?,?,?,?,?,'draft') "
            + "ON DUPLICATE KEY UPDATE nomor_rujukan_pcare=VALUES(nomor_rujukan_pcare),"
            + "nomor_kartu_asuransi=VALUES(nomor_kartu_asuransi),"
            + "organisasi_tujuan_id=VALUES(organisasi_tujuan_id),"
            + "organisasi_asuransi_id=VALUES(organisasi_asuransi_id),"
            + "status=IF(status='draft','draft',status)";
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            statement.setString(2, jenis);
            statement.setString(3, nomorPcare);
            statement.setString(4, nomorKartu);
            statement.setString(5, organisasiTujuanIhs);
            statement.setString(6, organisasiAsuransiIhs);
            statement.executeUpdate();
        }
    }

    public void simpanDetailDraftRujukan(String noRawat, String jenis, String conditionId,
            String serviceCode, String serviceDisplay, String transportCode,
            String transportDisplay, String ambulanceNumber, String performerTypeCode,
            String performerTypeDisplay, String groupCode, String groupDisplay) throws Exception {
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE satu_sehat_rujukan SET condition_id=?,service_code=?,"
                     + "service_display=?,transport_code=?,transport_display=?,"
                     + "ambulance_number=?,performer_type_code=?,performer_type_display=?,"
                     + "kelompok_layanan_code=?,kelompok_layanan_display=? "
                     + "WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, conditionId);
            statement.setString(2, serviceCode);
            statement.setString(3, serviceDisplay);
            statement.setString(4, transportCode);
            statement.setString(5, transportDisplay);
            statement.setString(6, ambulanceNumber);
            statement.setString(7, performerTypeCode);
            statement.setString(8, performerTypeDisplay);
            statement.setString(9, groupCode);
            statement.setString(10, groupDisplay);
            statement.setString(11, noRawat);
            statement.setString(12, jenis);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Data rujukan belum tersimpan sebagai draft.");
            }
        }
    }

    public JsonNode bacaTask(String taskId) throws Exception {
        return bacaResource("/Task/" + taskId);
    }

    private JsonNode bacaResource(String path)
            throws IOException, NoSuchAlgorithmException, KeyManagementException {
        if (link == null || link.trim().isEmpty()) {
            throw new IllegalStateException("URLFHIRSATUSEHAT belum dikonfigurasi");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        HttpEntity<String> request = new HttpEntity<>("", headers);
        String response = kirimHttp(HttpMethod.GET, link + path, request);
        return mapper.readTree(response);
    }

    private String bacaNomorRujukanNasional(String serviceRequestId) {
        try {
            return cariNomorRujukanNasional(
                bacaResource("/ServiceRequest/" + serviceRequestId), serviceRequestId);
        } catch (RestClientException | IOException | NoSuchAlgorithmException
                | KeyManagementException e) {
            System.err.println("[SatuSehat Rujukan][WARN] ServiceRequest berhasil dikirim, "
                + "tetapi nomor rujukan nasional belum dapat dibaca: " + e.getMessage());
            return "";
        }
    }

    private String cariNomorRujukanNasional(JsonNode response, String serviceRequestId) {
        JsonNode serviceRequest = response;
        if (!"ServiceRequest".equals(response.path("resourceType").asText())) {
            serviceRequest = null;
            for (JsonNode entry : response.path("entry")) {
                JsonNode resource = entry.path("resource");
                if ("ServiceRequest".equals(resource.path("resourceType").asText())
                        && (serviceRequestId.equals(resource.path("id").asText())
                            || resource.path("id").isMissingNode())) {
                    serviceRequest = resource;
                    break;
                }
            }
        }
        if (serviceRequest == null) {
            return "";
        }
        for (JsonNode identifier : serviceRequest.path("identifier")) {
            if ("http://sys-ids.kemkes.go.id/referral-number-satusehat"
                    .equals(identifier.path("system").asText())) {
                return identifier.path("value").asText().trim();
            }
        }
        return "";
    }

    public boolean taskPersetujuanDisetujui(JsonNode task) {
        for (JsonNode output : task.path("output")) {
            if (!"response-referral-task".equals(output.path("type")
                    .path("coding").path(0).path("code").asText())) {
                continue;
            }
            if ("accepted".equals(output.path("valueCoding").path("code").asText())
                    && "http://hl7.org/fhir/task-status".equals(
                        output.path("valueCoding").path("system").asText())) {
                return true;
            }
        }
        return false;
    }

    public JsonNode updateTask(String taskId, ObjectNode task) throws Exception {
        if (link == null || link.trim().isEmpty()) {
            throw new IllegalStateException("URLFHIRSATUSEHAT belum dikonfigurasi");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        task.put("id", taskId);
        HttpEntity<String> request = new HttpEntity<>(mapper.writeValueAsString(task), headers);
        String response = kirimHttp(HttpMethod.PUT, link + "/Task/" + taskId, request);
        return mapper.readTree(response);
    }

    private JsonNode kirimResource(JsonNode body, String path) throws Exception {
        if (link == null || link.trim().isEmpty()) {
            throw new IllegalStateException("URLFHIRSATUSEHAT belum dikonfigurasi");
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + api.TokenSatuSehat());
        String payload = mapper.writeValueAsString(body);
        HttpEntity<String> request = new HttpEntity<>(payload, headers);
        JsonNode resourceType = body.path("resourceType");
        System.out.println("[SatuSehat Rujukan][HTTP] Resource="
            + (resourceType.isMissingNode() || resourceType.isNull()
                ? "unknown" : resourceType.asText()) + ", ukuran request="
            + payload.length() + " karakter");
        ResponseEntity<String> httpResponse = kirimHttpResponse(
            HttpMethod.POST, link + path, request);
        String responseBody = httpResponse.getBody();
        JsonNode response = responseBody == null || responseBody.trim().isEmpty()
            ? mapper.createObjectNode() : mapper.readTree(responseBody);
        String responseId = response.path("id").asText();
        if (responseId.isEmpty()) {
            responseId = idDariLocation(httpResponse.getHeaders().getFirst("Location"),
                resourceType.asText());
        }
        if (responseId.isEmpty()) {
            responseId = idDariLocation(
                httpResponse.getHeaders().getFirst("Content-Location"),
                resourceType.asText());
        }
        if (!responseId.isEmpty() && response.isObject()
                && response.path("id").asText().isEmpty()) {
            ((ObjectNode) response).put("id", responseId);
        }
        return response;
    }

    private String kirimHttp(HttpMethod method, String url, HttpEntity<String> request)
            throws NoSuchAlgorithmException, KeyManagementException {
        return kirimHttpResponse(method, url, request).getBody();
    }

    private ResponseEntity<String> kirimHttpResponse(HttpMethod method, String url,
            HttpEntity<String> request) throws NoSuchAlgorithmException, KeyManagementException {
        System.out.println("[SatuSehat Rujukan][HTTP] --> " + method + " " + url);
        try {
            ResponseEntity<String> response = api.getRest().exchange(
                url, method, request, String.class);
            String body = response.getBody();
            System.out.println("[SatuSehat Rujukan][HTTP] <-- HTTP "
                + response.getStatusCode().value() + ", ukuran respons="
                + (body == null ? 0 : body.length()) + " karakter");
            return response;
        } catch (HttpStatusCodeException e) {
            String responseBody = e.getResponseBodyAsString();
            System.err.println("[SatuSehat Rujukan][HTTP] <-- HTTP "
                + e.getStatusCode().value() + " " + e.getStatusText());
            if (responseBody != null && !responseBody.trim().isEmpty()) {
                System.err.println("[SatuSehat Rujukan][HTTP] Detail respons: " + responseBody);
            }
            throw e;
        }
    }

    private String idDariLocation(String location, String resourceType) {
        if (location == null || resourceType == null || resourceType.isEmpty()) {
            return "";
        }
        String marker = "/" + resourceType + "/";
        int resourceIndex = location.lastIndexOf(marker);
        if (resourceIndex < 0) {
            return "";
        }
        String id = location.substring(resourceIndex + marker.length());
        int nextSlash = id.indexOf('/');
        if (nextSlash >= 0) {
            id = id.substring(0, nextSlash);
        }
        return id.matches("[A-Za-z0-9.-]{1,64}") ? id : "";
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
                             String nomorNasional, String taskPraId, String taskKandidatId,
                             String organisasiTujuanIhs, String request, String response) throws Exception {
        String sql = "INSERT INTO satu_sehat_rujukan "
            + "(no_rawat,jenis_rujukan,nomor_rujukan_pcare,nomor_kartu_asuransi,"
            + "task_pra_id,task_kandidat_id,careplan_id,servicerequest_id,nomor_rujukan_nasional,"
            + "organisasi_tujuan_id,status,tanggal,payload_request,payload_response) "
            + "VALUES (?,?,?,?,?,?,?,?,?,?,'sent',NOW(),?,?) "
            + "ON DUPLICATE KEY UPDATE "
            + "nomor_rujukan_pcare=COALESCE(NULLIF(VALUES(nomor_rujukan_pcare),''),nomor_rujukan_pcare),"
            + "nomor_kartu_asuransi=COALESCE(NULLIF(VALUES(nomor_kartu_asuransi),''),nomor_kartu_asuransi),"
            + "task_pra_id=COALESCE(NULLIF(VALUES(task_pra_id),''),task_pra_id),"
            + "task_kandidat_id=COALESCE(NULLIF(VALUES(task_kandidat_id),''),task_kandidat_id),"
            + "careplan_id=COALESCE(NULLIF(VALUES(careplan_id),''),careplan_id),"
            + "servicerequest_id=COALESCE(NULLIF(VALUES(servicerequest_id),''),servicerequest_id),"
            + "nomor_rujukan_nasional=COALESCE(NULLIF(VALUES(nomor_rujukan_nasional),''),nomor_rujukan_nasional),"
            + "organisasi_tujuan_id=COALESCE(NULLIF(VALUES(organisasi_tujuan_id),''),organisasi_tujuan_id),"
            + "payload_request=VALUES(payload_request),payload_response=VALUES(payload_response),tanggal=NOW(),status='sent'";
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            statement.setString(2, jenis);
            statement.setString(3, nomorPcare);
            statement.setString(4, nomorKartu);
            statement.setString(5, taskPraId);
            statement.setString(6, taskKandidatId);
            statement.setString(7, carePlanId);
            statement.setString(8, serviceRequestId);
            statement.setString(9, nomorNasional);
            statement.setString(10, organisasiTujuanIhs);
            statement.setString(11, request);
            statement.setString(12, response);
            statement.executeUpdate();
        }
    }

    public String cariNomorRujukanNasional(String noRawat) {
        return cariNomorRujukanNasional(noRawat, "rawat_jalan");
    }

    public String cariNomorRujukanNasional(String noRawat, String jenis) {
        if (noRawat == null || noRawat.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor rawat belum diisi.");
        }
        if (jenis == null || jenis.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis rujukan belum diisi.");
        }
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT ifnull(nomor_rujukan_nasional,'') FROM satu_sehat_rujukan "
                 + "WHERE no_rawat=? AND jenis_rujukan=?")) {
            statement.setString(1, noRawat);
            statement.setString(2, jenis);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString(1) : "";
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                "Gagal membaca Nomor Rujukan Nasional dari database.", e);
        }
    }
}
