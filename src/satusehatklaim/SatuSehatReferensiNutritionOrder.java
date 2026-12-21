/*
 * Modul dikembangkan Oleh m.Nurkholis
 */

/*
 * Referensi SNOMED NutritionOrder dari cache lokal.
 */

package satusehatklaim;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.validasi;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public final class SatuSehatReferensiNutritionOrder extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private final validasi Valid = new validasi();
    private final ObjectMapper mapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;

    public SatuSehatReferensiNutritionOrder(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        setLocation(10, 2);
        setSize(628, 674);

        tabMode = new DefaultTableModel(null, new String[]{"Code", "Display", "System"}) {
            @Override
            public boolean isCellEditable(int rowIndex, int colIndex) {
                return false;
            }
        };
        tbKamar.setModel(tabMode);
        tbKamar.setPreferredScrollableViewportSize(new Dimension(500, 500));
        tbKamar.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        TableColumn codeColumn = tbKamar.getColumnModel().getColumn(0);
        codeColumn.setPreferredWidth(100);
        TableColumn displayColumn = tbKamar.getColumnModel().getColumn(1);
        displayColumn.setPreferredWidth(300);
        TableColumn systemColumn = tbKamar.getColumnModel().getColumn(2);
        systemColumn.setPreferredWidth(250);
        tbKamar.setDefaultRenderer(Object.class, new WarnaTable());

        Keyword.setDocument(new batasInput((byte) 100).getKata(Keyword));
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbKamar = new widget.Table();
        panelGlass6 = new widget.panelisi();
        jLabel16 = new widget.Label();
        Keyword = new widget.TextBox();
        BtnCari = new widget.Button();
        jLabel17 = new widget.Label();
        BtnKeluar = new widget.Button();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)),
                "::[ Pencarian Data Referensi NutritionOrder Satu Sehat ]::",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50)));
        internalFrame1.setName("internalFrame1");
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setName("Scroll");
        Scroll.setOpaque(true);
        tbKamar.setName("tbKamar");
        Scroll.setViewportView(tbKamar);
        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        panelGlass6.setName("panelGlass6");
        panelGlass6.setPreferredSize(new java.awt.Dimension(44, 54));
        panelGlass6.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel16.setText("Key Word :");
        jLabel16.setName("jLabel16");
        jLabel16.setPreferredSize(new java.awt.Dimension(65, 23));
        panelGlass6.add(jLabel16);

        Keyword.setName("Keyword");
        Keyword.setPreferredSize(new java.awt.Dimension(300, 23));
        Keyword.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                KeywordKeyPressed(evt);
            }
        });
        panelGlass6.add(Keyword);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png")));
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
        BtnCari.setName("BtnCari");
        BtnCari.setPreferredSize(new java.awt.Dimension(28, 23));
        BtnCari.addActionListener(this::BtnCariActionPerformed);
        BtnCari.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnCariKeyPressed(evt);
            }
        });
        panelGlass6.add(BtnCari);

        jLabel17.setName("jLabel17");
        jLabel17.setPreferredSize(new java.awt.Dimension(30, 23));
        panelGlass6.add(jLabel17);

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png")));
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar");
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKeluar.addActionListener(this::BtnKeluarActionPerformed);
        BtnKeluar.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent evt) {
                BtnKeluarKeyPressed(evt);
            }
        });
        panelGlass6.add(BtnKeluar);

        internalFrame1.add(panelGlass6, java.awt.BorderLayout.PAGE_END);
        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);
        pack();
    }

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            dispose();
        } else {
            Valid.pindah(evt, Keyword, BtnKeluar);
        }
    }

    private void KeywordKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_ENTER || evt.getKeyCode() == KeyEvent.VK_PAGE_DOWN) {
            BtnCariActionPerformed(null);
        } else if (evt.getKeyCode() == KeyEvent.VK_PAGE_UP) {
            BtnKeluar.requestFocus();
        } else if (evt.getKeyCode() == KeyEvent.VK_UP) {
            tbKamar.requestFocus();
        }
    }

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {
        runBackground(() -> tampil(Keyword.getText()));
    }

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {
        if (evt.getKeyCode() == KeyEvent.VK_SPACE) {
            BtnCariActionPerformed(null);
        } else {
            Valid.pindah(evt, Keyword, BtnKeluar);
        }
    }

    private void formWindowOpened(java.awt.event.WindowEvent evt) {
        runBackground(() -> tampil(""));
        if (koneksiDB.CARICEPAT().equals("aktif")) {
            Keyword.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (Keyword.getText().length() > 2) {
                        runBackground(() -> tampil(Keyword.getText()));
                    }
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    if (Keyword.getText().length() > 2) {
                        runBackground(() -> tampil(Keyword.getText()));
                    } else if (Keyword.getText().isEmpty()) {
                        runBackground(() -> tampil(""));
                    }
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    if (Keyword.getText().length() > 2) {
                        runBackground(() -> tampil(Keyword.getText()));
                    }
                }
            });
        }
    }

    private void tampil(String cari) {
        try (BufferedReader reader = Files.newBufferedReader(
                Paths.get("./cache/nutritionorder.iyem"), StandardCharsets.UTF_8)) {
            JsonNode root = mapper.readTree(reader);
            JsonNode concepts = root.path("nutritionorder");
            if (!concepts.isArray()) {
                throw new IllegalStateException(
                        "Cache nutritionorder.iyem tidak memiliki array nutritionorder.");
            }

            String keyword = cari.trim().toLowerCase(Locale.ROOT);
            DefaultTableModel model = new DefaultTableModel(
                    null, new String[]{"Code", "Display", "System"}) {
                @Override
                public boolean isCellEditable(int rowIndex, int colIndex) {
                    return false;
                }
            };
            for (JsonNode concept : concepts) {
                String code = concept.path("Code").asText();
                String display = concept.path("Display").asText();
                String system = concept.path("System").asText();
                if (system.isEmpty()) {
                    system = "http://snomed.info/sct";
                }
                if (keyword.isEmpty()
                        || code.toLowerCase(Locale.ROOT).contains(keyword)
                        || display.toLowerCase(Locale.ROOT).contains(keyword)) {
                    model.addRow(new Object[]{code, display, system});
                }
            }
            SwingUtilities.invokeLater(() -> {
                if (isDisplayable()) {
                    tabMode.setRowCount(0);
                    for (int row = 0; row < model.getRowCount(); row++) {
                        tabMode.addRow(new Object[]{
                            model.getValueAt(row, 0),
                            model.getValueAt(row, 1),
                            model.getValueAt(row, 2)
                        });
                    }
                }
            });
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> {
                if (isDisplayable()) {
                    javax.swing.JOptionPane.showMessageDialog(this,
                            "Gagal membaca cache SNOMED diet.\n" + ex.getMessage());
                }
            });
        }
    }

    public JTable getTable() {
        return tbKamar;
    }

    private void runBackground(Runnable task) {
        if (ceksukses) {
            return;
        }
        if (executor.isShutdown() || executor.isTerminated() || !isDisplayable()) {
            return;
        }

        ceksukses = true;
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            executor.submit(() -> {
                try {
                    task.run();
                } finally {
                    ceksukses = false;
                    SwingUtilities.invokeLater(() -> {
                        if (isDisplayable()) {
                            setCursor(Cursor.getDefaultCursor());
                        }
                    });
                }
            });
        } catch (RejectedExecutionException ex) {
            ceksukses = false;
            setCursor(Cursor.getDefaultCursor());
        }
    }

    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }

    private widget.Button BtnCari;
    private widget.Button BtnKeluar;
    private widget.TextBox Keyword;
    private widget.ScrollPane Scroll;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.panelisi panelGlass6;
    private widget.Table tbKamar;
}
