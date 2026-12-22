/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package khanzahmsserviceaplicare;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.BPJSApiAplicare;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.awt.AlphaComposite;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import javax.imageio.ImageIO;
import javax.swing.Timer;
import javax.swing.ScrollPaneConstants;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class frmUtama extends javax.swing.JFrame {

    private final sekuel Sequel = new sekuel();
    private String requestJson, utc = "";
    private String URL;
    private String kodeppk;
    private final BPJSApiAplicare api = new BPJSApiAplicare();
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private final ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode nameNode;
    private int counter = 0;
    private Image watermarkImage;

    private static final int MAX_RETRY = 3;
    private static final int BASE_DELAY_MS = 2000;
    private static final int MAX_DELAY_MS = 10000;
    private static final int HEARTBEAT_INTERVAL_SEC = 300; // 5 menit

    public frmUtama() {
        initComponents();
        this.setSize(420, 400);
        this.setLocationRelativeTo(null);

        loadWatermark();

        try {
            kodeppk = Sequel.cariIsi("select setting.kode_ppk from setting");
            if (kodeppk == null || kodeppk.isEmpty()) {
                kodeppk = "";
                log("[WARNING] Kode PPK tidak ditemukan di database");
            } else {
                log("[INFO] Kode PPK: " + kodeppk);
            }
        } catch (Exception e) {
            kodeppk = "";
            log("[ERROR] Gagal ambil Kode PPK: " + e.getMessage());
        }

        try {
            URL = koneksiDB.URLAPIAPLICARE();
            if (URL == null || URL.isEmpty()) {
                log("[ERROR] URLAPIAPLICARE tidak ditemukan di database.xml");
                log("        Lokasi: setting/database.xml");
            } else {
                log("[INFO] URL Aplicare: " + URL);
            }
        } catch (Exception e) {
            URL = "";
            log("[ERROR] Gagal ambil URL: " + e.getMessage());
        }

        log("");
        log("[INFO] Timer dimulai, menunggu trigger...");
        log("[INFO] Jadwal otomatis: setiap jam pada menit 01 detik 01");
        log("[INFO] Atau klik tombol 'Update Sekarang' untuk manual");
        log("[INFO] Retry: " + MAX_RETRY + " kali");
        log("[INFO] Heartbeat DB: setiap " + (HEARTBEAT_INTERVAL_SEC / 60) + " menit");
        log("");

        jam();
    }

    private void loadWatermark() {
        try {
            java.net.URL imgUrl = getClass().getResource("/picture/aplicare.png");
            if (imgUrl != null) {
                BufferedImage original = ImageIO.read(imgUrl);
                if (original != null) {
                    watermarkImage = original.getScaledInstance(300, 300, Image.SCALE_SMOOTH);
                }
            }
        } catch (Exception e) {
            System.out.println("Watermark not loaded: " + e.getMessage());
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (watermarkImage != null) {
            Graphics2D g2d = (Graphics2D) g;
            int x = (getWidth() - watermarkImage.getWidth(null)) / 2;
            int y = (getHeight() - watermarkImage.getHeight(null)) / 2;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
            g2d.drawImage(watermarkImage, x, y, null);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }

    private void log(String msg) {
        TeksArea.append(msg + "\n");
        TeksArea.setCaretPosition(TeksArea.getDocument().getLength());
        repaint();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jScrollPane1 = new javax.swing.JScrollPane();
        TeksArea = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        btnManual = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("SIMKES Khanza Service Aplicare");

        TeksArea.setColumns(20);
        TeksArea.setRows(5);
        TeksArea.setEditable(false);
        TeksArea.setLineWrap(true);
        TeksArea.setWrapStyleWord(true);
        TeksArea.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 12));

        jScrollPane1 = new javax.swing.JScrollPane();
        jScrollPane1.setViewportView(TeksArea);
        jScrollPane1.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        jScrollPane1.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);

        getContentPane().add(jScrollPane1, java.awt.BorderLayout.CENTER);

        jPanel1 = new javax.swing.JPanel();
        jPanel1.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));

        btnManual = new javax.swing.JButton();
        btnManual.setText("Update Sekarang");
        btnManual.setToolTipText("Klik untuk menjalankan update manual");
        btnManual.setPreferredSize(new java.awt.Dimension(150, 30));
        btnManual.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManualActionPerformed(evt);
            }
        });
        jPanel1.add(btnManual);

        jButton1 = new javax.swing.JButton();
        jButton1.setText("Keluar");
        jButton1.setPreferredSize(new java.awt.Dimension(100, 30));
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_END);

        pack();
    }

    private void btnManualActionPerformed(java.awt.event.ActionEvent evt) {
        log("");
        log("========================================");
        log("[MANUAL TRIGGER] Update dimulai oleh pengguna");
        log("========================================");
        jalankanUpdate();
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        System.exit(0);
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(frmUtama.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new frmUtama().setVisible(true);
            }
        });
    }

    private javax.swing.JTextArea TeksArea;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton btnManual;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;

    // ============================================
    // METHOD BANTU: Dapatkan koneksi yang valid
    // ============================================
    /**
     * Membuat koneksi baru dan memvalidasinya. Jika koneksi gagal dibuat atau
     * tidak valid, akan mencoba beberapa kali.
     */
    private Connection bukaKoneksiValid() throws SQLException {
        SQLException lastEx = null;
        for (int attempt = 1; attempt <= 3; attempt++) {
            Connection c = null;
            try {
                c = koneksiDB.condb();
                if (c != null && !c.isClosed() && c.isValid(3)) {
                    return c;
                }
                // kalau tidak valid, tutup dan coba lagi
                if (c != null) {
                    try {
                        c.close();
                    } catch (Exception ignored) {
                    }
                }
            } catch (SQLException ex) {
                lastEx = ex;
                if (c != null) {
                    try {
                        c.close();
                    } catch (Exception ignored) {
                    }
                }
            }
            try {
                Thread.sleep(500L * attempt);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        if (lastEx != null) {
            throw lastEx;
        }
        throw new SQLException("Gagal mendapatkan koneksi database yang valid setelah 3 percobaan");
    }

    /**
     * Menutup resource dengan aman tanpa melempar exception.
     */
    private void tutupQuietly(AutoCloseable... resources) {
        if (resources == null) {
            return;
        }
        for (AutoCloseable r : resources) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception ignored) {
                }
            }
        }
    }

    // ============================================
    // METHOD UPDATE
    // ============================================
    private void jalankanUpdate() {
        long startTotal = System.currentTimeMillis();

        if (URL == null || URL.isEmpty()) {
            log("[ERROR] URL Aplicare kosong! Eksekusi dibatalkan.");
            log("========================================");
            log("");
            return;
        }

        if (kodeppk == null || kodeppk.isEmpty()) {
            log("[ERROR] Kode PPK kosong! Eksekusi dibatalkan.");
            log("========================================");
            log("");
            return;
        }

        // Variabel lokal — bukan field class, agar aman & selalu ditutup
        Connection koneksi = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            // ✅ Buka koneksi + validasi
            koneksi = bukaKoneksiValid();
            log("[DB] Koneksi database berhasil");

            // ✅ Query digabung dengan subquery agar tidak perlu Sequel.cariIsi() per baris
            String sql
                    = "SELECT "
                    + "  a.kode_kelas_aplicare, "
                    + "  a.kd_bangsal, "
                    + "  b.nm_bangsal, "
                    + "  a.kelas, "
                    + "  (SELECT COUNT(kd_kamar) FROM kamar "
                    + "     WHERE statusdata='1' AND kelas=a.kelas AND kd_bangsal=a.kd_bangsal) AS total_kamar, "
                    + "  (SELECT COUNT(kd_kamar) FROM kamar "
                    + "     WHERE statusdata='1' AND kelas=a.kelas AND kd_bangsal=a.kd_bangsal "
                    + "       AND status='KOSONG') AS tersedia "
                    + "FROM aplicare_ketersediaan_kamar a "
                    + "INNER JOIN bangsal b ON a.kd_bangsal = b.kd_bangsal";

            ps = koneksi.prepareStatement(sql);
            rs = ps.executeQuery();
            log("[DB] Query data ruangan berhasil");

            int totalRuang = 0;
            int totalSukses = 0;
            int totalGagal = 0;
            int totalCreated = 0;
            int totalUpdated = 0;

            while (rs.next()) {
                totalRuang++;
                String kodeKelas = rs.getString("kode_kelas_aplicare");
                String kdBangsal = rs.getString("kd_bangsal");
                String nmBangsal = rs.getString("nm_bangsal");
                String kelas = rs.getString("kelas");
                String totalKamar = rs.getString("total_kamar");
                String tersedia = rs.getString("tersedia");

                if (totalKamar == null) {
                    totalKamar = "0";
                }
                if (tersedia == null) {
                    tersedia = "0";
                }

                log("");
                log("[ROOM " + totalRuang + "] " + kodeKelas + " - " + nmBangsal);

                boolean processed = false;
                int retryCount = 0;
                int delay = BASE_DELAY_MS;

                while (!processed && retryCount < MAX_RETRY) {
                    try {
                        long startRequest = System.currentTimeMillis();

                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("X-Cons-ID", koneksiDB.CONSIDAPIAPLICARE());

                        utc = String.valueOf(api.GetUTCdatetimeAsString());
                        headers.add("X-Timestamp", utc);
                        headers.add("X-Signature", api.getHmac(utc));
                        headers.add("user_key", koneksiDB.USERKEYAPIAPLICARE());

                        requestJson = "{\"kodekelas\":\"" + kodeKelas + "\", "
                                + "\"koderuang\":\"" + kdBangsal + "\","
                                + "\"namaruang\":\"" + nmBangsal + "\","
                                + "\"kapasitas\":\"" + totalKamar + "\","
                                + "\"tersedia\":\"" + tersedia + "\","
                                + "\"tersediapria\":\"" + tersedia + "\","
                                + "\"tersediawanita\":\"" + tersedia + "\","
                                + "\"tersediapriawanita\":\"" + tersedia + "\""
                                + "}";

                        if (retryCount == 0) {
                            log("  [URL] " + URL + "/rest/bed/update/" + kodeppk);
                            log("  [JSON] " + requestJson);
                        } else {
                            log("  [RETRY " + retryCount + "] Mengirim ulang...");
                        }

                        requestEntity = new HttpEntity(requestJson, headers);

                        log("  [REQUEST] Mengirim update... ");

                        root = mapper.readTree(
                                api.getRest().exchange(
                                        URL + "/rest/bed/update/" + kodeppk,
                                        HttpMethod.POST,
                                        requestEntity,
                                        String.class
                                ).getBody()
                        );

                        nameNode = root.path("metadata");
                        long endRequest = System.currentTimeMillis();
                        String message = nameNode.path("message").asText();

                        // ✅ Jika ada pesan "Data tidak ada di database", coba CREATE
                        if (message.contains("Data tidak ada di database")) {
                            log("  [INFO] " + message + ", mencoba registrasi...");

                            boolean kelasValid = api.isKelasValid(kodeKelas);

                            if (kelasValid) {
                                log("  [VALID] Kode kelas '" + kodeKelas + "' valid di BPJS");

                                try {
                                    root = mapper.readTree(
                                            api.getRest().exchange(
                                                    URL + "/rest/bed/create/" + kodeppk,
                                                    HttpMethod.POST,
                                                    requestEntity,
                                                    String.class
                                            ).getBody()
                                    );

                                    nameNode = root.path("metadata");
                                    String createMessage = nameNode.path("message").asText();
                                    long endCreate = System.currentTimeMillis();

                                    if (createMessage.equals("Data berhasil disimpan.")) {
                                        log("  [RESULT] CREATE berhasil! (" + (endCreate - startRequest) + " ms)");
                                        totalSukses++;
                                        totalCreated++;
                                    } else {
                                        log("  [RESULT] CREATE ditolak BPJS: " + createMessage);
                                        totalGagal++;
                                    }
                                } catch (Exception ex) {
                                    log("  [ERROR] CREATE gagal: " + ex.getMessage());
                                    totalGagal++;
                                }
                            } else {
                                log("  [ERROR] Kode kelas '" + kodeKelas + "' TIDAK VALID di BPJS!");
                                totalGagal++;
                            }
                        } else {
                            log("  [RESULT] UPDATE berhasil: " + message + " (" + (endRequest - startRequest) + " ms)");
                            totalSukses++;
                            totalUpdated++;
                        }

                        processed = true;

                    } catch (Exception ex) {
                        retryCount++;
                        if (retryCount < MAX_RETRY) {
                            log("  [WARNING] Error, retry " + retryCount + "/" + MAX_RETRY + " (" + delay + "ms)");
                            log("           " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
                            try {
                                Thread.sleep(delay);
                                delay = Math.min(delay * 2, MAX_DELAY_MS);
                            } catch (InterruptedException ie) {
                                Thread.currentThread().interrupt();
                            }
                        } else {
                            log("  [ERROR] Gagal setelah " + MAX_RETRY + " percobaan: " + ex.getMessage());
                            totalGagal++;
                        }
                    }
                }

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }

            log("");
            log("========================================");
            log("[SUMMARY] Sinkronisasi selesai");
            log("  Total Ruangan : " + totalRuang);
            log("  Berhasil      : " + totalSukses);
            log("    - Update    : " + totalUpdated);
            log("    - Register  : " + totalCreated);
            log("  Gagal         : " + totalGagal);

        } catch (SQLException ex) {
            log("[ERROR] Database: " + ex.getMessage());
            log("        SQLState: " + ex.getSQLState() + ", ErrorCode: " + ex.getErrorCode());
            ex.printStackTrace();
        } catch (Exception ex) {
            log("[ERROR] Umum: " + ex.getClass().getSimpleName() + " - " + ex.getMessage());
            ex.printStackTrace();
        } finally {
            // ✅ Selalu tutup semua resource di sini
            tutupQuietly(rs, ps, koneksi);
            log("[DB] Koneksi ditutup");
        }

        long endTotal = System.currentTimeMillis();
        log("  Durasi        : " + (endTotal - startTotal) + " ms");
        log("========================================");
        log("");
    }

    // ============================================
    // HEARTBEAT: jaga koneksi tetap hidup
    // ============================================
    private void heartbeat() {
        Connection c = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            c = bukaKoneksiValid();
            p = c.prepareStatement("SELECT 1");
            r = p.executeQuery();
            if (r.next()) {
                // tidak perlu log tiap kali agar tidak memenuhi text area
            }
        } catch (Exception ex) {
            log("[HEARTBEAT] Koneksi DB bermasalah: " + ex.getMessage());
        } finally {
            tutupQuietly(r, p, c);
        }
    }

    private void jam() {
        ActionListener taskPerformer = new ActionListener() {
            private int nilai_jam;
            private int nilai_menit;
            private int nilai_detik;

            public void actionPerformed(ActionEvent e) {
                counter++;

                Date now = Calendar.getInstance().getTime();
                nilai_jam = now.getHours();
                nilai_menit = now.getMinutes();
                nilai_detik = now.getSeconds();

                String jam = String.format("%02d", nilai_jam);
                String menit = String.format("%02d", nilai_menit);
                String detik = String.format("%02d", nilai_detik);

                if (counter % 30 == 0) {
                    log("[SYSTEM AKTIF] " + jam + ":" + menit + ":" + detik);
                }

                // ✅ Heartbeat setiap 5 menit agar koneksi tidak idle lama
                if (counter % HEARTBEAT_INTERVAL_SEC == 0) {
                    heartbeat();
                }

                if (detik.equals("01") && menit.equals("01")) {
                    log("");
                    log("========================================");
                    log("[AUTO TRIGGER] Sinkronisasi ketersediaan kamar dimulai - " + jam + ":" + menit + ":" + detik);
                    log("========================================");
                    jalankanUpdate();
                }
            }
        };

        new Timer(1000, taskPerformer).start();
    }
}
