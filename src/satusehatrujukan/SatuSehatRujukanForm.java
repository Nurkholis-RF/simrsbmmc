/*
 * Modul dikembangkan Oleh m.Nurkholis
 */

package satusehatrujukan;

import bridging.SatuSehatCekNIK;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class SatuSehatRujukanForm extends JDialog {
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"rawat_jalan", "rawat_inap"});
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel(
        new Object[]{"No Rawat","Pasien","Diagnosis","Encounter","Patient IHS","Task/ServiceRequest","Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final SatuSehatRujukan api = new SatuSehatRujukan();
    private final SatuSehatCekNIK cekIhs = new SatuSehatCekNIK();

    public SatuSehatRujukanForm(Frame parent, boolean modal) {
        super(parent, modal);
        setTitle("SatuSehat - Rujukan Pasien");
        setSize(900, 520);
        setLocationRelativeTo(parent);
        initComponents();
    }

    public void setJenis(String jenis) {
        cmbJenis.setSelectedItem(jenis == null ? "rawat_jalan" : jenis);
        tampil();
    }

    public void setNoRawat(String noRawat) {
        tampil(noRawat);
    }

    private void initComponents() {
        table.setModel(model);
        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        atas.add(new JLabel("Jenis rujukan"));
        atas.add(cmbJenis);
        JButton btnRefresh = new JButton("Refresh");
        JButton btnKirim = new JButton("Kirim SatuSehat");
        JButton btnKeluar = new JButton("Keluar");
        atas.add(btnRefresh);
        atas.add(btnKirim);
        atas.add(btnKeluar);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(atas, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(table), BorderLayout.CENTER);

        cmbJenis.addActionListener(e -> tampil());
        btnRefresh.addActionListener(e -> tampil());
        btnKeluar.addActionListener(e -> dispose());
        btnKirim.addActionListener(this::kirimSelected);
        tampil();
    }

    private void tampil() {
        tampil(null);
    }

    private void tampil(String noRawatFilter) {
        model.setRowCount(0);
        String sql = "SELECT rp.no_rawat,pasien.nm_pasien,"
            + "ifnull(GROUP_CONCAT(DISTINCT CONCAT(diagnose.kd_penyakit,' - ',penyakit.nm_penyakit) SEPARATOR '; '),'') diagnosis,"
            + "ifnull(se.id_encounter,''),ifnull(pasien.no_ktp,''),"
            + "ifnull(sr.task_pra_id,''),ifnull(sr.careplan_id,''),ifnull(sr.servicerequest_id,''),ifnull(sr.status,'draft') "
            + "FROM reg_periksa rp "
            + "INNER JOIN pasien ON pasien.no_rkm_medis=rp.no_rkm_medis "
            + "LEFT JOIN satu_sehat_encounter se ON se.no_rawat=rp.no_rawat "
            + "LEFT JOIN diagnosa_pasien diagnose ON diagnose.no_rawat=rp.no_rawat "
            + "LEFT JOIN penyakit ON penyakit.kd_penyakit=diagnose.kd_penyakit "
            + "LEFT JOIN satu_sehat_rujukan sr ON sr.no_rawat=rp.no_rawat "
            + "AND sr.jenis_rujukan=? ";
        if (noRawatFilter != null && !noRawatFilter.trim().isEmpty()) {
            sql += "WHERE rp.no_rawat=? ";
        } else {
            sql += "WHERE rp.tgl_registrasi>=date_sub(current_date(), interval 30 day) ";
        }
        sql += "GROUP BY rp.no_rawat,pasien.nm_pasien,se.id_encounter,pasien.no_ktp,"
            + "sr.task_pra_id,sr.careplan_id,sr.servicerequest_id,sr.status "
            + "ORDER BY rp.tgl_registrasi DESC,rp.jam_reg DESC LIMIT 300";

        try (Connection connection = koneksiDB.condb();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cmbJenis.getSelectedItem().toString());
            if (noRawatFilter != null && !noRawatFilter.trim().isEmpty()) {
                statement.setString(2, noRawatFilter);
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), cekIhs.tampilIDPasien(rs.getString(5)),
                        rs.getString(6).isEmpty()
                            ? rs.getString(7) + "|" + rs.getString(8)
                            : rs.getString(6),
                        rs.getString(9)
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(),
                "SatuSehat Rujukan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kirimSelected(ActionEvent event) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih pasien terlebih dahulu.");
            return;
        }
        final String noRawat = model.getValueAt(row, 0).toString();
        final String patientIhs = model.getValueAt(row, 4).toString();
        if (patientIhs.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Pasien belum memiliki IHS. Lakukan pencarian dan sinkronisasi IHS terlebih dahulu.");
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                if ("rawat_jalan".equals(cmbJenis.getSelectedItem().toString())) {
                    kirimRawatJalan(noRawat, patientIhs, row);
                } else {
                    kirimRawatInap(noRawat, patientIhs, row);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Gagal mengirim: " + e.getMessage(), "SatuSehat Rujukan",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private void kirimRawatJalan(String noRawat, String patientIhs, int row) throws Exception {
        String encounterId = model.getValueAt(row, 3).toString();
        if (encounterId.trim().isEmpty()) {
            throw new IllegalStateException("Encounter SatuSehat belum tersedia untuk kunjungan ini");
        }
        String[] ids = cariDataPerujuk(noRawat);
        if (ids[0].trim().isEmpty() || ids[1].trim().isEmpty()) {
            throw new IllegalStateException("IHS Practitioner atau Organization Perujuk belum tersedia");
        }
        SatuSehatRujukan.RujukanRalan data = new SatuSehatRujukan.RujukanRalan();
        data.noRawat = noRawat;
        data.patientIhs = patientIhs;
        data.practitionerIhs = ids[0];
        data.requesterOrgIhs = ids[1];
        data.performerOrgIhs = JOptionPane.showInputDialog(this,
            "Masukkan Organization IHS fasyankes tujuan:");
        if (data.performerOrgIhs == null || data.performerOrgIhs.trim().isEmpty()) {
            return;
        }
        data.encounterId = encounterId;
        data.deskripsiRencana = model.getValueAt(row, 2).toString();
        data.nomorRujukanPcare = JOptionPane.showInputDialog(this,
            "Nomor rujukan PCare (opsional):");
        data.nomorKartuAsuransi = JOptionPane.showInputDialog(this,
            "Nomor kartu asuransi (opsional):");
        api.kirimBundleRujukanRalan(data);
        JOptionPane.showMessageDialog(this, "Bundle Rujukan Rawat Jalan berhasil dikirim.");
        tampil(noRawat);
    }

    private void kirimRawatInap(String noRawat, String patientIhs, int row) throws Exception {
        String[] ids = cariDataPerujuk(noRawat);
        if (ids[0].trim().isEmpty() || ids[1].trim().isEmpty()) {
            throw new IllegalStateException("IHS Practitioner atau Organization Perujuk belum tersedia");
        }
        String diagnosisCode = model.getValueAt(row, 2).toString();
        int separator = diagnosisCode.indexOf(" - ");
        String code = separator >= 0 ? diagnosisCode.substring(0, separator) : diagnosisCode;
        String display = separator >= 0 ? diagnosisCode.substring(separator + 3) : diagnosisCode;
        com.fasterxml.jackson.databind.node.ObjectNode task =
            api.bangunTaskPraRujukan(noRawat, patientIhs, ids[1], code, display);
        api.kirimTaskRujukan(task, noRawat, "rawat_inap");
        JOptionPane.showMessageDialog(this, "Pra permintaan kandidat Rawat Inap berhasil dikirim.");
        tampil(noRawat);
    }

    private String[] cariDataPerujuk(String noRawat) {
        String practitionerIhs = "";
        String orgIhs = "";
        try (Connection connection = koneksiDB.condb();
             PreparedStatement statement = connection.prepareStatement(
                 "SELECT pegawai.no_ktp,rp.kd_poli FROM reg_periksa rp "
                 + "INNER JOIN dokter ON dokter.kd_dokter=rp.kd_dokter "
                 + "INNER JOIN pegawai ON pegawai.nik=dokter.kd_dokter "
                 + "WHERE rp.no_rawat=? LIMIT 1")) {
            statement.setString(1, noRawat);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    practitionerIhs = cekIhs.tampilIDParktisi(rs.getString(1));
                }
            }
        } catch (Exception ignored) {}
        orgIhs = koneksiDB.IDSATUSEHAT();
        return new String[]{practitionerIhs, orgIhs};
    }
}
