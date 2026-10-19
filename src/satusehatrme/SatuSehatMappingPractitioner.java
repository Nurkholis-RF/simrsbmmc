package satusehatrme;

import bridging.SatuSehatReferensiPraktisi;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;

public final class SatuSehatMappingPractitioner extends javax.swing.JDialog {
    private static final String TABLE = "mapping_practitioner_satusehat";
    private final Connection koneksi = koneksiDB.condb();
    private final DefaultTableModel tabMode = new DefaultTableModel(null, new Object[]{
        "Jenis SDM", "ID Lokal", "Nama SDM Lokal",
        "Practitioner IHS Number", "Nama Praktisi"
    }) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JenisSdm jenisSdmTerpilih;
    private String idSdmTerpilih = "";
    private String namaPraktisiTerpilih = "";

    public enum JenisSdm {
        DOKTER,
        PETUGAS
    }

    public static final class Mapping {
        private final String practitionerId;
        private final String namaPraktisi;

        private Mapping(String practitionerId, String namaPraktisi) {
            this.practitionerId = practitionerId;
            this.namaPraktisi = namaPraktisi;
        }

        public String getPractitionerId() {
            return practitionerId;
        }

        public String getNamaPraktisi() {
            return namaPraktisi;
        }
    }

    public SatuSehatMappingPractitioner(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        setBounds(java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds());
        tbMapping.setModel(tabMode);
        tbMapping.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tbMapping.setDefaultRenderer(Object.class, new WarnaTable());
        int[] widths = {95, 100, 180, 220, 220};
        for (int i = 0; i < widths.length; i++) {
            TableColumn column = tbMapping.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
        }
        txtPractitionerId.setDocument(new batasInput((byte) 64).getKata(txtPractitionerId));
        txtCari.setDocument(new batasInput((byte) 100).getKata(txtCari));
        tampil();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        internalFrame = new widget.InternalFrame();
        panelInput = new widget.PanelBiasa();
        labelPetugas = new widget.Label();
        labelDokter = new widget.Label();
        labelPractitionerId = new widget.Label();
        txtPractitionerId = new widget.TextBox();
        txtPetugas = new widget.TextBox();
        txtDokter = new widget.TextBox();
        btnPilihPractitioner = new widget.Button();
        btnPilihPetugas = new widget.Button();
        btnPilihDokter = new widget.Button();
        scroll = new widget.ScrollPane();
        tbMapping = new widget.Table();
        panelGlass8 = new widget.panelisi();
        panelGlass9 = new widget.panelisi();
        jPanel3 = new javax.swing.JPanel();
        labelCari = new widget.Label();
        labelRecord = new widget.Label();
        lblCount = new widget.Label();
        txtCari = new widget.TextBox();
        btnCari = new widget.Button();
        btnBaru = new widget.Button();
        btnSimpan = new widget.Button();
        btnHapus = new widget.Button();
        btnEdit = new widget.Button();
        btnPrint = new widget.Button();
        btnAll = new widget.Button();
        btnKeluar = new widget.Button();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);

        internalFrame.setBorder(javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)),
                "::[ Data Mapping Practitioner Satu Sehat ]::",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50)));
        internalFrame.setLayout(new BorderLayout(1, 1));

        panelInput.setLayout(null);
        panelInput.setPreferredSize(new Dimension(100, 44));
        labelPractitionerId.setText("ID Satu Sehat :");
        labelPractitionerId.setBounds(0, 10, 86, 23);
        panelInput.add(labelPractitionerId);
        txtPractitionerId.setEditable(false);
        txtPractitionerId.setHighlighter(null);
        txtPractitionerId.setBounds(89, 10, 150, 23);
        panelInput.add(txtPractitionerId);
        btnPilihPractitioner.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png")));
        btnPilihPractitioner.setToolTipText("Cari Practitioner SATUSEHAT berdasarkan NIK SDM terpilih");
        btnPilihPractitioner.setMnemonic('1');
        btnPilihPractitioner.setBounds(242, 10, 28, 23);
        btnPilihPractitioner.addActionListener(evt -> btnPilihPractitionerActionPerformed(evt));
        panelInput.add(btnPilihPractitioner);

        labelPetugas.setText("Petugas :");
        labelPetugas.setBounds(285, 10, 60, 23);
        panelInput.add(labelPetugas);
        txtPetugas.setEditable(false);
        txtPetugas.setHighlighter(null);
        txtPetugas.setBounds(345, 10, 150, 23);
        panelInput.add(txtPetugas);
        btnPilihPetugas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png")));
        btnPilihPetugas.setToolTipText("Pilih petugas lokal");
        btnPilihPetugas.setMnemonic('2');
        btnPilihPetugas.setBounds(498, 10, 28, 23);
        btnPilihPetugas.addActionListener(evt -> btnPilihPetugasActionPerformed(evt));
        panelInput.add(btnPilihPetugas);

        labelDokter.setText("Dokter :");
        labelDokter.setBounds(540, 10, 60, 23);
        panelInput.add(labelDokter);
        txtDokter.setEditable(false);
        txtDokter.setHighlighter(null);
        txtDokter.setBounds(600, 10, 150, 23);
        panelInput.add(txtDokter);
        btnPilihDokter.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/190.png")));
        btnPilihDokter.setToolTipText("Pilih dokter lokal");
        btnPilihDokter.setMnemonic('3');
        btnPilihDokter.setBounds(753, 10, 28, 23);
        btnPilihDokter.addActionListener(evt -> btnPilihDokterActionPerformed(evt));
        panelInput.add(btnPilihDokter);
        tbMapping.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        scroll.setViewportView(tbMapping);
        internalFrame.add(panelInput, BorderLayout.PAGE_START);
        internalFrame.add(scroll, BorderLayout.CENTER);

        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new Dimension(44, 100));
        jPanel3.setLayout(new BorderLayout(1, 1));
        panelGlass8.setPreferredSize(new Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));
        btnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png")));
        btnSimpan.setMnemonic('S');
        btnSimpan.setText("Simpan");
        btnSimpan.setToolTipText("Alt+S");
        btnSimpan.setPreferredSize(new Dimension(100, 30));
        btnSimpan.addActionListener(evt -> btnSimpanActionPerformed(evt));
        btnSimpan.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnSimpanKeyPressed(evt);
            }
        });
        panelGlass8.add(btnSimpan);

        btnBaru.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png")));
        btnBaru.setMnemonic('B');
        btnBaru.setText("Baru");
        btnBaru.setToolTipText("Alt+B");
        btnBaru.setPreferredSize(new Dimension(100, 30));
        btnBaru.addActionListener(evt -> btnBaruActionPerformed(evt));
        btnBaru.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnBaruKeyPressed(evt);
            }
        });
        panelGlass8.add(btnBaru);

        btnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png")));
        btnHapus.setMnemonic('H');
        btnHapus.setText("Hapus");
        btnHapus.setToolTipText("Alt+H");
        btnHapus.setPreferredSize(new Dimension(100, 30));
        btnHapus.addActionListener(evt -> btnHapusActionPerformed(evt));
        btnHapus.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnHapusKeyPressed(evt);
            }
        });
        panelGlass8.add(btnHapus);

        btnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png")));
        btnEdit.setMnemonic('G');
        btnEdit.setText("Ganti");
        btnEdit.setToolTipText("Alt+G");
        btnEdit.setPreferredSize(new Dimension(100, 30));
        btnEdit.addActionListener(evt -> btnEditActionPerformed(evt));
        btnEdit.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnEditKeyPressed(evt);
            }
        });
        panelGlass8.add(btnEdit);

        btnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png")));
        btnPrint.setMnemonic('T');
        btnPrint.setText("Cetak");
        btnPrint.setToolTipText("Alt+T");
        btnPrint.setPreferredSize(new Dimension(100, 30));
        btnPrint.addActionListener(evt -> btnPrintActionPerformed(evt));
        btnPrint.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnPrintKeyPressed(evt);
            }
        });
        panelGlass8.add(btnPrint);

        btnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png")));
        btnAll.setMnemonic('M');
        btnAll.setText("Semua");
        btnAll.setToolTipText("Alt+M");
        btnAll.setPreferredSize(new Dimension(100, 30));
        btnAll.addActionListener(evt -> btnAllActionPerformed(evt));
        btnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnAllKeyPressed(evt);
            }
        });
        panelGlass8.add(btnAll);

        btnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png")));
        btnKeluar.setMnemonic('K');
        btnKeluar.setText("Keluar");
        btnKeluar.setToolTipText("Alt+K");
        btnKeluar.setPreferredSize(new Dimension(100, 30));
        btnKeluar.addActionListener(evt -> btnKeluarActionPerformed(evt));
        btnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnKeluarKeyPressed(evt);
            }
        });
        panelGlass8.add(btnKeluar);
        jPanel3.add(panelGlass8, BorderLayout.CENTER);

        panelGlass9.setPreferredSize(new Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));
        labelCari.setText("Key Word :");
        labelCari.setPreferredSize(new Dimension(70, 23));
        panelGlass9.add(labelCari);
        txtCari.setPreferredSize(new Dimension(450, 23));
        txtCari.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                txtCariKeyPressed(evt);
            }
        });
        panelGlass9.add(txtCari);
        btnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        btnCari.setMnemonic('2');
        btnCari.setToolTipText("Alt+2");
        btnCari.setPreferredSize(new Dimension(28, 23));
        btnCari.addActionListener(evt -> btnCariActionPerformed(evt));
        btnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                btnCariKeyPressed(evt);
            }
        });
        panelGlass9.add(btnCari);
        labelRecord.setText("Record :");
        labelRecord.setPreferredSize(new Dimension(75, 23));
        panelGlass9.add(labelRecord);
        lblCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblCount.setText("0");
        lblCount.setPreferredSize(new Dimension(80, 23));
        panelGlass9.add(lblCount);
        jPanel3.add(panelGlass9, BorderLayout.PAGE_START);
        internalFrame.add(jPanel3, BorderLayout.PAGE_END);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(internalFrame, BorderLayout.CENTER);

        tbMapping.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbMappingMouseClicked(evt);
            }
        });
        tbMapping.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent evt) {
                tbMappingKeyReleased(evt);
            }
        });
        pack();
    }//GEN-END:initComponents

    private void btnCariActionPerformed(ActionEvent evt) {
        tampil();
    }

    private void btnPilihPractitionerActionPerformed(ActionEvent evt) {
        pilihReferensiPraktisi();
    }

    private void btnPilihPetugasActionPerformed(ActionEvent evt) {
        pilihSdmLokal(JenisSdm.PETUGAS);
    }

    private void btnPilihDokterActionPerformed(ActionEvent evt) {
        pilihSdmLokal(JenisSdm.DOKTER);
    }

    private void btnBaruActionPerformed(ActionEvent evt) {
        kosongkan();
    }

    private void btnSimpanActionPerformed(ActionEvent evt) {
        simpan();
    }

    private void btnHapusActionPerformed(ActionEvent evt) {
        hapus();
    }

    private void btnKeluarActionPerformed(ActionEvent evt) {
        dispose();
    }

    private void btnEditActionPerformed(ActionEvent evt) {
        simpan(true);
    }

    private void btnPrintActionPerformed(ActionEvent evt) {
        try {
            tbMapping.print();
        } catch (java.awt.print.PrinterException e) {
            JOptionPane.showMessageDialog(this, "Gagal mencetak data mapping: " + e.getMessage(),
                    "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnAllActionPerformed(ActionEvent evt) {
        txtCari.setText("");
        tampil();
    }

    private void btnCariKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            tampil();
        }
    }

    private void txtCariKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            tampil();
        }
    }

    private void tbMappingKeyReleased(KeyEvent evt) {
        if (tbMapping.getSelectedRow() >= 0
                && (evt.getKeyCode() == KeyEvent.VK_ENTER
                || evt.getKeyCode() == KeyEvent.VK_UP
                || evt.getKeyCode() == KeyEvent.VK_DOWN)) {
            pilihMapping();
        }
    }

    private void tbMappingMouseClicked(java.awt.event.MouseEvent evt) {
        pilihMapping();
    }

    private void btnSimpanKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            simpan();
        }
    }

    private void btnBaruKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            kosongkan();
        }
    }

    private void btnHapusKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            hapus();
        }
    }

    private void btnEditKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            simpan(true);
        }
    }

    private void btnPrintKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            btnPrintActionPerformed(null);
        }
    }

    private void btnAllKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            btnAllActionPerformed(null);
        }
    }

    private void btnKeluarKeyPressed(KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        }
    }

    private void tampil() {
        tabMode.setRowCount(0);
        if (koneksi == null) {
            JOptionPane.showMessageDialog(this, "Koneksi database SIMRS tidak tersedia.",
                    "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String sql = "SELECT jenis_sdm,id_sdm_lokal,nama_sdm_lokal,"
                + "practitioner_id_satusehat,nama_praktisi FROM " + TABLE
                + " WHERE jenis_sdm LIKE ? OR id_sdm_lokal LIKE ? "
                + "OR nama_sdm_lokal LIKE ? OR practitioner_id_satusehat LIKE ? "
                + "OR nama_praktisi LIKE ? ORDER BY jenis_sdm,id_sdm_lokal";
        String cari = "%" + txtCari.getText().trim() + "%";
        try (PreparedStatement statement = koneksi.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) {
                statement.setString(i, cari);
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    tabMode.addRow(new Object[]{
                        result.getString("jenis_sdm"),
                        result.getString("id_sdm_lokal"), result.getString("nama_sdm_lokal"),
                        result.getString("practitioner_id_satusehat"),
                        result.getString("nama_praktisi")
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Mapping Practitioner : " + e);
            JOptionPane.showMessageDialog(this, "Gagal memuat mapping practitioner: " + e.getMessage(),
                    "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
        }
        lblCount.setText(Integer.toString(tabMode.getRowCount()));
    }

    private void pilihMapping() {
        int row = tbMapping.getSelectedRow();
        if (row < 0) {
            return;
        }
        row = tbMapping.convertRowIndexToModel(row);
        jenisSdmTerpilih = JenisSdm.valueOf(tabMode.getValueAt(row, 0).toString());
        idSdmTerpilih = tabMode.getValueAt(row, 1).toString();
        String namaSdm = tabMode.getValueAt(row, 2).toString();
        txtPetugas.setText(jenisSdmTerpilih == JenisSdm.PETUGAS
                ? idSdmTerpilih + " - " + namaSdm : "");
        txtDokter.setText(jenisSdmTerpilih == JenisSdm.DOKTER
                ? idSdmTerpilih + " - " + namaSdm : "");
        txtPractitionerId.setText(tabMode.getValueAt(row, 3).toString());
        namaPraktisiTerpilih = tabMode.getValueAt(row, 4).toString();
    }

    private void pilihSdmLokal(JenisSdm jenisSdm) {
        try {
            List<String[]> dataSdm = cariDataSdmLokal(jenisSdm, "");
            if (dataSdm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Data " + jenisSdm.name().toLowerCase()
                        + " lokal tidak ditemukan.",
                        "Mapping Practitioner", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"ID Lokal", "Nama SDM Lokal", "NIK"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (String[] data : dataSdm) {
                model.addRow(data);
            }
            JTable tabelSdm = new JTable(model);
            tabelSdm.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
            tabelSdm.setRowSorter(sorter);
            JTextField txtFilterSdm = new JTextField();
            txtFilterSdm.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                private void filterData() {
                    String filter = txtFilterSdm.getText().trim();
                    sorter.setRowFilter(filter.isEmpty()
                            ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(filter)));
                }

                @Override
                public void insertUpdate(javax.swing.event.DocumentEvent event) {
                    filterData();
                }

                @Override
                public void removeUpdate(javax.swing.event.DocumentEvent event) {
                    filterData();
                }

                @Override
                public void changedUpdate(javax.swing.event.DocumentEvent event) {
                    filterData();
                }
            });
            JPanel panelCariSdm = new JPanel(new BorderLayout(5, 0));
            panelCariSdm.add(new JLabel("Cari kode, nama, atau NIK :"), BorderLayout.WEST);
            panelCariSdm.add(txtFilterSdm, BorderLayout.CENTER);
            JPanel panelPilihSdm = new JPanel(new BorderLayout(0, 5));
            panelPilihSdm.add(panelCariSdm, BorderLayout.NORTH);
            panelPilihSdm.add(new JScrollPane(tabelSdm), BorderLayout.CENTER);
            panelPilihSdm.setPreferredSize(new Dimension(720, 380));
            if (tabelSdm.getRowCount() > 0) {
                tabelSdm.setRowSelectionInterval(0, 0);
            }
            int pilihan = JOptionPane.showConfirmDialog(this, panelPilihSdm,
                    "Pilih " + jenisSdm.name(), JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);
            int baris = tabelSdm.getSelectedRow();
            if (pilihan == JOptionPane.OK_OPTION && baris >= 0) {
                int modelRow = tabelSdm.convertRowIndexToModel(baris);
                pilihSdmLokal(jenisSdm,
                        model.getValueAt(modelRow, 0).toString(),
                        model.getValueAt(modelRow, 1).toString());
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Mapping Practitioner : " + e);
            JOptionPane.showMessageDialog(this, "Gagal mencari data SDM lokal: " + e.getMessage(),
                    "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihReferensiPraktisi() {
        if (jenisSdmTerpilih == null || idSdmTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih dokter atau petugas lokal terlebih dahulu.",
                    "Mapping Practitioner", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nik;
        try {
            nik = ambilDataSdm(jenisSdmTerpilih, idSdmTerpilih)[1].trim();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat NIK SDM lokal: " + e.getMessage(),
                    "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!nik.matches("[0-9]{16}")) {
            JOptionPane.showMessageDialog(this,
                    "Data SDM lokal terpilih tidak memiliki NIK 16 digit.",
                    "Mapping Practitioner", JOptionPane.WARNING_MESSAGE);
            return;
        }
        java.awt.Frame parent = getOwner() instanceof java.awt.Frame
                ? (java.awt.Frame) getOwner() : null;
        SatuSehatReferensiPraktisi referensi
                = new SatuSehatReferensiPraktisi(parent, true);
        referensi.setNIKAwal(nik);
        referensi.setLocationRelativeTo(this);
        referensi.setVisible(true);

        if (!referensi.getIdPraktisiTerpilih().isEmpty()) {
            txtPractitionerId.setText(referensi.getIdPraktisiTerpilih());
            namaPraktisiTerpilih = referensi.getNamaPraktisiTerpilih();
        }
    }

    private void simpan() {
        simpan(false);
    }

    private void simpan(boolean perbarui) {
        if (jenisSdmTerpilih == null || idSdmTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih dokter atau petugas lokal terlebih dahulu.",
                    "Mapping Practitioner", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (namaPraktisiTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih Practitioner dari SATUSEHAT terlebih dahulu.",
                    "Mapping Practitioner", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            boolean berhasil = simpanAtauPerbarui(
                    jenisSdmTerpilih, idSdmTerpilih,
                    txtPractitionerId.getText(), namaPraktisiTerpilih, perbarui);
            if (berhasil) {
                JOptionPane.showMessageDialog(this, "Mapping practitioner berhasil disimpan.",
                        "Mapping Practitioner", JOptionPane.INFORMATION_MESSAGE);
                kosongkan();
                tampil();
            } else {
                JOptionPane.showMessageDialog(this, "Mapping gagal disimpan. Periksa duplikasi ID/IHS Number.",
                        "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Mapping Practitioner", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (jenisSdmTerpilih == null || idSdmTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih mapping yang akan dihapus.",
                    "Mapping Practitioner", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int pilihan = JOptionPane.showConfirmDialog(this,
                "Hapus mapping practitioner yang dipilih?", "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION);
        if (pilihan == JOptionPane.YES_OPTION) {
            String sql = "DELETE FROM " + TABLE + " WHERE jenis_sdm=? AND id_sdm_lokal=?";
            try (PreparedStatement statement = koneksi.prepareStatement(sql)) {
                statement.setString(1, jenisSdmTerpilih.name());
                statement.setString(2, idSdmTerpilih);
                statement.executeUpdate();
                kosongkan();
                tampil();
            } catch (java.sql.SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menghapus mapping practitioner: " + e.getMessage(),
                        "Mapping Practitioner", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void kosongkan() {
        jenisSdmTerpilih = null;
        idSdmTerpilih = "";
        namaPraktisiTerpilih = "";
        txtPetugas.setText("");
        txtDokter.setText("");
        txtPractitionerId.setText("");
        tbMapping.clearSelection();
    }

    private void pilihSdmLokal(JenisSdm jenisSdm, String id, String nama) {
        jenisSdmTerpilih = jenisSdm;
        idSdmTerpilih = id;
        txtPetugas.setText(jenisSdm == JenisSdm.PETUGAS ? id + " - " + nama : "");
        txtDokter.setText(jenisSdm == JenisSdm.DOKTER ? id + " - " + nama : "");
        txtPractitionerId.setText("");
        namaPraktisiTerpilih = "";
    }

    public boolean simpanAtauPerbarui(JenisSdm jenisSdm, String idSdmLokal,
            String practitionerId, String namaPraktisi) {
        return simpanAtauPerbarui(jenisSdm, idSdmLokal,
                practitionerId, namaPraktisi, true);
    }

    private boolean simpanAtauPerbarui(JenisSdm jenisSdm, String idSdmLokal,
            String practitionerId, String namaPraktisi, boolean perbarui) {
        if (jenisSdm == null) {
            throw new IllegalArgumentException("Jenis SDM wajib dipilih.");
        }

        String idLokal = wajibIsi(idSdmLokal, "ID SDM lokal");
        String[] dataSdm;
        try {
            dataSdm = ambilDataSdm(jenisSdm, idLokal);
        } catch (Exception e) {
            throw new IllegalArgumentException("Data SDM lokal tidak ditemukan: " + e.getMessage(), e);
        }
        String idPractitioner = wajibIsi(practitionerId, "IHS Number");
        String nama = wajibIsi(namaPraktisi, "Nama praktisi");
        String namaSdm = wajibIsi(dataSdm[0], "Nama SDM lokal");
        periksaPanjang(idLokal, 20, "ID SDM lokal");
        periksaPanjang(namaSdm, 150, "Nama SDM lokal");
        periksaPanjang(idPractitioner, 64, "IHS Number");
        periksaPanjang(nama, 150, "Nama praktisi");

        String jenis = jenisSdm.name();
        String cariId = "SELECT 1 FROM " + TABLE
                + " WHERE jenis_sdm=? AND id_sdm_lokal=?";
        if (koneksi == null) {
            throw new IllegalStateException("Koneksi database SIMRS tidak tersedia.");
        }
        String cariPractitioner = "SELECT 1 FROM " + TABLE
                + " WHERE practitioner_id_satusehat=? "
                + "AND NOT (jenis_sdm=? AND id_sdm_lokal=?)";
        try (PreparedStatement cari = koneksi.prepareStatement(cariPractitioner)) {
            cari.setString(1, idPractitioner);
            cari.setString(2, jenis);
            cari.setString(3, idLokal);
            try (ResultSet result = cari.executeQuery()) {
                if (result.next()) {
                    throw new IllegalStateException(
                            "IHS Number tersebut sudah digunakan oleh mapping SDM lain. "
                            + "Periksa data mapping yang sudah tersimpan.");
                }
            }
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Gagal memeriksa duplikasi mapping Practitioner: " + e.getMessage(), e);
        }

        try (PreparedStatement cari = koneksi.prepareStatement(cariId)) {
            cari.setString(1, jenis);
            cari.setString(2, idLokal);
            try (ResultSet result = cari.executeQuery()) {
                boolean mappingLokalSudahAda = result.next();
                if (mappingLokalSudahAda && !perbarui) {
                    throw new IllegalStateException(
                            "Dokter atau petugas lokal ini sudah memiliki mapping Practitioner. "
                            + "Pilih mapping yang tersimpan lalu gunakan Ganti untuk memperbaruinya.");
                }
                if (!mappingLokalSudahAda && perbarui) {
                    throw new IllegalStateException(
                            "Mapping Practitioner lokal tidak ditemukan. Gunakan Simpan untuk "
                            + "menambahkan mapping baru.");
                }
                if (mappingLokalSudahAda) {
                    String update = "UPDATE " + TABLE
                            + " SET nama_sdm_lokal=?,practitioner_id_satusehat=?,nama_praktisi=? "
                            + "WHERE jenis_sdm=? AND id_sdm_lokal=?";
                    try (PreparedStatement statement = koneksi.prepareStatement(update)) {
                        statement.setString(1, namaSdm);
                        statement.setString(2, idPractitioner);
                        statement.setString(3, nama);
                        statement.setString(4, jenis);
                        statement.setString(5, idLokal);
                        statement.executeUpdate();
                    }
                } else {
                    String insert = "INSERT INTO " + TABLE
                            + " (jenis_sdm,id_sdm_lokal,nama_sdm_lokal,"
                            + "practitioner_id_satusehat,nama_praktisi) VALUES (?,?,?,?,?)";
                    try (PreparedStatement statement = koneksi.prepareStatement(insert)) {
                        statement.setString(1, jenis);
                        statement.setString(2, idLokal);
                        statement.setString(3, namaSdm);
                        statement.setString(4, idPractitioner);
                        statement.setString(5, nama);
                        statement.executeUpdate();
                    }
                }
            }
        } catch (java.sql.SQLException e) {
            if ("23000".equals(e.getSQLState()) && e.getErrorCode() == 1062) {
                throw new IllegalStateException(
                        "IHS Number tersebut sudah digunakan oleh mapping SDM lain. "
                        + "Periksa data mapping yang sudah tersimpan.", e);
            }
            throw new IllegalStateException(
                    "Gagal menyimpan mapping Practitioner ke database: " + e.getMessage(), e);
        }

        return true;
    }

    private String[] ambilDataSdm(JenisSdm jenisSdm, String idSdmLokal)
            throws Exception {
        if (koneksi == null) {
            throw new IllegalStateException("Koneksi database SIMRS tidak tersedia.");
        }
        String sql = jenisSdm == JenisSdm.DOKTER
                ? "SELECT dokter.nm_dokter AS nama,IFNULL(pegawai.no_ktp,'') AS nik "
                + "FROM dokter LEFT JOIN pegawai ON pegawai.nik=dokter.kd_dokter "
                + "WHERE dokter.kd_dokter=?"
                : "SELECT petugas.nama AS nama,IFNULL(pegawai.no_ktp,'') AS nik "
                + "FROM petugas LEFT JOIN pegawai ON pegawai.nik=petugas.nip "
                + "WHERE petugas.nip=?";
        try (PreparedStatement statement = koneksi.prepareStatement(sql)) {
            statement.setString(1, idSdmLokal);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalArgumentException("Data SDM tidak ditemukan.");
                }
                return new String[]{result.getString("nama"), result.getString("nik")};
            }
        }
    }

    private List<String[]> cariDataSdmLokal(JenisSdm jenisSdm, String kataKunci)
            throws Exception {
        if (koneksi == null) {
            throw new IllegalStateException("Koneksi database SIMRS tidak tersedia.");
        }
        String sql = jenisSdm == JenisSdm.DOKTER
                ? "SELECT dokter.kd_dokter AS id,dokter.nm_dokter AS nama,"
                + "IFNULL(pegawai.no_ktp,'') AS nik FROM dokter "
                + "LEFT JOIN pegawai ON pegawai.nik=dokter.kd_dokter "
                + "WHERE dokter.kd_dokter LIKE ? OR dokter.nm_dokter LIKE ? "
                + "ORDER BY dokter.nm_dokter"
                : "SELECT petugas.nip AS id,petugas.nama AS nama,"
                + "IFNULL(pegawai.no_ktp,'') AS nik FROM petugas "
                + "LEFT JOIN pegawai ON pegawai.nik=petugas.nip "
                + "WHERE petugas.nip LIKE ? OR petugas.nama LIKE ? "
                + "ORDER BY petugas.nama";
        String cari = "%" + kataKunci + "%";
        List<String[]> data = new ArrayList<>();
        try (PreparedStatement statement = koneksi.prepareStatement(sql)) {
            statement.setString(1, cari);
            statement.setString(2, cari);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    data.add(new String[]{
                        result.getString("id"), result.getString("nama"),
                        result.getString("nik")
                    });
                }
            }
        }
        return data;
    }

    public static Mapping cari(JenisSdm jenisSdm, String idSdmLokal) {
        if (jenisSdm == null) {
            throw new IllegalArgumentException("Jenis SDM wajib dipilih.");
        }
        String idLokal = wajibIsi(idSdmLokal, "ID SDM lokal");
        String sql = "SELECT practitioner_id_satusehat,nama_praktisi FROM " + TABLE
                + " WHERE jenis_sdm=? AND id_sdm_lokal=?";
        Connection connection = koneksiDB.condb();
        if (connection == null) {
            throw new IllegalStateException("Koneksi database SIMRS tidak tersedia.");
        }
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, jenisSdm.name());
            statement.setString(2, idLokal);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                String practitionerId = result.getString("practitioner_id_satusehat");
                String namaPraktisi = result.getString("nama_praktisi");
                if (practitionerId == null || practitionerId.trim().isEmpty()) {
                    return null;
                }
                return new Mapping(practitionerId, namaPraktisi);
            }
        } catch (java.sql.SQLException e) {
            throw new IllegalStateException(
                    "Gagal membaca mapping Practitioner dari database: " + e.getMessage(), e);
        }
    }

    private static String wajibIsi(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " wajib diisi.");
        }
        return value.trim();
    }

    private static void periksaPanjang(String value, int panjangMaksimum,
            String field) {
        if (value != null && value.length() > panjangMaksimum) {
            throw new IllegalArgumentException(
                    field + " melebihi " + panjangMaksimum + " karakter.");
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button btnBaru;
    private widget.Button btnAll;
    private widget.Button btnCari;
    private widget.Button btnEdit;
    private widget.Button btnHapus;
    private widget.Button btnKeluar;
    private widget.Button btnPilihDokter;
    private widget.Button btnPilihPetugas;
    private widget.Button btnPilihPractitioner;
    private widget.Button btnPrint;
    private widget.Button btnSimpan;
    private widget.InternalFrame internalFrame;
    private javax.swing.JPanel jPanel3;
    private widget.Label labelCari;
    private widget.Label labelRecord;
    private widget.Label labelPractitionerId;
    private widget.Label labelDokter;
    private widget.Label labelPetugas;
    private widget.Label lblCount;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.PanelBiasa panelInput;
    private widget.ScrollPane scroll;
    private widget.Table tbMapping;
    private widget.TextBox txtCari;
    private widget.TextBox txtDokter;
    private widget.TextBox txtPetugas;
    private widget.TextBox txtPractitionerId;
    // End of variables declaration//GEN-END:variables
}
