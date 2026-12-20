/*
  By Mas Elkhanza
 */

package bridging;

import satusehatklaim.SatuSehatEpisodeOfCare;
import satusehatklaim.SatuSehatEncounterReg;
import satusehatklaim.PreviewKartu;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.JTable;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;

/**
 *
 * @author dosen
 */
public final class SatuSehatKirimEpisodeOfCare extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;   
    private int i=0;
    private StringBuilder htmlContent;    
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final SatuSehatEpisodeOfCare episodeOfCare = new SatuSehatEpisodeOfCare();
    private volatile boolean ceksukses = false;
    private SwingWorker<java.util.List<Object[]>, Void> previewWorker;
    private int nomorPreview;
    
    /** Creates new form DlgKamar
     * @param parent
     * @param modal */
    public SatuSehatKirimEpisodeOfCare(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        this.setLocation(10,2);
        setSize(Math.max(628, Math.min(1180,
                java.awt.Toolkit.getDefaultToolkit().getScreenSize().width - 20)),674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","Tanggal Registrasi","No.Rawat","No.RM","Nama Pasien","No.KTP Pasien","ID Encounter",
                "Jenis Episode","Diagnosis","Kode Poli","Nama Poli","Episode Terdahulu (detail)","ID EpisodeOfCare"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                boolean a = false;
                if (colIndex==0) {
                    a=true;
                }
                return a;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, 
                 java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class,
                 java.lang.String.class, java.lang.String.class,
                 java.lang.String.class
             };
             @Override
             public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
             }
        };
        tbObat.setModel(tabMode);

        //tbKamar.setDefaultRenderer(Object.class, new WarnaTable(panelJudul.getBackground(),tbKamar.getBackground()));
        tbObat.setPreferredScrollableViewportSize(new Dimension(500,500));
        tbObat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tbObat.setToolTipText("Sorot baris untuk preview kunjungan; klik dua kali untuk detail dan riwayat.");

        for (i = 0; i < 13; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(110);
            }else if(i==2){
                column.setPreferredWidth(105);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(110);
            }else if(i==6){
                column.setPreferredWidth(215);
            }else if(i==7){
                column.setPreferredWidth(100);
            }else if(i==8){
                column.setPreferredWidth(250);
            }else if(i==9){
                column.setPreferredWidth(80);
            }else if(i==10){
                column.setPreferredWidth(160);
            }else if(i==11){
                column.setMinWidth(0);
                column.setMaxWidth(0);
                column.setPreferredWidth(0);
            }else if(i==12){
                column.setPreferredWidth(220);
            }
        }
        tbObat.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && tbObat.getSelectedRow() >= 0) {
                    tampilkanDetailKunjungan(tbObat.getSelectedRow());
                }
            }
        });
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        pasangPreviewKunjungan();
        
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));
        
        HTMLEditorKit kit = new HTMLEditorKit();
        LoadHTML.setEditable(true);
        LoadHTML.setEditorKit(kit);
        StyleSheet styleSheet = kit.getStyleSheet();
        styleSheet.addRule(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
        );
        Document doc = kit.createDefaultDocument();
        LoadHTML.setDocument(doc);
    }
    
    

    /** This method is called from within the constructor to
     * initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is
     * always regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPopupMenu1 = new javax.swing.JPopupMenu();
        ppPilihSemua = new widget.MenuItem();
        ppBersihkan = new widget.MenuItem();
        LoadHTML = new widget.editorpane();
        internalFrame1 = new widget.InternalFrame();
        Scroll = new widget.ScrollPane();
        tbObat = new widget.Table();
        panelPreviewKunjungan = new javax.swing.JPanel();
        scrollPreviewKunjungan = new javax.swing.JScrollPane();
        panelKartuPreviewKunjungan = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        panelGlass8 = new widget.panelisi();
        jLabel7 = new widget.Label();
        LCount = new widget.Label();
        BtnAll = new widget.Button();
        BtnEncounter = new widget.Button();
        BtnKirim = new widget.Button();
        BtnUpdate = new widget.Button();
        BtnPrint = new widget.Button();
        BtnKeluar = new widget.Button();
        panelGlass9 = new widget.panelisi();
        jLabel15 = new widget.Label();
        DTPCari1 = new widget.Tanggal();
        jLabel17 = new widget.Label();
        DTPCari2 = new widget.Tanggal();
        jLabel16 = new widget.Label();
        TCari = new widget.TextBox();
        BtnCari = new widget.Button();

        jPopupMenu1.setName("jPopupMenu1"); // NOI18N

        ppPilihSemua.setBackground(new java.awt.Color(255, 255, 254));
        ppPilihSemua.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppPilihSemua.setForeground(new java.awt.Color(50, 50, 50));
        ppPilihSemua.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppPilihSemua.setText("Pilih Semua");
        ppPilihSemua.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppPilihSemua.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppPilihSemua.setName("ppPilihSemua"); // NOI18N
        ppPilihSemua.setPreferredSize(new java.awt.Dimension(150, 26));
        ppPilihSemua.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppPilihSemuaActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppPilihSemua);

        ppBersihkan.setBackground(new java.awt.Color(255, 255, 254));
        ppBersihkan.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        ppBersihkan.setForeground(new java.awt.Color(50, 50, 50));
        ppBersihkan.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png"))); // NOI18N
        ppBersihkan.setText("Hilangkan Pilihan");
        ppBersihkan.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        ppBersihkan.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        ppBersihkan.setName("ppBersihkan"); // NOI18N
        ppBersihkan.setPreferredSize(new java.awt.Dimension(150, 26));
        ppBersihkan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ppBersihkanActionPerformed(evt);
            }
        });
        jPopupMenu1.add(ppBersihkan);

        LoadHTML.setBorder(null);
        LoadHTML.setName("LoadHTML"); // NOI18N

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setIconImage(null);
        setIconImages(null);
        setUndecorated(true);
        setResizable(false);
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowOpened(java.awt.event.WindowEvent evt) {
                formWindowOpened(evt);
            }
        });

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Satu Sehat EpisodeOfCare Mandiri ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
        internalFrame1.setFont(new java.awt.Font("Tahoma", 0, 11)); // NOI18N
        internalFrame1.setName("internalFrame1"); // NOI18N
        internalFrame1.setLayout(new java.awt.BorderLayout(1, 1));

        Scroll.setComponentPopupMenu(jPopupMenu1);
        Scroll.setName("Scroll"); // NOI18N
        Scroll.setOpaque(true);

        tbObat.setComponentPopupMenu(jPopupMenu1);
        tbObat.setName("tbObat"); // NOI18N
        Scroll.setViewportView(tbObat);

        internalFrame1.add(Scroll, java.awt.BorderLayout.CENTER);

        panelPreviewKunjungan.setBorder(javax.swing.BorderFactory.createTitledBorder(
                javax.swing.BorderFactory.createEmptyBorder(),
                "Preview Kunjungan",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new java.awt.Font("Tahoma", 0, 11),
                new java.awt.Color(50, 50, 50)));
        panelPreviewKunjungan.setName("panelPreviewKunjungan"); // NOI18N
        panelPreviewKunjungan.setPreferredSize(new java.awt.Dimension(350, 100));
        panelPreviewKunjungan.setLayout(new java.awt.BorderLayout(4, 4));

        scrollPreviewKunjungan.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollPreviewKunjungan.setName("scrollPreviewKunjungan"); // NOI18N
        scrollPreviewKunjungan.getVerticalScrollBar().setUnitIncrement(16);
        panelKartuPreviewKunjungan.setName("panelKartuPreviewKunjungan"); // NOI18N
        panelKartuPreviewKunjungan.setOpaque(false);
        panelKartuPreviewKunjungan.setLayout(new javax.swing.BoxLayout(
                panelKartuPreviewKunjungan, javax.swing.BoxLayout.Y_AXIS));
        scrollPreviewKunjungan.setViewportView(panelKartuPreviewKunjungan);

        panelPreviewKunjungan.add(scrollPreviewKunjungan, java.awt.BorderLayout.CENTER);
        internalFrame1.add(panelPreviewKunjungan, java.awt.BorderLayout.EAST);

        jPanel3.setName("jPanel3"); // NOI18N
        jPanel3.setOpaque(false);
        jPanel3.setPreferredSize(new java.awt.Dimension(44, 100));
        jPanel3.setLayout(new java.awt.BorderLayout(1, 1));

        panelGlass8.setName("panelGlass8"); // NOI18N
        panelGlass8.setPreferredSize(new java.awt.Dimension(44, 44));
        panelGlass8.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 5, 9));

        jLabel7.setText("Record :");
        jLabel7.setName("jLabel7"); // NOI18N
        jLabel7.setPreferredSize(new java.awt.Dimension(53, 23));
        panelGlass8.add(jLabel7);

        LCount.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        LCount.setText("0");
        LCount.setName("LCount"); // NOI18N
        LCount.setPreferredSize(new java.awt.Dimension(60, 23));
        panelGlass8.add(LCount);

        BtnAll.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/Search-16x16.png"))); // NOI18N
        BtnAll.setMnemonic('M');
        BtnAll.setText("Semua");
        BtnAll.setToolTipText("Alt+M");
        BtnAll.setName("BtnAll"); // NOI18N
        BtnAll.setPreferredSize(new java.awt.Dimension(100, 30));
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
        panelGlass8.add(BtnAll);

        BtnEncounter.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/inventaris.png"))); // NOI18N
        BtnEncounter.setMnemonic('G');
        BtnEncounter.setText("Encounter");
        BtnEncounter.setToolTipText("Kirim Encounter untuk kunjungan yang dicentang");
        BtnEncounter.setFont(new java.awt.Font("Tahoma", 0, 10)); // NOI18N
        BtnEncounter.setName("BtnEncounter"); // NOI18N
        BtnEncounter.setPreferredSize(new java.awt.Dimension(110, 30));
        BtnEncounter.addActionListener(evt -> BtnEncounterActionPerformed(evt));
        panelGlass8.add(BtnEncounter);

        BtnKirim.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/34.png"))); // NOI18N
        BtnKirim.setMnemonic('K');
        BtnKirim.setText("Kirim");
        BtnKirim.setToolTipText("Alt+K");
        BtnKirim.setName("BtnKirim"); // NOI18N
        BtnKirim.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnKirim.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnKirimActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnKirim);

        BtnUpdate.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/edit_f2.png"))); // NOI18N
        BtnUpdate.setMnemonic('U');
        BtnUpdate.setText("Update");
        BtnUpdate.setToolTipText("Alt+U");
        BtnUpdate.setName("BtnUpdate"); // NOI18N
        BtnUpdate.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnUpdate.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnUpdateActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnUpdate);

        BtnPrint.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/b_print.png"))); // NOI18N
        BtnPrint.setMnemonic('T');
        BtnPrint.setText("Cetak");
        BtnPrint.setToolTipText("Alt+T");
        BtnPrint.setName("BtnPrint"); // NOI18N
        BtnPrint.setPreferredSize(new java.awt.Dimension(100, 30));
        BtnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnPrintActionPerformed(evt);
            }
        });
        panelGlass8.add(BtnPrint);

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

        jLabel15.setText("Tgl. Registrasi :");
        jLabel15.setName("jLabel15"); // NOI18N
        jLabel15.setPreferredSize(new java.awt.Dimension(85, 23));
        panelGlass9.add(jLabel15);

        DTPCari1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-02-2026" }));
        DTPCari1.setDisplayFormat("dd-MM-yyyy");
        DTPCari1.setName("DTPCari1"); // NOI18N
        DTPCari1.setOpaque(false);
        DTPCari1.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari1);

        jLabel17.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel17.setText("s.d.");
        jLabel17.setName("jLabel17"); // NOI18N
        jLabel17.setPreferredSize(new java.awt.Dimension(24, 23));
        panelGlass9.add(jLabel17);

        DTPCari2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "09-02-2026" }));
        DTPCari2.setDisplayFormat("dd-MM-yyyy");
        DTPCari2.setName("DTPCari2"); // NOI18N
        DTPCari2.setOpaque(false);
        DTPCari2.setPreferredSize(new java.awt.Dimension(95, 23));
        panelGlass9.add(DTPCari2);

        jLabel16.setText("Key Word :");
        jLabel16.setName("jLabel16"); // NOI18N
        jLabel16.setPreferredSize(new java.awt.Dimension(70, 23));
        panelGlass9.add(jLabel16);

        TCari.setName("TCari"); // NOI18N
        TCari.setPreferredSize(new java.awt.Dimension(210, 23));
        TCari.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                TCariKeyPressed(evt);
            }
        });
        panelGlass9.add(TCari);

        BtnCari.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/accept.png"))); // NOI18N
        BtnCari.setMnemonic('6');
        BtnCari.setToolTipText("Alt+6");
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
        });
        panelGlass9.add(BtnCari);

        jPanel3.add(panelGlass9, java.awt.BorderLayout.PAGE_START);

        internalFrame1.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        getContentPane().add(internalFrame1, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKeluarActionPerformed
        dispose();
    }//GEN-LAST:event_BtnKeluarActionPerformed

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnPrint,BtnKeluar);}
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try{
            htmlContent = new StringBuilder();
            htmlContent.append(                             
                "<tr class='isi'>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal Registrasi</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jenis Episode</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Diagnosis</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Poli</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Poli</b></td>"+
                    "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID EpisodeOfCare</b></td>"+
                "</tr>"
            );
            for (i = 0; i < tabMode.getRowCount(); i++) {
                htmlContent.append(
                    "<tr class='isi'>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,1).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,2).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,3).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,4).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,5).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,6).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,7).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,8).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,9).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,10).toString()+"</td>"+
                        "<td valign='top'>"+tbObat.getValueAt(i,12).toString()+"</td>"+
                    "</tr>");
            }
            LoadHTML.setText(
                "<html>"+
                  "<table width='1500px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
                   htmlContent.toString()+
                  "</table>"+
                "</html>"
            );
            htmlContent=null;

            File g = new File("file2.css");            
            BufferedWriter bg = new BufferedWriter(new FileWriter(g));
            bg.write(
                ".isi td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-bottom: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi2 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#323232;}"+
                ".isi3 td{border-right: 1px solid #e2e7dd;font: 8.5px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi4 td{font: 11px tahoma;height:12px;border-top: 1px solid #e2e7dd;background: #ffffff;color:#323232;}"+
                ".isi5 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#AA0000;}"+
                ".isi6 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#FF0000;}"+
                ".isi7 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#C8C800;}"+
                ".isi8 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#00AA00;}"+
                ".isi9 td{font: 8.5px tahoma;border:none;height:12px;background: #ffffff;color:#969696;}"
            );
            bg.close();

            File f = new File("DataSatuSehatEpisodeOfCare.html");            
            BufferedWriter bw = new BufferedWriter(new FileWriter(f));            
            bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                        "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                        "<table width='1700px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                            "<tr class='isi2'>"+
                                "<td valign='top' align='center'>"+
                                    "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                    akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                    akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                    "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT EPISODE OF CARE<br><br></font>"+
                                "</td>"+
                           "</tr>"+
                        "</table>")
            );
            bw.close();                         
            Desktop.getDesktop().browse(f.toURI());
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        this.setCursor(Cursor.getDefaultCursor());       
    }//GEN-LAST:event_BtnPrintActionPerformed

    private void TCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_TCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_ENTER){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_DOWN){
            BtnCariActionPerformed(null);
        }else if(evt.getKeyCode()==KeyEvent.VK_PAGE_UP){
            BtnKeluar.requestFocus();
        }else if(evt.getKeyCode()==KeyEvent.VK_UP){
            tbObat.requestFocus();
        }
    }//GEN-LAST:event_TCariKeyPressed

    private void BtnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnCariActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        runBackground(() ->tampil());
        this.setCursor(Cursor.getDefaultCursor());
    }//GEN-LAST:event_BtnCariActionPerformed

    private void BtnCariKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnCariKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            BtnCariActionPerformed(null);
        }else{
            Valid.pindah(evt,TCari,BtnPrint);
        }
    }//GEN-LAST:event_BtnCariKeyPressed

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKirimActionPerformed
        kirimTerpilih(false);
    }//GEN-LAST:event_BtnKirimActionPerformed

    private void BtnEncounterActionPerformed(java.awt.event.ActionEvent evt) {
        kirimEncounterTerpilih();
    }

    private void kirimEncounterTerpilih() {
        java.util.Set<String> daftarNoRawat = new java.util.LinkedHashSet<>();
        for (int baris = 0; baris < tbObat.getRowCount(); baris++) {
            if (Boolean.TRUE.equals(tbObat.getValueAt(baris, 0))) {
                String noRawat = field(baris, 2);
                if (!noRawat.isEmpty()) {
                    daftarNoRawat.add(noRawat);
                }
            }
        }
        if (daftarNoRawat.isEmpty() && tbObat.getSelectedRow() >= 0) {
            int baris = tbObat.convertRowIndexToModel(tbObat.getSelectedRow());
            String noRawat = field(baris, 2);
            if (!noRawat.isEmpty()) {
                daftarNoRawat.add(noRawat);
            }
        }
        if (daftarNoRawat.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih dahulu kunjungan yang akan dikirim Encounter-nya.",
                    "Encounter SATUSEHAT", JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.util.List<String> daftar = new java.util.ArrayList<>(daftarNoRawat);
        runBackground(() -> {
            StringBuilder ringkasan = new StringBuilder();
            int berhasil = 0;
            SatuSehatEncounterReg pengirim = new SatuSehatEncounterReg();
            for (String noRawat : daftar) {
                SatuSehatEncounterReg.Hasil hasil = pengirim.kirim(noRawat);
                if (hasil.berhasil) {
                    berhasil++;
                }
                ringkasan.append(noRawat).append(" : ").append(hasil.pesan).append('\n');
            }
            tampil();
            final int jumlahBerhasil = berhasil;
            final String detail = ringkasan.toString();
            SwingUtilities.invokeLater(() -> {
                if (isDisplayable()) {
                    JOptionPane.showMessageDialog(this,
                            "Berhasil " + jumlahBerhasil + " dari " + daftar.size()
                            + " kunjungan.\n\n" + detail,
                            "Encounter SATUSEHAT",
                            jumlahBerhasil == daftar.size()
                            ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
                }
            });
        });
    }

    private void ppPilihSemuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppPilihSemuaActionPerformed
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(true,i,0);
        }
    }//GEN-LAST:event_ppPilihSemuaActionPerformed

    private void ppBersihkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ppBersihkanActionPerformed
        for(i=0;i<tbObat.getRowCount();i++){
            tbObat.setValueAt(false,i,0);
        }
    }//GEN-LAST:event_ppBersihkanActionPerformed

    private void BtnUpdateActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnUpdateActionPerformed
        kirimTerpilih(true);
    }//GEN-LAST:event_BtnUpdateActionPerformed

    private void kirimTerpilih(boolean update) {
        int berhasil = 0;
        int gagal = 0;
        String statusBaru = "";
        StringBuilder ringkasanGagal = new StringBuilder();
        if (update) {
            Object[] pilihan = {"Aktif", "Selesai"};
            Object dipilih = JOptionPane.showInputDialog(this,
                    "Pilih status EpisodeOfCare yang akan dikirim ke SATUSEHAT:",
                    "Update Status EpisodeOfCare", JOptionPane.QUESTION_MESSAGE,
                    null, pilihan, pilihan[0]);
            if (dipilih == null) return;
            statusBaru = dipilih.equals("Aktif") ? "active" : "finished";
        }
        List<Integer> barisTerpilih = new ArrayList<>();
        for (int row = 0; row < tbObat.getRowCount(); row++) {
            if (Boolean.TRUE.equals(tbObat.getValueAt(row, 0))) {
                barisTerpilih.add(row);
            }
        }
        Collections.sort(barisTerpilih, (rowA, rowB) -> {
            int tanggal = nilaiTabel(rowA, 1).compareTo(nilaiTabel(rowB, 1));
            return tanggal != 0 ? tanggal : nilaiTabel(rowA, 2).compareTo(nilaiTabel(rowB, 2));
        });
        for (int row : barisTerpilih) {
            String idEpisode = nilaiTabel(row, 12);
            if (!update && !idEpisode.isEmpty()) continue;
            try {
                if (update) {
                    if (idEpisode.isEmpty()) {
                        gagal++;
                        continue;
                    }
                    episodeOfCare.ubahStatusMandiri(idEpisode,
                            tbObat.getValueAt(row, 6).toString(), statusBaru);
                    berhasil++;
                    tbObat.setValueAt(false, row, 0);
                } else {
                    String noRawat = tbObat.getValueAt(row, 2).toString();
                    String idEncounter = nilaiTabel(row, 6);
                    if (idEncounter.isEmpty()) {
                        SatuSehatEncounterReg.Hasil encounter =
                                new SatuSehatEncounterReg().kirim(noRawat);
                        if (!encounter.berhasil || encounter.idEncounter.isEmpty()) {
                            gagal++;
                            ringkasanGagal.append(noRawat).append(": ")
                                    .append(encounter.pesan == null || encounter.pesan.isEmpty()
                                            ? "Encounter SATUSEHAT gagal dibuat."
                                            : encounter.pesan).append('\n');
                            continue;
                        }
                        idEncounter = encounter.idEncounter;
                        tbObat.setValueAt(idEncounter, row, 6);
                    }
                    SatuSehatEpisodeOfCare.HasilEpisode hasil =
                            episodeOfCare.kirimMandiri(
                                    noRawat,
                                    idEncounter,
                                    this);
                    if (!hasil.dibatalkan && !hasil.dilewati) {
                        berhasil++;
                        tbObat.setValueAt(false, row, 0);
                    } else {
                        gagal++;
                        if (hasil.dilewati && hasil.pesan != null && !hasil.pesan.isEmpty()) {
                            ringkasanGagal.append(tbObat.getValueAt(row, 2)).append(": ")
                                    .append(hasil.pesan).append('\n');
                        }
                    }
                }
            } catch (Exception e) {
                gagal++;
                String noRawat = tbObat.getValueAt(row, 2).toString();
                String pesan = e.getMessage();
                if (pesan == null || pesan.trim().isEmpty()) {
                    pesan = e.getClass().getSimpleName();
                }
                ringkasanGagal.append(noRawat).append(": ").append(pesan).append('\n');
            }
        }
        String ringkasan = "Episode of Care terkirim: " + berhasil + "\nGagal/dilewati: " + gagal;
        if (ringkasanGagal.length() > 0) {
            ringkasan += "\n\n" + ringkasanGagal.toString();
        }
        JOptionPane.showMessageDialog(this, ringkasan);
        runBackground(() -> tampil());
    }

    private void tampilkanDetailKunjungan(int row) {
        String idEpisodeSebelumnya = nilaiTabel(row, 11);
        String idEpisode = nilaiTabel(row, 12);
        String idEncounter = nilaiTabel(row, 6);
        StringBuilder detail = new StringBuilder();
        detail.append("Tanggal registrasi: ").append(tbObat.getValueAt(row, 1)).append('\n')
                .append("No. Rawat: ").append(tbObat.getValueAt(row, 2)).append('\n')
                .append("No. RM: ").append(tbObat.getValueAt(row, 3)).append('\n')
                .append("Nama pasien: ").append(tbObat.getValueAt(row, 4)).append('\n')
                .append("No. KTP: ").append(tbObat.getValueAt(row, 5)).append('\n')
                .append("Poli: ").append(tbObat.getValueAt(row, 10)).append('\n')
                .append("Jenis Episode: ").append(tbObat.getValueAt(row, 7)).append('\n')
                .append("Diagnosis: ").append(tbObat.getValueAt(row, 8)).append('\n')
                .append("Encounter ID: ").append(idEncounter.isEmpty() ? "Belum tersedia" : idEncounter).append('\n')
                .append("EpisodeOfCare ID kunjungan ini: ")
                .append(idEpisode.isEmpty() ? "Belum dipetakan" : idEpisode).append('\n')
                .append("Episode terdahulu lokal: ")
                .append(idEpisodeSebelumnya.isEmpty() ? "Tidak ditemukan" : idEpisodeSebelumnya).append('\n')
                .append("Saat pengiriman, sistem otomatis memakai kandidat aktif yang cocok jika hanya ada satu. ")
                .append("Jika tidak ada kandidat aktif, sistem membuat episode baru; bila ambigu, sistem meminta konfirmasi.");
        try {
            detail.append("\n\nRIWAYAT KUNJUNGAN RELEVAN (urut terlama ke terbaru)\n")
                    .append(riwayatKunjungan(nilaiTabel(row, 3), nilaiTabel(row, 7)));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat kunjungan: " + e.getMessage(),
                    "Riwayat Kunjungan", JOptionPane.ERROR_MESSAGE);
            return;
        }
        JTextArea isiDetail = new JTextArea(detail.toString());
        isiDetail.setEditable(false);
        isiDetail.setCaretPosition(0);
        isiDetail.setPreferredSize(new Dimension(900, 480));
        JOptionPane.showMessageDialog(this, new JScrollPane(isiDetail),
                "Detail dan Riwayat Kunjungan EpisodeOfCare", JOptionPane.INFORMATION_MESSAGE);
    }

    private String nilaiTabel(int row, int column) {
        Object value = tbObat.getValueAt(row, column);
        return value == null ? "" : value.toString().trim();
    }

    private void pasangPreviewKunjungan() {
        tampilkanPesanPreviewKunjungan("Sorot satu kunjungan untuk melihat preview.");
        tbObat.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                tampilkanPreviewKunjungan();
            }
        });
        internalFrame1.revalidate();
        internalFrame1.repaint();
    }

    private void tampilkanPreviewKunjungan() {
        int row = tbObat.getSelectedRow();
        int request = ++nomorPreview;
        if (previewWorker != null) {
            previewWorker.cancel(true);
        }
        if (row < 0) {
            tampilkanPesanPreviewKunjungan("Sorot satu kunjungan untuk melihat preview.");
            return;
        }

        final String tanggal = nilaiTabel(row, 1);
        final String noRawat = nilaiTabel(row, 2);
        final String noRM = nilaiTabel(row, 3);
        final String pasien = nilaiTabel(row, 4);
        final String nik = nilaiTabel(row, 5);
        final String idEncounter = nilaiTabel(row, 6);
        final String jenis = nilaiTabel(row, 7);
        final String diagnosis = nilaiTabel(row, 8);
        final String kodePoli = nilaiTabel(row, 9);
        final String namaPoli = nilaiTabel(row, 10);
        final String episodeSebelumnya = nilaiTabel(row, 11);
        final String idEpisode = nilaiTabel(row, 12);

        tampilkanPesanPreviewKunjungan("Memuat preview kunjungan...");
        previewWorker = new SwingWorker<java.util.List<Object[]>, Void>() {
            @Override
            protected java.util.List<Object[]> doInBackground() throws Exception {
                String riwayat = riwayatKunjungan(noRM, jenis);
                java.util.List<Object[]> kartu = new java.util.ArrayList<>();

                ObjectNode ringkasan = new ObjectMapper().createObjectNode();
                ringkasan.put("resourceType", "Encounter");
                ringkasan.put("status", "finished");
                ringkasan.putArray("identifier").addObject().put("value", noRawat);
                ringkasan.putObject("class").put("display",
                        (jenis.equals("") ? "EpisodeOfCare" : jenis)
                        + (diagnosis.isEmpty() ? "" : " | " + diagnosis));
                ringkasan.putObject("subject").put("display", pasien);
                ringkasan.putObject("period").put("start", tanggal);
                ringkasan.put("_namaRM", noRM);
                ringkasan.put("_nik", nik);
                ringkasan.put("_poli", namaPoli + " (" + kodePoli + ")");
                ringkasan.put("_diagnosis", diagnosis);
                ringkasan.put("_encounter", idEncounter);
                ringkasan.put("_episode", idEpisode);
                ringkasan.put("_episodeSebelumnya", episodeSebelumnya);
                ringkasan.put("_riwayat", riwayat);
                kartu.add(new Object[]{"Ringkasan Kunjungan", "", ringkasan});

                if (!diagnosis.isEmpty() && !idEncounter.isEmpty()) {
                    String kodeDiagnosis = diagnosis.contains(" - ")
                            ? diagnosis.substring(0, diagnosis.indexOf(" - ")) : diagnosis;
                    String namaDiagnosis = diagnosis.contains(" - ")
                            ? diagnosis.substring(diagnosis.indexOf(" - ") + 3) : diagnosis;
                    JsonNode episodeResource = episodeOfCare.bangun(
                            noRawat, idEncounter, kodeDiagnosis, namaDiagnosis);
                    if (episodeResource != null) {
                        kartu.add(new Object[]{"EpisodeOfCare", "", episodeResource});
                    }
                }
                return kartu;
            }

            @Override
            protected void done() {
                if (isCancelled() || request != nomorPreview) {
                    return;
                }
                try {
                    java.util.List<Object[]> kartu = get();
                    panelKartuPreviewKunjungan.removeAll();
                    for (Object[] item : kartu) {
                        JPanel render = PreviewKartu.render(
                                (String) item[0], (String) item[1], (JsonNode) item[2]);
                        render.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
                        panelKartuPreviewKunjungan.add(render);
                        panelKartuPreviewKunjungan.add(javax.swing.Box.createVerticalStrut(12));
                    }
                    panelKartuPreviewKunjungan.revalidate();
                    panelKartuPreviewKunjungan.repaint();
                    scrollPreviewKunjungan.getVerticalScrollBar().setValue(0);
                } catch (Exception e) {
                    tampilkanPesanPreviewKunjungan("Gagal memuat preview kunjungan: " + e.getMessage());
                }
            }
        };
        previewWorker.execute();
    }

    private void tampilkanPesanPreviewKunjungan(String pesan) {
        panelKartuPreviewKunjungan.removeAll();
        JTextArea teks = new JTextArea(pesan);
        teks.setEditable(false);
        teks.setOpaque(false);
        teks.setLineWrap(true);
        teks.setWrapStyleWord(true);
        teks.setFont(new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 12));
        teks.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        panelKartuPreviewKunjungan.add(teks);
        panelKartuPreviewKunjungan.revalidate();
        panelKartuPreviewKunjungan.repaint();
    }

    private String riwayatKunjungan(String noRkmMedis, String jenisEpisode) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "select concat(rp.tgl_registrasi,' ',rp.jam_reg) as tanggal,"
                + "rp.no_rawat,ifnull(po.nm_poli,'') as nama_poli,"
                + "ifnull((select concat(dx.kd_penyakit,' - ',ifnull(py.nm_penyakit,dx.kd_penyakit)) "
                + "from diagnosa_pasien dx left join penyakit py on py.kd_penyakit=dx.kd_penyakit "
                + "where dx.no_rawat=rp.no_rawat order by dx.prioritas,dx.kd_penyakit limit 1),'') as diagnosis,"
                + "ifnull(enc.id_encounter,'') as id_encounter,"
                + "ifnull((select group_concat(distinct eoc.id_episode_of_care order by eoc.id_episode_of_care separator ', ') "
                + "from satu_sehat_episode_of_care eoc where eoc.no_rawat=rp.no_rawat),'') as id_episode "
                + "from reg_periksa rp left join poliklinik po on po.kd_poli=rp.kd_poli "
                + "left join satu_sehat_encounter enc on enc.no_rawat=rp.no_rawat "
                + "where rp.no_rkm_medis=? ");
        if ("MATA".equalsIgnoreCase(jenisEpisode)) {
            sql.append("and (lower(rp.kd_poli) like '%mata%' or lower(rp.kd_poli) like '%oft%' "
                    + "or lower(rp.kd_poli) like '%oph%' or lower(po.nm_poli) like '%mata%' "
                    + "or lower(po.nm_poli) like '%oftalm%' or lower(po.nm_poli) like '%ophthalm%') ");
        } else if ("ANC".equalsIgnoreCase(jenisEpisode)) {
            sql.append("and (lower(po.nm_poli) like '%anc%' or exists ("
                    + "select 1 from diagnosa_pasien dx join map_episode_of_care me "
                    + "on me.icd10_code=dx.kd_penyakit where dx.no_rawat=rp.no_rawat "
                    + "and me.eoc_code='ANC')) ");
        } else if ("diab".equalsIgnoreCase(jenisEpisode)) {
            sql.append("and exists (select 1 from diagnosa_pasien dx join map_episode_of_care me "
                    + "on me.icd10_code=dx.kd_penyakit where dx.no_rawat=rp.no_rawat "
                    + "and me.eoc_code='diab') ");
        }
        sql.append("order by rp.tgl_registrasi,rp.jam_reg,rp.no_rawat");

        StringBuilder riwayat = new StringBuilder();
        int jumlah = 0;
        try (Connection koneksiRiwayat = koneksiDB.newConnection();
                PreparedStatement query = koneksiRiwayat.prepareStatement(sql.toString())) {
            query.setString(1, noRkmMedis);
            try (ResultSet hasil = query.executeQuery()) {
                while (hasil.next()) {
                    jumlah++;
                    riwayat.append(jumlah).append(". ")
                            .append(nz(hasil.getString("tanggal"))).append(" | No.Rawat ")
                            .append(nz(hasil.getString("no_rawat"))).append(" | ")
                            .append(nz(hasil.getString("nama_poli"))).append(" | ")
                            .append(nz(hasil.getString("diagnosis"))).append('\n')
                            .append("   Encounter: ").append(nz(hasil.getString("id_encounter")))
                            .append(" | EpisodeOfCare: ").append(nz(hasil.getString("id_episode"))).append('\n');
                }
            }
        }
        if (jumlah == 0) {
            return "Tidak ada riwayat kunjungan yang sesuai jenis episode.";
        }
        return riwayat.toString();
    }

    private String nz(String value) {
        return value == null ? "" : value;
    }

    private void BtnAllActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnAllActionPerformed
        TCari.setText("");
        runBackground(() ->tampil());
    }//GEN-LAST:event_BtnAllActionPerformed

    private void BtnAllKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnAllKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            TCari.setText("");
            runBackground(() ->tampil());
        }else{
            Valid.pindah(evt, BtnPrint, BtnKeluar);
        }
    }//GEN-LAST:event_BtnAllKeyPressed

    private void formWindowOpened(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowOpened
        runBackground(() -> tampil());
        if(koneksiDB.CARICEPAT().equals("aktif")){
            TCari.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void removeUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
                @Override
                public void changedUpdate(DocumentEvent e) {
                    if(TCari.getText().length()>2){
                        runBackground(() ->tampil());
                    }
                }
            });
        }
    }//GEN-LAST:event_formWindowOpened

    /**
    * @param args the command line arguments
    */
    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            SatuSehatKirimEpisodeOfCare dialog = new SatuSehatKirimEpisodeOfCare(new javax.swing.JFrame(), true);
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
    private widget.Button BtnCari;
    private widget.Button BtnEncounter;
    private widget.Button BtnKeluar;
    private widget.Button BtnKirim;
    private widget.Button BtnPrint;
    private widget.Button BtnUpdate;
    private widget.Tanggal DTPCari1;
    private widget.Tanggal DTPCari2;
    private widget.Label LCount;
    private widget.editorpane LoadHTML;
    private widget.ScrollPane Scroll;
    private widget.TextBox TCari;
    private widget.InternalFrame internalFrame1;
    private widget.Label jLabel15;
    private widget.Label jLabel16;
    private widget.Label jLabel17;
    private widget.Label jLabel7;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPopupMenu jPopupMenu1;
    private widget.panelisi panelGlass8;
    private widget.panelisi panelGlass9;
    private javax.swing.JPanel panelKartuPreviewKunjungan;
    private javax.swing.JPanel panelPreviewKunjungan;
    private javax.swing.JScrollPane scrollPreviewKunjungan;
    private widget.MenuItem ppBersihkan;
    private widget.MenuItem ppPilihSemua;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
        Valid.tabelKosong(tabMode);
        String sql = "select concat(rp.tgl_registrasi,' ',rp.jam_reg) as registrasi, "
                + "rp.no_rawat,rp.no_rkm_medis,p.nm_pasien,p.no_ktp, "
                + "ifnull(enc.id_encounter,'') as id_encounter,"
                + "case "
                + "when lower(ifnull(po.nm_poli,'')) like '%anc%' then 'ANC' "
                + "when lower(rp.kd_poli) like '%mata%' or lower(rp.kd_poli) like '%oft%' "
                + " or lower(rp.kd_poli) like '%oph%' or lower(ifnull(po.nm_poli,'')) like '%mata%' "
                + " or lower(ifnull(po.nm_poli,'')) like '%oftalm%' or lower(ifnull(po.nm_poli,'')) like '%ophthalm%' "
                + "then 'MATA' "
                + "when exists (select 1 from map_episode_of_care me where me.icd10_code=dp.kd_penyakit "
                + "and me.eoc_code='ANC') then 'ANC' "
                + "when exists (select 1 from map_episode_of_care me where me.icd10_code=dp.kd_penyakit "
                + "and me.eoc_code='diab') then 'diab' "
                + "else '' end as jenis_episode,"
                + "concat(dp.kd_penyakit,' - ',ifnull(py.nm_penyakit,dp.kd_penyakit)) as diagnosis,"
                + "rp.kd_poli,ifnull(po.nm_poli,'') as nm_poli,"
                + "(select ep_prev.id_episode_of_care "
                + " from satu_sehat_episode_of_care ep_prev "
                + " inner join reg_periksa rp_prev on rp_prev.no_rawat=ep_prev.no_rawat "
                + " inner join poliklinik po_prev on po_prev.kd_poli=rp_prev.kd_poli "
                + " where rp_prev.no_rkm_medis=rp.no_rkm_medis "
                + " and ep_prev.no_rawat<>rp.no_rawat "
                + " and ep_prev.id_episode_of_care is not null "
                + " and ( "
                + "  (lower(po_prev.nm_poli) like '%mata%' or lower(rp_prev.kd_poli) like '%mata%' "
                + "   or lower(rp_prev.kd_poli) like '%oft%' or lower(rp_prev.kd_poli) like '%oph%' "
                + "   or lower(po_prev.nm_poli) like '%oftalm%' or lower(po_prev.nm_poli) like '%ophthalm%') "
                + "   and ep_prev.kd_penyakit=dp.kd_penyakit "
                + "  or exists (select 1 from map_episode_of_care map_current "
                + "       join map_episode_of_care map_prev "
                + "         on map_prev.eoc_code=map_current.eoc_code "
                + "       where map_current.icd10_code=dp.kd_penyakit "
                + "         and map_current.eoc_code in ('ANC','diab') "
                + "         and map_prev.icd10_code=ep_prev.kd_penyakit) "
                + " ) "
                + " order by rp_prev.tgl_registrasi desc,rp_prev.jam_reg desc,ep_prev.no_rawat desc limit 1"
                + ") as id_episode_sebelumnya,"
                + "ifnull(ep.id_episode_of_care,'') as id_episode "
                + "from reg_periksa rp "
                + "inner join pasien p on p.no_rkm_medis=rp.no_rkm_medis "
                + "left join poliklinik po on po.kd_poli=rp.kd_poli "
                + "left join satu_sehat_encounter enc on enc.no_rawat=rp.no_rawat "
                + "left join diagnosa_pasien dp on dp.no_rawat=rp.no_rawat "
                + " and dp.prioritas=(select min(dp2.prioritas) from diagnosa_pasien dp2 where dp2.no_rawat=rp.no_rawat) "
                + "left join penyakit py on py.kd_penyakit=dp.kd_penyakit "
                + "left join satu_sehat_episode_of_care ep on ep.no_rawat=rp.no_rawat "
                + " and ep.kd_penyakit=dp.kd_penyakit "
                + "where rp.tgl_registrasi between ? and ? "
                + "and (lower(ifnull(po.nm_poli,'')) like '%anc%' "
                + "or lower(rp.kd_poli) like '%mata%' or lower(rp.kd_poli) like '%oft%' "
                + "or lower(rp.kd_poli) like '%oph%' or lower(ifnull(po.nm_poli,'')) like '%mata%' "
                + "or lower(ifnull(po.nm_poli,'')) like '%oftalm%' or lower(ifnull(po.nm_poli,'')) like '%ophthalm%' "
                + "or exists (select 1 from map_episode_of_care me where me.icd10_code=dp.kd_penyakit "
                + "and me.eoc_code in ('ANC','diab'))) "
                + (TCari.getText().trim().isEmpty() ? "" :
                   "and (rp.no_rawat like ? or rp.no_rkm_medis like ? or p.nm_pasien like ? "
                   + "or p.no_ktp like ? or dp.kd_penyakit like ? or py.nm_penyakit like ?) ")
                + "order by rp.tgl_registrasi desc,rp.jam_reg desc,rp.no_rawat";
        try (PreparedStatement query = koneksi.prepareStatement(sql)) {
            query.setString(1, Valid.SetTgl(DTPCari1.getSelectedItem() + ""));
            query.setString(2, Valid.SetTgl(DTPCari2.getSelectedItem() + ""));
            if (!TCari.getText().trim().isEmpty()) {
                String cari = "%" + TCari.getText().trim() + "%";
                for (int parameter = 3; parameter <= 8; parameter++) {
                    query.setString(parameter, cari);
                }
            }
            try (ResultSet hasil = query.executeQuery()) {
                while (hasil.next()) {
                    tabMode.addRow(new Object[]{
                        false, hasil.getString("registrasi"), hasil.getString("no_rawat"),
                        hasil.getString("no_rkm_medis"), hasil.getString("nm_pasien"),
                        hasil.getString("no_ktp"), hasil.getString("id_encounter"),
                        hasil.getString("jenis_episode"), hasil.getString("diagnosis"),
                        hasil.getString("kd_poli"), hasil.getString("nm_poli"),
                        hasil.getString("id_episode_sebelumnya"),
                        hasil.getString("id_episode")
                    });
                }
            }
        } catch (Exception e) {
            System.out.println("Notifikasi Episode of Care tampil : " + e);
            if (String.valueOf(e.getMessage()).contains("map_episode_of_care")) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this,
                        "Tabel mapping EpisodeOfCare belum tersedia. Jalankan database/upgrade_episode_of_care_mapping.sql terlebih dahulu.",
                        "Mapping EpisodeOfCare", JOptionPane.ERROR_MESSAGE));
            }
        }
        LCount.setText(""+tabMode.getRowCount());
    }

    public void isCek(){
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_klaim());
        BtnUpdate.setEnabled(akses.getsatu_sehat_kirim_klaim());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_klaim());
        BtnEncounter.setEnabled(akses.getsatu_sehat_kirim_encounter());
    }

    private String field(int row, int column) {
        Object value = tbObat.getValueAt(row, column);
        return value == null ? "" : value.toString().trim();
    }
    
    public JTable getTable(){
        return tbObat;
    }
    
    private void runBackground(Runnable task) {
        if (ceksukses) return;
        if (executor.isShutdown() || executor.isTerminated()) return;
        if (!isDisplayable()) return;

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
        }
    }
    
    @Override
    public void dispose() {
        executor.shutdownNow();
        super.dispose();
    }
}
