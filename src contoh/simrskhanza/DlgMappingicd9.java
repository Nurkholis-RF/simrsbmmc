/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

 /*
 * DlgMappingICD9.java
 *
 * Created on Nov 04, 2025, 12:22:23 AM
 */
package simrskhanza;

import bridging.ApiSNOMED;
import com.fasterxml.jackson.databind.JsonNode;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JWindow;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 *
 * @author dosen
 */
public final class DlgMappingicd9 extends javax.swing.JDialog {

    private final DefaultTableModel tabMode;
    private Connection koneksi = koneksiDB.condb();
    private sekuel Sequel = new sekuel();
    private validasi Valid = new validasi();
    private PreparedStatement ps;
    private ResultSet rs;
    private int i = 0;

    // SNOMED CT Integration
    private ApiSNOMED snomedService;
    private JPopupMenu snomedPopup;
    private JList<String> snomedList;
    private DefaultListModel<String> snomedListModel;
    private int currentEditingRow = -1;
    private JsonNode currentSnomedResults;
    private SwingWorker<ApiSNOMED.SnomedSearchResult, Void> searchWorker;
    // Add these instance variables
    private JWindow currentLoadingPopup;
    private JLabel loadingLabel;

    /**
     * Creates new form DlgKtgPerawatan
     *
     * @param parent
     * @param modal
     */
    public DlgMappingicd9(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10, 10);
        setSize(459, 539);

        // Initialize SNOMED service
        snomedService = new ApiSNOMED();

        // Initialize SNOMED autocomplete components
        initSnomedAutocomplete();

        // Updated table with SNOMED columns
        Object[] row = {"Kode ICD 9", "Nama ICD 9", "SNOMED Code", "SNOMED Display"};
        tabMode = new DefaultTableModel(null, row) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                // Column 0 (checkbox) and column 4 (SNOMED Display) are editable
                return colIndex == 0 || colIndex == 3;
            }

            Class[] types = new Class[]{
                java.lang.Object.class,
                java.lang.Object.class,
                java.lang.Object.class, // SNOMED Code
                java.lang.Object.class // SNOMED Display (editable)
            };

            @Override
            public Class getColumnClass(int columnIndex) {
                return types[columnIndex];
            }
        };

        tbKategori.setModel(tabMode);
        tbKategori.setPreferredScrollableViewportSize(new Dimension(680, 500));
        tbKategori.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        // Set column widths
        for (i = 0; i < 4; i++) {
            TableColumn column = tbKategori.getColumnModel().getColumn(i);
            if (i == 0) {
                column.setPreferredWidth(100); // Kode Kategori
            } else if (i == 1) {
                column.setPreferredWidth(400); // Nama Kategori
            } else if (i == 2) {
                column.setPreferredWidth(120); // SNOMED Code
            } else if (i == 3) {
                column.setPreferredWidth(240); // SNOMED Display (editable)
            }
        }
        tbKategori.setDefaultRenderer(Object.class, new WarnaTable());

        // Add cell editor listener for SNOMED Display column
        tbKategori.getModel().addTableModelListener(e -> {
            if (e.getColumn() == 3 && e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int rowx = e.getFirstRow();
                if (rowx >= 0) {
                    onSnomedDisplayEdit(rowx);
                }
            }
        });

        TKd.setDocument(new batasInput((byte) 5).getKata(TKd));
        TNm.setDocument(new batasInput((byte) 30).getKata(TNm));
        TCari.setDocument(new batasInput((byte) 100).getKata(TCari));
        if (koneksiDB.CARICEPAT().equals("aktif")) {
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (TCari.getText().length() > 2) {
                        tampil();
                    }
                }
            });
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbKategori = new widget.Table();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        BtnSimpan = new widget.Button();
        BtnBatal = new widget.Button();
        BtnHapus = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel6 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();
        BtnAll = new widget.Button();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        panelGlass2 = new widget.panelisi();
        jLabel3 = new widget.Label();
        jLabel4 = new widget.Label();
        TKd = new widget.TextBox();
        TNm = new widget.TextBox();
        SnomedCode = new widget.TextBox();
        SnomedDisplay = new widget.TextBox();
        jLabel11 = new widget.Label();
        cmblimit = new widget.ComboBox();
        jLabel12 = new widget.Label();
        cmbstatus = new widget.ComboBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Mapping ICD 9 ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbKategori.setToolTipText("Silahkan klik untuk memilih data yang mau diedit ataupun dihapus");
        tbKategori.setName("tbKategori"); // NOI18N
        tbKategori.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tbKategoriMouseClicked(evt);
            }
        });
        tbKategori.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                tbKategoriKeyPressed(evt);
            }
        });
        Scroll.setViewportView(tbKategori);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        BtnSimpan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/save-16x16.png"))); // NOI18N
        BtnSimpan.setMnemonic('S');
        BtnSimpan.setText("Simpan");
        BtnSimpan.setToolTipText("Alt+S");
        BtnSimpan.setName("BtnSimpan"); // NOI18N
        BtnSimpan.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnSimpanActionPerformed(evt);
            }
        });
        BtnSimpan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnSimpanKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnSimpan);

        BtnBatal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Cancel-2-16x16.png"))); // NOI18N
        BtnBatal.setMnemonic('B');
        BtnBatal.setText("Baru");
        BtnBatal.setToolTipText("Alt+B");
        BtnBatal.setName("BtnBatal"); // NOI18N
        BtnBatal.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnBatal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnBatalActionPerformed(evt);
            }
        });
        BtnBatal.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnBatalKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnBatal);

        BtnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/stop_f2.png"))); // NOI18N
        BtnHapus.setMnemonic('H');
        BtnHapus.setText("Hapus");
        BtnHapus.setToolTipText("Alt+H");
        BtnHapus.setName("BtnHapus"); // NOI18N
        BtnHapus.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnHapusActionPerformed(evt);
            }
        });
        BtnHapus.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnHapusKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnHapus);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKeluarActionPerformed(evt);
            }
        });
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        panelGlass8.add(BtnKeluar);

        jPanel3.add(panelGlass8, java.awt.BorderLayout.CENTER);

        panelGlass9.setName("panelGlass9"); // NOI18N
        panelGlass9.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass9.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel6.setText("Key Word :");
        jLabel6.setName("jLabel6"); // NOI18N
        jLabel6.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel6);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(250, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('1');
        BtnCari.setToolTipText("Alt+1");
        BtnCari.setName("BtnCari"); // NOI18N
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnCariActionPerformed(evt);
            }
        });
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
            public void keyReleased(java.awt.event.KeyEvent evt) {
                BtnCariKeyReleased(evt);
            }
        });
        panelGlass9.add(BtnCari);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('2');
        BtnAll.setToolTipText("Alt+2");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnAll.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnAllActionPerformed(evt);
            }
        });
        BtnAll.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnAllKeyPressed(evt);
            }
        });
        panelGlass9.add(BtnAll);

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass9.add(jLabel7);

        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(50, 23));
        panelGlass9.add(LCount);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        panelGlass2.setName("panelGlass2"); // NOI18N
        panelGlass2.setPreferredSize(new java.awt.Dimension(240, 47));
        panelGlass2.setLayout(null);

        jLabel3.setText("Kode ICD 9 :");
        jLabel3.setName("jLabel3"); // NOI18N
        panelGlass2.add(jLabel3);
        jLabel3.setBounds(0, 12, 80, 23);

        jLabel4.setText("Nama ICD 9 :");
        jLabel4.setName("jLabel4"); // NOI18N
        panelGlass2.add(jLabel4);
        jLabel4.setBounds(160, 10, 80, 23);

        TKd.setHighlighter(null);
        TKd.setName("TKd"); // NOI18N
        TKd.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TKdKeyPressed(evt);
            }
        });
        panelGlass2.add(TKd);
        TKd.setBounds(90, 10, 70, 23);

        TNm.setName("TNm"); // NOI18N
        TNm.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TNmKeyPressed(evt);
            }
        });
        panelGlass2.add(TNm);
        TNm.setBounds(246, 12, 300, 23);

        SnomedCode.setHighlighter(null);
        SnomedCode.setName("SnomedCode"); // NOI18N
        SnomedCode.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SnomedCodeKeyPressed(evt);
            }
        });
        panelGlass2.add(SnomedCode);
        SnomedCode.setBounds(550, 10, 80, 23);

        SnomedDisplay.setName("SnomedDisplay"); // NOI18N
        SnomedDisplay.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                SnomedDisplayKeyPressed(evt);
            }
        });
        panelGlass2.add(SnomedDisplay);
        SnomedDisplay.setBounds(630, 10, 215, 23);

        jLabel11.setText("Limit :");
        jLabel11.setName("jLabel11"); // NOI18N
        jLabel11.setPreferredSize(new java.awt.Dimension(55, 23));
        panelGlass2.add(jLabel11);
        jLabel11.setBounds(850, 10, 50, 23);

        cmblimit.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "50", "100", "200", "1000", "All" }));
        cmblimit.setName("cmblimit"); // NOI18N
        cmblimit.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass2.add(cmblimit);
        cmblimit.setBounds(900, 10, 80, 23);

        jLabel12.setText("Status :");
        jLabel12.setName("jLabel12"); // NOI18N
        jLabel12.setPreferredSize(new java.awt.Dimension(55, 23));
        panelGlass2.add(jLabel12);
        jLabel12.setBounds(980, 10, 50, 23);

        cmbstatus.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Semua", "Belum", "Sudah" }));
        cmbstatus.setName("cmbstatus"); // NOI18N
        cmbstatus.setPreferredSize(new java.awt.Dimension(80, 23));
        panelGlass2.add(cmbstatus);
        cmbstatus.setBounds(1030, 10, 80, 23);

        internalFrame1.add(panelGlass2, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void TKdKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TKdKeyPressed
        Valid.pindah(evt, TCari, TNm, TCari);
}//GEN-LAST:event_TKdKeyPressed

    private void TNmKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TNmKeyPressed
        Valid.pindah(evt, TKd, BtnSimpan);
}//GEN-LAST:event_TNmKeyPressed

    private void BtnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnSimpanActionPerformed
        if (!BtnSimpan.isEnabled()) {
            return;
        }
        String inputKodeIcd9 = TKd.getText().trim();
        String inputNamaIcd9 = TNm.getText().trim();

        if (inputKodeIcd9.isEmpty()) {
            Valid.textKosong(TKd, "kode icd9");
            return;
        }
        if (inputNamaIcd9.isEmpty()) {
            Valid.textKosong(TNm, "nama icd9");
            return;
        }

        if (Sequel.cariInteger("SELECT COUNT(kode) FROM icd9 WHERE kode = ?", inputKodeIcd9) == 0) {
            JOptionPane.showMessageDialog(null, "Kode ICD9 tidak terdaftar di master ICD9!");
            return;
        }

        try {
            int totalRows = tbKategori.getRowCount();
            if (totalRows == 0) {
                JOptionPane.showMessageDialog(null, "Tidak ada data SNOMED di tabel!");
                return;
            }

            int berhasilSimpan = 0;
            int berhasilUpdate = 0;
            int gagal = 0;
            int dilewati = 0;

            BtnSimpan.setEnabled(false);

            for (int row = 0; row < totalRows; row++) {
                try {
                    Object icd9Obj = tbKategori.getValueAt(row, 0);  // Kolom 0: ICD-9
                    Object namaObj = tbKategori.getValueAt(row, 1); // Kolom 1: Nama ICD-9 (opsional)
                    Object codeObj = tbKategori.getValueAt(row, 2); // Kolom 2: SNOMED Code
                    Object displayObj = tbKategori.getValueAt(row, 3); // Kolom 3: SNOMED Display

                    // Ambil nilai dengan aman
                    String icd9 = (icd9Obj == null) ? "" : icd9Obj.toString().trim();
                    String snomedCode = (codeObj == null) ? "" : codeObj.toString().trim();
                    String snomedDisplay = (displayObj == null) ? "" : displayObj.toString().trim();

                    // Skip jika kosong
                    if (icd9.isEmpty() || snomedCode.isEmpty() || snomedDisplay.isEmpty()) {
                        dilewati++;
                        continue;
                    }

                    // Validasi: pastikan ICD-9 ini ada di master
                    if (Sequel.cariInteger("SELECT COUNT(kode) FROM icd9 WHERE kode = ?", icd9) == 0) {
                        gagal++;
                        System.err.println("Error baris " + row + ": ICD-9 '" + icd9 + "' tidak ditemukan di master.");
                        continue;
                    }

                    // Cek apakah sudah ada di database
                    int count = Sequel.cariInteger(
                            "SELECT COUNT(*) FROM mapping_snomed_icd9 WHERE icd9 = ?",
                            icd9
                    );

                    if (count > 0) {
                        // UPDATE
                        Sequel.mengedit("mapping_snomed_icd9",
                                "icd9=?", // WHERE
                                "kd_snomed=?, display=?, system=?",
                                4,
                                new String[]{
                                    snomedCode,
                                    snomedDisplay,
                                    "http://snomed.info/sct",
                                    icd9
                                }
                        );
                        berhasilUpdate++;
                    } else {
                        // INSERT
                        if (Sequel.menyimpantf("mapping_snomed_icd9",
                                "?, ?, ?, ?",
                                "Kode ICD9",
                                4,
                                new String[]{
                                    snomedCode,
                                    snomedDisplay,
                                    icd9,
                                    "http://snomed.info/sct"
                                })) {
                            berhasilSimpan++;
                        } else {
                            gagal++;
                        }
                    }
                } catch (Exception e) {
                    gagal++;
                    System.err.println("Error baris " + row + ": " + e.getMessage());
                }
            }

            String pesan = "Proses Selesai!\n"
                    + "Total baris: " + totalRows + "\n"
                    + "Berhasil Simpan: " + berhasilSimpan + "\n"
                    + "Berhasil Update: " + berhasilUpdate + "\n"
                    + "Dilewati (kosong): " + dilewati + "\n"
                    + "Gagal: " + gagal;

            JOptionPane.showMessageDialog(null, pesan);
            tampil();
            emptTeks();

        } catch (Exception e) {
            System.err.println("Error umum saat menyimpan mapping ICD9: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Terjadi kesalahan sistem. Lihat log untuk detail.");
        } finally {
            BtnSimpan.setEnabled(true);
        }
}//GEN-LAST:event_BtnSimpanActionPerformed

    private void BtnSimpanKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnSimpanKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnSimpanActionPerformed(null);
        } else {
            Valid.pindah(evt, TNm, BtnBatal);
        }
}//GEN-LAST:event_BtnSimpanKeyPressed

    private void BtnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnBatalActionPerformed
        emptTeks();
}//GEN-LAST:event_BtnBatalActionPerformed

    private void BtnBatalKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnBatalKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            emptTeks();
        } else {
            Valid.pindah(evt, BtnSimpan, BtnHapus);
        }
}//GEN-LAST:event_BtnBatalKeyPressed

    private void BtnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnHapusActionPerformed
        for (i = 0; i < tbKategori.getRowCount(); i++) {
            if (tbKategori.getValueAt(i, 0).toString().equals("true")) {
                Sequel.meghapus("mapping_snomed_icd9", "icd9", tbKategori.getValueAt(i, 0).toString());
            }
        }
        tampil();
        emptTeks();
}//GEN-LAST:event_BtnHapusActionPerformed

    private void BtnHapusKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnHapusKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnHapusActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnBatal, BtnSimpan);
        }
}//GEN-LAST:event_BtnHapusKeyPressed

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
}//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        } else {
            Valid.pindah(evt, BtnSimpan, TCari);
        }
}//GEN-LAST:event_BtnKeluarKeyPressed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_ENTER) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCari.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_UP) {
            tbKategori.requestFocus();
        }
}//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        tampil();
}//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, TCari, BtnAll);
        }
}//GEN-LAST:event_BtnCariKeyPressed

    private void BtnCariKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyReleased
        // TODO add your handling code here:
}//GEN-LAST:event_BtnCariKeyReleased

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        tampil();
        emptTeks();
}//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnAllActionPerformed(null);
        } else {
            Valid.pindah(evt, BtnCari, TKd);
        }
}//GEN-LAST:event_BtnAllKeyPressed

    private void tbKategoriMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tbKategoriMouseClicked
        if (tabMode.getRowCount() != 0) {
            try {
                getData();
            } catch (java.lang.NullPointerException e) {
            }
        }
}//GEN-LAST:event_tbKategoriMouseClicked

    private void tbKategoriKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_tbKategoriKeyPressed
        if (tabMode.getRowCount() != 0) {
            if ((evt.getKeyCode() == KeyEvent.VK_ENTER) || (evt.getKeyCode() == KeyEvent.VK_UP) || (evt.getKeyCode() == KeyEvent.VK_DOWN)) {
                try {
                    getData();
                } catch (java.lang.NullPointerException e) {
                }
            } else if (evt.getKeyCode() == KeyEvent.VK_SHIFT) {
                TCari.setText("");
                TCari.requestFocus();
            }
        }
}//GEN-LAST:event_tbKategoriKeyPressed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        tampil();
    }//GEN-LAST:event_formWindowOpened

    private void SnomedCodeKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SnomedCodeKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SnomedCodeKeyPressed

    private void SnomedDisplayKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_SnomedDisplayKeyPressed
        // TODO add your handling code here:
    }//GEN-LAST:event_SnomedDisplayKeyPressed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            DlgMappingicd9 dialog = new DlgMappingicd9(new javax.swing.JFrame(), true);
            dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    System.exit(0);
                }
            });
            dialog.setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private widget.Button BtnAll;
    private widget.Button BtnBatal;
    private widget.Button BtnCari;
    private widget.Button BtnHapus;
    private widget.Button BtnKeluar;
    private widget.Button BtnSimpan;
    private widget.Label LCount;
    private widget.ScrollPane Scroll;
    private widget.TextBox SnomedCode;
    private widget.TextBox SnomedDisplay;
    private widget.TextBox TCari;
    private widget.TextBox TKd;
    private widget.TextBox TNm;
    private widget.ComboBox cmblimit;
    private widget.ComboBox cmbstatus;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel11;
    private widget.Label jLabel12;
    private widget.Label jLabel3;
    private widget.Label jLabel4;
    private widget.Label jLabel6;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private widget.panelisi panelGlass2;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private widget.Table tbKategori;
    // End of variables declaration//GEN-END:variables

    private void tampil() {
        Valid.tabelKosong(tabMode);
        try {
            // Baca nilai limit dari cmblimit
            String limitValue = "50"; // default
            if (cmblimit.getSelectedItem() != null) {
                limitValue = cmblimit.getSelectedItem().toString();
            }

            // Baca nilai status dari cmbstatus
            String statusValue = "Semua"; // default
            if (cmbstatus.getSelectedItem() != null) {
                statusValue = cmbstatus.getSelectedItem().toString();
            }

            StringBuilder sql = new StringBuilder();
            sql.append("SELECT \n");
            sql.append("    icd9.kode,\n");
            sql.append("    icd9.deskripsi_panjang,\n");
            sql.append("    mapping_snomed_icd9.kd_snomed,\n");
            sql.append("    mapping_snomed_icd9.display\n");
            sql.append("FROM \n");
            sql.append("    icd9\n");
            sql.append("    LEFT JOIN prosedur_pasien ON icd9.kode = prosedur_pasien.kode\n");
            sql.append("    LEFT JOIN mapping_snomed_icd9 ON icd9.kode = mapping_snomed_icd9.icd9\n");
            sql.append("WHERE \n");
            sql.append("    (icd9.kode LIKE ? \n");
            sql.append("    OR icd9.deskripsi_panjang LIKE ? \n");
            sql.append("    OR mapping_snomed_icd9.display LIKE ?) \n");

            if ("Sudah".equalsIgnoreCase(statusValue)) {
                sql.append("    AND mapping_snomed_icd9.kd_snomed IS NOT NULL \n");
                sql.append("    AND mapping_snomed_icd9.display IS NOT NULL \n");
                sql.append("    AND mapping_snomed_icd9.kd_snomed != '' \n");
                sql.append("    AND mapping_snomed_icd9.display != '' \n");
            } else if ("Belum".equalsIgnoreCase(statusValue)) {
                sql.append("    AND (mapping_snomed_icd9.kd_snomed IS NULL \n");
                sql.append("    OR mapping_snomed_icd9.display IS NULL \n");
                sql.append("    OR mapping_snomed_icd9.kd_snomed = '' \n");
                sql.append("    OR mapping_snomed_icd9.display = '') \n");
            }
            sql.append("GROUP BY \n");
            sql.append("    icd9.kode, icd9.deskripsi_panjang, mapping_snomed_icd9.kd_snomed, mapping_snomed_icd9.display\n");
            sql.append("ORDER BY \n");
            sql.append("    COUNT(prosedur_pasien.no_rawat) DESC, icd9.kode ASC\n");

            if (!"All".equalsIgnoreCase(limitValue)) {
                try {
                    int limitInt = Integer.parseInt(limitValue);
                    sql.append("LIMIT ").append(limitInt);
                } catch (NumberFormatException e) {
                    sql.append("LIMIT 50"); // fallback aman
                }
            }

            ps = koneksi.prepareStatement(sql.toString());
            try {
                String cari = "%" + TCari.getText().trim() + "%";
                ps.setString(1, cari);
                ps.setString(2, cari);
                ps.setString(3, cari);
                rs = ps.executeQuery();
                while (rs.next()) {
                    tabMode.addRow(new Object[]{
                        rs.getString(1), // kode icd9
                        rs.getString(2), // deskripsi
                        rs.getString(3), // snomed code
                        rs.getString(4) // snomed display
                    });
                }
            } catch (Exception e) {
                System.out.println("Error eksekusi query: " + e);
            } finally {
                if (rs != null) {
                    try {
                        rs.close();
                    } catch (Exception ignored) {
                    }
                }
                if (ps != null) {
                    try {
                        ps.close();
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi : " + e);
        }
        LCount.setText("" + tabMode.getRowCount());
    }

    private void getData() {
        int row = tbKategori.getSelectedRow();
        if (row != -1) {
            TKd.setText(tbKategori.getValueAt(row, 0).toString());
            TNm.setText(tbKategori.getValueAt(row, 1).toString());
            SnomedCode.setText(tbKategori.getValueAt(row, 2).toString());
            SnomedDisplay.setText(tbKategori.getValueAt(row, 3).toString());
        }
    }

    public void emptTeks() {
        TKd.setText("");
        TNm.setText("");
        SnomedCode.setText("");
        SnomedDisplay.setText("");
        TCari.setText("");
        TKd.requestFocus();
//        Valid.autoNomer(tabMode, "KP", 3, TKd);
    }

    public JTable getTable() {
        return tbKategori;
    }

    /**
     * Initialize SNOMED autocomplete popup with professional styling
     */
    private void initSnomedAutocomplete() {
        snomedListModel = new DefaultListModel<>();
        snomedList = new JList<>(snomedListModel);
        snomedList.setVisibleRowCount(8);
        snomedList.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        snomedList.setBackground(Color.WHITE);
        snomedList.setSelectionBackground(new Color(51, 153, 255));
        snomedList.setSelectionForeground(Color.WHITE);
        snomedList.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));

        // Custom cell renderer for better appearance
        snomedList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value != null) {
                    String text = value.toString();
                    // Format: "Code - Display"
                    if (text.contains(" - ")) {
                        String[] parts = text.split(" - ", 2);
                        label.setText("<html><b>" + parts[0] + "</b> - " + parts[1] + "</html>");
                    }
                }

                label.setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
                return label;
            }
        });

        // Handle selection from popup
        snomedList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) { // Single click for selection
                    selectSnomedFromPopup();
                }
            }
        });

        // Handle keyboard selection
        snomedList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent evt) {
                switch (evt.getKeyCode()) {
                    case KeyEvent.VK_ENTER:
                        selectSnomedFromPopup();
                        break;
                    case KeyEvent.VK_ESCAPE:
                        hideSnomedPopup();
                        break;
                    case KeyEvent.VK_UP:
                        if (snomedList.getSelectedIndex() == 0) {
                            evt.consume(); // Prevent going beyond first item
                        }
                        break;
                    case KeyEvent.VK_DOWN:
                        if (snomedList.getSelectedIndex() == snomedListModel.getSize() - 1) {
                            evt.consume(); // Prevent going beyond last item
                        }
                        break;
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(snomedList);
        scrollPane.setPreferredSize(new Dimension(500, 180));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        snomedPopup = new JPopupMenu();
        snomedPopup.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        snomedPopup.add(scrollPane);
        snomedPopup.setFocusable(false);

        // Add loading indicator
        loadingLabel = new JLabel("Searching SNOMED CT...", JLabel.CENTER);
        loadingLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        loadingLabel.setForeground(Color.GRAY);
        loadingLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /**
     * Called when user edits SNOMED Display column with professional debounce
     * and feedback
     */
    private void onSnomedDisplayEdit(int row) {
        currentEditingRow = row;
        String searchTerm = tabMode.getValueAt(row, 3).toString().trim();

        // Clear previous results immediately
        hideSnomedPopup();

        // Minimum 3 characters to trigger search
        if (searchTerm.length() < 3) {
            clearSnomedCodeColumn(row);
            return;
        }

        // Cancel previous search if still running
        if (searchWorker != null && !searchWorker.isDone()) {
            searchWorker.cancel(true);
        }

        // Show loading indicator
        showLoadingIndicator(row);

        // Start new search with SwingWorker (async)
        searchWorker = new SwingWorker<ApiSNOMED.SnomedSearchResult, Void>() {
            private final String originalSearchTerm = searchTerm;
            private final long searchStartTime = System.currentTimeMillis();

            @Override
            protected ApiSNOMED.SnomedSearchResult doInBackground() throws Exception {
                // Smart debounce: shorter delay for longer queries
                int debounceTime = originalSearchTerm.length() > 5 ? 200 : 300;
                Thread.sleep(debounceTime);

                if (isCancelled()) {
                    return null;
                }

                // Verify search term hasn't changed
                String currentTerm = tabMode.getValueAt(row, 3).toString().trim();
                if (!currentTerm.equals(originalSearchTerm)) {
                    return null;
                }

                return snomedService.searchSnomedConcepts(originalSearchTerm, 25, 0);
            }

            @Override
            protected void done() {
                long searchDuration = System.currentTimeMillis() - searchStartTime;

                if (isCancelled()) {
                    return;
                }

                try {
                    ApiSNOMED.SnomedSearchResult result = get();

                    // Verify we're still on the same row and search term
                    String currentTerm = tabMode.getValueAt(currentEditingRow, 3).toString().trim();
                    if (!currentTerm.equals(originalSearchTerm)) {
                        return;
                    }

                    if (result != null && result.isSuccess()) {
                        displaySnomedResults(result, row, searchDuration);
                    } else {
                        showNoResultsMessage(row, result);
                    }
                } catch (Exception e) {
                    showErrorMessage(row, "Search failed: " + e.getMessage());
                }
            }
        };

        searchWorker.execute();
    }

    /**
     * Show loading indicator while searching
     */
    private void showLoadingIndicator(int row) {
        SwingUtilities.invokeLater(() -> {
            try {
                Rectangle cellRect = tbKategori.getCellRect(row, 3, true);
                Point location = new Point(cellRect.x, cellRect.y + cellRect.height);

                // Create loading popup
                JWindow loadingPopup = new JWindow();
                loadingPopup.setLayout(new BorderLayout());
                loadingPopup.add(loadingLabel, BorderLayout.CENTER);
                loadingPopup.setSize(200, 60);
                loadingPopup.setLocation(
                        tbKategori.getLocationOnScreen().x + location.x,
                        tbKategori.getLocationOnScreen().y + location.y
                );
                loadingPopup.setVisible(true);

                // Store reference to close later
                currentLoadingPopup = loadingPopup;
            } catch (Exception e) {
                System.err.println("Error showing loading indicator: " + e.getMessage());
            }
        });
    }

    /**
     * Display SNOMED search results in professional popup
     */
    private void displaySnomedResults(ApiSNOMED.SnomedSearchResult result, int row, long searchDuration) {
        SwingUtilities.invokeLater(() -> {
            // Close loading indicator
            if (currentLoadingPopup != null) {
                currentLoadingPopup.dispose();
                currentLoadingPopup = null;
            }

            if (result.getTotalResults() == 0) {
                showNoResultsMessage(row, result);
                return;
            }

            currentSnomedResults = result.getConcepts();
            snomedListModel.clear();

            // Add results with formatting
            for (JsonNode concept : currentSnomedResults) {
                String code = concept.get("code").asText();
                String display = concept.get("display").asText();
                snomedListModel.addElement(code + " - " + display);
            }

            // Show results count in first item
            if (snomedListModel.size() > 0) {
                String firstItem = snomedListModel.get(0).toString();
                snomedListModel.set(0, firstItem + "   (" + result.getTotalResults() + " results, " + searchDuration + "ms)");
            }

            // Show popup at cell location
            try {
                Rectangle cellRect = tbKategori.getCellRect(row, 3, true);
                Point location = new Point(cellRect.x, cellRect.y + cellRect.height);
                Point screenLocation = tbKategori.getLocationOnScreen();

                snomedPopup.show(tbKategori, location.x, location.y);

                // Auto-adjust width based on content
                adjustPopupWidth();

                snomedList.requestFocusInWindow();
                snomedList.setSelectedIndex(0);

                // Add subtle shadow effect
                ((JComponent) snomedPopup.getComponent(0)).setBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(150, 150, 150)),
                                BorderFactory.createLineBorder(Color.WHITE)
                        )
                );

            } catch (Exception e) {
                System.err.println("Error showing results popup: " + e.getMessage());
            }
        });
    }

    /**
     * Adjust popup width based on content
     */
    private void adjustPopupWidth() {
        int maxWidth = 500;
        int minWidth = 400;

        // Specify the exact type based on your list model
        ListCellRenderer<Object> renderer = (ListCellRenderer<Object>) snomedList.getCellRenderer();
        for (int i = 0; i < snomedListModel.size(); i++) {
            Component comp = renderer.getListCellRendererComponent(
                    snomedList, snomedListModel.get(i), i, false, false);
            int width = comp.getPreferredSize().width + 30; // Add padding
            if (width > maxWidth) {
                maxWidth = Math.min(width, 600); // Cap at 600
            }
        }

        snomedPopup.getComponent(0).setPreferredSize(
                new Dimension(Math.max(minWidth, maxWidth), 180)
        );
        snomedPopup.pack();
    }

    /**
     * Show no results message
     */
    private void showNoResultsMessage(int row, ApiSNOMED.SnomedSearchResult result) {
        SwingUtilities.invokeLater(() -> {
            if (currentLoadingPopup != null) {
                currentLoadingPopup.dispose();
                currentLoadingPopup = null;
            }

            // Show temporary message in the code column
            if (result != null && result.getErrorMessage() != null) {
                tabMode.setValueAt("No results found", row, 2);
            } else {
                tabMode.setValueAt("No matches", row, 2);
            }

            // Clear after delay
            Timer clearTimer = new Timer(2000, e -> {
                if (tabMode.getValueAt(row, 3).toString().trim().isEmpty()) {
                    tabMode.setValueAt("", row, 4);
                }
            });
            clearTimer.setRepeats(false);
            clearTimer.start();
        });
    }

    /**
     * Show error message
     */
    private void showErrorMessage(int row, String message) {
        SwingUtilities.invokeLater(() -> {
            if (currentLoadingPopup != null) {
                currentLoadingPopup.dispose();
                currentLoadingPopup = null;
            }

            JOptionPane.showMessageDialog(tbKategori,
                    message,
                    "SNOMED Search Error",
                    JOptionPane.ERROR_MESSAGE);
        });
    }

    /**
     * Clear SNOMED code when display is cleared
     */
    private void clearSnomedCodeColumn(int row) {
        String displayText = tabMode.getValueAt(row, 3).toString().trim();
        if (displayText.isEmpty()) {
            tabMode.setValueAt("", row, 2);
        }
    }

    /**
     * Select SNOMED concept from popup with smooth interaction
     */
    private void selectSnomedFromPopup() {
        if (currentEditingRow < 0 || snomedList.getSelectedIndex() < 0) {
            return;
        }

        try {
            int selectedIndex = snomedList.getSelectedIndex();
            JsonNode selectedConcept = currentSnomedResults.get(selectedIndex);

            String code = selectedConcept.get("code").asText();
            String display = selectedConcept.get("display").asText();

            // Update table with selected SNOMED concept
            tabMode.setValueAt(code, currentEditingRow, 2);
            tabMode.setValueAt(display, currentEditingRow, 3);

            hideSnomedPopup();

            // Provide visual feedback
            provideSelectionFeedback(currentEditingRow);

            System.out.println("Selected SNOMED: " + code + " - " + display);
        } catch (Exception e) {
            System.err.println("Error selecting SNOMED: " + e.getMessage());
        }
    }

    /**
     * Provide visual feedback when selection is made
     */
    private void provideSelectionFeedback(int row) {
        Timer highlightTimer = new Timer(100, null);
        highlightTimer.addActionListener(e -> {
            try {
                Color originalColor = tbKategori.getBackground();
                tbKategori.setRowSelectionInterval(row, row);
                tbKategori.setSelectionBackground(new Color(220, 240, 255));

                Timer resetTimer = new Timer(500, e2 -> {
                    tbKategori.clearSelection();
                    tbKategori.setSelectionBackground(originalColor);
                });
                resetTimer.setRepeats(false);
                resetTimer.start();

            } catch (Exception ex) {
                // Ignore selection errors
            }
        });
        highlightTimer.setRepeats(false);
        highlightTimer.start();
    }

    /**
     * Hide SNOMED autocomplete popup
     */
    private void hideSnomedPopup() {
        SwingUtilities.invokeLater(() -> {
            if (snomedPopup != null && snomedPopup.isVisible()) {
                snomedPopup.setVisible(false);
            }
            if (currentLoadingPopup != null) {
                currentLoadingPopup.dispose();
                currentLoadingPopup = null;
            }
        });
    }
}
