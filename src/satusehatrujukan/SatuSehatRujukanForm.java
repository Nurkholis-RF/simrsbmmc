/*
 * Modul dikembangkan Oleh m.Nurkholis
 */

package satusehatrujukan;

import bridging.SatuSehatCekNIK;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import org.springframework.web.client.HttpStatusCodeException;

public class SatuSehatRujukanForm extends JDialog {
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"No Rawat","Pasien","Diagnosis","Encounter ID","Patient IHS",
            "Pra-Task ID","Pra-response ID","Kandidat Task ID","Rekomendasi Task ID",
            "Persetujuan Task ID","CarePlan ID","ServiceRequest ID","No. PCare",
            "No. Kartu","IHS Tujuan","IHS Asuransi","Status","Condition ID",
            "No. Rujukan Nasional"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final SatuSehatRujukan api = new SatuSehatRujukan();
    private final ObjectMapper mapper = new ObjectMapper();
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private final widget.ComboBox cmbJenis = new widget.ComboBox();
    private final widget.ComboBox cmbTahap = new widget.ComboBox();
    private final widget.Table table = new widget.Table();
    private final widget.TextBox txtTaskPra = new widget.TextBox();
    private final widget.TextBox txtPraResponseId = new widget.TextBox();
    private final widget.TextBox txtRecommendationId = new widget.TextBox();
    private final widget.TextBox txtTujuanIhs = new widget.TextBox();
    private final widget.ComboBox cmbTujuanIhs = new widget.ComboBox();
    private final widget.TextBox txtInsuranceOrgIhs = new widget.TextBox();
    private final widget.TextBox txtNomorPcare = new widget.TextBox();
    private final widget.TextBox txtNomorKartu = new widget.TextBox();
    private final widget.TextBox txtGroupCode = new widget.TextBox();
    private final widget.TextBox txtGroupDisplay = new widget.TextBox();
    private final widget.ComboBox cmbGroup = new widget.ComboBox();
    private final widget.TextBox txtConditionId = new widget.TextBox();
    private final widget.TextBox txtServiceCode = new widget.TextBox();
    private final widget.TextBox txtServiceDisplay = new widget.TextBox();
    private final widget.ComboBox cmbService = new widget.ComboBox();
    private final widget.TextBox txtTransportCode = new widget.TextBox();
    private final widget.TextBox txtTransportDisplay = new widget.TextBox();
    private final widget.ComboBox cmbTransport = new widget.ComboBox();
    private final widget.TextBox txtAmbulanceNumber = new widget.TextBox();
    private final widget.TextBox txtPerformerTypeCode = new widget.TextBox();
    private final widget.TextBox txtPerformerTypeDisplay = new widget.TextBox();
    private final widget.ComboBox cmbPerformerType = new widget.ComboBox();
    private final JTextArea txtCriteriaResponse = new JTextArea(5, 50);
    private final JTextArea txtAreaResponse = new JTextArea(5, 50);
    private final JTextArea txtTaskPreview = new JTextArea(5, 50);
    private final JLabel lblCriteriaResponse =
        new JLabel("QuestionnaireResponse kriteria rujukan (JSON)");
    private final JLabel lblAreaResponse =
        new JLabel("QuestionnaireResponse area (JSON)");
    private final JLabel lblTaskPreview =
        new JLabel("Task respons/rekomendasi (hasil GET)");
    private final widget.Label lblStatus = new widget.Label();
    private final widget.Button btnKirim = new widget.Button();
    private final widget.Button btnKirimEncounter = new widget.Button();
    private final widget.Button btnSimpan = new widget.Button();
    private final widget.panelisi atas = new widget.panelisi();
    private final JPanel daftar = new JPanel(new BorderLayout());
    private final widget.InternalFrame internalFrame = new widget.InternalFrame();
    private final widget.InternalFrame rujukanPanel = new widget.InternalFrame();
    private final widget.panelisi isian = new widget.panelisi();
    private final widget.panelisi bawah = new widget.panelisi();
    private final JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 9));
    private final widget.ScrollPane tableScroll = new widget.ScrollPane();
    private final widget.Label lblJenis = new widget.Label();
    private final widget.Label lblTahap = new widget.Label();
    private final widget.Label lblTaskPra = new widget.Label();
    private final widget.Label lblPraResponseId = new widget.Label();
    private final widget.Label lblRecommendationId = new widget.Label();
    private final widget.Label lblTujuanIhs = new widget.Label();
    private final widget.Label lblInsuranceOrgIhs = new widget.Label();
    private final widget.Label lblNomorPcare = new widget.Label();
    private final widget.Label lblNomorKartu = new widget.Label();
    private final widget.Label lblGroupCode = new widget.Label();
    private final widget.Label lblGroupDisplay = new widget.Label();
    private final widget.Label lblConditionId = new widget.Label();
    private final widget.Label lblServiceCode = new widget.Label();
    private final widget.Label lblServiceDisplay = new widget.Label();
    private final widget.Label lblTransportCode = new widget.Label();
    private final widget.Label lblTransportDisplay = new widget.Label();
    private final widget.Label lblAmbulanceNumber = new widget.Label();
    private final widget.Label lblPerformerTypeCode = new widget.Label();
    private final widget.Label lblPerformerTypeDisplay = new widget.Label();
    private final widget.Button btnRefresh = new widget.Button();
    private final widget.Button btnMuatTask = new widget.Button();
    private final widget.Button btnKeluar = new widget.Button();
    private final JTabbedPane tabData = new JTabbedPane();
    private final JPanel questionnairePanel = new JPanel(new GridBagLayout());

    private static final class RujukanTerminologi {
        final String system;
        final String code;
        final String display;

        RujukanTerminologi(String system, String code, String display) {
            this.system = system;
            this.code = code;
            this.display = display;
        }

        @Override public String toString() {
            return code.isEmpty() ? "-- Pilih --" : display + " (" + code + ")";
        }
    }

    private static final class FasyankesOption {
        final String ihs;
        final String display;
        final String details;

        FasyankesOption(String ihs, String display, String details) {
            this.ihs = ihs;
            this.display = display;
            this.details = details;
        }

        @Override public String toString() {
            return ihs.isEmpty() ? "-- Pilih kandidat SATUSEHAT --"
                : display + " (" + ihs + ")"
                    + (details.isEmpty() ? "" : " — " + details);
        }
    }
    // End of variables declaration//GEN-END:variables

    public SatuSehatRujukanForm(Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setSize(1260, 840);
        setLocationRelativeTo(parent);
    }

    public void setJenis(String jenis) {
        String jenisDipilih = jenis == null ? "rawat_jalan" : jenis;
        if (!jenisDipilih.equals(cmbJenis.getSelectedItem())) {
            cmbJenis.setSelectedItem(jenisDipilih);
        } else {
            tampil();
        }
    }

    public void setNoRawat(String noRawat) {
        tampil(noRawat);
    }

    /** This method is called from within the constructor to initialize the form. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        cmbJenis.setModel(new javax.swing.DefaultComboBoxModel(
            new String[]{"rawat_jalan", "rawat_inap", "rawat_darurat"}));
        lblJenis.setText("Jenis rujukan");
        lblTahap.setText("Tahap");
        lblTaskPra.setText("Task pra-permintaan");
        lblPraResponseId.setText("Task respons pra-permintaan");
        lblRecommendationId.setText("Task rekomendasi");
        lblTujuanIhs.setText("IHS fasyankes tujuan");
        lblInsuranceOrgIhs.setText("IHS organisasi asuransi");
        lblNomorPcare.setText("No. rujukan PCare");
        lblNomorKartu.setText("No. kartu asuransi");
        lblGroupCode.setText("Kode kelompok layanan");
        lblGroupDisplay.setText("Kelompok layanan");
        lblConditionId.setText("Condition ID diagnosis");
        lblServiceCode.setText("Kode layanan");
        lblServiceDisplay.setText("Jenis pelayanan yang diminta");
        lblTransportCode.setText("Kode transportasi");
        lblTransportDisplay.setText("Transportasi");
        lblAmbulanceNumber.setText("Nomor registrasi ambulans");
        lblPerformerTypeCode.setText("Kode tenaga kesehatan");
        lblPerformerTypeDisplay.setText("Jenis tenaga kesehatan");
        btnRefresh.setText("Refresh");
        btnRefresh.setIcon(new ImageIcon(getClass().getResource("/picture/Search-16x16.png")));
        btnRefresh.setPreferredSize(new Dimension(100, 30));
        btnMuatTask.setText("Muat Task");
        btnMuatTask.setPreferredSize(new Dimension(100, 30));
        btnKirim.setText("Kirim");
        btnKirim.setIcon(new ImageIcon(getClass().getResource("/picture/accept.png")));
        btnKirim.setPreferredSize(new Dimension(190, 30));
        btnKirimEncounter.setText("Kirim Encounter");
        btnKirimEncounter.setPreferredSize(new Dimension(150, 30));
        btnSimpan.setText("Simpan");
        btnSimpan.setIcon(new ImageIcon(getClass().getResource("/picture/save-16x16.png")));
        btnSimpan.setMnemonic('S');
        btnSimpan.setToolTipText("Alt+S");
        btnSimpan.setPreferredSize(new Dimension(100, 30));
        btnKeluar.setText("Keluar");
        btnKeluar.setIcon(new ImageIcon(getClass().getResource("/picture/exit.png")));
        btnKeluar.setMnemonic('K');
        btnKeluar.setToolTipText("Alt+K");
        btnKeluar.setPreferredSize(new Dimension(100, 30));
        txtTaskPra.setColumns(24);
        txtTaskPra.setPreferredSize(new Dimension(250, 23));
        txtTujuanIhs.setColumns(24);
        txtTujuanIhs.setPreferredSize(new Dimension(250, 23));
        txtNomorPcare.setColumns(20);
        txtNomorPcare.setPreferredSize(new Dimension(210, 23));
        txtNomorKartu.setColumns(20);
        txtNomorKartu.setPreferredSize(new Dimension(210, 23));
        txtPraResponseId.setPreferredSize(new Dimension(250, 23));
        txtRecommendationId.setPreferredSize(new Dimension(250, 23));
        txtInsuranceOrgIhs.setPreferredSize(new Dimension(250, 23));
        txtGroupCode.setPreferredSize(new Dimension(210, 23));
        txtGroupDisplay.setPreferredSize(new Dimension(250, 23));
        txtConditionId.setPreferredSize(new Dimension(250, 23));
        txtServiceCode.setPreferredSize(new Dimension(210, 23));
        txtServiceDisplay.setPreferredSize(new Dimension(250, 23));
        txtTransportCode.setPreferredSize(new Dimension(210, 23));
        txtTransportDisplay.setPreferredSize(new Dimension(250, 23));
        txtAmbulanceNumber.setPreferredSize(new Dimension(210, 23));
        txtPerformerTypeCode.setPreferredSize(new Dimension(210, 23));
        txtPerformerTypeDisplay.setPreferredSize(new Dimension(250, 23));
        cmbTahap.setPreferredSize(new Dimension(210, 23));

        cmbJenis.setName("cmbJenis");
        cmbTahap.setName("cmbTahap");
        table.setName("table");
        txtTaskPra.setName("txtTaskPra");
        txtTujuanIhs.setName("txtTujuanIhs");
        txtNomorPcare.setName("txtNomorPcare");
        txtNomorKartu.setName("txtNomorKartu");
        lblStatus.setName("lblStatus");
        btnKirim.setName("btnKirim");
        btnKirimEncounter.setName("btnKirimEncounter");
        btnSimpan.setName("btnSimpan");
        atas.setName("atas");
        daftar.setName("daftar");
        internalFrame.setName("internalFrame");
        rujukanPanel.setName("rujukanPanel");
        isian.setName("isian");
        bawah.setName("bawah");
        tombol.setName("tombol");
        tableScroll.setName("tableScroll");
        lblJenis.setName("lblJenis");
        lblTahap.setName("lblTahap");
        lblTaskPra.setName("lblTaskPra");
        lblTujuanIhs.setName("lblTujuanIhs");
        lblNomorPcare.setName("lblNomorPcare");
        lblNomorKartu.setName("lblNomorKartu");
        btnRefresh.setName("btnRefresh");
        btnKeluar.setName("btnKeluar");

        table.setModel(model);
        tableScroll.setViewportView(table);
        tableScroll.setPreferredSize(new Dimension(452, 200));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(24);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {110, 180, 240, 150, 150, 150, 160, 150, 170, 170,
            150, 170, 120, 120, 140, 140, 90, 150, 170};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        getContentPane().setLayout(new BorderLayout());
        javax.swing.border.TitledBorder frameBorder = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(240, 245, 235)),
            "::[ Rujukan SatuSehat ]::");
        frameBorder.setTitleFont(new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 11));
        frameBorder.setTitleColor(new Color(50, 50, 50));
        internalFrame.setFont(new java.awt.Font("Tahoma", java.awt.Font.ITALIC, 12));
        internalFrame.setBorder(frameBorder);
        internalFrame.setLayout(new BorderLayout(1, 1));

        daftar.setLayout(new BorderLayout());
        daftar.setOpaque(false);
        daftar.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        daftar.add(tableScroll, BorderLayout.CENTER);
        internalFrame.add(buatPanelRujukan(), BorderLayout.NORTH);
        internalFrame.add(daftar, BorderLayout.CENTER);
        internalFrame.add(buatPanelBawah(), BorderLayout.SOUTH);
        getContentPane().add(internalFrame, BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> {
            aturTahap();
            tampil();
        });
        cmbTahap.addActionListener(e -> aturBidangTahap());
        btnRefresh.addActionListener(e -> tampil());
        btnMuatTask.addActionListener(e -> muatTaskSelected());
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                pilihKunjungan();
            }
        });
        btnKirim.addActionListener(this::kirimSelected);
        btnKirimEncounter.addActionListener(this::kirimEncounterSelected);
        btnSimpan.addActionListener(this::simpanDraftSelected);
        cmbGroup.addActionListener(e -> salinTerminologi(cmbGroup, txtGroupCode, txtGroupDisplay));
        cmbService.addActionListener(e -> salinTerminologi(cmbService, txtServiceCode, txtServiceDisplay));
        cmbTransport.addActionListener(e -> salinTerminologi(cmbTransport, txtTransportCode, txtTransportDisplay));
        cmbPerformerType.addActionListener(e -> salinTerminologi(cmbPerformerType,
            txtPerformerTypeCode, txtPerformerTypeDisplay));
        cmbTujuanIhs.addActionListener(e -> {
            Object selected = cmbTujuanIhs.getSelectedItem();
            if (selected instanceof FasyankesOption) {
                FasyankesOption option = (FasyankesOption) selected;
                txtTujuanIhs.setText(option.ihs);
                cmbTujuanIhs.setToolTipText(option.details);
            } else {
                txtTujuanIhs.setText("");
                cmbTujuanIhs.setToolTipText(null);
            }
        });
        muatTerminologiCache();
        tampil();
    }// </editor-fold>//GEN-END:initComponents

    private JPanel buatPanelRujukan() {
        rujukanPanel.setLayout(new BorderLayout(8, 8));
        rujukanPanel.setPreferredSize(new Dimension(0, 390));

        atas.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));
        atas.setPreferredSize(new Dimension(0, 44));
        lblJenis.setPreferredSize(new Dimension(90, 23));
        cmbJenis.setPreferredSize(new Dimension(150, 23));
        atas.add(lblJenis);
        atas.add(cmbJenis);
        atas.add(lblTahap);
        atas.add(cmbTahap);
        atas.add(btnRefresh);
        atas.add(btnMuatTask);

        isian.setLayout(new GridBagLayout());

        txtTaskPreview.setEditable(false);
        txtCriteriaResponse.setLineWrap(true);
        txtCriteriaResponse.setWrapStyleWord(true);
        txtAreaResponse.setLineWrap(true);
        txtAreaResponse.setWrapStyleWord(true);
        tambahIsian(questionnairePanel, lblCriteriaResponse,
            new JScrollPane(txtCriteriaResponse), 0, 0);
        tambahIsian(questionnairePanel, lblAreaResponse,
            new JScrollPane(txtAreaResponse), 0, 1);
        tambahIsian(questionnairePanel, lblTaskPreview,
            new JScrollPane(txtTaskPreview), 0, 2);
        tabData.addTab("Data rujukan", isian);
        tabData.addTab("Questionnaire / respons", questionnairePanel);

        rujukanPanel.add(atas, BorderLayout.NORTH);
        rujukanPanel.add(tabData, BorderLayout.CENTER);
        aturTahap();
        return rujukanPanel;
    }

    private JPanel buatPanelBawah() {
        bawah.setLayout(new BorderLayout(8, 0));
        tombol.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 9));
        tombol.setOpaque(false);
        btnKeluar.addActionListener(event -> dispose());
        tombol.add(btnKirimEncounter);
        tombol.add(btnSimpan);
        tombol.add(btnKirim);
        tombol.add(btnKeluar);
        bawah.add(tombol, BorderLayout.CENTER);

        return bawah;
    }

    private void tambahIsian(JPanel panel, JLabel label, java.awt.Component input,
            int kolom, int baris) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = kolom;
        c.gridy = baris;
        panel.add(label, c);
        c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 12);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = kolom + 1;
        c.gridy = baris;
        panel.add(input, c);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void aturTahap() {
        boolean rawatJalan = "rawat_jalan".equals(cmbJenis.getSelectedItem());
        String tahapTerpilih = (String) cmbTahap.getSelectedItem();
        cmbTahap.removeAllItems();
        if (rawatJalan) {
            cmbTahap.addItem("1. Pra-permintaan");
            cmbTahap.addItem("2. Pencarian kandidat");
            cmbTahap.addItem("3. Rujukan final");
        } else {
            cmbTahap.addItem("1. Pra-permintaan");
            cmbTahap.addItem("2. Pencarian kandidat");
            cmbTahap.addItem("3. Minta persetujuan rujukan");
            cmbTahap.addItem("4. Kirim ServiceRequest (setelah disetujui)");
        }
        if (tahapTerpilih != null) {
            cmbTahap.setSelectedItem(tahapTerpilih);
        }
        aturBidangTahap();
        aturTeksTombol();
    }

    private void aturBidangTahap() {
        int tahap = cmbTahap.getSelectedIndex();
        aturIsianTahap(tahap);
        txtPraResponseId.setEnabled(tahap > 0);
        txtTaskPra.setEnabled(true);
        txtRecommendationId.setEnabled(tahap >= 2);
        cmbTujuanIhs.setEnabled(tahap >= 2);
        txtNomorPcare.setEnabled(tahap >= 2);
        txtNomorKartu.setEnabled(tahap >= 2);
        txtInsuranceOrgIhs.setEnabled(tahap >= 2);
        txtConditionId.setEnabled(true);
        cmbService.setEnabled(tahap >= 2);
        cmbTransport.setEnabled(tahap >= 2);
        txtAmbulanceNumber.setEnabled(tahap >= 2);
        cmbPerformerType.setEnabled(tahap >= 2);
        cmbGroup.setEnabled(tahap == 1);
        txtCriteriaResponse.setEnabled(tahap == 1);
        txtAreaResponse.setEnabled(tahap == 1);
        rujukanPanel.setPreferredSize(new Dimension(0,
            tahap == 0 ? 205 : tahap == 1 ? 330 : 390));
        tabData.setPreferredSize(new Dimension(0,
            tahap == 0 ? 150 : tahap == 1 ? 275 : 335));
        tabData.setSelectedIndex(0);
        rujukanPanel.revalidate();
        rujukanPanel.repaint();
        aturTeksTombol();
    }

    private void aturIsianTahap(int tahap) {
        isian.removeAll();
        if (tahap == 0) {
            tambahIsian(isian, lblTaskPra, txtTaskPra, 0, 0);
        } else if (tahap == 1) {
            tambahIsian(isian, lblTaskPra, txtTaskPra, 0, 0);
            tambahIsian(isian, lblPraResponseId, txtPraResponseId, 2, 0);
            tambahIsian(isian, lblGroupDisplay, cmbGroup, 0, 1);
        } else {
            tambahIsian(isian, lblPraResponseId, txtPraResponseId, 0, 0);
            tambahIsian(isian, lblRecommendationId, txtRecommendationId, 2, 0);
            tambahIsian(isian, lblTujuanIhs, cmbTujuanIhs, 0, 1);
            tambahIsian(isian, lblConditionId, txtConditionId, 2, 1);
            tambahIsian(isian, lblNomorPcare, txtNomorPcare, 0, 2);
            tambahIsian(isian, lblNomorKartu, txtNomorKartu, 2, 2);
            tambahIsian(isian, lblInsuranceOrgIhs, txtInsuranceOrgIhs, 0, 3);
            tambahIsian(isian, lblServiceDisplay, cmbService, 0, 4);
            tambahIsian(isian, lblTransportDisplay, cmbTransport, 2, 4);
            tambahIsian(isian, lblAmbulanceNumber, txtAmbulanceNumber, 0, 5);
            tambahIsian(isian, lblPerformerTypeDisplay, cmbPerformerType, 2, 5);
        }

        questionnairePanel.removeAll();
        if (tahap == 1) {
            tambahIsian(questionnairePanel, lblCriteriaResponse,
                new JScrollPane(txtCriteriaResponse), 0, 0);
            tambahIsian(questionnairePanel, lblAreaResponse,
                new JScrollPane(txtAreaResponse), 0, 1);
            tambahIsian(questionnairePanel, lblTaskPreview,
                new JScrollPane(txtTaskPreview), 0, 2);
            tabData.setTitleAt(1, "Kriteria & respons");
        } else {
            tambahIsian(questionnairePanel, lblTaskPreview,
                new JScrollPane(txtTaskPreview), 0, 0);
            tabData.setTitleAt(1, "Respons SATUSEHAT");
        }
        isian.revalidate();
        isian.repaint();
        questionnairePanel.revalidate();
        questionnairePanel.repaint();
    }

    private void aturTeksTombol() {
        int tahap = cmbTahap.getSelectedIndex();
        boolean rawatJalan = "rawat_jalan".equals(cmbJenis.getSelectedItem());
        btnKirim.setText(tahap == 0 ? "Kirim pra-permintaan"
            : tahap == 1 ? "Kirim pencarian kandidat"
            : tahap == 2 && !rawatJalan ? "Minta persetujuan rujukan"
            : rawatJalan ? "Kirim rujukan final" : "Kirim ServiceRequest");
    }

    private void pilihKunjungan() {
        int row = table.getSelectedRow();
        if (row < 0) {
            btnKirim.setEnabled(false);
            btnKirimEncounter.setEnabled(false);
            btnSimpan.setEnabled(false);
            txtTaskPra.setText("");
            txtPraResponseId.setText("");
            txtRecommendationId.setText("");
            txtTujuanIhs.setText("");
            txtInsuranceOrgIhs.setText("");
            txtNomorPcare.setText("");
            txtNomorKartu.setText("");
            txtConditionId.setText("");
            txtServiceCode.setText("");
            txtServiceDisplay.setText("");
            txtTransportCode.setText("");
            txtTransportDisplay.setText("");
            txtAmbulanceNumber.setText("");
            txtPerformerTypeCode.setText("");
            txtPerformerTypeDisplay.setText("");
            txtGroupCode.setText("");
            txtGroupDisplay.setText("");
            pilihTerminologi(cmbService, "");
            pilihTerminologi(cmbTransport, "");
            pilihTerminologi(cmbPerformerType, "");
            pilihTerminologi(cmbGroup, "");
            txtCriteriaResponse.setText("");
            txtAreaResponse.setText("");
            txtTaskPreview.setText("");
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        txtTaskPra.setText(model.getValueAt(modelRow, 5).toString().trim());
        txtPraResponseId.setText(model.getValueAt(modelRow, 6).toString().trim());
        txtRecommendationId.setText(model.getValueAt(modelRow, 8).toString().trim());
        txtNomorPcare.setText(model.getValueAt(modelRow, 12).toString().trim());
        txtNomorKartu.setText(model.getValueAt(modelRow, 13).toString().trim());
        cmbTujuanIhs.removeAllItems();
        cmbTujuanIhs.addItem(new FasyankesOption("", "", ""));
        txtTujuanIhs.setText(model.getValueAt(modelRow, 14).toString().trim());
        pilihTujuanIhs(txtTujuanIhs.getText());
        txtInsuranceOrgIhs.setText(model.getValueAt(modelRow, 15).toString().trim());
        txtConditionId.setText(model.getValueAt(modelRow, 17).toString().trim());
        muatQuestionnaireResponses(model.getValueAt(modelRow, 0).toString().trim());
        muatDetailDraft(model.getValueAt(modelRow, 0).toString().trim());
        String encounterId = model.getValueAt(modelRow, 3).toString().trim();
        btnKirim.setEnabled(!encounterId.isEmpty());
        btnKirimEncounter.setEnabled(encounterId.isEmpty());
        btnKirimEncounter.setText(encounterId.isEmpty() ? "Kirim Encounter" : "Encounter Tersedia");
        btnSimpan.setEnabled(true);
        tampilStatus("Terpilih: " + model.getValueAt(modelRow, 1)
            + " | No. rawat: " + model.getValueAt(modelRow, 0), false);
        final String patientIhs = model.getValueAt(modelRow, 4).toString().trim();
        if (patientIhs.startsWith("P")) {
            return;
        }
        final String noKtp = patientIhs;
        if (noKtp.isEmpty()) {
            tampilStatus("Pasien terpilih belum memiliki NIK/IHS. Lengkapi data pasien terlebih dahulu.", true);
            return;
        }
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return new SatuSehatCekNIK().tampilIDPasien(noKtp);
            }
            @Override
            protected void done() {
                try {
                    String idIhs = get().trim();
                    if (table.getSelectedRow() >= 0) {
                        int selectedRow = table.convertRowIndexToModel(table.getSelectedRow());
                        if (selectedRow == modelRow) {
                            model.setValueAt(idIhs, modelRow, 4);
                            if (idIhs.isEmpty()) {
                                tampilStatus("Pasien terpilih belum memiliki IHS. Sinkronkan IHS pasien terlebih dahulu.", true);
                            }
                        }
                    }
                } catch (Exception e) {
                    tampilStatus("Gagal mencari IHS pasien: " + e.getMessage(), true);
                }
            }
        }.execute();
    }

    private void tampil() {
        tampil(null);
    }

    private void tampil(String noRawatFilter) {
        model.setRowCount(0);
        btnKirim.setEnabled(false);
        btnKirimEncounter.setEnabled(false);
        btnSimpan.setEnabled(false);
        String sql = "SELECT rp.no_rawat,pasien.nm_pasien,"
            + "ifnull(CONCAT(diagnose.kd_penyakit,' - ',penyakit.nm_penyakit),'') diagnosis,"
            + "ifnull(se.id_encounter,''),ifnull(pasien.no_ktp,''),"
            + "ifnull(sr.task_pra_id,''),ifnull(sr.task_pra_response_id,''),"
            + "ifnull(sr.task_kandidat_id,''),ifnull(sr.task_rekomendasi_id,''),"
            + "ifnull(sr.task_persetujuan_id,''),ifnull(sr.careplan_id,''),"
            + "ifnull(sr.servicerequest_id,''),ifnull(sr.nomor_rujukan_pcare,''),"
            + "ifnull(sr.nomor_kartu_asuransi,''),ifnull(sr.organisasi_tujuan_id,''),"
            + "ifnull(sr.organisasi_asuransi_id,''),ifnull(sr.status,'draft'),"
            + "ifnull(sc.id_condition,''),ifnull(sr.nomor_rujukan_nasional,'') "
            + "FROM reg_periksa rp "
            + "INNER JOIN pasien ON pasien.no_rkm_medis=rp.no_rkm_medis "
            + "LEFT JOIN satu_sehat_encounter se ON se.no_rawat=rp.no_rawat "
            + "LEFT JOIN diagnosa_pasien diagnose ON diagnose.no_rawat=rp.no_rawat "
            + "AND diagnose.prioritas='1' "
            + "LEFT JOIN penyakit ON penyakit.kd_penyakit=diagnose.kd_penyakit "
            + "LEFT JOIN satu_sehat_condition sc ON sc.no_rawat=diagnose.no_rawat "
            + "AND sc.kd_penyakit=diagnose.kd_penyakit AND sc.status=diagnose.status "
            + "LEFT JOIN satu_sehat_rujukan sr ON sr.no_rawat=rp.no_rawat "
            + "AND sr.jenis_rujukan=? ";
        if (noRawatFilter != null && !noRawatFilter.trim().isEmpty()) {
            sql += "WHERE rp.no_rawat=? ";
        } else {
            sql += "WHERE rp.tgl_registrasi>=date_sub(current_date(), interval 30 day) ";
        }
        sql += "ORDER BY rp.tgl_registrasi DESC,rp.jam_reg DESC LIMIT 300";

        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cmbJenis.getSelectedItem().toString());
            if (noRawatFilter != null && !noRawatFilter.trim().isEmpty()) {
                statement.setString(2, noRawatFilter);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5),
                        rs.getString(6), rs.getString(7), rs.getString(8), rs.getString(9),
                        rs.getString(10), rs.getString(11), rs.getString(12), rs.getString(13),
                        rs.getString(14), rs.getString(15), rs.getString(16), rs.getString(17),
                        rs.getString(18), rs.getString(19)
                    });
                }
            }
            if (noRawatFilter != null && !noRawatFilter.trim().isEmpty()
                    && model.getRowCount() > 0) {
                table.setRowSelectionInterval(0, 0);
            } else if (model.getRowCount() == 0) {
                btnKirim.setEnabled(false);
                btnKirimEncounter.setEnabled(false);
                btnSimpan.setEnabled(false);
                tampilStatus("Tidak ada data rujukan untuk ditampilkan.", false);
            } else {
                tampilStatus(model.getRowCount()
                    + " kunjungan ditampilkan. Pilih pasien untuk memulai rujukan.", false);
            }
        } catch (Exception e) {
            tampilStatus("Gagal memuat data: " + e.getMessage(), true);
        }
    }

    private void kirimEncounterSelected(ActionEvent event) {
        int row = table.getSelectedRow();
        if (row < 0) {
            tampilStatus("Pilih kunjungan terlebih dahulu.", true);
            return;
        }
        final int modelRow = table.convertRowIndexToModel(row);
        final String noRawat = model.getValueAt(modelRow, 0).toString();
        btnKirimEncounter.setEnabled(false);
        btnSimpan.setEnabled(false);
        tampilStatus("Membuat Encounter Satu Sehat...", false);
        new SwingWorker<SatuSehatRujukanEncounter.Result, Void>() {
            @Override
            protected SatuSehatRujukanEncounter.Result doInBackground() {
                return new SatuSehatRujukanEncounter().send(noRawat);
            }

            @Override
            protected void done() {
                try {
                    SatuSehatRujukanEncounter.Result hasil = get();
                    tampil(noRawat);
                    tampilStatus(hasil.message, !hasil.success);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilStatus("Pengiriman Encounter terhenti. Silakan coba kembali.", true);
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    tampilStatus("Gagal mengirim Encounter: " + cause.getMessage(), true);
                } finally {
                    btnSimpan.setEnabled(table.getSelectedRow() >= 0);
                }
            }
        }.execute();
    }

    private void simpanDraftSelected(ActionEvent event) {
        int row = table.getSelectedRow();
        if (row < 0) {
            tampilStatus("Pilih kunjungan terlebih dahulu.", true);
            return;
        }
        final int modelRow = table.convertRowIndexToModel(row);
        final String noRawat = model.getValueAt(modelRow, 0).toString();
        final String jenis = cmbJenis.getSelectedItem().toString();
        final String nomorPcare = txtNomorPcare.getText().trim();
        final String nomorKartu = txtNomorKartu.getText().trim();
        final String tujuanIhs = txtTujuanIhs.getText().trim();
        final String asuransiIhs = txtInsuranceOrgIhs.getText().trim();
        final String praResponseId = txtPraResponseId.getText().trim();
        final String criteriaResponse = txtCriteriaResponse.getText().trim();
        final String areaResponse = txtAreaResponse.getText().trim();
        final String conditionId = txtConditionId.getText().trim();
        final String serviceCode = txtServiceCode.getText().trim();
        final String serviceDisplay = txtServiceDisplay.getText().trim();
        final String transportCode = txtTransportCode.getText().trim();
        final String transportDisplay = txtTransportDisplay.getText().trim();
        final String ambulanceNumber = txtAmbulanceNumber.getText().trim();
        final String performerTypeCode = txtPerformerTypeCode.getText().trim();
        final String performerTypeDisplay = txtPerformerTypeDisplay.getText().trim();
        final String groupCode = txtGroupCode.getText().trim();
        final String groupDisplay = txtGroupDisplay.getText().trim();
        btnSimpan.setEnabled(false);
        btnKirimEncounter.setEnabled(false);
        tampilStatus("Menyimpan data rujukan...", false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                api.simpanDraftRujukan(noRawat, jenis, nomorPcare, nomorKartu,
                    tujuanIhs, asuransiIhs);
                api.simpanDetailDraftRujukan(noRawat, jenis, conditionId, serviceCode,
                    serviceDisplay, transportCode, transportDisplay, ambulanceNumber,
                    performerTypeCode, performerTypeDisplay, groupCode, groupDisplay);
                if (!praResponseId.isEmpty() || !criteriaResponse.isEmpty()
                        || !areaResponse.isEmpty()) {
                    api.simpanQuestionnaireDraft(noRawat, jenis, praResponseId,
                        criteriaResponse, areaResponse);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    tampil(noRawat);
                    tampilStatus("Data rujukan tersimpan sebagai draft.", false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilStatus("Penyimpanan draft terhenti. Silakan coba kembali.", true);
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    tampilStatus("Gagal menyimpan draft: " + cause.getMessage(), true);
                }
            }
        }.execute();
    }

    private void kirimSelected(ActionEvent event) {
        int row = table.getSelectedRow();
        if (row < 0) {
            tampilStatus("Pilih pasien terlebih dahulu.", true);
            return;
        }
        final int modelRow = table.convertRowIndexToModel(row);
        final String noRawat = model.getValueAt(modelRow, 0).toString();
        final String patientIhs = model.getValueAt(modelRow, 4).toString().trim();
        final String noKtp = patientIhs;
        final String encounterId = model.getValueAt(modelRow, 3).toString();
        final String diagnosis = model.getValueAt(modelRow, 2).toString();
        final String jenis = cmbJenis.getSelectedItem().toString();
        final int tahap = cmbTahap.getSelectedIndex();
        final String praTaskId = txtTaskPra.getText().trim();
        final String praResponseId = txtPraResponseId.getText().trim();
        final String recommendationId = txtRecommendationId.getText().trim();
        final String tujuanIhs = txtTujuanIhs.getText().trim();
        final String nomorPcare = txtNomorPcare.getText().trim();
        final String nomorKartu = txtNomorKartu.getText().trim();
        final String insuranceOrgIhs = txtInsuranceOrgIhs.getText().trim();
        final String conditionId = txtConditionId.getText().trim();
        final String serviceCode = txtServiceCode.getText().trim();
        final String serviceDisplay = txtServiceDisplay.getText().trim();
        final String transportCode = txtTransportCode.getText().trim();
        final String transportDisplay = txtTransportDisplay.getText().trim();
        final String ambulanceNumber = txtAmbulanceNumber.getText().trim();
        final String performerTypeCode = txtPerformerTypeCode.getText().trim();
        final String performerTypeDisplay = txtPerformerTypeDisplay.getText().trim();
        final String groupCode = txtGroupCode.getText().trim();
        final String groupDisplay = txtGroupDisplay.getText().trim();
        final String criteriaResponse = txtCriteriaResponse.getText().trim();
        final String areaResponse = txtAreaResponse.getText().trim();
        final String carePlanId = model.getValueAt(modelRow, 10).toString().trim();
        final String approvalTaskId = model.getValueAt(modelRow, 9).toString().trim();
        final boolean rawatJalan = "rawat_jalan".equals(jenis);
        if (encounterId.trim().isEmpty()) {
            tampilStatus("Encounter belum tersedia. Klik Kirim Encounter terlebih dahulu.", true);
            return;
        }
        if (tahap > 0 && praResponseId.isEmpty()) {
            tampilStatus("Isi ID Task respons pra-permintaan SATUSEHAT.", true);
            return;
        }
        if (tahap == 1 && (criteriaResponse.isEmpty() || areaResponse.isEmpty()
                || groupCode.isEmpty() || groupDisplay.isEmpty())) {
            tampilStatus("QuestionnaireResponse kriteria/area dan kelompok layanan wajib diisi.", true);
            return;
        }
        if (tahap >= 2 && (tujuanIhs.isEmpty() || serviceCode.isEmpty()
                || serviceDisplay.isEmpty())) {
            tampilStatus("Isi IHS tujuan serta kode dan nama layanan yang diminta.", true);
            return;
        }
        if (tahap >= 2 && recommendationId.isEmpty()) {
            tampilStatus("Isi ID Task rekomendasi SATUSEHAT sebelum melanjutkan.", true);
            return;
        }
        if (tahap == 3 && !rawatJalan && (approvalTaskId.isEmpty() || carePlanId.isEmpty())) {
            tampilStatus("Task persetujuan dan CarePlan belum tersedia.", true);
            return;
        }
        if (tahap == 3 && !rawatJalan) {
            int approved = JOptionPane.showConfirmDialog(this,
                "Pastikan Task persetujuan SATUSEHAT telah berstatus completed dan "
                    + "hasilnya menyatakan disetujui. Lanjutkan mengirim ServiceRequest?",
                "Konfirmasi persetujuan rujukan", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (approved != JOptionPane.YES_OPTION) return;
        }

        btnKirim.setEnabled(false);
        tampilStatus("Mengirim rujukan ke SATUSEHAT...", false);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                String resolvedPatientIhs = patientIhs;
                if (!resolvedPatientIhs.startsWith("P")) {
                    if (noKtp.isEmpty()) {
                        throw new IllegalStateException(
                            "Pasien belum memiliki NIK/IHS. Lengkapi data pasien terlebih dahulu.");
                    }
                    resolvedPatientIhs = new SatuSehatCekNIK().tampilIDPasien(noKtp);
                }
                if (resolvedPatientIhs.trim().isEmpty()) {
                    throw new IllegalStateException(
                        "Pasien belum memiliki IHS. Sinkronkan IHS pasien terlebih dahulu.");
                }
                String[] ids = cariDataPerujuk(noRawat);
                if (ids[0].trim().isEmpty() || ids[1].trim().isEmpty()) {
                    throw new IllegalStateException(
                        "IHS Practitioner atau Organization perujuk belum tersedia.");
                }
                int separator = diagnosis.indexOf(" - ");
                String code = separator >= 0 ? diagnosis.substring(0, separator) : diagnosis;
                String display = separator >= 0 ? diagnosis.substring(separator + 3) : diagnosis;
                if (code.trim().isEmpty()) {
                    throw new IllegalStateException("Diagnosis primer ICD-10 belum tersedia.");
                }

                if (tahap == 0) {
                    api.kirimPraPermintaan(noRawat, resolvedPatientIhs, encounterId,
                        ids[1], code, display, jenis);
                    return "Pra-permintaan rujukan berhasil dikirim.";
                }
                if (tahap == 1) {
                    JsonNode taskResponse = api.bacaTask(praResponseId);
                    com.fasterxml.jackson.databind.node.ObjectNode task =
                        api.bangunTaskPencarianKandidat(resolvedPatientIhs, encounterId,
                            ids[1], praTaskId, jenis, code, display, taskResponse, criteriaResponse,
                            areaResponse, groupCode, groupDisplay);
                    api.simpanQuestionnaireDraft(noRawat, jenis, praResponseId,
                        criteriaResponse, areaResponse);
                    api.kirimTaskPencarianKandidat(task, noRawat, jenis);
                    return "Pencarian kandidat berhasil dikirim.";
                }

                SatuSehatRujukan.RujukanRalan data = new SatuSehatRujukan.RujukanRalan();
                data.noRawat = noRawat;
                data.patientIhs = resolvedPatientIhs;
                data.practitionerIhs = ids[0];
                data.requesterOrgIhs = ids[1];
                data.performerOrgIhs = tujuanIhs;
                data.insuranceOrgIhs = insuranceOrgIhs;
                data.encounterId = encounterId;
                data.conditionId = conditionId;
                data.serviceCode = serviceCode;
                data.serviceDisplay = serviceDisplay;
                data.transportCode = transportCode;
                data.transportDisplay = transportDisplay;
                data.ambulanceNumber = ambulanceNumber;
                data.performerTypeCode = performerTypeCode;
                data.performerTypeDisplay = performerTypeDisplay;
                data.nomorRujukanPcare = nomorPcare;
                data.nomorKartuAsuransi = nomorKartu;
                data.jenisRujukan = jenis;
                JsonNode recommendationTask = api.bacaTask(recommendationId);
                api.validasiTaskRekomendasi(recommendationTask, tujuanIhs);
                if (rawatJalan) {
                    api.kirimBundleRujukanRalan(data);
                    return pesanRujukanTerkirim(
                        "Bundle rujukan rawat jalan berhasil dikirim.", data);
                }
                if (tahap == 2) {
                    api.kirimBundleTugasRujukan(data, recommendationTask, "");
                    api.simpanRekomendasiRujukan(noRawat, jenis, recommendationId);
                    return "Permintaan persetujuan rujukan berhasil dikirim.";
                }
                JsonNode approvalTask = api.bacaTask(approvalTaskId);
                if (!api.taskPersetujuanDisetujui(approvalTask)) {
                    throw new IllegalStateException(
                        "Task persetujuan tidak memuat respon accepted. ServiceRequest tidak dikirim.");
                }
                api.kirimServiceRequestRujukan(data, carePlanId);
                return pesanRujukanTerkirim(
                    "ServiceRequest rujukan berhasil dikirim setelah verifikasi Task.", data);
            }
            @Override
            protected void done() {
                btnKirim.setEnabled(true);
                aturTeksTombol();
                try {
                    tampil(noRawat);
                    tampilStatus(get(), false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilStatus("Pengiriman rujukan terhenti. Silakan coba kembali.", true);
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    if (cause instanceof HttpStatusCodeException) {
                        HttpStatusCodeException httpError = (HttpStatusCodeException) cause;
                        tampilStatus("Gagal mengirim rujukan (HTTP "
                            + httpError.getStatusCode().value() + "). "
                            + "Detail lengkap tercetak di CMD.", true);
                    } else {
                        tampilStatus("Gagal mengirim rujukan: " + cause.getMessage(), true);
                    }
                }
            }
        }.execute();
    }

    private String pesanRujukanTerkirim(String pesan, SatuSehatRujukan.RujukanRalan data) {
        if (data.nomorRujukanNasional == null || data.nomorRujukanNasional.trim().isEmpty()) {
            return pesan + " Nomor Rujukan Nasional belum terbaca dari ServiceRequest.";
        }
        return pesan + " Nomor Rujukan Nasional: " + data.nomorRujukanNasional;
    }

    private void muatTaskSelected() {
        int tahap = cmbTahap.getSelectedIndex();
        int selected = table.getSelectedRow();
        if (selected < 0) {
            tampilStatus("Pilih kunjungan terlebih dahulu.", true);
            return;
        }
        final int modelRow = table.convertRowIndexToModel(selected);
        final String noRawat = model.getValueAt(modelRow, 0).toString().trim();
        final String jenis = cmbJenis.getSelectedItem().toString();
        final String sourceTaskId = tahap == 0
            ? txtTaskPra.getText().trim()
            : tahap == 2
                ? model.getValueAt(modelRow, 7).toString().trim()
                : tahap == 3
                    ? model.getValueAt(modelRow, 9).toString().trim()
                    : txtPraResponseId.getText().trim();
        if (sourceTaskId.isEmpty()) {
            tampilStatus(tahap == 0 ? "Kirim pra-permintaan terlebih dahulu."
                : tahap == 2 ? "Kirim pencarian kandidat terlebih dahulu."
                : tahap == 3 ? "Task persetujuan belum tersedia."
                : "Task respons pra-permintaan belum tersedia.", true);
            return;
        }
        btnMuatTask.setEnabled(false);
        new SwingWorker<JsonNode, Void>() {
            @Override
            protected JsonNode doInBackground() throws Exception {
                JsonNode task;
                if (tahap == 0) {
                    task = api.cariTaskResponsPra(sourceTaskId);
                    api.simpanPraResponseId(noRawat, jenis, task.path("id").asText());
                } else if (tahap == 2) {
                    task = api.cariTaskRekomendasi(sourceTaskId);
                    api.simpanRekomendasiRujukan(noRawat, jenis, task.path("id").asText());
                } else {
                    task = api.bacaTask(sourceTaskId);
                }
                return task;
            }
            @Override
            protected void done() {
                try {
                    JsonNode task = get();
                    if (tahap == 0) {
                        txtPraResponseId.setText(task.path("id").asText());
                    } else if (tahap == 2) {
                        txtRecommendationId.setText(task.path("id").asText());
                        muatKandidatFasyankes(task);
                    }
                    txtTaskPreview.setText(mapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsString(task));
                    tampilStatus(tahap == 0
                        ? "Respons pra-permintaan berhasil dimuat."
                        : tahap == 2 ? "Rekomendasi fasyankes berhasil dimuat."
                        : "Task berhasil dimuat dari SATUSEHAT.", false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tampilStatus("Pemuatan Task terhenti.", true);
                } catch (java.util.concurrent.ExecutionException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    tampilStatus("Gagal memuat Task: " + cause.getMessage(), true);
                } catch (Exception e) {
                    tampilStatus("Gagal menampilkan Task: " + e.getMessage(), true);
                } finally {
                    btnMuatTask.setEnabled(true);
                }
            }
        }.execute();
    }

    private void tampilStatus(String pesan, boolean error) {
        String prefix = error
            ? "[SatuSehat Rujukan][ERROR] "
            : "[SatuSehat Rujukan] ";
        if (error) {
            System.err.println(prefix + pesan);
        } else {
            System.out.println(prefix + pesan);
        }
    }

    private void muatTerminologiCache() {
        muatTerminologi(cmbGroup, "kelompok_layanan");
        muatTerminologi(cmbService, "jenis_pelayanan");
        muatTerminologi(cmbTransport, "transportasi");
        muatTerminologi(cmbPerformerType, "tenaga_kesehatan");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void muatTerminologi(widget.ComboBox combo, String kategori) {
        combo.removeAllItems();
        combo.addItem(new RujukanTerminologi("", "", ""));
        String sql = "SELECT code_system,code,display "
            + "FROM satu_sehat_rujukan_terminologi "
            + "WHERE kategori=? AND aktif=1 ORDER BY display,code";
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, kategori);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    combo.addItem(new RujukanTerminologi(
                        rs.getString(1), rs.getString(2), rs.getString(3)));
                }
            }
        } catch (Exception e) {
            tampilStatus("Gagal memuat cache terminologi " + kategori + ": " + e.getMessage(), true);
        }
    }

    private void salinTerminologi(widget.ComboBox combo, widget.TextBox code, widget.TextBox display) {
        Object selected = combo.getSelectedItem();
        if (selected instanceof RujukanTerminologi) {
            RujukanTerminologi terminology = (RujukanTerminologi) selected;
            code.setText(terminology.code);
            display.setText(terminology.display);
        } else {
            code.setText("");
            display.setText("");
        }
    }

    private void pilihTerminologi(widget.ComboBox combo, String code) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            Object item = combo.getItemAt(i);
            if (item instanceof RujukanTerminologi
                    && ((RujukanTerminologi) item).code.equals(code)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.setSelectedIndex(0);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void muatKandidatFasyankes(JsonNode task) {
        String selectedIhs = txtTujuanIhs.getText().trim();
        cmbTujuanIhs.removeAllItems();
        cmbTujuanIhs.addItem(new FasyankesOption("", "", ""));
        for (JsonNode output : task.path("output")) {
            if (!"candidate-referral-facility".equals(output.path("type")
                    .path("coding").path(0).path("code").asText())) {
                continue;
            }
            String reference = output.path("valueReference").path("reference").asText();
            if (!reference.startsWith("Organization/")) continue;
            String ihs = reference.substring("Organization/".length());
            String display = output.path("valueReference").path("display").asText();
            if (display.isEmpty()) display = ihs;
            cmbTujuanIhs.addItem(new FasyankesOption(
                ihs, display, ringkasAtributKandidat(output)));
        }
        pilihTujuanIhs(selectedIhs);
    }

    private String ringkasAtributKandidat(JsonNode output) {
        StringBuilder details = new StringBuilder();
        tambahDetail(details, "Kode BPJS", nilaiExtension(output, "bpjs-code"));
        tambahDetail(details, "Kode Kemkes", nilaiExtension(output, "kemkes-code"));
        tambahDetail(details, "Jarak", nilaiExtension(output, "distance"));
        tambahDetail(details, "Estimasi waktu", nilaiExtension(output, "estimated-time"));
        tambahDetail(details, "Strata", nilaiExtension(output, "strata"));

        JsonNode bed = cariExtension(output, "bed-availability");
        if (bed != null) {
            String bedName = nilaiExtension(bed, "name");
            String category = nilaiExtension(bed, "category");
            String available = nilaiExtension(bed, "available");
            String total = nilaiExtension(bed, "total");
            String occupied = nilaiExtension(bed, "occupied");
            StringBuilder bedDetails = new StringBuilder();
            if (!category.isEmpty()) bedDetails.append(category).append(": ");
            if (!bedName.isEmpty()) bedDetails.append(bedName).append(" ");
            if (!available.isEmpty()) {
                bedDetails.append(available);
                if (!total.isEmpty()) bedDetails.append("/").append(total);
                bedDetails.append(" tersedia");
            }
            if (!occupied.isEmpty()) {
                if (bedDetails.length() > 0) bedDetails.append(", ");
                bedDetails.append(occupied).append(" terpakai");
            }
            tambahDetail(details, "Tempat tidur", bedDetails.toString().trim());
        }
        return details.toString();
    }

    private JsonNode cariExtension(JsonNode node, String name) {
        for (JsonNode extension : node.path("extension")) {
            String url = extension.path("url").asText();
            if (name.equals(url) || url.endsWith("/" + name)) {
                return extension;
            }
            JsonNode nested = cariExtension(extension, name);
            if (nested != null) return nested;
        }
        return null;
    }

    private String nilaiExtension(JsonNode node, String name) {
        JsonNode extension = cariExtension(node, name);
        if (extension == null) return "";
        for (String field : new String[]{"valueCode", "valueString", "valueInteger",
                "valueDecimal"}) {
            if (!extension.path(field).isMissingNode()) {
                return extension.path(field).asText().trim();
            }
        }
        JsonNode quantity = extension.path("valueQuantity");
        if (!quantity.isMissingNode()) {
            String value = quantity.path("value").asText().trim();
            JsonNode unitNode = quantity.path("unit");
            String unit = (unitNode.isMissingNode() || unitNode.isNull()
                ? quantity.path("code").asText() : unitNode.asText()).trim();
            return value.isEmpty() ? "" : value + (unit.isEmpty() ? "" : " " + unit);
        }
        return "";
    }

    private void tambahDetail(StringBuilder details, String label, String value) {
        if (value == null || value.trim().isEmpty()) return;
        if (details.length() > 0) details.append("; ");
        details.append(label).append(": ").append(value.trim());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void pilihTujuanIhs(String ihs) {
        if (cmbTujuanIhs.getItemCount() == 0) {
            cmbTujuanIhs.addItem(new FasyankesOption("", "", ""));
        }
        String selectedIhs = ihs == null ? "" : ihs.trim();
        for (int i = 0; i < cmbTujuanIhs.getItemCount(); i++) {
            Object item = cmbTujuanIhs.getItemAt(i);
            if (item instanceof FasyankesOption
                    && ((FasyankesOption) item).ihs.equals(selectedIhs)) {
                cmbTujuanIhs.setSelectedIndex(i);
                return;
            }
        }
        if (!selectedIhs.isEmpty()) {
            cmbTujuanIhs.addItem(new FasyankesOption(
                selectedIhs, "Fasyankes tersimpan", ""));
            cmbTujuanIhs.setSelectedIndex(cmbTujuanIhs.getItemCount() - 1);
        } else {
            cmbTujuanIhs.setSelectedIndex(0);
        }
    }

    private void muatQuestionnaireResponses(String noRawat) {
        String sql = "SELECT IFNULL(questionnaire_response,'') FROM satu_sehat_rujukan "
            + "WHERE no_rawat=? AND jenis_rujukan=?";
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            statement.setString(2, cmbJenis.getSelectedItem().toString());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next() || rs.getString(1).trim().isEmpty()) {
                    txtCriteriaResponse.setText("");
                    txtAreaResponse.setText("");
                    return;
                }
                JsonNode saved = mapper.readTree(rs.getString(1));
                JsonNode criteria = saved.path("criteria");
                JsonNode area = saved.path("area");
                txtCriteriaResponse.setText(criteria.isNull() ? "" : criteria.asText());
                txtAreaResponse.setText(area.isNull() ? "" : area.asText());
            }
        } catch (Exception e) {
            tampilStatus("Gagal memuat QuestionnaireResponse: " + e.getMessage(), true);
        }
    }

    private void muatDetailDraft(String noRawat) {
        String sql = "SELECT IFNULL(condition_id,''),IFNULL(service_code,''),"
            + "IFNULL(service_display,''),IFNULL(transport_code,''),"
            + "IFNULL(transport_display,''),IFNULL(ambulance_number,''),"
            + "IFNULL(performer_type_code,''),IFNULL(performer_type_display,''),"
            + "IFNULL(kelompok_layanan_code,''),IFNULL(kelompok_layanan_display,'') "
            + "FROM satu_sehat_rujukan WHERE no_rawat=? AND jenis_rujukan=?";
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, noRawat);
            statement.setString(2, cmbJenis.getSelectedItem().toString());
            txtServiceCode.setText("");
            txtServiceDisplay.setText("");
            txtTransportCode.setText("");
            txtTransportDisplay.setText("");
            txtAmbulanceNumber.setText("");
            txtPerformerTypeCode.setText("");
            txtPerformerTypeDisplay.setText("");
            txtGroupCode.setText("");
            txtGroupDisplay.setText("");
            pilihTerminologi(cmbService, "");
            pilihTerminologi(cmbTransport, "");
            pilihTerminologi(cmbPerformerType, "");
            pilihTerminologi(cmbGroup, "");
            try (ResultSet rs = statement.executeQuery()) {
                txtServiceCode.setText("");
                txtServiceDisplay.setText("");
                txtTransportCode.setText("");
                txtTransportDisplay.setText("");
                txtAmbulanceNumber.setText("");
                txtPerformerTypeCode.setText("");
                txtPerformerTypeDisplay.setText("");
                txtGroupCode.setText("");
                txtGroupDisplay.setText("");
                if (!rs.next()) return;
                if (!rs.getString(1).trim().isEmpty()) txtConditionId.setText(rs.getString(1));
                txtServiceCode.setText(rs.getString(2));
                txtServiceDisplay.setText(rs.getString(3));
                txtTransportCode.setText(rs.getString(4));
                txtTransportDisplay.setText(rs.getString(5));
                txtAmbulanceNumber.setText(rs.getString(6));
                txtPerformerTypeCode.setText(rs.getString(7));
                txtPerformerTypeDisplay.setText(rs.getString(8));
                txtGroupCode.setText(rs.getString(9));
                txtGroupDisplay.setText(rs.getString(10));
                pilihTerminologi(cmbService, rs.getString(2));
                pilihTerminologi(cmbTransport, rs.getString(4));
                pilihTerminologi(cmbPerformerType, rs.getString(7));
                pilihTerminologi(cmbGroup, rs.getString(9));
            }
        } catch (Exception e) {
            tampilStatus("Gagal memuat detail rujukan: " + e.getMessage(), true);
        }
    }

    private String[] cariDataPerujuk(String noRawat) throws Exception {
        String practitionerKtp = "";
        try (Connection connection = koneksiDB.newConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT pegawai.no_ktp,rp.kd_poli FROM reg_periksa rp "
                 + "INNER JOIN dokter ON dokter.kd_dokter=rp.kd_dokter "
                 + "INNER JOIN pegawai ON pegawai.nik=dokter.kd_dokter "
                 + "WHERE rp.no_rawat=? LIMIT 1")) {
            statement.setString(1, noRawat);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    practitionerKtp = rs.getString(1);
                }
            }
        }
        String practitionerIhs = practitionerKtp == null || practitionerKtp.trim().isEmpty()
            ? "" : new SatuSehatCekNIK().tampilIDParktisi(practitionerKtp.trim());
        String orgIhs = koneksiDB.IDSATUSEHAT();
        return new String[]{practitionerIhs, orgIhs};
    }
}
