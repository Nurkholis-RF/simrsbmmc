package khanzahmsservicemobilejkn;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.ApiMobileJKN;
import fungsi.koneksiDB;
import fungsi.sekuel;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.Timer;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import org.apache.commons.lang.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

public class frmUtama extends JFrame {
    private Connection koneksi = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private String requestJson, URL = "", utc = "", link = "", datajam = "", nol_jam = "", nol_menit = "", nol_detik = "", jam = "", menit = "",
            detik = "", hari = "", noresep = "", kodepoli = "", kodedokter = "", kodebpjs = Sequel.cariIsi("select password_asuransi.kd_pj from password_asuransi");
    private ApiMobileJKN api = new ApiMobileJKN();
    private HttpHeaders headers;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode nameNode;
    private PreparedStatement ps, ps2, ps3;
    private ResultSet rs, rs2, rs3;
    private Calendar cal = Calendar.getInstance();
    private int day = cal.get(Calendar.DAY_OF_WEEK);
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
    private SimpleDateFormat tanggalFormat = new SimpleDateFormat("yyyy-MM-dd");
    private Date parsedDate;
    private Date date = new Date();

    private BufferedImage watermarkImage;
    private StyledDocument doc;
    private JTextPane textPane;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private JScrollPane jScrollPane1;
    private JTextArea TeksArea;
    private JPanel jPanel1;
    private JLabel jLabel1;
    private JTextField Tanggal1;
    private JLabel jLabel3;
    private JTextField Tanggal2;
    private JLabel jLabel2;
    private JButton jButton1;

    // === KOMPONEN BARU UNTUK STATUS ===
    private JPanel panelStatus;
    private JLabel lblStatus;
    private JLabel lblStatusCaption;
    private JLabel lblServerStatus;
    private JLabel lblServerCaption;
    private JLabel lblBPJSStatus;
    private JLabel lblBPJSCaption;
    private JLabel lblLastProcess;
    private JLabel lblLastCaption;
    private JLabel lblTotalCaption;
    private JLabel lblTotalProcessed;
    private JLabel lblSuccessCaption;
    private JLabel lblTotalSuccess;
    private JLabel lblFailedCaption;
    private JLabel lblTotalFailed;
    private JLabel lblStatusSpacer;
    private JButton btnProsesSekarang;
    private JButton btnClearLog;
    // End of variables declaration//GEN-END:variables

    // === VARIABEL STATISTIK ===
    private int totalProcessed = 0;
    private int totalSuccess = 0;
    private int totalFailed = 0;

    public frmUtama() {
        initComponents();
        setupTextPane();
        setupWatermarkBackground();
        try {
            link = koneksiDB.URLAPIMOBILEJKN();
            loadWatermark();
            updateStatus("Server", "Connected");
            updateStatus("BPJS", "Online");
        } catch (Exception e) {
            System.out.println("E : " + e);
            updateStatus("Server", "Disconnected");
            updateStatus("BPJS", "Offline");
        }

        this.setSize(850, 650);
        this.setLocationRelativeTo(null);

        date = new Date();
        Tanggal1.setText(tanggalFormat.format(date));
        Tanggal2.setText(tanggalFormat.format(date));

        jam();
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("SIMKES Khanza Service Mobile JKN");
        setLayout(new BorderLayout());

        panelStatus = new JPanel(new GridLayout(2, 8, 2, 2));
        panelStatus.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204), 1),
            " Status Sistem ",
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new Font("Tahoma", Font.BOLD, 12),
            new Color(0, 102, 204)
        ));
        panelStatus.setBackground(new Color(245, 248, 250));

        lblStatusCaption = new JLabel("Status:");
        panelStatus.add(lblStatusCaption);
        lblStatus = new JLabel("Running");
        lblStatus.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblStatus.setForeground(new Color(0, 150, 0));
        panelStatus.add(lblStatus);

        lblServerCaption = new JLabel("Server:");
        panelStatus.add(lblServerCaption);
        lblServerStatus = new JLabel("Connected");
        lblServerStatus.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblServerStatus.setForeground(new Color(0, 150, 0));
        panelStatus.add(lblServerStatus);

        lblBPJSCaption = new JLabel("BPJS:");
        panelStatus.add(lblBPJSCaption);
        lblBPJSStatus = new JLabel("Online");
        lblBPJSStatus.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblBPJSStatus.setForeground(new Color(0, 150, 0));
        panelStatus.add(lblBPJSStatus);

        lblLastCaption = new JLabel("Last:");
        panelStatus.add(lblLastCaption);
        lblLastProcess = new JLabel("-");
        lblLastProcess.setFont(new Font("Tahoma", Font.PLAIN, 11));
        panelStatus.add(lblLastProcess);
        lblTotalCaption = new JLabel("Total:");
        panelStatus.add(lblTotalCaption);
        lblTotalProcessed = new JLabel("0");
        lblTotalProcessed.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTotalProcessed.setForeground(new Color(0, 0, 150));
        panelStatus.add(lblTotalProcessed);
        lblSuccessCaption = new JLabel("Berhasil:");
        panelStatus.add(lblSuccessCaption);
        lblTotalSuccess = new JLabel("0");
        lblTotalSuccess.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTotalSuccess.setForeground(new Color(0, 150, 0));
        panelStatus.add(lblTotalSuccess);
        lblFailedCaption = new JLabel("Gagal:");
        panelStatus.add(lblFailedCaption);
        lblTotalFailed = new JLabel("0");
        lblTotalFailed.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTotalFailed.setForeground(new Color(200, 0, 0));
        panelStatus.add(lblTotalFailed);
        lblStatusSpacer = new JLabel();
        panelStatus.add(lblStatusSpacer);

        add(panelStatus, BorderLayout.NORTH);

        TeksArea = new JTextArea();
        TeksArea.setColumns(20);
        TeksArea.setRows(5);
        TeksArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        TeksArea.setForeground(new Color(0, 102, 204));

        jScrollPane1 = new JScrollPane();
        jScrollPane1.setViewportView(TeksArea);
        jScrollPane1.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 102, 204), 1),
            " Log Aktivitas ",
            javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new Font("Tahoma", Font.BOLD, 12),
            new Color(0, 102, 204)
        ));

        add(jScrollPane1, BorderLayout.CENTER);

        jPanel1 = new JPanel();
        jPanel1.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
        jPanel1.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        jPanel1.setBackground(new Color(245, 248, 250));

        jLabel1 = new JLabel();
        jLabel1.setHorizontalAlignment(JLabel.RIGHT);
        jLabel1.setText("Tanggal :");
        jLabel1.setPreferredSize(new Dimension(70, 25));
        jPanel1.add(jLabel1);

        Tanggal1 = new JTextField();
        Tanggal1.setPreferredSize(new Dimension(100, 25));
        Tanggal1.setFont(new Font("Tahoma", Font.PLAIN, 11));
        jPanel1.add(Tanggal1);

        jLabel3 = new JLabel();
        jLabel3.setText("s.d.");
        jLabel3.setPreferredSize(new Dimension(28, 25));
        jPanel1.add(jLabel3);

        Tanggal2 = new JTextField();
        Tanggal2.setPreferredSize(new Dimension(100, 25));
        Tanggal2.setFont(new Font("Tahoma", Font.PLAIN, 11));
        jPanel1.add(Tanggal2);

        jLabel2 = new JLabel();
        jLabel2.setPreferredSize(new Dimension(10, 25));
        jPanel1.add(jLabel2);

        btnProsesSekarang = new JButton("Proses Sekarang");
        btnProsesSekarang.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnProsesSekarang.setBackground(new Color(0, 102, 204));
        btnProsesSekarang.setForeground(Color.WHITE);
        btnProsesSekarang.setFocusPainted(false);
        btnProsesSekarang.setPreferredSize(new Dimension(150, 30));
        btnProsesSekarang.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnProsesSekarangActionPerformed(evt);
            }
        });
        jPanel1.add(btnProsesSekarang);

        btnClearLog = new JButton("Clear Log");
        btnClearLog.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnClearLog.setBackground(new Color(200, 200, 200));
        btnClearLog.setFocusPainted(false);
        btnClearLog.setPreferredSize(new Dimension(120, 30));
        btnClearLog.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnClearLogActionPerformed(evt);
            }
        });
        jPanel1.add(btnClearLog);

        jButton1 = new JButton();
        jButton1.setText("Keluar");
        jButton1.setFont(new Font("Tahoma", Font.BOLD, 11));
        jButton1.setBackground(new Color(200, 50, 50));
        jButton1.setForeground(Color.WHITE);
        jButton1.setFocusPainted(false);
        jButton1.setPreferredSize(new Dimension(100, 30));
        jButton1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1);

        add(jPanel1, BorderLayout.SOUTH);

        pack();
    }
    // </editor-fold>//GEN-END:initComponents

    // ===== ACTION UNTUK TOMBOL BARU =====
    private void btnProsesSekarangActionPerformed(ActionEvent evt) {
        appendInfo("\n[MANUAL] Proses dijalankan secara manual oleh user\n");
        runMainProcess();
    }

    private void btnClearLogActionPerformed(ActionEvent evt) {
        try {
            textPane.setText("");
            appendInfo("[CLEAR] Log berhasil dibersihkan\n");
        } catch (Exception e) {
            System.out.println("Error clear log: " + e.getMessage());
        }
    }

    // ===== METHOD UNTUK UPDATE STATUS =====
    private void updateStatus(String component, String status) {
        if (component.equals("Server")) {
            if (status.equals("Connected")) {
                lblServerStatus.setText("Connected");
                lblServerStatus.setForeground(new Color(0, 150, 0));
            } else {
                lblServerStatus.setText("Disconnected");
                lblServerStatus.setForeground(new Color(200, 0, 0));
            }
        } else if (component.equals("BPJS")) {
            if (status.equals("Online")) {
                lblBPJSStatus.setText("Online");
                lblBPJSStatus.setForeground(new Color(0, 150, 0));
            } else {
                lblBPJSStatus.setText("Offline");
                lblBPJSStatus.setForeground(new Color(200, 0, 0));
            }
        }
    }

    private void updateStatistics(int processed, int success, int failed) {
        totalProcessed += processed;
        totalSuccess += success;
        totalFailed += failed;
        
        lblTotalProcessed.setText(String.valueOf(totalProcessed));
        lblTotalSuccess.setText(String.valueOf(totalSuccess));
        lblTotalFailed.setText(String.valueOf(totalFailed));
    }

    private void updateLastProcess(String time) {
        lblLastProcess.setText(time);
    }

    // ============================================================
    // METHOD UTAMA - EKSEKUSI PROSES
    // ============================================================
    private void runMainProcess() {
        try {
            // Update status
            lblStatus.setText("Processing...");
            lblStatus.setForeground(new Color(255, 165, 0));
            
            // ==========================================
            // INFO POLI BUKA
            // ==========================================
            List<String> poliBuka = getDaftarPoliBuka();
            if (poliBuka.isEmpty()) {
                appendInfo("[INFO] " + dateFormat.format(new Date()) + " - Tidak ada poli yang buka saat ini.\n\n");
            } else {
                appendInfo("[INFO] " + dateFormat.format(new Date()) + " - Poli buka: " + StringUtils.join(poliBuka, ", ") + "\n\n");
            }

            // ==========================================
            // 1. AUTO-CHECKIN FALLBACK - DIHAPUS
            // ==========================================
            appendInfo("[INFO] Auto-checkin fallback TIDAK AKTIF - Pasien harus checkin via Mobile JKN\n");

            // ==========================================
            // 2. PROSES BATAL ANTRIAN
            // ==========================================
            appendBlack("[START] WS batal antrian Mobile JKN\n");
            prosesBatalAntrian();

            // ==========================================
            // 3. PROSES MJKN (JKN MOBILE) - KIRIM TASK ID
            // ==========================================
            appendBlue("[START] WS update taskid untuk JKN Mobile\n");
            prosesTaskIdMJKN();

            // ==========================================
            // 4. PROSES ONSITE (BPJS DAFTAR LANGSUNG KE RS)
            // ==========================================
            appendBlack("[START] Kirim Task ID untuk BPJS Onsite\n");
            prosesTaskIdOnsite();

            // ==========================================
            // 5. PROSES NON JKN (PASIEN NON BPJS)
            // ==========================================
            appendBlack("[START] Proses pasien NON JKN - Simpan ke database dengan audit\n");
            prosesPasienNonJKN();

            // Update status selesai
            lblStatus.setText("Running");
            lblStatus.setForeground(new Color(0, 150, 0));
            updateLastProcess(dateFormat.format(new Date()));

            appendBlack("\n" + "=".repeat(60) + "\n");
            appendBlack("  Proses update selesai\n");
            appendBlack("=".repeat(60) + "\n\n");

        } catch (Exception ez) {
            System.out.println("Notif : " + ez);
            lblStatus.setText("Error");
            lblStatus.setForeground(new Color(200, 0, 0));
            appendError("[ERROR] " + ez.getMessage() + "\n");
        }
    }

    // ============================================================
    // CEK APAKAH PASIEN BARU
    // ============================================================
    private boolean isPasienBaru(String noRawat) {
        boolean isBaru = false;
        String pasienbaru = Sequel.cariIsi(
            "SELECT pasienbaru FROM referensi_mobilejkn_bpjs WHERE no_rawat = ?", 
            noRawat
        );
        if (pasienbaru.equals("1")) {
            return true;
        }
        
        String stts = Sequel.cariIsi(
            "SELECT stts_daftar FROM reg_periksa WHERE no_rawat = ?", 
            noRawat
        );
        if (stts.equalsIgnoreCase("Baru")) {
            return true;
        }
        
        return false;
    }

    // ============================================================
    // GET JAM BUKA POLI DARI JADWAL
    // ============================================================
    private String getJamBukaPoliFromJadwal(String kdPoli, String tanggalPeriksa) {
        String jamBuka = "";
        PreparedStatement psJam = null;
        ResultSet rsJam = null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date dateTgl = sdf.parse(tanggalPeriksa);
            Calendar calTgl = Calendar.getInstance();
            calTgl.setTime(dateTgl);
            int dayOfWeek = calTgl.get(Calendar.DAY_OF_WEEK);
            
            String namaHari = "";
            switch (dayOfWeek) {
                case 1: namaHari = "AKHAD"; break;
                case 2: namaHari = "SENIN"; break;
                case 3: namaHari = "SELASA"; break;
                case 4: namaHari = "RABU"; break;
                case 5: namaHari = "KAMIS"; break;
                case 6: namaHari = "JUMAT"; break;
                case 7: namaHari = "SABTU"; break;
            }
            
            psJam = koneksi.prepareStatement(
                "SELECT jam_mulai FROM jadwal WHERE kd_poli = ? AND hari_kerja = ? LIMIT 1"
            );
            psJam.setString(1, kdPoli);
            psJam.setString(2, namaHari);
            rsJam = psJam.executeQuery();
            if (rsJam.next()) {
                jamBuka = rsJam.getString("jam_mulai");
            }
            rsJam.close();
            psJam.close();
            
        } catch (Exception e) {
            System.out.println("Error get jam buka: " + e);
        }
        return jamBuka;
    }

    // ============================================================
    // CEK APAKAH POLI SUDAH TUTUP
    // ============================================================
    private boolean isPoliTutup(String kdPoli, String tanggalPeriksa) {
        try {
            if (kdPoli == null || kdPoli.equals("") || tanggalPeriksa == null || tanggalPeriksa.equals("")) {
                return false;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date tglPeriksa = sdf.parse(tanggalPeriksa);
            Calendar calPeriksa = Calendar.getInstance();
            calPeriksa.setTime(tglPeriksa);
            int hariPeriksa = calPeriksa.get(Calendar.DAY_OF_WEEK);

            String namaHari = "";
            switch (hariPeriksa) {
                case 1: namaHari = "AKHAD"; break;
                case 2: namaHari = "SENIN"; break;
                case 3: namaHari = "SELASA"; break;
                case 4: namaHari = "RABU"; break;
                case 5: namaHari = "KAMIS"; break;
                case 6: namaHari = "JUMAT"; break;
                case 7: namaHari = "SABTU"; break;
                default: return false;
            }

            String jamSelesai = Sequel.cariIsi(
                "SELECT jam_selesai FROM jadwal WHERE kd_poli = '" + kdPoli + "' AND hari_kerja = '" + namaHari + "' LIMIT 1"
            );
            
            if (jamSelesai == null || jamSelesai.equals("")) {
                return true;
            }

            Calendar now = Calendar.getInstance();
            int jamSekarang = now.get(Calendar.HOUR_OF_DAY);
            int menitSekarang = now.get(Calendar.MINUTE);
            int detikSekarang = now.get(Calendar.SECOND);
            String waktuSekarang = String.format("%02d:%02d:%02d", jamSekarang, menitSekarang, detikSekarang);

            return waktuSekarang.compareTo(jamSelesai) > 0;

        } catch (Exception e) {
            System.out.println("Error isPoliTutup: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // CEK SUMBER PASIEN (MJKN atau ONSITE)
    // ============================================================
    private String getSumberPasien(String noRawat) {
        String sumber = Sequel.cariIsi(
            "SELECT COUNT(*) FROM referensi_mobilejkn_bpjs WHERE no_rawat = ?", 
            noRawat
        );
        if (!sumber.equals("0")) {
            return "MJKN";
        }
        return "ONSITE";
    }

    // ============================================================
    // GET WAKTU TASK 1 (HELPER)
    // ============================================================
    private String getWaktuTask1(String noRawat) {
        return Sequel.cariIsi(
            "SELECT waktu FROM referensi_mobilejkn_bpjs_taskid WHERE no_rawat = ? AND taskid = '1'", 
            noRawat
        );
    }

    // ============================================================
    // GET WAKTU UNTUK TASK 1 & 2 - SUMBER DARI antrian_loket
    // FALLBACK HANYA JIKA: data tidak ditemukan DAN poli sudah tutup
    // ============================================================
    private String getWaktuForTask12(String noRawat, String taskId, String source) {
        String waktu = "";
        
        try {
            String kdPoli = Sequel.cariIsi("SELECT kd_poli FROM reg_periksa WHERE no_rawat = ?", noRawat);
            String tglPeriksa = Sequel.cariIsi("SELECT tgl_registrasi FROM reg_periksa WHERE no_rawat = ?", noRawat);
            String noReg = Sequel.cariIsi("SELECT no_reg FROM reg_periksa WHERE no_rawat = ?", noRawat);
            int nomorAntrian = 0;
            try {
                nomorAntrian = Integer.parseInt(noReg);
            } catch (Exception e) {}
            
            if (taskId.equals("1")) {
                // ===== TASK 1 - SUMBER DARI antrian_loket (start_time) =====
                String query = "SELECT CONCAT(postdate, ' ', start_time) " +
                              "FROM antrian_loket " +
                              "WHERE no_rawat = ? " +
                              "AND type = 'Loket Pendaftaran' " +
                              "AND status IN ('Selesai', 'Dipanggil') " +
                              "ORDER BY start_time ASC LIMIT 1";
                
                waktu = Sequel.cariIsi(query, noRawat);
                
                if (!waktu.equals("") && !waktu.equals("0000-00-00 00:00:00")) {
                    appendBlue("[INFO] Task 1 menggunakan antrian_loket.start_time untuk " + 
                              getNamaPasien(noRawat) + " (no_rawat: " + noRawat + ")\n");
                    return waktu;
                }
                
                // ===== CEK SYARAT FALLBACK =====
                if (isPoliTutup(kdPoli, tglPeriksa)) {
                    String jamBuka = getJamBukaPoliFromJadwal(kdPoli, tglPeriksa);
                    if (jamBuka.equals("")) {
                        jamBuka = "08:00:00";
                    }
                    
                    try {
                        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
                        Date jamBukaDate = timeFormat.parse(jamBuka);
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(jamBukaDate);
                        
                        int tambahanMenit = Math.max(0, (nomorAntrian - 1) * 2);
                        cal.add(Calendar.MINUTE, tambahanMenit);
                        
                        String jamEstimasi = timeFormat.format(cal.getTime());
                        waktu = tglPeriksa + " " + jamEstimasi;
                        
                        appendWarn("[FALLBACK] Task 1 estimasi: " + waktu + " (POLI TUTUP, jam_buka=" + jamBuka + " + " + tambahanMenit + " menit)\n");
                        return waktu;
                    } catch (Exception e) {
                        waktu = tglPeriksa + " " + jamBuka;
                        appendWarn("[FALLBACK] Task 1 menggunakan jam buka: " + waktu + " (POLI TUTUP)\n");
                        return waktu;
                    }
                } else {
                    appendInfo("[INFO] Task 1 DITAHAN: data antrian_loket belum tersedia (poli masih buka)\n");
                    return "";
                }
                
            } else if (taskId.equals("2")) {
                // ===== TASK 2 - SUMBER DARI antrian_loket (end_time) =====
                String query = "SELECT CONCAT(postdate, ' ', end_time) " +
                              "FROM antrian_loket " +
                              "WHERE no_rawat = ? " +
                              "AND type = 'Loket Pendaftaran' " +
                              "AND end_time > '00:00:00' " +
                              "AND status IN ('Selesai', 'Dipanggil') " +
                              "ORDER BY end_time ASC LIMIT 1";
                
                waktu = Sequel.cariIsi(query, noRawat);
                
                if (!waktu.equals("") && !waktu.equals("0000-00-00 00:00:00")) {
                    appendBlue("[INFO] Task 2 menggunakan antrian_loket.end_time untuk " + 
                              getNamaPasien(noRawat) + " (no_rawat: " + noRawat + ")\n");
                    return waktu;
                }
                
                // ===== CEK SYARAT FALLBACK =====
                if (isPoliTutup(kdPoli, tglPeriksa)) {
                    String waktuTask1 = getWaktuTask1(noRawat);
                    
                    if (waktuTask1.equals("")) {
                        String jamBuka = getJamBukaPoliFromJadwal(kdPoli, tglPeriksa);
                        if (jamBuka.equals("")) {
                            jamBuka = "08:00:00";
                        }
                        
                        try {
                            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
                            Date jamBukaDate = timeFormat.parse(jamBuka);
                            Calendar cal = Calendar.getInstance();
                            cal.setTime(jamBukaDate);
                            
                            int tambahanMenit = Math.max(0, (nomorAntrian - 1) * 2);
                            cal.add(Calendar.MINUTE, tambahanMenit);
                            String jamEstimasi = timeFormat.format(cal.getTime());
                            waktuTask1 = tglPeriksa + " " + jamEstimasi;
                        } catch (Exception e) {
                            waktuTask1 = tglPeriksa + " " + jamBuka;
                        }
                    }
                    
                    try {
                        Date task1Time = dateFormat.parse(waktuTask1);
                        Calendar cal = Calendar.getInstance();
                        cal.setTime(task1Time);
                        cal.add(Calendar.MINUTE, 3);
                        Date task2Estimate = cal.getTime();
                        
                        Calendar batasMaksimal = Calendar.getInstance();
                        batasMaksimal.setTime(task1Time);
                        batasMaksimal.add(Calendar.MINUTE, 10);
                        
                        if (task2Estimate.after(batasMaksimal.getTime())) {
                            task2Estimate = batasMaksimal.getTime();
                            appendWarn("[FALLBACK] Task 2 disesuaikan ke batas maksimal 10 menit dari Task 1\n");
                        }
                        
                        waktu = dateFormat.format(task2Estimate);
                        appendWarn("[FALLBACK] Task 2 estimasi: " + waktu + " (POLI TUTUP, Task1=" + waktuTask1 + " + 3 menit)\n");
                        return waktu;
                        
                    } catch (Exception e) {
                        appendError("[ERROR] Gagal membuat estimasi Task 2\n");
                        return "";
                    }
                } else {
                    appendInfo("[INFO] Task 2 DITAHAN: data antrian_loket.end_time belum tersedia (poli masih buka)\n");
                    return "";
                }
            }
        } catch (Exception e) {
            System.out.println("Error getWaktuForTask12: " + e.getMessage());
            appendError("[ERROR] getWaktuForTask12: " + e.getMessage() + "\n");
        }
        return waktu;
    }

 // ============================================================
// GET WAKTU UNTUK TASK 3-7
// SUMBER WAKTU SESUAI TABEL:
// Task 3 = mutasi_berkas.dikirim
// Task 4 = mutasi_berkas.diterima
// Task 5 = pemeriksaan_ralan (tgl_perawatan + jam_rawat)
// Task 6 = resep_obat (tgl_perawatan + jam)
// Task 7 = resep_obat (tgl_penyerahan + jam_penyerahan)
// FALLBACK HANYA JIKA: data tidak ditemukan DAN poli sudah tutup
// ============================================================
private String getWaktuForTask(String noRawat, String taskId, String source) {
    String waktu = "";
    try {
        String kdPoli = Sequel.cariIsi("SELECT kd_poli FROM reg_periksa WHERE no_rawat = '" + noRawat + "'");
        String tglPeriksa = Sequel.cariIsi("SELECT tgl_registrasi FROM reg_periksa WHERE no_rawat = '" + noRawat + "'");
        
        int batasMaksimalMenit = 0;
        String taskSebelumnya = "";
        
        if (taskId.equals("3")) {
            batasMaksimalMenit = 30;
            taskSebelumnya = "2";
        } else if (taskId.equals("4")) {
            batasMaksimalMenit = 15;
            taskSebelumnya = "3";
        } else if (taskId.equals("5")) {
            batasMaksimalMenit = 10;
            taskSebelumnya = "4";
        } else if (taskId.equals("6")) {
            batasMaksimalMenit = 15;
            taskSebelumnya = "5";
        } else if (taskId.equals("7")) {
            batasMaksimalMenit = 10;
            taskSebelumnya = "6";
        }
        
        String waktuSebelumnya = "";
        if (!taskSebelumnya.equals("")) {
            waktuSebelumnya = Sequel.cariIsi(
                "SELECT waktu FROM referensi_mobilejkn_bpjs_taskid WHERE no_rawat = '" + noRawat + "' AND taskid = '" + taskSebelumnya + "'"
            );
        }
        
        // ===== CEK SUMBER DATA ASLI =====
        if (taskId.equals("3")) {
            // TASK 3 = mutasi_berkas.dikirim
            waktu = Sequel.cariIsi(
                "SELECT dikirim FROM mutasi_berkas WHERE no_rawat = '" + noRawat + "' AND dikirim <> '0000-00-00 00:00:00'"
            );
            if (!waktu.equals("") && !waktu.equals("0000-00-00 00:00:00")) {
                appendBlue("[INFO] Task 3 menggunakan mutasi_berkas.dikirim\n");
                return waktu;
            }
        } else if (taskId.equals("4")) {
            // TASK 4 = mutasi_berkas.diterima
            waktu = Sequel.cariIsi(
                "SELECT diterima FROM mutasi_berkas WHERE no_rawat = '" + noRawat + "' AND diterima <> '0000-00-00 00:00:00'"
            );
            if (!waktu.equals("") && !waktu.equals("0000-00-00 00:00:00")) {
                appendBlue("[INFO] Task 4 menggunakan mutasi_berkas.diterima\n");
                return waktu;
            }
        } else if (taskId.equals("5")) {
            // TASK 5 = pemeriksaan_ralan (tgl_perawatan + jam_rawat)
            waktu = Sequel.cariIsi(
                "SELECT CONCAT(tgl_perawatan,' ',jam_rawat) FROM pemeriksaan_ralan WHERE no_rawat = '" + noRawat + "'"
            );
            if (!waktu.equals("") && !waktu.equals("0000-00-00 00:00:00")) {
                appendBlue("[INFO] Task 5 menggunakan pemeriksaan_ralan\n");
                return waktu;
            }
        } else if (taskId.equals("6")) {
            // TASK 6 = resep_obat (tgl_perawatan + jam) WHERE tgl_perawatan <> '0000-00-00' AND status='ralan'
            waktu = Sequel.cariIsi(
                "SELECT CONCAT(tgl_perawatan,' ',jam) FROM resep_obat WHERE tgl_perawatan <> '0000-00-00' AND status='ralan' AND no_rawat = '" + noRawat + "'"
            );
            if (!waktu.equals("") && !waktu.equals("0000-00-00 00:00:00")) {
                appendBlue("[INFO] Task 6 menggunakan resep_obat\n");
                return waktu;
            }
        } else if (taskId.equals("7")) {
            // TASK 7 = resep_obat (tgl_penyerahan + jam_penyerahan) WHERE concat(...) <> '0000-00-00 00:00:00'
            waktu = Sequel.cariIsi(
                "SELECT CONCAT(tgl_penyerahan,' ',jam_penyerahan) FROM resep_obat WHERE status='ralan' AND no_rawat = '" + noRawat + "' AND CONCAT(tgl_penyerahan,' ',jam_penyerahan) <> '0000-00-00 00:00:00'"
            );
            if (!waktu.equals("") && !waktu.equals("0000-00-00 00:00:00")) {
                appendBlue("[INFO] Task 7 menggunakan resep_obat.tgl_penyerahan\n");
                return waktu;
            }
        }
        
        // ===== CEK SYARAT FALLBACK =====
        // Fallback HANYA jika: data tidak ditemukan DAN poli sudah tutup
        if (isPoliTutup(kdPoli, tglPeriksa)) {
            
            if (!waktuSebelumnya.equals("")) {
                try {
                    Date waktuSebelum = dateFormat.parse(waktuSebelumnya);
                    Calendar cal = Calendar.getInstance();
                    cal.setTime(waktuSebelum);
                    
                    int tambahanMenit = 2;
                    if (taskId.equals("3")) {
                        tambahanMenit = 5;
                    } else if (taskId.equals("4")) {
                        tambahanMenit = 3;
                    } else if (taskId.equals("5")) {
                        tambahanMenit = 2;
                    } else if (taskId.equals("6")) {
                        tambahanMenit = 3;
                    } else if (taskId.equals("7")) {
                        tambahanMenit = 2;
                    }
                    
                    cal.add(Calendar.MINUTE, tambahanMenit);
                    Date taskEstimate = cal.getTime();
                    
                    Calendar batasMaksimal = Calendar.getInstance();
                    batasMaksimal.setTime(waktuSebelum);
                    batasMaksimal.add(Calendar.MINUTE, batasMaksimalMenit);
                    
                    if (taskEstimate.after(batasMaksimal.getTime())) {
                        taskEstimate = batasMaksimal.getTime();
                        appendWarn("[FALLBACK] Task " + taskId + " disesuaikan ke batas maksimal " + 
                                  batasMaksimalMenit + " menit dari Task " + taskSebelumnya + "\n");
                    }
                    
                    waktu = dateFormat.format(taskEstimate);
                    appendWarn("[FALLBACK] Task " + taskId + " estimasi: " + waktu + 
                              " (POLI TUTUP, Task" + taskSebelumnya + " + " + tambahanMenit + " menit)\n");
                    return waktu;
                    
                } catch (Exception e) {
                    appendError("[ERROR] Gagal membuat estimasi Task " + taskId + "\n");
                    return "";
                }
            } else {
                // Jika tidak ada task sebelumnya, gunakan estimasi dari no_reg + jadwal
                String reg = Sequel.cariIsi("SELECT no_reg FROM reg_periksa WHERE no_rawat = '" + noRawat + "'");
                if (!reg.equals("")) {
                    int noReg = Integer.parseInt(reg);
                    String jamBuka = getJamBukaPoliFromJadwal(kdPoli, tglPeriksa);
                    if (jamBuka.equals("")) {
                        jamBuka = "08:00:00";
                    }
                    
                    String query = "SELECT DATE_ADD(CONCAT('" + tglPeriksa + "',' ','" + jamBuka + "'), INTERVAL " + 
                                  (noReg * 2 + 5) + " MINUTE) ";
                    waktu = Sequel.cariIsi(query);
                    appendWarn("[FALLBACK] Task " + taskId + " estimasi dari no_reg + jadwal (POLI TUTUP)\n");
                    return waktu;
                }
            }
        } else {
            // Poli masih buka, data belum ada → TAHAN
            appendInfo("[INFO] Task " + taskId + " DITAHAN: data belum tersedia (poli masih buka)\n");
            return "";
        }
        
    } catch (Exception e) {
        System.out.println("Error getWaktuForTask: " + e.getMessage());
        appendError("[ERROR] getWaktuForTask: " + e.getMessage() + "\n");
    }
    return waktu;
}
    // ============================================================
    // 1. PROSES BATAL ANTRIAN
    // ============================================================
    private void prosesBatalAntrian() {
        try {
            ps = koneksi.prepareStatement(
                    "SELECT * FROM referensi_mobilejkn_bpjs_batal where referensi_mobilejkn_bpjs_batal.statuskirim='Belum' and referensi_mobilejkn_bpjs_batal.tanggalbatal between " + (Tanggal1.getText().equals(Tanggal2.getText()) ? "SUBDATE('" + Tanggal2.getText() + "',INTERVAL 6 DAY) and '" + Tanggal2.getText() + "'" : "'" + Tanggal1.getText() + "' and '" + Tanggal2.getText() + "'"));
            try {
                rs = ps.executeQuery();
                while (rs.next()) {
                    try {
                        headers = new HttpHeaders();
                        headers.setContentType(MediaType.APPLICATION_JSON);
                        headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                        utc = String.valueOf(api.GetUTCdatetimeAsString());
                        headers.add("x-timestamp", utc);
                        headers.add("x-signature", api.getHmac(utc));
                        headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                        requestJson = "{"
                                + "\"kodebooking\": \"" + rs.getString("nobooking") + "\","
                                + "\"keterangan\": \"" + rs.getString("keterangan") + "\""
                                + "}";
                        appendBlack("[BATAL] JSON : " + requestJson + "\n");
                        requestEntity = new HttpEntity(requestJson, headers);
                        URL = link + "/antrean/batal";
                        System.out.println("URL : " + URL);
                        root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                        nameNode = root.path("metadata");
                        if (nameNode.path("code").asText().equals("200")) {
                            Sequel.queryu2("update referensi_mobilejkn_bpjs_batal set statuskirim='Sudah' where nomorreferensi='" + rs.getString("nomorreferensi") + "'");
                            datajam = rs.getString("tanggalbatal");
                            if (!datajam.equals("")) {
                                if (Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3, new String[]{rs.getString("no_rawat"), "99", datajam}) == true) {
                                    parsedDate = dateFormat.parse(datajam);
                                    try {
                                        appendBlack("[BATAL] Kirim Task 99\n");
                                        String codeTask99 = kirimTaskKeBPJS(rs.getString("no_rawat"), "99", datajam, rs.getString("nobooking"));
                                        
                                        if (!codeTask99.equals("200")) {
                                            Sequel.queryu2("delete from referensi_mobilejkn_bpjs_taskid where taskid='99' and no_rawat='" + rs.getString("no_rawat") + "'");
                                        }
                                        
                                        appendBlack("[BATAL] Task 99 selesai\n");
                                    } catch (Exception ex) {
                                        System.out.println("Notifikasi Bridging : " + ex);
                                    }
                                }
                            }
                        }
                        appendBlack("[BATAL] Respon : " + nameNode.path("code").asText() + " " + nameNode.path("message").asText() + "\n");
                    } catch (Exception ex) {
                        System.out.println("Notifikasi Bridging : " + ex);
                    }
                }
            } catch (Exception ex) {
                System.out.println("Notif Ketersediaan : " + ex);
            } finally {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            }
        } catch (Exception ex) {
            System.out.println("Notif Ketersediaan : " + ex);
        }
    }

    // ============================================================
    // 2. PROSES TASK ID MJKN (PASIEN BPJS DARI MOBILE JKN)
    // ============================================================
    private void prosesTaskIdMJKN() {
        try {
            ps = koneksi.prepareStatement(
                    "SELECT referensi_mobilejkn_bpjs.nobooking,referensi_mobilejkn_bpjs.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,"
                    + "referensi_mobilejkn_bpjs.tanggalperiksa,referensi_mobilejkn_bpjs.status,referensi_mobilejkn_bpjs.validasi, "
                    + "referensi_mobilejkn_bpjs.pasienbaru "
                    + "FROM referensi_mobilejkn_bpjs INNER JOIN reg_periksa ON referensi_mobilejkn_bpjs.no_rawat=reg_periksa.no_rawat "
                    + "INNER JOIN pasien ON reg_periksa.no_rkm_medis=pasien.no_rkm_medis "
                    + "WHERE referensi_mobilejkn_bpjs.status='Checkin' and referensi_mobilejkn_bpjs.tanggalperiksa between '" + Tanggal1.getText() + "' and '" + Tanggal2.getText() + "' "
                    + "order by referensi_mobilejkn_bpjs.tanggalperiksa");
            try {
                rs = ps.executeQuery();
                int countMJKN = 0;
                while (rs.next()) {
                    String noRawat = rs.getString("no_rawat");
                    String nobooking = rs.getString("nobooking");
                    String pasienbaru = rs.getString("pasienbaru");
                    
                    appendBlue("[MJKN] Kirim Task untuk " + getNamaPasien(noRawat) + "\n");
                    processTaskForPatient(noRawat, nobooking, "JKN Mobile", pasienbaru);
                    countMJKN++;
                }
                appendBlue("[MJKN] Total pasien MJKN diproses: " + countMJKN + "\n");
            } catch (Exception ex) {
                System.out.println("Notif : " + ex);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception ex) {
            System.out.println("Notif : " + ex);
        }
    }

    // ============================================================
    // 3. PROSES TASK ID ONSITE (BPJS DAFTAR LANGSUNG KE RS)
    // ============================================================
    private void prosesTaskIdOnsite() {
        try {
            ps = koneksi.prepareStatement(
                    "SELECT reg_periksa.no_reg,reg_periksa.no_rawat,reg_periksa.tgl_registrasi,reg_periksa.kd_dokter,dokter.nm_dokter,reg_periksa.kd_poli,poliklinik.nm_poli,reg_periksa.stts_daftar,reg_periksa.no_rkm_medis,reg_periksa.kd_pj " +
                    "FROM reg_periksa INNER JOIN dokter ON reg_periksa.kd_dokter=dokter.kd_dokter INNER JOIN poliklinik ON reg_periksa.kd_poli=poliklinik.kd_poli WHERE reg_periksa.tgl_registrasi between '" + Tanggal1.getText() + "' and '" + Tanggal2.getText() + "' " +
                    "and reg_periksa.no_rawat not in (select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.tanggalperiksa between '" + Tanggal1.getText() + "' and '" + Tanggal2.getText() + "') " +
                    "and reg_periksa.kd_pj = '" + kodebpjs + "' " +
                    "order by concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg)");
            try {
                rs = ps.executeQuery();
                int countOnsite = 0;
                while (rs.next()) {
                    String noRawat = rs.getString("no_rawat");
                    String tanggalPeriksa = rs.getString("tgl_registrasi");
                    String kdPj = rs.getString("kd_pj");
                    String sttsDaftar = rs.getString("stts_daftar");

                    ps2 = koneksi.prepareStatement("select * from jadwal where jadwal.hari_kerja=? and jadwal.kd_dokter=? and jadwal.kd_poli=?");
                    try {
                        ps2.setString(1, hari);
                        ps2.setString(2, rs.getString("kd_dokter"));
                        ps2.setString(3, rs.getString("kd_poli"));
                        rs2 = ps2.executeQuery();
                        if (rs2.next()) {
                            kodedokter = Sequel.cariIsi("select maping_dokter_dpjpvclaim.kd_dokter_bpjs from maping_dokter_dpjpvclaim where maping_dokter_dpjpvclaim.kd_dokter='" + rs.getString("kd_dokter") + "'");
                            kodepoli = Sequel.cariIsi("select maping_poli_bpjs.kd_poli_bpjs from maping_poli_bpjs where maping_poli_bpjs.kd_poli_rs='" + rs.getString("kd_poli") + "'");
                            if ((!kodedokter.equals("")) && (!kodepoli.equals(""))) {
                                String pasienbaru = rs.getString("stts_daftar").replaceAll("Baru", "1").replaceAll("Lama", "0").replaceAll("-", "0");
                                String sisakuota = String.valueOf(rs2.getInt("kuota") - Integer.parseInt(rs.getString("no_reg")));
                                String jampraktek = rs2.getString("jam_mulai").substring(0, 5) + "-" + rs2.getString("jam_selesai").substring(0, 5);
                                String estimasi = Sequel.cariIsi("select DATE_ADD(concat('" + rs.getString("tgl_registrasi") + "',' ','" + rs2.getString("jam_mulai") + "'),INTERVAL " + (Integer.parseInt(rs.getString("no_reg")) * 5) + " MINUTE) ");

                                simpanKeReferensiOnsite(
                                    noRawat,
                                    rs.getString("no_rkm_medis"),
                                    "-",
                                    "-",
                                    "-",
                                    rs.getString("tgl_registrasi"),
                                    kodepoli,
                                    rs.getString("nm_poli"),
                                    pasienbaru,
                                    rs.getString("no_rkm_medis"),
                                    rs.getString("no_reg"),
                                    estimasi,
                                    sisakuota,
                                    rs2.getString("kuota"),
                                    sisakuota,
                                    rs2.getString("kuota"),
                                    kodedokter,
                                    rs.getString("nm_dokter"),
                                    jampraktek,
                                    "3",
                                    "-",
                                    kdPj
                                );

                                appendBlack("[ONSITE] Kirim Task untuk " + getNamaPasien(noRawat) + "\n");
                                processTaskForPatient(noRawat, noRawat, "BPJS Onsite", pasienbaru);
                                countOnsite++;
                            }
                        }
                    } catch (Exception ex) {
                        System.out.println("Notif : " + ex);
                    } finally {
                        if (rs2 != null) rs2.close();
                        if (ps2 != null) ps2.close();
                    }
                }
                if (countOnsite == 0) {
                    appendBlack("[ONSITE] Tidak ada pasien BPJS Onsite yang perlu diproses\n");
                } else {
                    appendBlack("[ONSITE] Total pasien BPJS Onsite diproses: " + countOnsite + "\n");
                }
            } catch (Exception ex) {
                System.out.println("Notif Ketersediaan : " + ex);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception ex) {
            System.out.println("Notif Ketersediaan : " + ex);
        }
    }

    // ============================================================
    // 4. PROSES NON JKN (PASIEN NON BPJS)
    // ============================================================
    private void prosesPasienNonJKN() {
        try {
            ps = koneksi.prepareStatement(
                    "SELECT reg_periksa.no_reg,reg_periksa.no_rawat,reg_periksa.tgl_registrasi,reg_periksa.kd_dokter,dokter.nm_dokter,reg_periksa.kd_poli,poliklinik.nm_poli,reg_periksa.stts_daftar,reg_periksa.no_rkm_medis,reg_periksa.kd_pj " +
                    "FROM reg_periksa INNER JOIN dokter ON reg_periksa.kd_dokter=dokter.kd_dokter INNER JOIN poliklinik ON reg_periksa.kd_poli=poliklinik.kd_poli WHERE reg_periksa.tgl_registrasi between '" + Tanggal1.getText() + "' and '" + Tanggal2.getText() + "' " +
                    "and reg_periksa.no_rawat not in (select referensi_mobilejkn_bpjs.no_rawat from referensi_mobilejkn_bpjs where referensi_mobilejkn_bpjs.tanggalperiksa between '" + Tanggal1.getText() + "' and '" + Tanggal2.getText() + "') " +
                    "and reg_periksa.kd_pj != '" + kodebpjs + "' " +
                    "order by concat(reg_periksa.tgl_registrasi,' ',reg_periksa.jam_reg)");
            try {
                rs = ps.executeQuery();
                int countNonJKN = 0;
                while (rs.next()) {
                    ps2 = koneksi.prepareStatement("select * from jadwal where jadwal.hari_kerja=? and jadwal.kd_dokter=? and jadwal.kd_poli=?");
                    try {
                        ps2.setString(1, hari);
                        ps2.setString(2, rs.getString("kd_dokter"));
                        ps2.setString(3, rs.getString("kd_poli"));
                        rs2 = ps2.executeQuery();
                        if (rs2.next()) {
                            kodedokter = Sequel.cariIsi("select maping_dokter_dpjpvclaim.kd_dokter_bpjs from maping_dokter_dpjpvclaim where maping_dokter_dpjpvclaim.kd_dokter='" + rs.getString("kd_dokter") + "'");
                            kodepoli = Sequel.cariIsi("select maping_poli_bpjs.kd_poli_bpjs from maping_poli_bpjs where maping_poli_bpjs.kd_poli_rs='" + rs.getString("kd_poli") + "'");
                            
                            if ((!kodedokter.equals("")) && (!kodepoli.equals(""))) {
                                try {
                                    String estimasi = Sequel.cariIsi("select DATE_ADD(concat('" + rs.getString("tgl_registrasi") + "',' ','" + rs2.getString("jam_mulai") + "'),INTERVAL " + (Integer.parseInt(rs.getString("no_reg")) * 5) + " MINUTE) ");
                                    parsedDate = dateFormat.parse(estimasi);

                                    String pasienbaru = rs.getString("stts_daftar").replaceAll("Baru", "1").replaceAll("Lama", "0").replaceAll("-", "0");
                                    String sisakuota = String.valueOf(rs2.getInt("kuota") - Integer.parseInt(rs.getString("no_reg")));
                                    String jampraktek = rs2.getString("jam_mulai").substring(0, 5) + "-" + rs2.getString("jam_selesai").substring(0, 5);
                                    String kdPj = rs.getString("kd_pj");

                                    simpanKeReferensiOnsite(
                                        rs.getString("no_rawat"),
                                        rs.getString("no_rkm_medis"),
                                        "-",
                                        "-",
                                        "-",
                                        rs.getString("tgl_registrasi"),
                                        kodepoli,
                                        rs.getString("nm_poli"),
                                        pasienbaru,
                                        rs.getString("no_rkm_medis"),
                                        rs.getString("no_reg"),
                                        estimasi,
                                        sisakuota,
                                        rs2.getString("kuota"),
                                        sisakuota,
                                        rs2.getString("kuota"),
                                        kodedokter,
                                        rs.getString("nm_dokter"),
                                        jampraktek,
                                        "3",
                                        "-",
                                        kdPj
                                    );
                                    
                                    countNonJKN++;
                                } catch (Exception ex) {
                                    System.out.println("Error simpan Non JKN: " + ex);
                                    appendError("[ERROR] simpan Non JKN: " + ex.getMessage() + "\n");
                                }
                            }
                        }
                    } catch (Exception ex) {
                        System.out.println("Notif : " + ex);
                    } finally {
                        if (rs2 != null) rs2.close();
                        if (ps2 != null) ps2.close();
                    }
                }
                appendBlack("[NONJKN] Total pasien NON JKN disimpan ke database: " + countNonJKN + "\n");
            } catch (Exception ex) {
                System.out.println("Notif Ketersediaan : " + ex);
            } finally {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
            }
        } catch (Exception ex) {
            System.out.println("Notif Ketersediaan : " + ex);
        }
    }

    // ============================================================
    // PROSES TASK UNTUK PASIEN (CORE LOGIC) - DENGAN URUTAN WAJIB
    // ============================================================
    private void processTaskForPatient(String noRawat, String kodebooking, String source, String pasienbaru) {
        try {
            String nama = getNamaPasien(noRawat);
            String sourceName = source.equals("JKN Mobile") ? "JKN Mobile" : "Onsite";
            boolean isBaru = pasienbaru.equals("1");

            if (source.equals("JKN Mobile")) {
                appendBlue("[PROSES] Memproses task untuk " + nama + " (Sumber: " + sourceName + ") - Kode Booking: " + kodebooking + "\n");
            } else {
                appendBlack("[PROSES] Memproses task untuk " + nama + " (Sumber: " + sourceName + ") - Kode Booking: " + kodebooking + "\n");
            }

            // ============================================================
            // STEP 1: AMBIL STATE AWAL
            // ============================================================
            List<String> existingTasks = getExistingTaskIds(noRawat);
            boolean task1Exists = existingTasks.contains("1");
            boolean task2Exists = existingTasks.contains("2");
            boolean task3Exists = existingTasks.contains("3");
            boolean task4Exists = existingTasks.contains("4");
            boolean task5Exists = existingTasks.contains("5");
            boolean task6Exists = existingTasks.contains("6");
            boolean task7Exists = existingTasks.contains("7");
            boolean hasResep = hasResep(noRawat);

            String formattedTasks = formatTaskList(existingTasks);
            String statusResep = formatStatus(hasResep);
            String statusBaru = formatStatus(isBaru);
            
            if (source.equals("JKN Mobile")) {
                appendBlue("[PROSES] Task saat ini: " + formattedTasks + ", Ada Resep: " + statusResep + ", Pasien Baru: " + statusBaru + "\n");
            } else {
                appendBlack("[PROSES] Task saat ini: " + formattedTasks + ", Ada Resep: " + statusResep + ", Pasien Baru: " + statusBaru + "\n");
            }

            // ============================================================
            // STEP 2: TASK 1 & 2 (HANYA PASIEN BARU) - WAJIB URUT
            // ============================================================
            if (isBaru) {
                // --- TASK 1 ---
                if (!task1Exists) {
                    String waktuKirim = getWaktuForTask12(noRawat, "1", source);
                    if (!waktuKirim.equals("")) {
                        kirimTaskKeBPJS(noRawat, "1", waktuKirim, kodebooking);
                        existingTasks = getExistingTaskIds(noRawat);
                        task1Exists = existingTasks.contains("1");
                    }
                    
                    if (!task1Exists) {
                        appendInfo("[INFO] Proses DITAHAN untuk " + nama + " - Task 1 belum siap\n");
                        return;
                    }
                }

                // --- TASK 2 ---
                if (!task2Exists && task1Exists) {
                    String waktuKirim = getWaktuForTask12(noRawat, "2", source);
                    if (!waktuKirim.equals("")) {
                        kirimTaskKeBPJS(noRawat, "2", waktuKirim, kodebooking);
                        existingTasks = getExistingTaskIds(noRawat);
                        task2Exists = existingTasks.contains("2");
                    }
                    
                    if (!task2Exists) {
                        appendInfo("[INFO] Proses DITAHAN untuk " + nama + " - Task 2 belum siap\n");
                        return;
                    }
                }
            } else {
                appendInfo("[INFO] Pasien LAMA, langsung mulai dari Task 3\n");
            }

            // ============================================================
            // STEP 3: TASK 3,4,5 - WAJIB URUT
            // ============================================================
            
            // --- TASK 3 ---
            if (!task3Exists) {
                String waktuKirim = getWaktuForTask(noRawat, "3", source);
                if (!waktuKirim.equals("")) {
                    kirimTaskKeBPJS(noRawat, "3", waktuKirim, kodebooking);
                    existingTasks = getExistingTaskIds(noRawat);
                    task3Exists = existingTasks.contains("3");
                }
                
                if (!task3Exists) {
                    appendInfo("[INFO] Proses DITAHAN untuk " + nama + " - Task 3 belum siap\n");
                    return;
                }
            }

            // --- TASK 4 ---
            if (!task4Exists && task3Exists) {
                String waktuKirim = getWaktuForTask(noRawat, "4", source);
                if (!waktuKirim.equals("")) {
                    kirimTaskKeBPJS(noRawat, "4", waktuKirim, kodebooking);
                    existingTasks = getExistingTaskIds(noRawat);
                    task4Exists = existingTasks.contains("4");
                }
                
                if (!task4Exists) {
                    appendInfo("[INFO] Proses DITAHAN untuk " + nama + " - Task 4 belum siap\n");
                    return;
                }
            }

            // --- TASK 5 ---
            if (!task5Exists && task4Exists) {
                String waktuKirim = getWaktuForTask(noRawat, "5", source);
                if (!waktuKirim.equals("")) {
                    kirimTaskKeBPJS(noRawat, "5", waktuKirim, kodebooking);
                    existingTasks = getExistingTaskIds(noRawat);
                    task5Exists = existingTasks.contains("5");
                }
                
                if (!task5Exists) {
                    appendInfo("[INFO] Proses DITAHAN untuk " + nama + " - Task 5 belum siap\n");
                    return;
                }
            }

            // ============================================================
            // STEP 4: CEK KELENGKAPAN TASK WAJIB
            // ============================================================
            existingTasks = getExistingTaskIds(noRawat);
            task1Exists = existingTasks.contains("1");
            task2Exists = existingTasks.contains("2");
            task3Exists = existingTasks.contains("3");
            task4Exists = existingTasks.contains("4");
            task5Exists = existingTasks.contains("5");
            task6Exists = existingTasks.contains("6");
            task7Exists = existingTasks.contains("7");

            boolean taskWajibLengkap = task3Exists && task4Exists && task5Exists;
            if (isBaru) {
                taskWajibLengkap = taskWajibLengkap && task1Exists && task2Exists;
            }

            String formattedTasksAfter = formatTaskList(existingTasks);
            if (source.equals("JKN Mobile")) {
                appendBlue("[PROSES] State setelah Task 3,4,5: " + formattedTasksAfter + " | Wajib Lengkap: " + formatStatus(taskWajibLengkap) + "\n");
            } else {
                appendBlack("[PROSES] State setelah Task 3,4,5: " + formattedTasksAfter + " | Wajib Lengkap: " + formatStatus(taskWajibLengkap) + "\n");
            }

            // ============================================================
            // STEP 5: TASK 6 & 7 - HANYA JIKA WAJIB LENGKAP DAN ADA RESEP
            // ============================================================
            if (!taskWajibLengkap) {
                appendInfo("[INFO] Task 6 & 7 DITAHAN untuk " + nama + " - Task wajib belum lengkap\n");
                return;
            }

            if (!hasResep) {
                appendInfo("[INFO] Tidak ada resep untuk " + nama + " - Task 6 & 7 tidak diperlukan\n");
                return;
            }

            // --- TASK 6 ---
            if (!task6Exists) {
                String waktuKirim = getWaktuForTask(noRawat, "6", source);
                if (!waktuKirim.equals("")) {
                    String noResep = getNoResep(noRawat);
                    if (!noResep.equals("")) {
                        kirimAddFarmasiKeBPJS(noRawat, kodebooking, noResep);
                    }
                    
                    kirimTaskKeBPJS(noRawat, "6", waktuKirim, kodebooking);
                    existingTasks = getExistingTaskIds(noRawat);
                    task6Exists = existingTasks.contains("6");
                }
                
                if (!task6Exists) {
                    appendInfo("[INFO] Proses DITAHAN untuk " + nama + " - Task 6 belum siap\n");
                    return;
                }
            }

            // --- TASK 7 ---
            if (!task7Exists && task6Exists) {
                String waktuKirim = getWaktuForTask(noRawat, "7", source);
                if (!waktuKirim.equals("")) {
                    kirimTaskKeBPJS(noRawat, "7", waktuKirim, kodebooking);
                    existingTasks = getExistingTaskIds(noRawat);
                    task7Exists = existingTasks.contains("7");
                }
                
                if (!task7Exists) {
                    appendInfo("[INFO] Proses DITAHAN untuk " + nama + " - Task 7 belum siap\n");
                    return;
                }
            }

            // ============================================================
            // STEP 6: SELESAI
            // ============================================================
            if (task6Exists && task7Exists) {
                appendInfo("[INFO] SEMUA TASK SELESAI untuk " + nama + " ✅\n");
            } else if (task6Exists && !task7Exists) {
                appendInfo("[INFO] Task 7 masih ditahan untuk " + nama + "\n");
            }

            updateStatistics(1, 0, 0);

        } catch (Exception e) {
            System.out.println("Error processTaskForPatient: " + e.getMessage());
            appendError("[ERROR] processTaskForPatient: " + e.getMessage() + "\n");
            updateStatistics(0, 0, 1);
        }
    }

    // ============================================================
    // FORMAT TASK LIST
    // ============================================================
    private String formatTaskList(List<String> tasks) {
        String[] urutan = {"1", "2", "3", "4", "5", "6", "7"};
        List<String> formatted = new ArrayList<>();
        for (String taskId : urutan) {
            if (tasks.contains(taskId)) {
                formatted.add(taskId);
            }
        }
        return formatted.toString();
    }

    // ============================================================
    // FORMAT STATUS
    // ============================================================
    private String formatStatus(boolean value) {
        return value ? "Ya" : "Tidak";
    }

    // ============================================================
    // KIRIM TASK KE BPJS
    // ============================================================
    private String kirimTaskKeBPJS(String noRawat, String taskId, String waktuKirim, String kodebooking) {
        int maxRetry = 3;
        int retryCount = 0;
        String currentWaktu = waktuKirim;
        boolean success = false;
        String nama = getNamaPasien(noRawat);
        String lastResponseCode = "";

        while (!success && retryCount < maxRetry) {
            try {
                String waktuSebelumnya = getWaktuTaskSebelumnya(noRawat, taskId);
                if (waktuSebelumnya != null && !waktuSebelumnya.isEmpty()) {
                    Date waktuBaru = dateFormat.parse(currentWaktu);
                    Date waktuLama = dateFormat.parse(waktuSebelumnya);
                    if (!waktuBaru.after(waktuLama)) {
                        appendWarn("[WARN] Task " + taskId + " (" + currentWaktu + ") <= sebelumnya (" + waktuSebelumnya + ") untuk " + nama + "\n");
                        appendWarn("[FIX] Auto-fix: tambah 2 menit dari waktu sebelumnya\n");
                        Calendar c = Calendar.getInstance();
                        c.setTime(waktuLama);
                        c.add(Calendar.MINUTE, 2);
                        currentWaktu = dateFormat.format(c.getTime());
                    }
                }

                appendBlue("[TASK] Kirim Task " + taskId + " (percobaan " + (retryCount + 1) + ") untuk " + nama + " (Kode Booking: " + kodebooking + ")\n");
                headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
                utc = String.valueOf(api.GetUTCdatetimeAsString());
                headers.add("x-timestamp", utc);
                headers.add("x-signature", api.getHmac(utc));
                headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());
                parsedDate = dateFormat.parse(currentWaktu);
                requestJson = "{"
                        + "\"kodebooking\": \"" + kodebooking + "\","
                        + "\"taskid\": \"" + taskId + "\","
                        + "\"waktu\": " + parsedDate.getTime() + ""
                        + "}";
                appendBlue("[TASK] JSON : " + requestJson + "\n");
                requestEntity = new HttpEntity(requestJson, headers);
                URL = link + "/antrean/updatewaktu";
                System.out.println("URL : " + URL);
                root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
                nameNode = root.path("metadata");
                String responseCode = nameNode.path("code").asText();
                String responseMessage = nameNode.path("message").asText();
                appendBlue("[TASK] Respon : " + responseCode + " " + responseMessage + "\n");
                lastResponseCode = responseCode;

                if (responseCode.equals("200")) {
                    Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3,
                            new String[]{noRawat, taskId, currentWaktu});
                    appendBlue("[TASK] Task " + taskId + " BERHASIL untuk " + nama + "\n");
                    catatResponTask(noRawat, taskId, responseCode, responseMessage);
                    updateStatistics(0, 1, 0);
                    success = true;
                } else if (responseCode.equals("208")) {
                    if (!getExistingTaskIds(noRawat).contains(taskId)) {
                        Sequel.menyimpantf2("referensi_mobilejkn_bpjs_taskid", "?,?,?", "task id", 3,
                                new String[]{noRawat, taskId, currentWaktu});
                    }
                    appendWarn("[TASK] Task " + taskId + " sudah ada di server BPJS, disinkronkan.\n");
                    catatResponTask(noRawat, taskId, responseCode, responseMessage);
                    success = true;
                } else {
                    catatResponTask(noRawat, taskId, responseCode, responseMessage);
                    updateStatistics(0, 0, 1);
                    retryCount++;
                    if (retryCount < maxRetry) {
                        appendBlue("[RETRY] Gagal, retry " + retryCount + " dalam 2 detik...\n");
                        Thread.sleep(2000);
                        Date d = dateFormat.parse(currentWaktu);
                        Calendar c = Calendar.getInstance();
                        c.setTime(d);
                        c.add(Calendar.MINUTE, 1);
                        currentWaktu = dateFormat.format(c.getTime());
                    }
                }
            } catch (Exception ex) {
                appendError("[ERROR] " + ex.getMessage() + "\n");
                System.out.println("Error kirimTaskKeBPJS: " + ex);
                retryCount++;
                updateStatistics(0, 0, 1);
            }
        }

        if (!success) {
            appendError("[FAIL] Task " + taskId + " GAGAL setelah " + maxRetry + " kali percobaan untuk " + nama + "\n");
            updateStatistics(0, 0, 1);
        }
        return lastResponseCode;
    }

    // ============================================================
    // KIRIM ADD FARMASI KE BPJS
    // ============================================================
    private void kirimAddFarmasiKeBPJS(String noRawat, String kodebooking, String noResep) {
        try {
            String jenisResep = getJenisResep(noResep);
            String nomorAntrean = StringUtils.right(noResep, 4);
            String nama = getNamaPasien(noRawat);

            appendBlack("\n[FARMASI] Menjalankan WS tambah antrian farmasi untuk " + nama + " (Kode Booking: " + kodebooking + ")\n");
            headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.add("x-cons-id", koneksiDB.CONSIDAPIMOBILEJKN());
            utc = String.valueOf(api.GetUTCdatetimeAsString());
            headers.add("x-timestamp", utc);
            headers.add("x-signature", api.getHmac(utc));
            headers.add("user_key", koneksiDB.USERKEYAPIMOBILEJKN());

            requestJson = "{"
                    + "\"kodebooking\": \"" + kodebooking + "\","
                    + "\"jenisresep\": \"" + jenisResep + "\","
                    + "\"nomorantrean\": \"" + nomorAntrean + "\","
                    + "\"keterangan\": \"Resep dibuat secara elektronik di poli\""
                    + "}";

            appendBlack("[FARMASI] JSON : " + requestJson + "\n");
            requestEntity = new HttpEntity(requestJson, headers);
            URL = link + "/antrean/farmasi/add";
            System.out.println("URL Farmasi : " + URL);
            root = mapper.readTree(api.getRest().exchange(URL, HttpMethod.POST, requestEntity, String.class).getBody());
            nameNode = root.path("metadata");
            appendBlack("[FARMASI] Respon : " + nameNode.path("code").asText() + " " + nameNode.path("message").asText() + "\n");

        } catch (Exception ex) {
            System.out.println("Error kirimAddFarmasiKeBPJS: " + ex.getMessage());
            appendError("[FARMASI] Error: " + ex.getMessage() + "\n");
        }
    }

    // ============================================================
    // CATAT RESPON TASK
    // ============================================================
    private void catatResponTask(String noRawat, String taskId, String code, String message) {
        PreparedStatement psInsert = null;
        try {
            String kolomTask = "";
            switch (taskId) {
                case "1": kolomTask = "taskid1"; break;
                case "2": kolomTask = "taskid2"; break;
                case "3": kolomTask = "taskid3"; break;
                case "4": kolomTask = "taskid4"; break;
                case "5": kolomTask = "taskid5"; break;
                case "6": kolomTask = "taskid6"; break;
                case "7": kolomTask = "taskid7"; break;
                default: 
                    appendBlack("[INFO] Task " + taskId + " tidak dicatat ke database (hanya task 1-7)\n");
                    return;
            }
            
            if (code.equals("200") || code.equals("208")) {
                String cekExist = Sequel.cariIsi(
                    "SELECT no_rawat FROM referensi_mobilejkn_bpjs_taskid_status200 WHERE no_rawat = '" + noRawat + "'"
                );
                
                if (cekExist.equals("")) {
                    String sql = "INSERT INTO referensi_mobilejkn_bpjs_taskid_status200 (no_rawat) VALUES ('" + noRawat + "')";
                    psInsert = koneksi.prepareStatement(sql);
                    psInsert.executeUpdate();
                }
                
                String updateSql = "UPDATE referensi_mobilejkn_bpjs_taskid_status200 SET " + kolomTask + " = NOW() WHERE no_rawat = '" + noRawat + "'";
                psInsert = koneksi.prepareStatement(updateSql);
                psInsert.executeUpdate();
                
                appendBlue("[DB] Task " + taskId + " berhasil dicatat ke tabel status200 (code: " + code + ")\n");
                
            } else {
                String sql = "INSERT INTO referensi_mobilejkn_bpjs_taskid_status201 (no_rawat, message, code) VALUES ('" + noRawat + "', '" + "Task " + taskId + ": " + message + "', '" + code + "') "
                           + "ON DUPLICATE KEY UPDATE message = VALUES(message), code = VALUES(code)";
                psInsert = koneksi.prepareStatement(sql);
                psInsert.executeUpdate();
                
                appendWarn("[DB] Task " + taskId + " gagal dicatat ke tabel status201 (code: " + code + ")\n");
            }
        } catch (Exception e) {
            System.out.println("Error catatResponTask: " + e.getMessage());
            appendError("[ERROR] catatResponTask: " + e.getMessage() + "\n");
        } finally {
            try { if (psInsert != null) psInsert.close(); } catch (Exception e) {}
        }
    }

    // ============================================================
    // GETTER METHODS
    // ============================================================
    private String getNamaPasien(String noRawat) {
        try {
            String nama = Sequel.cariIsi(
                "SELECT nm_pasien FROM reg_periksa INNER JOIN pasien ON reg_periksa.no_rkm_medis = pasien.no_rkm_medis WHERE reg_periksa.no_rawat = '" + noRawat + "'"
            );
            if (nama != null && !nama.equals("")) {
                return nama;
            }
            return noRawat;
        } catch (Exception e) {
            System.out.println("Error getNamaPasien: " + e.getMessage());
            return noRawat;
        }
    }

    private String getNamaPoli(String kdPoli) {
        try {
            if (kdPoli == null || kdPoli.equals("")) {
                return "Poli tidak dikenal";
            }
            String nama = Sequel.cariIsi("SELECT nm_poli FROM poliklinik WHERE kd_poli = '" + kdPoli + "'");
            if (nama != null && !nama.equals("")) {
                return nama;
            }
            return "Poli " + kdPoli;
        } catch (Exception e) {
            System.out.println("Error getNamaPoli: " + e.getMessage());
            return "Poli " + kdPoli;
        }
    }

    private String getJenisResep(String noResep) {
        int countRacikan = Sequel.cariInteger("select count(resep_dokter_racikan.no_resep) from resep_dokter_racikan where resep_dokter_racikan.no_resep='" + noResep + "'");
        return countRacikan > 0 ? "Racikan" : "Non Racikan";
    }

    private List<String> getExistingTaskIds(String noRawat) {
        List<String> tasks = new ArrayList<>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = koneksi.prepareStatement(
                    "SELECT taskid FROM referensi_mobilejkn_bpjs_taskid WHERE no_rawat = ?"
            );
            ps.setString(1, noRawat);
            rs = ps.executeQuery();
            while (rs.next()) {
                tasks.add(rs.getString("taskid"));
            }
        } catch (Exception e) {
            System.out.println("Error getExistingTaskIds: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            } catch (Exception e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
        return tasks;
    }

    private String getWaktuTaskSebelumnya(String noRawat, String taskId) {
        String waktu = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            String[] urutan = {"1", "2", "3", "4", "5", "6", "7"};
            int indexSekarang = -1;
            for (int i = 0; i < urutan.length; i++) {
                if (urutan[i].equals(taskId)) {
                    indexSekarang = i;
                    break;
                }
            }
            if (indexSekarang <= 0) {
                return null;
            }

            String taskSebelumnya = urutan[indexSekarang - 1];
            ps = koneksi.prepareStatement(
                    "SELECT waktu FROM referensi_mobilejkn_bpjs_taskid WHERE no_rawat = ? AND taskid = ?"
            );
            ps.setString(1, noRawat);
            ps.setString(2, taskSebelumnya);
            rs = ps.executeQuery();
            if (rs.next()) {
                waktu = rs.getString("waktu");
            }
        } catch (Exception e) {
            System.out.println("Error getWaktuTaskSebelumnya: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
                if (ps != null) {
                    ps.close();
                }
            } catch (Exception e) {
                System.out.println("Error closing resources: " + e.getMessage());
            }
        }
        return waktu;
    }

    private boolean hasResep(String noRawat) {
        String cekResep = Sequel.cariIsi("select resep_obat.no_resep from resep_obat where resep_obat.no_rawat=?", noRawat);
        return !cekResep.equals("");
    }

    private String getNoResep(String noRawat) {
        return Sequel.cariIsi("select resep_obat.no_resep from resep_obat where resep_obat.no_rawat=?", noRawat);
    }

    // ============================================================
    // SIMPAN KE REFERENSI ONSITE
    // ============================================================
    private void simpanKeReferensiOnsite(String noRawat, String noRkmMedis, String nomorkartu, String nik,
            String nohp, String tglRegistrasi, String kodepoli, String namapoli, String pasienbaru,
            String norm, String noReg, String estimasi, String sisakuotaJKN, String kuotaJKN,
            String sisakuotaNonJKN, String kuotaNonJKN, String kodedokter, String namadokter,
            String jampraktek, String jeniskunjungan, String nomorreferensi, String kdPj) {
        
        PreparedStatement psInsert = null;
        String userName = getUserName();
        String ipAddress = getIpAddress();
        
        try {
            String sql = "INSERT INTO referensi_nonjkn_onsite "
                    + "(nobooking, no_rawat, nomorkartu, nik, nohp, kodepoli, namapoli, "
                    + "pasienbaru, norm, tanggalperiksa, kodedokter, namadokter, jampraktek, "
                    + "jeniskunjungan, nomorreferensi, nomorantrean, angkaantrean, "
                    + "estimasidilayani, sisakuotajkn, kuotajkn, sisakuotanonjkn, kuotanonjkn, "
                    + "kd_pj, action_type, changed_by, ip_address, version, is_active) "
                    + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?, "
                    + "'INSERT', ?, ?, 1, 1) "
                    + "ON DUPLICATE KEY UPDATE "
                    + "nomorkartu = VALUES(nomorkartu), "
                    + "nik = VALUES(nik), "
                    + "nohp = VALUES(nohp), "
                    + "kodepoli = VALUES(kodepoli), "
                    + "namapoli = VALUES(namapoli), "
                    + "pasienbaru = VALUES(pasienbaru), "
                    + "norm = VALUES(norm), "
                    + "tanggalperiksa = VALUES(tanggalperiksa), "
                    + "kodedokter = VALUES(kodedokter), "
                    + "namadokter = VALUES(namadokter), "
                    + "jampraktek = VALUES(jampraktek), "
                    + "jeniskunjungan = VALUES(jeniskunjungan), "
                    + "nomorreferensi = VALUES(nomorreferensi), "
                    + "nomorantrean = VALUES(nomorantrean), "
                    + "angkaantrean = VALUES(angkaantrean), "
                    + "estimasidilayani = VALUES(estimasidilayani), "
                    + "sisakuotajkn = VALUES(sisakuotajkn), "
                    + "kuotajkn = VALUES(kuotajkn), "
                    + "sisakuotanonjkn = VALUES(sisakuotanonjkn), "
                    + "kuotanonjkn = VALUES(kuotanonjkn), "
                    + "kd_pj = VALUES(kd_pj), "
                    + "action_type = 'UPDATE', "
                    + "changed_by = VALUES(changed_by), "
                    + "ip_address = VALUES(ip_address), "
                    + "changed_at = NOW(), "
                    + "version = version + 1, "
                    + "is_active = 1";

            psInsert = koneksi.prepareStatement(sql);
            psInsert.setString(1, noRawat);
            psInsert.setString(2, noRawat);
            psInsert.setString(3, nomorkartu);
            psInsert.setString(4, nik);
            psInsert.setString(5, nohp);
            psInsert.setString(6, kodepoli);
            psInsert.setString(7, namapoli);
            psInsert.setString(8, pasienbaru);
            psInsert.setString(9, norm);
            psInsert.setString(10, tglRegistrasi);
            psInsert.setString(11, kodedokter);
            psInsert.setString(12, namadokter);
            psInsert.setString(13, jampraktek);
            psInsert.setString(14, jeniskunjungan);
            psInsert.setString(15, nomorreferensi);
            psInsert.setString(16, noReg);
            psInsert.setString(17, noReg);
            psInsert.setString(18, estimasi);
            psInsert.setString(19, sisakuotaJKN);
            psInsert.setString(20, kuotaJKN);
            psInsert.setString(21, sisakuotaNonJKN);
            psInsert.setString(22, kuotaNonJKN);
            psInsert.setString(23, kdPj);
            psInsert.setString(24, userName);
            psInsert.setString(25, ipAddress);

            int rowsAffected = psInsert.executeUpdate();
            
            if (rowsAffected == 1) {
                appendBlack("[AUDIT] " + userName + " INSERT data untuk " + getNamaPasien(noRawat) + " (Jenis Bayar: " + kdPj + ", IP: " + ipAddress + ")\n");
            } else {
                appendBlack("[AUDIT] " + userName + " UPDATE data untuk " + getNamaPasien(noRawat) + " (Jenis Bayar: " + kdPj + ", IP: " + ipAddress + ")\n");
                
                String oldKdPj = Sequel.cariIsi("SELECT kd_pj FROM referensi_nonjkn_onsite WHERE no_rawat = '" + noRawat + "' ORDER BY version DESC LIMIT 1");
                if (!oldKdPj.equals(kdPj)) {
                    appendWarn("[PERUBAHAN] " + userName + " mengubah JENIS BAYAR dari '" + oldKdPj + "' menjadi '" + kdPj + "' untuk " + getNamaPasien(noRawat) + "\n");
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error simpanKeReferensiOnsite: " + e.getMessage());
            appendError("[ERROR] simpanKeReferensiOnsite: " + e.getMessage() + "\n");
        } finally {
            try { if (psInsert != null) psInsert.close(); } catch (Exception e) {}
        }
    }

    // ============================================================
    // GET USER NAME & IP ADDRESS
    // ============================================================
    private String getUserName() {
        try {
            String petugas = Sequel.cariIsi("SELECT nama FROM petugas WHERE status = '1' LIMIT 1");
            if (petugas != null && !petugas.equals("")) {
                return petugas;
            }
            String user = Sequel.cariIsi("SELECT id_user FROM user LIMIT 1");
            if (user != null && !user.equals("")) {
                return user;
            }
            return "system";
        } catch (Exception e) {
            System.out.println("Error getUserName: " + e.getMessage());
            return "system";
        }
    }

    private String getIpAddress() {
        try {
            java.net.InetAddress localHost = java.net.InetAddress.getLocalHost();
            return localHost.getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    // ============================================================
    // isPoliBolehProses
    // ============================================================
    private boolean isPoliBolehProses(String kdPoli, String tanggalPeriksa) {
        try {
            if (kdPoli == null || kdPoli.equals("")) {
                return false;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date tglPeriksa = sdf.parse(tanggalPeriksa);
            Calendar calPeriksa = Calendar.getInstance();
            calPeriksa.setTime(tglPeriksa);
            int hariPeriksa = calPeriksa.get(Calendar.DAY_OF_WEEK);

            String namaHari = "";
            switch (hariPeriksa) {
                case 1: namaHari = "AKHAD"; break;
                case 2: namaHari = "SENIN"; break;
                case 3: namaHari = "SELASA"; break;
                case 4: namaHari = "RABU"; break;
                case 5: namaHari = "KAMIS"; break;
                case 6: namaHari = "JUMAT"; break;
                case 7: namaHari = "SABTU"; break;
                default: return false;
            }

            String countHari = Sequel.cariIsi(
                "SELECT COUNT(*) FROM jadwal WHERE kd_poli = '" + kdPoli + "' AND hari_kerja = '" + namaHari + "'"
            );
            if (countHari.equals("0")) {
                return false;
            }

            String today = tanggalFormat.format(new Date());
            if (!tanggalPeriksa.equals(today)) {
                return false;
            }

            Calendar now = Calendar.getInstance();
            int jamSekarang = now.get(Calendar.HOUR_OF_DAY);
            int menitSekarang = now.get(Calendar.MINUTE);
            String waktuSekarang = String.format("%02d", jamSekarang) + ":" + String.format("%02d", menitSekarang) + ":00";

            String jamMulai = Sequel.cariIsi(
                "SELECT jam_mulai FROM jadwal WHERE kd_poli = '" + kdPoli + "' AND hari_kerja = '" + namaHari + "' LIMIT 1"
            );
            if (jamMulai == null || jamMulai.equals("")) {
                return false;
            }

            String cekSebelum = Sequel.cariIsi(
                "SELECT COUNT(*) FROM jadwal "
                + "WHERE kd_poli = '" + kdPoli + "' "
                + "AND hari_kerja = '" + namaHari + "' "
                + "AND '" + waktuSekarang + "' < jam_mulai"
            );
            if (!cekSebelum.equals("0")) {
                return false;
            }

            return true;

        } catch (Exception e) {
            System.out.println("Error isPoliBolehProses: " + e.getMessage());
            return false;
        }
    }

    // ============================================================
    // getStatusPoli
    // ============================================================
    private String getStatusPoli(String kdPoli) {
        try {
            if (kdPoli == null || kdPoli.equals("")) {
                return "Poli tidak dikenal";
            }

            Calendar now = Calendar.getInstance();
            int hari = now.get(Calendar.DAY_OF_WEEK);
            int jamSekarang = now.get(Calendar.HOUR_OF_DAY);
            int menitSekarang = now.get(Calendar.MINUTE);

            String namaHari = "";
            switch (hari) {
                case 1: namaHari = "AKHAD"; break;
                case 2: namaHari = "SENIN"; break;
                case 3: namaHari = "SELASA"; break;
                case 4: namaHari = "RABU"; break;
                case 5: namaHari = "KAMIS"; break;
                case 6: namaHari = "JUMAT"; break;
                case 7: namaHari = "SABTU"; break;
            }

            String waktuSekarang = String.format("%02d", jamSekarang) + ":" + String.format("%02d", menitSekarang) + ":00";

            String countHari = Sequel.cariIsi(
                    "SELECT COUNT(*) FROM jadwal WHERE kd_poli = '" + kdPoli + "' AND hari_kerja = '" + namaHari + "'"
            );

            if (countHari.equals("0")) {
                return "libur hari " + namaHari;
            }

            String jamMulai = Sequel.cariIsi(
                    "SELECT jam_mulai FROM jadwal WHERE kd_poli = '" + kdPoli + "' AND hari_kerja = '" + namaHari + "' LIMIT 1"
            );
            String jamSelesai = Sequel.cariIsi(
                    "SELECT jam_selesai FROM jadwal WHERE kd_poli = '" + kdPoli + "' AND hari_kerja = '" + namaHari + "' LIMIT 1"
            );

            if (jamMulai == null || jamMulai.equals("") || jamSelesai == null || jamSelesai.equals("")) {
                return "tidak ada jadwal";
            }

            String cekSebelum = Sequel.cariIsi(
                    "SELECT COUNT(*) FROM jadwal "
                    + "WHERE kd_poli = '" + kdPoli + "' "
                    + "AND hari_kerja = '" + namaHari + "' "
                    + "AND '" + waktuSekarang + "' < jam_mulai"
            );

            if (!cekSebelum.equals("0")) {
                return "belum buka (jadwal " + jamMulai.substring(0, 5) + "-" + jamSelesai.substring(0, 5) + ")";
            }

            String cekWaktu = Sequel.cariIsi(
                    "SELECT COUNT(*) FROM jadwal "
                    + "WHERE kd_poli = '" + kdPoli + "' "
                    + "AND hari_kerja = '" + namaHari + "' "
                    + "AND '" + waktuSekarang + "' BETWEEN jam_mulai AND jam_selesai"
            );

            if (cekWaktu.equals("0")) {
                return "sudah tutup (jadwal " + jamMulai.substring(0, 5) + "-" + jamSelesai.substring(0, 5) + ")";
            }

            return "buka";

        } catch (Exception e) {
            System.out.println("Error getStatusPoli: " + e.getMessage());
            return "error cek jadwal";
        }
    }

    // ============================================================
    // getDaftarPoliBuka
    // ============================================================
    private List<String> getDaftarPoliBuka() {
        List<String> daftarPoli = new ArrayList<>();
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            Calendar now = Calendar.getInstance();
            int hari = now.get(Calendar.DAY_OF_WEEK);
            int jamSekarang = now.get(Calendar.HOUR_OF_DAY);
            int menitSekarang = now.get(Calendar.MINUTE);

            String namaHari = "";
            switch (hari) {
                case 1: namaHari = "AKHAD"; break;
                case 2: namaHari = "SENIN"; break;
                case 3: namaHari = "SELASA"; break;
                case 4: namaHari = "RABU"; break;
                case 5: namaHari = "KAMIS"; break;
                case 6: namaHari = "JUMAT"; break;
                case 7: namaHari = "SABTU"; break;
            }

            String waktuSekarang = String.format("%02d", jamSekarang) + ":" + String.format("%02d", menitSekarang) + ":00";

            ps = koneksi.prepareStatement(
                    "SELECT DISTINCT kd_poli FROM jadwal "
                    + "WHERE hari_kerja = ? "
                    + "AND ? BETWEEN jam_mulai AND jam_selesai"
            );
            ps.setString(1, namaHari);
            ps.setString(2, waktuSekarang);
            rs = ps.executeQuery();

            while (rs.next()) {
                String kdPoli = rs.getString("kd_poli");
                String namaPoli = getNamaPoli(kdPoli);
                daftarPoli.add(namaPoli + " (" + kdPoli + ")");
            }

        } catch (Exception e) {
            System.out.println("Error getDaftarPoliBuka: " + e.getMessage());
        } finally {
            try {
                if (rs != null) {
                    rs.close();
                }
            } catch (Exception e) {
            }
            try {
                if (ps != null) {
                    ps.close();
                }
            } catch (Exception e) {
            }
        }
        return daftarPoli;
    }

    // ============================================================
    // MAIN LOOP - TIMER 5 MENIT
    // ============================================================
    private void jam() {
        ActionListener taskPerformer = new ActionListener() {
            private int nilai_jam;
            private int nilai_menit;
            private int nilai_detik;
            private int lastMinute = -1;

            public void actionPerformed(ActionEvent e) {
                nol_jam = "";
                nol_menit = "";
                nol_detik = "";
                Date now = Calendar.getInstance().getTime();
                nilai_jam = now.getHours();
                nilai_menit = now.getMinutes();
                nilai_detik = now.getSeconds();
                if (nilai_jam <= 9) {
                    nol_jam = "0";
                }
                if (nilai_menit <= 9) {
                    nol_menit = "0";
                }
                if (nilai_detik <= 9) {
                    nol_detik = "0";
                }
                jam = nol_jam + Integer.toString(nilai_jam);
                menit = nol_menit + Integer.toString(nilai_menit);
                detik = nol_detik + Integer.toString(nilai_detik);

                if (jam.equals("01") && menit.equals("01") && detik.equals("01")) {
                    try {
                        textPane.setText("");
                        totalProcessed = 0;
                        totalSuccess = 0;
                        totalFailed = 0;
                        lblTotalProcessed.setText("0");
                        lblTotalSuccess.setText("0");
                        lblTotalFailed.setText("0");
                    } catch (Exception ex) {
                    }
                    date = new Date();
                    Tanggal1.setText(tanggalFormat.format(date));
                    Tanggal2.setText(tanggalFormat.format(date));
                }

                if (detik.equals("01") && ((nilai_menit % 5) == 0) && nilai_menit != lastMinute) {
                    lastMinute = nilai_menit;

                    day = cal.get(Calendar.DAY_OF_WEEK);
                    switch (day) {
                        case 1: hari = "AKHAD"; break;
                        case 2: hari = "SENIN"; break;
                        case 3: hari = "SELASA"; break;
                        case 4: hari = "RABU"; break;
                        case 5: hari = "KAMIS"; break;
                        case 6: hari = "JUMAT"; break;
                        case 7: hari = "SABTU"; break;
                        default: break;
                    }

                    try {
                        koneksi = koneksiDB.condb();
                        runMainProcess();
                    } catch (Exception ez) {
                        System.out.println("Notif : " + ez);
                        lblStatus.setText("Error");
                        lblStatus.setForeground(new Color(200, 0, 0));
                        appendError("[ERROR] " + ez.getMessage() + "\n");
                    }
                }
            }
        };
        new Timer(1000, taskPerformer).start();
    }

    // ============================================================
    // SETUP TEXT PANE & WATERMARK
    // ============================================================
    private void setupTextPane() {
        textPane = new JTextPane();
        textPane.setEditable(false);
        textPane.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textPane.setForeground(new Color(0, 102, 204));
        textPane.setBackground(new Color(0, 0, 0, 0));
        textPane.setOpaque(false);
        
        jScrollPane1.setViewportView(textPane);
        TeksArea.setVisible(false);
        
        doc = textPane.getStyledDocument();
    }

    private void appendText(String text, Color color) {
        try {
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            if (color != null) {
                StyleConstants.setForeground(attrs, color);
            }
            doc.insertString(doc.getLength(), text, attrs);
            textPane.setCaretPosition(doc.getLength());
        } catch (Exception e) {
            System.out.println("Error appendText: " + e.getMessage());
        }
    }

    private void appendBlue(String text) { appendText(text, new Color(0, 0, 255)); }
    private void appendBlack(String text) { appendText(text, Color.BLACK); }
    private void appendInfo(String text) { appendText(text, new Color(0, 128, 0)); }
    private void appendError(String text) { appendText(text, Color.RED); }
    private void appendWarn(String text) { appendText(text, new Color(255, 165, 0)); }

    private void setupWatermarkBackground() {
        JPanel bgPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (watermarkImage != null) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    int w = getWidth();
                    int h = getHeight();
                    int imgW = watermarkImage.getWidth();
                    int imgH = watermarkImage.getHeight();
                    if (imgW > 0 && imgH > 0) {
                        double scale = Math.min((w * 0.5) / imgW, (h * 0.5) / imgH);
                        int newW = (int) (imgW * scale);
                        int newH = (int) (imgH * scale);
                        int x = (w - newW) / 2;
                        int y = (h - newH) / 2;
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.05f));
                        g2d.drawImage(watermarkImage, x, y, newW, newH, this);
                    }
                    g2d.dispose();
                }
            }
        };
        bgPanel.setLayout(new BorderLayout());

        jScrollPane1.setOpaque(false);
        jScrollPane1.getViewport().setOpaque(false);

        bgPanel.add(jScrollPane1, BorderLayout.CENTER);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(panelStatus, BorderLayout.NORTH);
        getContentPane().add(bgPanel, BorderLayout.CENTER);
        getContentPane().add(jPanel1, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private void loadWatermark() {
        try {
            URL imageUrl = getClass().getResource("/picture/bmmc.png");
            if (imageUrl != null) {
                watermarkImage = ImageIO.read(imageUrl);
            }
        } catch (IOException e) {
            System.out.println("Error loading watermark: " + e.getMessage());
        }
    }

    private void jButton1ActionPerformed(ActionEvent evt) {
        System.exit(0);
    }
}