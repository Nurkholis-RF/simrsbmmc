package satusehatrme;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import bridging.QrRenderer;
import bridging.QrRendererFactory;
import fungsi.akses;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import satusehatklaim.SatuSehatCekNIK_v2;

public final class SSRMEAccess {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int MAX_RESPONSE_BYTES = 65536;

    private SSRMEAccess() {
    }

    public static ImageIcon buatIkon(int ukuran) {
        URL sumber = SSRMEAccess.class.getResource("/picture/satusehat-button-dark-color.png");
        if (sumber == null) {
            throw new IllegalStateException("Ikon SATUSEHAT tidak ditemukan.");
        }
        ImageIcon icon = new ImageIcon(sumber);
        return new ImageIcon(icon.getImage().getScaledInstance(ukuran, ukuran, Image.SCALE_SMOOTH));
    }

    public static void pasangMenuCekIhs(javax.swing.JPopupMenu popupMenu,
            javax.swing.JMenu menuBpjs, javax.swing.JTable table, int noRawatColumn,
            Component parent) {
        pasangMenuCekIhs(popupMenu, menuBpjs, table, noRawatColumn, parent, false);
    }

    public static void pasangMenuCekIhs(javax.swing.JPopupMenu popupMenu,
            javax.swing.JMenu menuBpjs, javax.swing.JTable table, int noRawatColumn,
            Component parent, boolean includeRiwayat) {
        java.awt.Dimension menuBpjsSize = menuBpjs.getPreferredSize();
            int menuWidth = menuBpjsSize == null || menuBpjsSize.width <= 0
                    ? 260 : menuBpjsSize.width;
        javax.swing.JMenu menuSatuSehat = new javax.swing.JMenu();
        menuSatuSehat.setBackground(new java.awt.Color(255, 255, 254));
        menuSatuSehat.setForeground(new java.awt.Color(50, 50, 50));
        menuSatuSehat.setFont(new java.awt.Font("Tahoma", 0, 11));
        menuSatuSehat.setIcon(new ImageIcon(SSRMEAccess.class.getResource("/picture/category.png")));
        menuSatuSehat.setText("Satu Sehat");
        menuSatuSehat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        menuSatuSehat.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        menuSatuSehat.setPreferredSize(new java.awt.Dimension(menuWidth, 26));

        widget.MenuItem itemCekIhs = new widget.MenuItem();
        itemCekIhs.setBackground(new java.awt.Color(255, 255, 254));
        itemCekIhs.setForeground(new java.awt.Color(50, 50, 50));
        itemCekIhs.setFont(new java.awt.Font("Tahoma", 0, 11));
        itemCekIhs.setIcon(new ImageIcon(SSRMEAccess.class.getResource("/picture/item.png")));
        itemCekIhs.setText("Cek IHS");
        itemCekIhs.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        itemCekIhs.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        itemCekIhs.setPreferredSize(new java.awt.Dimension(menuWidth, 26));
        itemCekIhs.addActionListener(event -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow < 0) {
                javax.swing.JOptionPane.showMessageDialog(parent,
                        "Pilih pasien terlebih dahulu.",
                        "Cek IHS Satu Sehat", javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(selectedRow);
            Object value = table.getModel().getValueAt(modelRow, noRawatColumn);
            cekIhsPasien(parent, value == null ? "" : value.toString().trim());
        });
        menuSatuSehat.add(itemCekIhs);

        if (includeRiwayat) {
            widget.MenuItem itemRiwayat = new widget.MenuItem();
            itemRiwayat.setBackground(new java.awt.Color(255, 255, 254));
            itemRiwayat.setForeground(new java.awt.Color(50, 50, 50));
            itemRiwayat.setFont(new java.awt.Font("Tahoma", 0, 11));
            itemRiwayat.setIcon(new ImageIcon(SSRMEAccess.class.getResource("/picture/item.png")));
            itemRiwayat.setText("SSRME Riwayat Perawatan");
            itemRiwayat.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
            itemRiwayat.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
            itemRiwayat.setPreferredSize(new java.awt.Dimension(menuWidth, 26));
            itemRiwayat.setEnabled(akses.getadmin()
                    || (akses.getssrme_shl() && akses.getdokter()));
            itemRiwayat.addActionListener(event -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow < 0) {
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            "Pilih pasien terlebih dahulu.",
                            "Akses Riwayat Perawatan SATUSEHAT",
                            javax.swing.JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int modelRow = table.convertRowIndexToModel(selectedRow);
                Object value = table.getModel().getValueAt(modelRow, noRawatColumn);
                rekammedis.RMRiwayatPerawatan.bukaSatuSehat(
                        parent, value == null ? "" : value.toString().trim());
            });
            menuSatuSehat.add(itemRiwayat);
        }

        int bpjsIndex = popupMenu.getComponentZOrder(menuBpjs);
        if (bpjsIndex >= 0) {
            popupMenu.insert(menuSatuSehat, bpjsIndex + 1);
        } else {
            popupMenu.add(menuSatuSehat);
        }

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            private void pilihBaris(java.awt.event.MouseEvent event) {
                if (!event.isPopupTrigger()) {
                    return;
                }
                int row = table.rowAtPoint(event.getPoint());
                if (row >= 0) {
                    table.setRowSelectionInterval(row, row);
                } else {
                    table.clearSelection();
                }
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent event) {
                pilihBaris(event);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent event) {
                pilihBaris(event);
            }
        });
    }

    public static void cekIhsPasien(Component parent, String noRawat) {
        if (noRawat == null || noRawat.trim().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(parent,
                    "Pilih kunjungan pasien terlebih dahulu.",
                    "Cek IHS Satu Sehat", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<SatuSehatCekNIK_v2.HasilIHS, Void>() {
            @Override
            protected SatuSehatCekNIK_v2.HasilIHS doInBackground() throws Exception {
                String nik = readPatientNik(noRawat.trim());
                if (!nik.matches("[0-9]{16}")) {
                    throw new IllegalStateException(
                            "NIK pasien pada data SIMRS harus berisi tepat 16 digit.");
                }
                return new SatuSehatCekNIK_v2().cekIHS(nik);
            }

            @Override
            protected void done() {
                try {
                    showIhsResult(parent, noRawat.trim(), get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    catatError("IHS", e);
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            "Pemeriksaan IHS terhenti. Silakan coba kembali.",
                            "Cek IHS Satu Sehat", javax.swing.JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    catatError("IHS", cause);
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            "Gagal memeriksa IHS pasien.\n\n" + cause.getMessage(),
                            "Cek IHS Satu Sehat", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static String readPatientNik(String noRawat) throws Exception {
        Connection connection = koneksiDB.condb();
        if (connection == null) {
            throw new IllegalStateException("Koneksi database SIMRS tidak tersedia.");
        }
        String sql = "SELECT IFNULL(pasien.no_ktp, '') AS nik "
                + "FROM reg_periksa "
                + "INNER JOIN pasien ON pasien.no_rkm_medis=reg_periksa.no_rkm_medis "
                + "WHERE reg_periksa.no_rawat=? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException("Kunjungan tidak ditemukan pada data SIMRS.");
                }
                String nik = result.getString("nik");
                return nik == null ? "" : nik.trim();
            }
        }
    }

    private static void showIhsResult(Component parent, String noRawat,
            SatuSehatCekNIK_v2.HasilIHS result) {
        if (result.ada()) {
            javax.swing.JOptionPane.showMessageDialog(parent, ringkasanIhs(result),
                    "Cek IHS Satu Sehat", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (SatuSehatCekNIK_v2.IHS_GAGAL.equals(result.status)) {
            javax.swing.JOptionPane.showMessageDialog(parent, result.pesan + "\nSilakan coba lagi.",
                    "Cek IHS Satu Sehat", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!SatuSehatCekNIK_v2.IHS_TIDAK_DITEMUKAN.equals(result.status)
                || result.adaTanpaIhs) {
            javax.swing.JOptionPane.showMessageDialog(parent, result.pesan,
                    "Cek IHS Satu Sehat", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (javax.swing.JOptionPane.showConfirmDialog(parent,
                result.pesan + "\n\nDaftarkan pasien ini ke SATUSEHAT sekarang?",
                "Cek IHS Satu Sehat",
                javax.swing.JOptionPane.YES_NO_OPTION,
                javax.swing.JOptionPane.QUESTION_MESSAGE) != javax.swing.JOptionPane.YES_OPTION) {
            return;
        }

        new SwingWorker<SatuSehatCekNIK_v2.HasilIHS, Void>() {
            @Override
            protected SatuSehatCekNIK_v2.HasilIHS doInBackground() throws Exception {
                String nik = readPatientNik(noRawat);
                if (!nik.matches("[0-9]{16}")) {
                    throw new IllegalStateException(
                            "NIK pasien pada data SIMRS harus berisi tepat 16 digit.");
                }
                return new SatuSehatCekNIK_v2().daftarkanPasien(nik);
            }

            @Override
            protected void done() {
                try {
                    SatuSehatCekNIK_v2.HasilIHS registration = get();
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            registration.ada() ? ringkasanIhs(registration) : registration.pesan,
                            "Daftar Pasien Satu Sehat",
                            registration.ada()
                                    ? javax.swing.JOptionPane.INFORMATION_MESSAGE
                                    : javax.swing.JOptionPane.WARNING_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    catatError("IHS", e);
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            "Pendaftaran pasien ke SATUSEHAT terhenti. Silakan coba kembali.",
                            "Daftar Pasien Satu Sehat", javax.swing.JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    catatError("IHS", cause);
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            "Gagal mendaftarkan pasien ke SATUSEHAT.\n\n" + cause.getMessage(),
                            "Daftar Pasien Satu Sehat", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private static String ringkasanIhs(SatuSehatCekNIK_v2.HasilIHS result) {
        StringBuilder summary = new StringBuilder("IHS Number      : ").append(result.ihs);
        if (!result.nama.isEmpty()) {
            summary.append("\nNama            : ").append(result.nama);
        }
        if (!result.gender.isEmpty()) {
            summary.append("\nJenis Kelamin   : ").append(result.gender);
        }
        if (!result.tglLahir.isEmpty()) {
            summary.append("\nTanggal Lahir   : ").append(result.tglLahir);
        }
        if (!result.nikServer.isEmpty()) {
            summary.append("\nNIK di server   : ").append(result.nikServer);
        }
        if (!result.aktif.isEmpty()) {
            summary.append("\nStatus          : ").append(result.aktif);
        }
        return summary.append("\n\n").append(result.pesan).toString();
    }

    public static void buka(Component parent, String action, String noRawat) {
        if (!"chl".equals(action) && !"shl".equals(action)) {
            throw new IllegalArgumentException("Jenis akses SSRME tidak dikenal.");
        }
        if (noRawat == null || noRawat.trim().isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(parent,
                    "Pilih kunjungan pasien terlebih dahulu.",
                    "Akses SSRME", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (("chl".equals(action)
                && (!akses.getssrme_chl() || !akses.getpetugas() || !akses.getregistrasi()))
                || ("shl".equals(action)
                && !akses.getadmin()
                && (!akses.getssrme_shl() || !akses.getdokter()))) {
            javax.swing.JOptionPane.showMessageDialog(parent,
                    "Akun SIMRS yang sedang digunakan tidak memiliki hak akses untuk tindakan ini.",
                    "Akses SSRME", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        String login = akses.getkode() == null ? "" : akses.getkode().trim();
        if (login.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(parent,
                    "Identitas pengguna SIMRS tidak tersedia. Silakan keluar lalu masuk kembali ke aplikasi.",
                    "Akses SSRME", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }
        WindowOwner owner = new WindowOwner(parent);
        JDialog progress = new JDialog(owner.window, "SSRME", java.awt.Dialog.ModalityType.MODELESS);
        progress.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        progress.add(new JLabel("Membaca data kunjungan dan meminta tautan SATUSEHAT...",
                SwingConstants.CENTER), BorderLayout.CENTER);
        progress.setSize(430, 100);
        progress.setLocationRelativeTo(parent);

        final JDialog[] consentDialog = new JDialog[1];
        SwingWorker<LinkResponse, LinkResponse> worker = new SwingWorker<LinkResponse, LinkResponse>() {
            @Override
            protected LinkResponse doInBackground() throws Exception {
                if ("chl".equals(action)) {
                    return request("chl", noRawat.trim(), login, "chl");
                }

                try {
                    return request("shl", noRawat.trim(), login, "shl");
                } catch (Exception shlFailure) {
                    catatError("shl", shlFailure);
                }

                LinkResponse consent = request("chl", noRawat.trim(), login, "shl");
                publish(consent);
                Exception lastFailure = null;
                for (int attempt = 0; attempt < 120; attempt++) {
                    Thread.sleep(5000);
                    try {
                        return request("shl", noRawat.trim(), login, "shl");
                    } catch (Exception e) {
                        lastFailure = e;
                    }
                }
                if (lastFailure != null) {
                    throw lastFailure;
                }
                throw new IOException("Persetujuan SATUSEHAT belum diterima dalam batas waktu.");
            }

            @Override
            protected void process(java.util.List<LinkResponse> updates) {
                if (!updates.isEmpty() && consentDialog[0] == null) {
                    progress.dispose();
                    consentDialog[0] = showConsent(parent, updates.get(updates.size() - 1));
                }
            }

            @Override
            protected void done() {
                progress.dispose();
                try {
                    LinkResponse response = get();
                    if ("chl".equals(action)) {
                        showConsent(parent, response);
                    } else {
                        if (consentDialog[0] != null) {
                            consentDialog[0].dispose();
                        }
                        showRme(parent, response);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    if (consentDialog[0] != null) {
                        consentDialog[0].dispose();
                    }
                    catatError(action, e);
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            "Permintaan SSRME terhenti. Silakan coba kembali.",
                            "Akses SSRME", javax.swing.JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException e) {
                    if (consentDialog[0] != null) {
                        consentDialog[0].dispose();
                    }
                    Throwable cause = e.getCause();
                    Throwable error = cause == null ? e : cause;
                    catatError(action, error);
                    javax.swing.JOptionPane.showMessageDialog(parent,
                            pesanErrorUntukPengguna(error),
                            "Akses SSRME", javax.swing.JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
        progress.setVisible(true);
    }

    private static LinkResponse request(String action, String noRawat, String username,
            String practitionerSourceAction)
            throws Exception {
        String ssrmeBase = validateApiBase(koneksiDB.URLRMESATUSEHAT());
        String authBase = validateConfiguredBase(
                koneksiDB.URLAUTHSATUSEHAT(), "URLAUTHSATUSEHAT");
        String fhirBase = validateConfiguredBase(
                koneksiDB.URLFHIRSATUSEHAT(), "URLFHIRSATUSEHAT");
        String clientId = koneksiDB.CLIENTIDSATUSEHAT();
        String clientSecret = koneksiDB.SECRETKEYSATUSEHAT();
        String organizationId = koneksiDB.IDSATUSEHAT();
        if (clientId == null || clientId.trim().isEmpty()
                || clientSecret == null || clientSecret.trim().isEmpty()) {
            throw new IllegalStateException("CLIENTIDSATUSEHAT atau SECRETKEYSATUSEHAT belum tersedia di database.xml.");
        }
        if (organizationId == null || organizationId.trim().isEmpty()) {
            throw new IllegalStateException("IDSATUSEHAT belum tersedia di database.xml.");
        }

        VisitData visit = readVisit(noRawat);
        if (!visit.patientNik.matches("[0-9]{16}")) {
            throw new SSRMERequestException(
                    "NIK pasien pada data pasien harus berisi tepat 16 digit. Periksa kolom pasien.no_ktp.",
                    "NIK pasien pada pasien.no_ktp kosong atau bukan 16 digit.");
        }
        if (visit.organizationName.isEmpty()) {
            throw new IllegalStateException("Nama organisasi belum tersedia pada tabel setting.");
        }

        String labelPraktisi = "shl".equals(practitionerSourceAction) ? "dokter" : "petugas";
        PractitionerData practitioner = readPractitioner(username, labelPraktisi);

        String accessToken = requestAccessToken(authBase, clientId.trim(), clientSecret.trim());
        String patientId = resolveFhirId(fhirBase, "Patient", visit.patientNik, accessToken);
        String practitionerId = resolveFhirId(
                fhirBase, "Practitioner", practitioner.nik, accessToken);

        ObjectNode payload = MAPPER.createObjectNode();
        payload.put("patient_id", patientId);
        payload.put("patient_name", visit.patientName);
        payload.put("practitioner_id", practitionerId);
        payload.put("practitioner_name", practitioner.name);
        payload.put("organization_id", organizationId.trim());
        payload.put("organization_name", visit.organizationName);
        byte[] requestBody = MAPPER.writeValueAsBytes(payload);
        try {
            HttpResponse response = sendRequest(
                    new URL(ssrmeBase + "/" + action),
                    "POST",
                    accessToken,
                    "application/json; charset=UTF-8",
                    requestBody);
            JsonNode root = response.json;
            boolean httpSuccess = response.status >= HttpURLConnection.HTTP_OK
                    && response.status < HttpURLConnection.HTTP_MULT_CHOICE;
            boolean success = httpSuccess && root.path("success").asBoolean(false);
            if (!success) {
                throw apiFailure("permintaan " + action.toUpperCase(Locale.ROOT),
                        response, labelPraktisi);
            }
            String linkField = "chl".equals(action) ? "verificationUrl" : "shlinkUrl";
            String link = textOrDefault(root.path("data").path(linkField), "");
            validateVerificationUrl(link, action);
            return new LinkResponse(link,
                    textOrDefault(root.path("data").path("expiredAt"), ""));
        } finally {
            Arrays.fill(requestBody, (byte) 0);
            payload.removeAll();
        }
    }

    private static String requestAccessToken(String authBase, String clientId, String clientSecret)
            throws Exception {
        String body = "client_id=" + URLEncoder.encode(clientId, "UTF-8")
                + "&client_secret=" + URLEncoder.encode(clientSecret, "UTF-8");
        byte[] requestBody = body.getBytes(StandardCharsets.UTF_8);
        try {
            HttpResponse response = sendRequest(
                    new URL(authBase + "/accesstoken?grant_type=client_credentials"),
                    "POST",
                    null,
                    "application/x-www-form-urlencoded; charset=UTF-8",
                    requestBody);
            String token = textOrDefault(response.json.path("access_token"), "");
            if (response.status != HttpURLConnection.HTTP_OK || token.isEmpty()) {
                throw apiFailure("autentikasi OAuth SATUSEHAT", response);
            }
            return token;
        } finally {
            Arrays.fill(requestBody, (byte) 0);
        }
    }

    private static String resolveFhirId(String fhirBase, String resource, String nik,
            String accessToken) throws Exception {
        String identifier = URLEncoder.encode(
                "https://fhir.kemkes.go.id/id/nik|" + nik, "UTF-8");
        HttpResponse response = sendRequest(
                new URL(fhirBase + "/" + resource + "?identifier=" + identifier),
                "GET",
                accessToken,
                null,
                null);
        if (response.status != HttpURLConnection.HTTP_OK) {
            throw apiFailure("pencarian " + resource + " SATUSEHAT", response);
        }
        JsonNode entries = response.json.path("entry");
        if (!"Bundle".equals(response.json.path("resourceType").asText()) || !entries.isArray()) {
            throw new SSRMERequestException("Format hasil pencarian " + resource
                    + " SATUSEHAT tidak valid. Silakan coba kembali.",
                    "FHIR search " + resource + " tidak mengembalikan Bundle berisi entry.");
        }
        Set<String> ids = new HashSet<String>();
        int foundResources = 0;
        int patientsWithoutIhs = 0;
        if (entries.isArray()) {
            for (JsonNode entry : entries) {
                JsonNode fhirResource = entry.path("resource");
                if (!resource.equals(fhirResource.path("resourceType").asText())) {
                    continue;
                }
                foundResources++;
                String candidate = textOrDefault(fhirResource.path("id"), "");
                if (candidate.isEmpty()) {
                    continue;
                }
                if ("Patient".equals(resource) && !hasIhsNumber(fhirResource)) {
                    patientsWithoutIhs++;
                    continue;
                }
                ids.add(candidate);
            }
        }
        if (hasNextPage(response.json)
                || (response.json.path("total").isNumber()
                && response.json.path("total").asInt() > entries.size())) {
            throw new SSRMERequestException("Pencarian " + resource
                    + " SATUSEHAT belum menghasilkan seluruh halaman data. Silakan coba kembali.",
                    "FHIR search " + resource + " memiliki hasil terpaginasikan; ID tidak dipilih.");
        }
        if ("Patient".equals(resource) && ids.isEmpty() && patientsWithoutIhs > 0) {
            throw new SSRMERequestException("Data " + resource
                    + " ditemukan di SATUSEHAT, tetapi belum memiliki IHS Number.",
                    "FHIR search menemukan " + resource + " tanpa identifier IHS Number.");
        }
        if (ids.isEmpty()) {
            if (foundResources > 0) {
                throw new SSRMERequestException("Data " + resource
                        + " dari SATUSEHAT tidak memiliki ID resource yang valid.",
                        "FHIR search menemukan " + resource + " tanpa resource.id.");
            }
            if ("Practitioner".equals(resource)) {
                throw new SSRMERequestException(
                        "Praktisi yang sedang login belum ditemukan di SATUSEHAT. "
                        + "Periksa NIK pegawai dan pencarian Referensi Praktisi SATUSEHAT.",
                        "FHIR search tidak menemukan Practitioner untuk NIK pengguna yang sedang login.");
            }
            throw new SSRMERequestException("Data " + resource
                    + " belum terdaftar di SATUSEHAT.", "FHIR search tidak menemukan " + resource + ".");
        }
        if (ids.size() != 1) {
            throw new SSRMERequestException("Pencarian " + resource
                    + " menghasilkan lebih dari satu data SATUSEHAT.",
                    "FHIR search menghasilkan " + ids.size() + " resource.id " + resource + ".");
        }
        return ids.iterator().next();
    }

    private static boolean hasIhsNumber(JsonNode resource) {
        for (JsonNode identifier : resource.path("identifier")) {
            String system = textOrDefault(identifier.path("system"), "");
            String value = textOrDefault(identifier.path("value"), "");
            if (system.endsWith("/ihs-number") && !value.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasNextPage(JsonNode bundle) {
        for (JsonNode link : bundle.path("link")) {
            if ("next".equals(link.path("relation").asText())) {
                return true;
            }
        }
        return false;
    }

    private static VisitData readVisit(String noRawat) throws Exception {
        Connection connection = koneksiDB.condb();
        if (connection == null) {
            throw new IllegalStateException("Koneksi database SIMRS tidak tersedia.");
        }
        String sql = "SELECT IFNULL(pasien.nm_pasien, '') AS patient_name, "
                + "IFNULL(pasien.no_ktp, '') AS patient_nik, "
                + "(SELECT nama_instansi FROM setting LIMIT 1) AS nama_instansi "
                + "FROM reg_periksa "
                + "INNER JOIN pasien ON pasien.no_rkm_medis=reg_periksa.no_rkm_medis "
                + "WHERE reg_periksa.no_rawat=? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SSRMERequestException(
                            "Kunjungan tidak ditemukan atau belum memiliki dokter penanggung jawab.",
                            "Tidak ditemukan data reg_periksa untuk kunjungan terpilih.");
                }
                return new VisitData(
                        result.getString("patient_name"),
                        result.getString("patient_nik"),
                        result.getString("nama_instansi"));
            }
        }
    }

    private static PractitionerData readPractitioner(String username, String role) throws Exception {
        Connection connection = koneksiDB.condb();
        if (connection == null) {
            throw new IllegalStateException("Koneksi database SIMRS tidak tersedia.");
        }
        String sql = "SELECT IFNULL(pegawai.no_ktp, '') AS practitioner_nik, "
                + "IFNULL(pegawai.nama, '') AS practitioner_name "
                + "FROM pegawai WHERE pegawai.nik=? LIMIT 1";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SSRMERequestException(
                            "Data " + role + " yang sedang login tidak ditemukan pada data pegawai SIMRS.",
                            "Tidak ditemukan pegawai untuk akun SIMRS yang sedang login.");
                }
                String nik = result.getString("practitioner_nik");
                String name = result.getString("practitioner_name");
                nik = nik == null ? "" : nik.trim();
                name = name == null ? "" : name.trim();
                if (!nik.matches("[0-9]{16}")) {
                    throw new SSRMERequestException(
                            "NIK " + role + " yang sedang login harus berisi tepat 16 digit. "
                            + "Periksa data pegawai.no_ktp.",
                            "NIK pegawai yang sedang login kosong atau bukan 16 digit.");
                }
                if (name.isEmpty()) {
                    throw new SSRMERequestException(
                            "Nama " + role + " yang sedang login belum tersedia pada data pegawai SIMRS.",
                            "Nama pegawai yang sedang login kosong.");
                }
                return new PractitionerData(nik, name);
            }
        }
    }

    private static String validateApiBase(String value) throws Exception {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException("URLRMESATUSEHAT belum diatur pada setting/database.xml.");
        }
        URI uri = new URI(value.trim());
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        String path = uri.getPath() == null ? "" : uri.getPath();
        if (!"https".equals(scheme)
                || !("api-satusehat.kemkes.go.id".equals(host)
                || "api-satusehat-stg.dto.kemkes.go.id".equals(host))
                || uri.getUserInfo() != null || uri.getPort() != -1
                || (!path.isEmpty() && !"/".equals(path) && !"/ssrme/v2/ntl".equals(path))
                || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalStateException("URLRMESATUSEHAT harus menggunakan endpoint SATUSEHAT Production atau Staging yang valid.");
        }
        return "https://" + host + "/ssrme/v2/ntl";
    }

    private static String validateConfiguredBase(String value, String settingName)
            throws Exception {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(settingName + " belum diatur pada setting/database.xml.");
        }
        URI uri = new URI(value.trim());
        if (!"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null || uri.getHost().isEmpty()
                || uri.getUserInfo() != null || uri.getPort() != -1
                || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalStateException(settingName
                    + " harus berupa URL HTTPS yang valid pada setting/database.xml.");
        }
        String base = value.trim();
        while (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }

    private static HttpResponse sendRequest(URL url, String method, String accessToken,
            String contentType, byte[] requestBody) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(45000);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Accept", "application/json");
        if (accessToken != null) {
            connection.setRequestProperty("Authorization", "Bearer " + accessToken);
        }
        if (requestBody != null) {
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", contentType);
            connection.setFixedLengthStreamingMode(requestBody.length);
        }
        try {
            if (requestBody != null) {
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(requestBody);
                }
            }
            int status = connection.getResponseCode();
            InputStream input = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            byte[] responseBytes = new byte[0];
            if (input != null) {
                try (InputStream response = input) {
                    responseBytes = readLimited(response, MAX_RESPONSE_BYTES);
                }
            }
            JsonNode root = responseBytes.length == 0
                    ? MAPPER.createObjectNode() : MAPPER.readTree(responseBytes);
            if (root == null || !root.isObject()) {
                throw new IOException("Response SATUSEHAT bukan objek JSON yang valid.");
            }
            return new HttpResponse(status, root);
        } finally {
            connection.disconnect();
        }
    }

    private static SSRMERequestException apiFailure(String step, HttpResponse response) {
        return apiFailure(step, response, "dokter");
    }

    private static SSRMERequestException apiFailure(String step, HttpResponse response,
            String labelPraktisi) {
        String providerMessage = textOrDefault(response.json.path("fault").path("faultstring"),
                textOrDefault(response.json.path("message"),
                textOrDefault(response.json.path("error_description"), "")));
        String detail = "SATUSEHAT " + step + " gagal, HTTP " + response.status;
        if (!providerMessage.isEmpty()) {
            detail += ": " + providerMessage.replaceAll("(?i)practitioner", labelPraktisi);
        }
        String userMessage;
        String normalizedMessage = providerMessage.toLowerCase(Locale.ROOT);
        if (response.status == HttpURLConnection.HTTP_BAD_REQUEST
                && normalizedMessage.contains("practitioner")
                && normalizedMessage.contains("organization")
                && (normalizedMessage.contains("not registered")
                || normalizedMessage.contains("tidak terdaftar"))) {
            userMessage = capitalize(labelPraktisi)
                    + " belum terdaftar pada fasilitas SATUSEHAT. Pastikan IDSATUSEHAT "
                    + "benar dan relasi PractitionerRole " + labelPraktisi + "-fasilitas sudah terdaftar, "
                    + "lalu coba kembali.";
        } else if (response.status == HttpURLConnection.HTTP_UNAUTHORIZED
                || response.status == HttpURLConnection.HTTP_FORBIDDEN) {
            userMessage = "SATUSEHAT menolak akses. Periksa kredensial, hak akses, dan lingkungan API.";
        } else if (response.status >= HttpURLConnection.HTTP_INTERNAL_ERROR
                || response.status == HttpURLConnection.HTTP_BAD_GATEWAY
                || response.status == HttpURLConnection.HTTP_UNAVAILABLE) {
            userMessage = "Layanan SATUSEHAT sedang mengalami gangguan. Silakan coba kembali.";
        } else {
            userMessage = "Permintaan ke SATUSEHAT gagal. Periksa data pasien dan "
                    + labelPraktisi + ", lalu hubungi administrator bila masalah berlanjut.";
        }
        return new SSRMERequestException(userMessage, detail);
    }

    private static String capitalize(String value) {
        return value.isEmpty() ? value
                : value.substring(0, 1).toUpperCase(Locale.ROOT) + value.substring(1);
    }

    private static String pesanErrorUntukPengguna(Throwable error) {
        if (error instanceof SSRMERequestException) {
            return ((SSRMERequestException) error).pesanPengguna;
        }
        if (error instanceof UnknownHostException || error instanceof ConnectException) {
            return "Tidak dapat terhubung ke SATUSEHAT. Periksa koneksi internet dan coba kembali.";
        }
        if (error instanceof IllegalStateException) {
            String detail = error.getMessage();
            if (detail != null && (detail.contains("URLSSRME")
                    || detail.contains("URLRMESATUSEHAT")
                    || detail.contains("URLAUTHSATUSEHAT")
                    || detail.contains("URLFHIRSATUSEHAT")
                    || detail.contains("IDSATUSEHAT")
                    || detail.contains("CLIENTIDSATUSEHAT")
                    || detail.contains("SECRETKEYSATUSEHAT"))) {
                return "Konfigurasi akses SATUSEHAT belum lengkap atau tidak sesuai. Hubungi administrator SIMRS.";
            }
            if (detail != null && detail.contains("tidak valid")) {
                return "Layanan SATUSEHAT mengembalikan data yang tidak valid. Hubungi administrator SIMRS.";
            }
        }
        return "Permintaan SSRME gagal diproses. Silakan coba kembali; jika masalah berlanjut, hubungi administrator SIMRS.";
    }

    private static void catatError(String action, Throwable error) {
        if (error instanceof SSRMERequestException) {
            String detail = error.getMessage();
            if (detail == null || detail.trim().isEmpty()) {
                detail = error.getClass().getSimpleName();
            }
            detail = detail.replace('\r', ' ').replace('\n', ' ');
            System.out.println("Notifikasi Bridging SSRME ("
                    + action.toUpperCase(Locale.ROOT) + "): " + detail);
            return;
        }
        System.out.println("Notifikasi Bridging SSRME ("
                + action.toUpperCase(Locale.ROOT) + "): " + error);
        error.printStackTrace(System.out);
    }

    private static String textOrDefault(JsonNode node, String defaultValue) {
        return node == null || node.isMissingNode() || node.isNull()
                ? defaultValue : node.asText();
    }

    private static byte[] readLimited(InputStream input, int limit) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > limit) {
                throw new IllegalStateException("Response SATUSEHAT melebihi batas ukuran yang diizinkan.");
            }
            output.write(buffer, 0, count);
        }
        return output.toByteArray();
    }

    private static void validateVerificationUrl(String value, String action) throws Exception {
        URI uri = new URI(value);
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (!"https".equalsIgnoreCase(uri.getScheme())
                || !("satusehat.kemkes.go.id".equals(host)
                || "satusehat-stg.dto.kemkes.go.id".equals(host))) {
            throw new IllegalStateException("Tautan SSRME yang diterima tidak valid.");
        }
        if (uri.getUserInfo() != null || uri.getPort() != -1) {
            throw new IllegalStateException("Tautan SSRME yang diterima tidak valid.");
        }
        String path = uri.getPath();
        boolean validPath = "chl".equals(action)
                ? path != null && path.startsWith("/rekammedis/consent")
                : path != null && ("/rekammedis".equals(path) || path.startsWith("/rekammedis/"));
        if (!validPath) {
            throw new IllegalStateException("Tautan SSRME yang diterima tidak valid.");
        }
    }

    private static JDialog showConsent(Component parent, LinkResponse response) {
        JDialog dialog = new JDialog(new WindowOwner(parent).window,
                "Persetujuan Rekam Medis Nasional", java.awt.Dialog.ModalityType.MODELESS);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel("Minta pasien menyetujui melalui SATUSEHAT Mobile. RME akan terbuka otomatis.",
                SwingConstants.CENTER);
        content.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new java.awt.BorderLayout(10, 10));
        QrRenderer renderer = QrRendererFactory.buat();
        if (renderer.aktif()) {
            try {
                Image image = renderer.render(response.url, 260);
                center.add(new JLabel(new ImageIcon(image)), BorderLayout.WEST);
            } catch (Exception e) {
                catatError("pembuatan QR", e);
                center.add(new JLabel("QR tidak dapat dibuat. Silakan salin atau buka tautan."),
                        BorderLayout.WEST);
            }
        } else {
            center.add(new JLabel("QR belum tersedia; salin tautan dan buka pada perangkat pasien."),
                    BorderLayout.WEST);
        }

        JTextArea link = new JTextArea(response.url, 4, 54);
        link.setLineWrap(true);
        link.setWrapStyleWord(true);
        link.setEditable(false);
        center.add(new JScrollPane(link), BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        if (!response.expiredAt.isEmpty()) {
            actions.add(new JLabel("Berlaku sampai " + response.expiredAt));
        }
        JButton copy = new JButton("Salin Tautan");
        copy.addActionListener((ActionEvent e) -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new StringSelection(response.url), null);
        });
        JButton open = new JButton("Buka Tautan");
        open.addActionListener((ActionEvent e) -> bukaBrowser(parent, response.url));
        JButton close = new JButton("Tutup");
        close.addActionListener((ActionEvent e) -> dialog.dispose());
        actions.add(copy);
        actions.add(open);
        actions.add(close);
        content.add(actions, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return dialog;
    }

    private static void showRme(Component parent, LinkResponse response) {
        JDialog dialog = new JDialog(new WindowOwner(parent).window,
                "Rekam Medis Elektronik Nasional SATUSEHAT", java.awt.Dialog.ModalityType.MODELESS);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton copy = new JButton("Salin Tautan");
        copy.addActionListener((ActionEvent e) -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new StringSelection(response.url), null);
        });
        JButton close = new JButton("Tutup");
        close.addActionListener((ActionEvent e) -> dialog.dispose());
        toolbar.add(copy);
        toolbar.add(close);
        dialog.add(toolbar, BorderLayout.NORTH);

        JFXPanel browser = new JFXPanel();
        dialog.add(browser, BorderLayout.CENTER);
        dialog.setSize(1100, 760);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        Platform.runLater(() -> {
            WebView view = new WebView();
            view.setContextMenuEnabled(true);
            WebEngine engine = view.getEngine();
            engine.setJavaScriptEnabled(true);
            engine.setUserAgent("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) "
                    + "AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.5 Safari/605.1.15");
            engine.setCreatePopupHandler(features -> engine);
            engine.setOnAlert(event -> System.out.println(
                    "Notifikasi WebView : " + event.getData()));
            engine.documentProperty().addListener((observable, oldDocument, newDocument) -> {
                if (newDocument != null) {
                    try {
                        SatuSehatWebCrypto.install(engine);
                    } catch (Exception e) {
                        catatError("inisialisasi WebCrypto SSRME", e);
                    }
                }
            });
            engine.getLoadWorker().exceptionProperty().addListener((observable, oldError, error) -> {
                if (engine.getLoadWorker().getState() == javafx.concurrent.Worker.State.FAILED) {
                    String location = engine.getLocation();
                    javax.swing.SwingUtilities.invokeLater(() -> {
                        if (dialog.isDisplayable()) {
                            javax.swing.JOptionPane.showMessageDialog(dialog,
                                    location + "\n" + (error == null
                                            ? "Gagal memuat halaman RME." : error.getMessage()),
                                    "RME Satu Sehat", javax.swing.JOptionPane.ERROR_MESSAGE);
                        }
                    });
                }
            });
            browser.setScene(new Scene(view));
            engine.load(response.url);
        });
    }

    private static void bukaBrowser(Component parent, String url) {
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new IllegalStateException("Browser desktop tidak tersedia.");
            }
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception e) {
            catatError("membuka tautan", e);
            javax.swing.JOptionPane.showMessageDialog(parent,
                    "Tautan tidak dapat dibuka. Salin tautan dan buka melalui browser, atau hubungi administrator jika masalah berlanjut.",
                    "Akses SSRME", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private static final class LinkResponse {
        private final String url;
        private final String expiredAt;

        private LinkResponse(String url, String expiredAt) {
            this.url = url;
            this.expiredAt = expiredAt;
        }
    }

    private static final class VisitData {
        private final String patientName;
        private final String patientNik;
        private final String organizationName;

        private VisitData(String patientName, String patientNik, String organizationName) {
            this.patientName = valueOrEmpty(patientName);
            this.patientNik = valueOrEmpty(patientNik).trim();
            this.organizationName = valueOrEmpty(organizationName).trim();
        }

        private static String valueOrEmpty(String value) {
            return value == null ? "" : value;
        }
    }

    private static final class PractitionerData {
        private final String nik;
        private final String name;

        private PractitionerData(String nik, String name) {
            this.nik = nik;
            this.name = name;
        }
    }

    private static final class HttpResponse {
        private final int status;
        private final JsonNode json;

        private HttpResponse(int status, JsonNode json) {
            this.status = status;
            this.json = json;
        }
    }

    private static final class SSRMERequestException extends IOException {
        private final String pesanPengguna;

        private SSRMERequestException(String pesanPengguna, String detail) {
            super(detail);
            this.pesanPengguna = pesanPengguna;
        }
    }

    private static final class WindowOwner {
        private final java.awt.Window window;

        private WindowOwner(Component parent) {
            this.window = parent instanceof java.awt.Window
                    ? (java.awt.Window) parent
                    : javax.swing.SwingUtilities.getWindowAncestor(parent);
        }
    }
}
