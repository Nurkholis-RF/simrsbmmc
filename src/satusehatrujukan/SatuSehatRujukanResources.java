package satusehatrujukan;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

final class SatuSehatRujukanResources {
    static final String SYSTEM_KEMKES = "http://terminology.kemkes.go.id";
    static final String SYSTEM_ICD10 = "http://hl7.org/fhir/sid/icd-10";
    static final String SYSTEM_SNOMED = "http://snomed.info/sct";

    private final ObjectMapper mapper;

    SatuSehatRujukanResources(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    ObjectNode taskPraPermintaan(String patientIhs, String encounterId, String orgIhs,
            String diagnosisCode, String diagnosisDisplay) {
        ObjectNode task = taskBase(patientIhs, encounterId, orgIhs, orgIhs,
            "referral-pre-request", "Referral pre request");
        tambahDiagnosis(task, "primary-diagnosis", "Primary diagnosis",
            diagnosisCode, diagnosisDisplay);
        return task;
    }

    ObjectNode taskPencarianKandidat(String patientIhs, String encounterId, String orgIhs,
            String praTaskId, String jenisRujukan, String diagnosisCode, String diagnosisDisplay,
            JsonNode kriteriaResponse, JsonNode areaResponse,
            String kelompokLayananCode, String kelompokLayananDisplay) {
        require(praTaskId, "Task pra-permintaan belum tersedia.");
        require(kelompokLayananCode, "Kode kelompok layanan wajib diisi.");
        require(kelompokLayananDisplay, "Nama kelompok layanan wajib diisi.");
        if (kriteriaResponse == null || areaResponse == null) {
            throw new IllegalArgumentException(
                "QuestionnaireResponse kriteria rujukan dan area wajib diisi.");
        }
        ObjectNode task = taskBase(patientIhs, encounterId, orgIhs, orgIhs,
            "request-referral-candidate", "Request for referral candidate");
        task.putArray("basedOn").addObject()
            .put("reference", "Task/" + praTaskId.trim());
        tambahDiagnosis(task, "primary-diagnosis", "Primary diagnosis",
            diagnosisCode, diagnosisDisplay);
        tambahQuestionnaireResponse(task, "referral-criteria", "Referral criteria",
            kriteriaResponse);
        tambahQuestionnaireResponse(task, "area", "Area", areaResponse);

        ObjectNode careTypeValue = mapper.createObjectNode();
        if ("rawat_inap".equals(jenisRujukan)) {
            careTypeValue.put("code", "737481003");
            careTypeValue.put("display", "Inpatient care management");
        } else if ("rawat_darurat".equals(jenisRujukan)) {
            careTypeValue.put("code", "385868005");
            careTypeValue.put("display", "Emergency treatment management");
        } else {
            careTypeValue.put("code", "737492002");
            careTypeValue.put("display", "Outpatient care management");
        }
        careTypeValue.put("system", SYSTEM_SNOMED);
        codingInput(task, SYSTEM_SNOMED, "119270007", "Management procedure",
            careTypeValue);

        ObjectNode serviceGroupValue = mapper.createObjectNode();
        serviceGroupValue.put("system", SYSTEM_KEMKES);
        serviceGroupValue.put("code", kelompokLayananCode.trim());
        serviceGroupValue.put("display", kelompokLayananDisplay.trim());
        codingInput(task, SYSTEM_KEMKES, "TK000562",
            "Kelompok Layanan", serviceGroupValue);
        return task;
    }

    ObjectNode carePlan(String patientIhs, String encounterId,
            String practitionerIhs, String orgIhs, String jenisRujukan,
            String diagnosisConditionId, String serviceCode, String serviceDisplay,
            boolean urgent) {
        require(patientIhs, "IHS pasien belum tersedia untuk CarePlan.");
        require(encounterId, "Encounter belum tersedia untuk CarePlan.");
        require(practitionerIhs, "IHS Practitioner perujuk belum tersedia untuk CarePlan.");
        require(orgIhs, "IHS Organization perujuk belum tersedia untuk CarePlan.");
        require(diagnosisConditionId, "Condition diagnosis primer SATUSEHAT belum tersedia.");
        require(serviceCode, "Kode kebutuhan layanan pada CarePlan belum diisi.");
        require(serviceDisplay, "Deskripsi kebutuhan layanan pada CarePlan belum diisi.");
        ObjectNode carePlan = mapper.createObjectNode();
        carePlan.put("resourceType", "CarePlan");
        carePlan.put("status", "active");
        carePlan.put("intent", "plan");
        carePlan.put("title", "Rencana Rujukan");
        carePlan.put("description", serviceDisplay.trim());
        carePlan.putArray("identifier").addObject()
            .put("system", "http://sys-ids.kemkes.go.id/careplan/authoring-organization")
            .put("value", orgIhs);
        carePlan.putObject("subject").put("reference", "Patient/" + patientIhs);
        carePlan.putObject("encounter").put("reference", "Encounter/" + encounterId);
        carePlan.putObject("author").put("reference", "Practitioner/" + practitionerIhs);
        carePlan.putArray("category").addObject().putArray("coding").addObject()
            .put("system", categorySystem(jenisRujukan))
            .put("code", categoryCode(jenisRujukan))
            .put("display", categoryDisplay(jenisRujukan));
        carePlan.withArray("category").addObject().putArray("coding").addObject()
            .put("system", SYSTEM_SNOMED)
            .put("code", "3457005")
            .put("display", "Patient referral");
        if (diagnosisConditionId != null && !diagnosisConditionId.trim().isEmpty()) {
            carePlan.putArray("addresses").addObject()
                .put("reference", "Condition/" + diagnosisConditionId.trim());
        }
        carePlan.putArray("contributor").addObject()
            .put("reference", "Organization/" + orgIhs);

        ObjectNode activity = carePlan.putArray("activity").addObject();
        ObjectNode detail = activity.putObject("detail");
        detail.put("kind", urgent ? "ServiceRequest" : "Appointment");
        detail.put("status", "not-started");
        detail.putObject("code").putArray("coding").addObject()
            .put("system", "http://terminology.kemkes.go.id/CodeSystem/clinical-speciality")
            .put("code", serviceCode.trim())
            .put("display", serviceDisplay.trim());
        return carePlan;
    }

    ObjectNode serviceRequest(String patientIhs, String encounterId, String orgIhs,
            String targetOrgIhs, String jenisRujukan, String nomorPcare,
            String nomorKartu, String insuranceOrgIhs, String carePlanReference,
            String conditionId, String transportCode, String transportDisplay,
            String ambulanceNumber, String performerTypeCode, String performerTypeDisplay) {
        require(patientIhs, "IHS pasien belum tersedia untuk ServiceRequest.");
        require(encounterId, "Encounter belum tersedia untuk ServiceRequest.");
        require(orgIhs, "IHS Organization perujuk belum tersedia untuk ServiceRequest.");
        require(targetOrgIhs, "IHS Organization tujuan belum tersedia untuk ServiceRequest.");
        require(carePlanReference, "CarePlan belum tersedia untuk ServiceRequest.");
        require(conditionId, "Condition diagnosis rujukan SATUSEHAT belum tersedia.");
        ObjectNode serviceRequest = mapper.createObjectNode();
        serviceRequest.put("resourceType", "ServiceRequest");
        serviceRequest.put("status", "active");
        serviceRequest.put("intent", "original-order");
        ArrayNode identifiers = serviceRequest.putArray("identifier");
        if (notBlank(nomorPcare)) {
            identifiers.addObject()
                .put("system", "http://sys-ids.kemkes.go.id/referral-number-pcare")
                .put("value", nomorPcare.trim());
        }
        if (notBlank(nomorKartu)) {
            require(insuranceOrgIhs, "IHS organisasi asuransi diperlukan untuk nomor kartu.");
            identifiers.addObject()
                .put("system", "https://sys-ids.kemkes.go.id/insurance-subscriber/"
                    + insuranceOrgIhs.trim())
                .put("value", nomorKartu.trim());
        }
        serviceRequest.putArray("category").addObject().putArray("coding").addObject()
            .put("system", SYSTEM_SNOMED)
            .put("code", "3457005")
            .put("display", "Patient referral");
        serviceRequest.putArray("code").addObject().putArray("coding").addObject()
            .put("system", codeSystem(jenisRujukan))
            .put("code", codeCode(jenisRujukan))
            .put("display", codeDisplay(jenisRujukan));
        serviceRequest.putObject("subject").put("reference", "Patient/" + patientIhs);
        serviceRequest.putObject("encounter").put("reference", "Encounter/" + encounterId);
        serviceRequest.putObject("requester").put("reference", "Organization/" + orgIhs);
        serviceRequest.putArray("performer").addObject()
            .put("reference", "Organization/" + targetOrgIhs);
        if (notBlank(performerTypeCode)) {
            serviceRequest.putObject("performerType").putArray("coding").addObject()
                .put("system", SYSTEM_SNOMED)
                .put("code", performerTypeCode.trim())
                .put("display", performerTypeDisplay == null ? "" : performerTypeDisplay.trim());
        }
        serviceRequest.putArray("basedOn").addObject()
            .put("reference", carePlanReference);
        if (notBlank(transportCode)) {
            ObjectNode locationCode = serviceRequest.putArray("locationCode").addObject();
            locationCode.putArray("coding").addObject()
                .put("system", SYSTEM_SNOMED)
                .put("code", transportCode.trim())
                .put("display", transportDisplay == null ? "" : transportDisplay.trim());
            if (notBlank(ambulanceNumber)) {
                locationCode.put("text", ambulanceNumber.trim());
            }
        }
        if (notBlank(conditionId)) {
            serviceRequest.putArray("reasonReference").addObject()
                .put("reference", "Condition/" + conditionId.trim());
        }
        return serviceRequest;
    }

    ObjectNode taskApproval(String patientIhs, String encounterId, String requesterOrgIhs,
            String targetOrgIhs, String targetOrgName, String recommendationTaskId,
            String conditionId) {
        require(recommendationTaskId, "Task rekomendasi SATUSEHAT belum diisi.");
        require(targetOrgIhs, "IHS fasyankes tujuan belum diisi.");
        ObjectNode task = taskBase(patientIhs, encounterId, requesterOrgIhs, targetOrgIhs,
            "referral-approval-request", "Referral approval request");
        task.putArray("basedOn").addObject()
            .put("reference", "Task/" + recommendationTaskId.trim());
        if (notBlank(conditionId)) {
            task.putArray("reasonReference").addObject()
                .put("reference", "Condition/" + conditionId.trim());
        }
        ObjectNode input = task.putArray("input").addObject();
        input.putObject("type").putArray("coding").addObject()
            .put("system", SYSTEM_KEMKES)
            .put("code", "referral-task")
            .put("display", "Referral task");
        ObjectNode reference = input.putObject("valueReference");
        reference.put("reference", "Organization/" + targetOrgIhs.trim());
        if (notBlank(targetOrgName)) {
            reference.put("display", targetOrgName.trim());
        }
        return task;
    }

    ObjectNode referralBundle(String tagCode, String tagDisplay) {
        ObjectNode bundle = mapper.createObjectNode();
        bundle.put("resourceType", "Bundle");
        bundle.put("type", "transaction");
        bundle.putObject("meta").putArray("tag").addObject()
            .put("system", SYSTEM_KEMKES)
            .put("code", tagCode)
            .put("display", tagDisplay);
        return bundle;
    }

    void addTransactionEntry(ObjectNode bundle, String fullUrl, JsonNode resource,
            String method, String url) {
        ObjectNode entry = bundle.withArray("entry").addObject();
        entry.put("fullUrl", fullUrl);
        entry.set("resource", resource);
        entry.putObject("request").put("method", method).put("url", url);
    }

    JsonNode questionnaireResponse(String json, String label) throws Exception {
        require(json, label + " QuestionnaireResponse belum diisi.");
        JsonNode response = mapper.readTree(json);
        if (!"QuestionnaireResponse".equals(response.path("resourceType").asText())) {
            throw new IllegalArgumentException(label
                + " harus berupa resource QuestionnaireResponse.");
        }
        if (!"completed".equals(response.path("status").asText())) {
            throw new IllegalArgumentException(label
                + " QuestionnaireResponse harus berstatus completed.");
        }
        if (!notBlank(response.path("id").asText())) {
            throw new IllegalArgumentException(label
                + " QuestionnaireResponse harus memiliki id untuk direferensikan.");
        }
        return response;
    }

    private ObjectNode taskBase(String patientIhs, String encounterId, String requesterOrgIhs,
            String ownerOrgIhs, String code, String display) {
        require(patientIhs, "IHS pasien belum tersedia untuk Task.");
        require(encounterId, "Encounter wajib tersedia untuk Task Rujukan.");
        require(requesterOrgIhs, "IHS Organization perujuk belum tersedia untuk Task.");
        require(ownerOrgIhs, "IHS Organization pemilik Task belum tersedia.");
        ObjectNode task = mapper.createObjectNode();
        task.put("resourceType", "Task");
        task.put("status", "requested");
        task.put("intent", "instance-order");
        task.put("priority", "routine");
        task.putArray("code").addObject().putArray("coding").addObject()
            .put("system", SYSTEM_KEMKES)
            .put("code", code)
            .put("display", display);
        task.putObject("for").put("reference", "Patient/" + patientIhs);
        task.putObject("encounter").put("reference", "Encounter/" + encounterId.trim());
        String now = OffsetDateTime.now(ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssxxx"));
        task.put("authoredOn", now);
        task.put("lastModified", now);
        task.putObject("requester").put("reference", "Organization/" + requesterOrgIhs);
        task.putObject("owner").put("reference", "Organization/" + ownerOrgIhs);
        return task;
    }

    private void tambahDiagnosis(ObjectNode task, String typeCode, String typeDisplay,
            String diagnosisCode, String diagnosisDisplay) {
        require(diagnosisCode, "Diagnosis ICD-10 belum tersedia.");
        require(diagnosisDisplay, "Deskripsi diagnosis ICD-10 belum tersedia.");
        ObjectNode input = task.putArray("input").addObject();
        input.putObject("type").putArray("coding").addObject()
            .put("system", SYSTEM_KEMKES)
            .put("code", typeCode)
            .put("display", typeDisplay);
        input.putObject("valueCoding")
            .put("system", SYSTEM_ICD10)
            .put("code", diagnosisCode.trim())
            .put("display", diagnosisDisplay == null ? "" : diagnosisDisplay.trim());
    }

    private void tambahQuestionnaireResponse(ObjectNode task, String typeCode,
            String typeDisplay, JsonNode response) {
        if (response == null) {
            return;
        }
        ObjectNode input = task.putArray("input").addObject();
        input.putObject("type").putArray("coding").addObject()
            .put("system", SYSTEM_KEMKES)
            .put("code", typeCode)
            .put("display", typeDisplay);
        input.putObject("valueReference")
            .put("reference", "#" + response.path("id").asText())
            .put("display", typeDisplay);
        task.withArray("contained").add(response);
    }

    private void codingInput(ObjectNode task, String typeSystem, String typeCode,
            String typeDisplay, ObjectNode value) {
        ObjectNode input = task.putArray("input").addObject();
        input.putObject("type").putArray("coding").addObject()
            .put("system", typeSystem)
            .put("code", typeCode)
            .put("display", typeDisplay);
        input.set("valueCoding", value);
    }

    private String categorySystem(String jenis) {
        return "rawat_darurat".equals(jenis) ? SYSTEM_KEMKES : SYSTEM_SNOMED;
    }

    private String categoryCode(String jenis) {
        if ("rawat_inap".equals(jenis)) return "736353004";
        if ("rawat_darurat".equals(jenis)) return "TK000068";
        return "736271009";
    }

    private String categoryDisplay(String jenis) {
        if ("rawat_inap".equals(jenis)) return "Inpatient care plan";
        if ("rawat_darurat".equals(jenis)) return "Emergency care plan";
        return "Outpatient care plan";
    }

    private String codeSystem(String jenis) {
        return "rawat_non_medis".equals(jenis) ? SYSTEM_KEMKES : SYSTEM_SNOMED;
    }

    private String codeCode(String jenis) {
        if ("rawat_inap".equals(jenis)) return "737481003";
        if ("rawat_darurat".equals(jenis)) return "385868005";
        if ("rawat_non_medis".equals(jenis)) return "rujukan-non-medis";
        return "737492002";
    }

    private String codeDisplay(String jenis) {
        if ("rawat_inap".equals(jenis)) return "Inpatient care management";
        if ("rawat_darurat".equals(jenis)) return "Emergency treatment management";
        if ("rawat_non_medis".equals(jenis)) return "Rujukan Non Medis";
        return "Outpatient care management";
    }

    private static boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static void require(String value, String message) {
        if (!notBlank(value)) {
            throw new IllegalArgumentException(message);
        }
    }
}
