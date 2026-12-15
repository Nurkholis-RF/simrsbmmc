/*
  By Mas Elkhanza
 */

package bridging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fungsi.WarnaTable;
import fungsi.batasInput;
import fungsi.koneksiDB;
import java.awt.Dimension;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import fungsi.sekuel;
import fungsi.validasi;
import fungsi.akses;
import layanan.DlgPemberianVaksin;
import satusehatklaim.SatuSehatEncounterReg;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.event.KeyEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.math.BigDecimal;
import java.lang.reflect.InvocationTargetException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import javax.swing.JOptionPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.text.Document;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.StyleSheet;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpStatusCodeException;

/**
 *
 * @author dosen
 */
public final class SatuSehatKirimVaksin extends javax.swing.JDialog {
    private final DefaultTableModel tabMode;
    private sekuel Sequel=new sekuel();
    private validasi Valid=new validasi();
    private Connection koneksi=koneksiDB.condb();
    private PreparedStatement ps;
    private ResultSet rs;   
    private int i=0;
    private String link="",json="",idpasien="",iddokter="";
    private String noRawatSetelahPemberian="";
    private Date tanggalSetelahPemberian;
    private List<KunciPemberianVaksin> pemberianBaruSetelahInput=new ArrayList<>();
    private ApiSatuSehat api=new ApiSatuSehat();
    private HttpHeaders headers ;
    private HttpEntity requestEntity;
    private ObjectMapper mapper = new ObjectMapper();
    private JsonNode root;
    private JsonNode response;
    private SatuSehatCekNIK cekViaSatuSehat=new SatuSehatCekNIK();   
    private StringBuilder htmlContent; 
    private widget.MenuItem ppInputPemberianVaksin;
    private widget.MenuItem ppEditBatchSatusehat;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private volatile boolean ceksukses = false;  
    
    /** Creates new form DlgKamar
     * @param parent
     * @param modal */
    public SatuSehatKirimVaksin(java.awt.Window parent, boolean modal) {
        super(parent, modal?java.awt.Dialog.ModalityType.APPLICATION_MODAL:java.awt.Dialog.ModalityType.MODELESS);
        initComponents();

        ppInputPemberianVaksin=new widget.MenuItem();
        ppInputPemberianVaksin.setText("Input Pemberian Vaksin");
        ppInputPemberianVaksin.addActionListener(evt -> bukaPemberianVaksinTerpilih());
        ppEditBatchSatusehat=new widget.MenuItem();
        ppEditBatchSatusehat.setText("Edit No. Batch Pemberian");
        ppEditBatchSatusehat.setEnabled(false);
        ppEditBatchSatusehat.addActionListener(evt -> editBatchSatusehatTerpilih());
        jPopupMenu1.addSeparator();
        jPopupMenu1.add(ppInputPemberianVaksin);
        jPopupMenu1.add(ppEditBatchSatusehat);
        tbObat.addMouseListener(new java.awt.event.MouseAdapter() {
            private void pilihBaris(java.awt.event.MouseEvent evt) {
                if(evt.isPopupTrigger()){
                    int baris=tbObat.rowAtPoint(evt.getPoint());
                    if(baris>=0){
                        tbObat.setRowSelectionInterval(baris,baris);
                        ppEditBatchSatusehat.setEnabled(akses.getsatu_sehat_kirim_Immunization()
                                &&bisaEditBatchSatusehat(baris));
                    }else{
                        tbObat.clearSelection();
                        ppEditBatchSatusehat.setEnabled(false);
                    }
                }
            }

            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                pilihBaris(evt);
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                pilihBaris(evt);
            }
        });

        this.setLocation(10,2);
        setSize(628,674);

        tabMode=new DefaultTableModel(null,new String[]{
                "P","Tanggal Registrasi","No.Rawat","No.RM","Nama Pasien","No.KTP Pasien","Stts Rawat","Stts Lanjut",
                "ID Encounter","Vaksin Code","Vaksin System","Kode Vaksin","Vaksin Display","Route Code","Route System",
                "Route Display","Dose Code","Dose System",                "Dose Unit","No.Batch","Tanggal & Jam Beri","Jml/Kps","Dosis/No",
                "ID Lokasi Satu Sehat","Nama Unit/Poli","Dokter Penanggung Jawab","No.KTP Praktisi","ID Imunisasi Satu Sehat",
                "No.Faktur"
            }){
              @Override public boolean isCellEditable(int rowIndex, int colIndex){
                return colIndex==0;
             }
             Class[] types = new Class[] {
                 java.lang.Boolean.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,
                 java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class,java.lang.String.class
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

        for (i = 0; i < 29; i++) {
            TableColumn column = tbObat.getColumnModel().getColumn(i);
            if(i==0){
                column.setPreferredWidth(20);
            }else if(i==1){
                column.setPreferredWidth(150);
            }else if(i==2){
                column.setPreferredWidth(105);
            }else if(i==3){
                column.setPreferredWidth(70);
            }else if(i==4){
                column.setPreferredWidth(150);
            }else if(i==5){
                column.setPreferredWidth(110);
            }else if(i==6){
                column.setPreferredWidth(63);
            }else if(i==7){
                column.setPreferredWidth(63);
            }else if(i==8){
                column.setPreferredWidth(210);
            }else if(i==9){
                column.setPreferredWidth(80);
            }else if(i==10){
                column.setPreferredWidth(170);
            }else if(i==11){
                column.setPreferredWidth(80);
            }else if(i==12){
                column.setPreferredWidth(170);
            }else if(i==13){
                column.setPreferredWidth(90);
            }else if(i==14){
                column.setPreferredWidth(170);
            }else if(i==15){
                column.setPreferredWidth(170);
            }else if(i==16){
                column.setPreferredWidth(60);
            }else if(i==17){
                column.setPreferredWidth(170);
            }else if(i==18){
                column.setPreferredWidth(60);
            }else if(i==19){
                column.setPreferredWidth(70);
            }else if(i==20){
                column.setPreferredWidth(150);
            }else if(i==21){
                column.setPreferredWidth(50);
            }else if(i==22){
                column.setPreferredWidth(50);
            }else if(i==23){
                column.setPreferredWidth(210);
            }else if(i==24){
                column.setPreferredWidth(150);
            }else if(i==25){
                column.setPreferredWidth(150);
            }else if(i==26){
                column.setPreferredWidth(105);
            }else if(i==27){
                column.setPreferredWidth(210);
            }else if(i==28){
                column.setMinWidth(0);
                column.setMaxWidth(0);
            }
        }
        tbObat.setDefaultRenderer(Object.class, new WarnaTable());
        
        TCari.setDocument(new batasInput((byte)100).getKata(TCari));
        
        try {
            link=koneksiDB.URLFHIRSATUSEHAT();
        } catch (Exception e) {
            System.out.println("Notif : "+e);
        }   
        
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

        internalFrame1.setBorder(javax.swing.BorderFactory.createTitledBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(240, 245, 235)), "::[ Pengiriman Data Imunisasi Satu Sehat ]::", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Tahoma", 0, 11), new java.awt.Color(50, 50, 50))); // NOI18N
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

        jLabel15.setText("Tgl.Registrasi :");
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

    private void BtnEncounterActionPerformed(java.awt.event.ActionEvent evt) {
        kirimEncounterTerpilih();
    }

    private void BtnKeluarKeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_BtnKeluarKeyPressed
        if(evt.getKeyCode()==KeyEvent.VK_SPACE){
            dispose();
        }else{Valid.pindah(evt,BtnPrint,BtnKeluar);}
    }//GEN-LAST:event_BtnKeluarKeyPressed

    private void BtnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnPrintActionPerformed
        this.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        if(tabMode.getRowCount()==0){
            JOptionPane.showMessageDialog(null,"Maaf, data sudah habis. Tidak ada data yang bisa anda print...!!!!");
            TCari.requestFocus();
        }else if(tabMode.getRowCount()!=0){            
            try{
                htmlContent = new StringBuilder();
                htmlContent.append(                             
                    "<tr class='isi'>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal Registrasi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Rawat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.RM</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Pasien</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Pasien</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Stts Rawat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Stts Lanjut</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Encounter</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Vaksin Code</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Vaksin System</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Kode Vaksin</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Vaksin Display</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Route Code</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Route System</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Route Display</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dose Code</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dose System</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dose Unit</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.Batch</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Tanggal & Jam Beri</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Jml/Kps</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dosis/No</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Lokasi Satu Sehat</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Nama Unit/Poli</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>Dokter Penanggung Jawab</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>No.KTP Praktisi</b></td>"+
                        "<td valign='middle' bgcolor='#FFFAFA' align='center'><b>ID Imunisasi Satu Sehat</b></td>"+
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
                            "<td valign='top'>"+tbObat.getValueAt(i,11).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,12).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,13).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,14).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,15).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,16).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,17).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,18).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,19).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,20).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,21).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,22).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,23).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,24).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,25).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,26).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,27).toString()+"</td>"+
                            "<td valign='top'>"+tbObat.getValueAt(i,28).toString()+"</td>"+
                        "</tr>");
                }
                LoadHTML.setText(
                    "<html>"+
                      "<table width='3000px' border='0' align='center' cellpadding='1px' cellspacing='0' class='tbl_form'>"+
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

                File f = new File("DataSatuSehatImunisasi.html");            
                BufferedWriter bw = new BufferedWriter(new FileWriter(f));            
                bw.write(LoadHTML.getText().replaceAll("<head>","<head>"+
                            "<link href=\"file2.css\" rel=\"stylesheet\" type=\"text/css\" />"+
                            "<table width='3000px' border='0' align='center' cellpadding='3px' cellspacing='0' class='tbl_form'>"+
                                "<tr class='isi2'>"+
                                    "<td valign='top' align='center'>"+
                                        "<font size='4' face='Tahoma'>"+akses.getnamars()+"</font><br>"+
                                        akses.getalamatrs()+", "+akses.getkabupatenrs()+", "+akses.getpropinsirs()+"<br>"+
                                        akses.getkontakrs()+", E-mail : "+akses.getemailrs()+"<br><br>"+
                                        "<font size='2' face='Tahoma'>DATA PENGIRIMAN SATU SEHAT IMUNISAS<br><br></font>"+        
                                    "</td>"+
                               "</tr>"+
                            "</table>")
                );
                bw.close();                         
                Desktop.getDesktop().browse(f.toURI());
            }catch(Exception e){
                System.out.println("Notifikasi : "+e);
            }           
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

    private String field(int row, int column) {
        Object value=tbObat.getValueAt(row,column);
        return value==null?"":value.toString().trim();
    }

    private String validasiPayloadImunisasi(int row) {
        int[] requiredColumns={5,8,9,10,12,13,14,15,16,17,18,19,20,21,22,23,26};
        String[] requiredNames={"NIK pasien","ID Encounter","kode vaksin","sistem kode vaksin","display vaksin",
            "kode rute","sistem kode rute","display rute","kode satuan dosis","sistem kode satuan dosis",
            "display satuan dosis","nomor batch","tanggal/jam pemberian","jumlah dosis","aturan pakai/nomor dosis",
            "ID lokasi SATUSEHAT","NIK dokter"};
        for(int index=0;index<requiredColumns.length;index++){
            if(field(row,requiredColumns[index]).equals("")){
                return "Data "+requiredNames[index]+" belum tersedia.";
            }
        }
        try{
            String kadaluarsa=ambilTanggalKadaluarsa(row);
            if(kadaluarsa.equals("")){
                return "Tanggal kedaluwarsa vaksin belum tersedia. Lengkapi data_batch.tgl_kadaluarsa atau databarang.expire.";
            }
            java.sql.Date.valueOf(kadaluarsa);
        }catch(Exception e){
            return "Tanggal kedaluwarsa vaksin tidak valid: "+e.getMessage();
        }
        try{
            OffsetDateTime.parse(field(row,20));
        }catch(Exception e){
            return "Tanggal/jam pemberian tidak valid: "+field(row,20);
        }
        try{
            if(new BigDecimal(field(row,21).replace(',','.')).compareTo(BigDecimal.ZERO)<=0){
                return "Jumlah dosis harus lebih besar dari nol.";
            }
        }catch(Exception e){
            return "Jumlah dosis tidak valid: "+field(row,21);
        }
        return "";
    }

    private String buatPayloadImunisasi(int row, String idPasien, String idDokter, String idImmunization) throws Exception {
        String error=validasiPayloadImunisasi(row);
        if(!error.equals("")){
            throw new IllegalArgumentException(error);
        }

        ObjectNode payload=mapper.createObjectNode();
        payload.put("resourceType","Immunization");
        if(idImmunization!=null&&!idImmunization.trim().equals("")){
            payload.put("id",idImmunization.trim());
        }
        payload.put("status","completed");
        payload.set("vaccineCode",buatCodeableConcept(field(row,10),field(row,9),field(row,12)));
        payload.putObject("patient").put("reference","Patient/"+idPasien);
        payload.putObject("encounter").put("reference","Encounter/"+field(row,8));
        payload.put("occurrenceDateTime",field(row,20));
        payload.put("recorded",field(row,20));
        payload.put("primarySource",true);

        payload.put("expirationDate",ambilTanggalKadaluarsa(row));

        ObjectNode location=payload.putObject("location");
        location.put("reference","Location/"+field(row,23));
        location.put("display",field(row,24));
        payload.put("lotNumber",field(row,19));
        payload.set("route",buatCodeableConcept(field(row,14),field(row,13),field(row,15)));

        ObjectNode doseQuantity=payload.putObject("doseQuantity");
        doseQuantity.put("value",new BigDecimal(field(row,21).replace(',','.')));
        doseQuantity.put("unit",field(row,18));
        doseQuantity.put("system",field(row,17));
        doseQuantity.put("code",field(row,16));

        ObjectNode performer=mapper.createObjectNode();
        ArrayNode performerFunction=performer.putObject("function").putArray("coding");
        ObjectNode performerCoding=performerFunction.addObject();
        performerCoding.put("system","http://terminology.hl7.org/CodeSystem/v2-0443");
        performerCoding.put("code","AP");
        performerCoding.put("display","Administering Provider");
        performer.putObject("actor").put("reference","Practitioner/"+idDokter);
        payload.putArray("performer").add(performer);

        ArrayNode reasonCoding=mapper.createArrayNode();
        ObjectNode reason=reasonCoding.addObject();
        reason.put("system","http://terminology.kemkes.go.id/CodeSystem/immunization-reason");
        reason.put("code","IM-Program");
        reason.put("display","Imunisasi Program");
        payload.putArray("reasonCode").addObject().set("coding",reasonCoding);

        ArrayNode protocolApplied=payload.putArray("protocolApplied");
        protocolApplied.addObject().put("doseNumberString",field(row,22));
        return mapper.writeValueAsString(payload);
    }

    private String ambilTanggalKadaluarsa(int row) throws Exception {
        String tanggal="";
        String sql="select coalesce(nullif(satu_sehat_pemberian_vaksin.tgl_kadaluarsa,'0000-00-00'),"+
                "nullif(nullif(data_batch.tgl_kadaluarsa,'0000-00-00'),''),"+
                "nullif(nullif(databarang.expire,'0000-00-00'),''),'') as tgl_kadaluarsa "+
                "from databarang left join data_batch on data_batch.kode_brng=databarang.kode_brng "+
                "and data_batch.no_batch=? and data_batch.no_faktur=? "+
                "left join satu_sehat_pemberian_vaksin on satu_sehat_pemberian_vaksin.no_rawat=? "+
                "and satu_sehat_pemberian_vaksin.tgl_perawatan=? and satu_sehat_pemberian_vaksin.jam=? "+
                "and satu_sehat_pemberian_vaksin.kode_brng=databarang.kode_brng "+
                "and satu_sehat_pemberian_vaksin.no_batch=? and satu_sehat_pemberian_vaksin.no_faktur=? "+
                "where databarang.kode_brng=?";
        try(PreparedStatement statement=koneksi.prepareStatement(sql)){
            statement.setString(1,field(row,19));
            statement.setString(2,field(row,28));
            statement.setString(3,field(row,2));
            statement.setString(4,field(row,20).substring(0,10));
            statement.setString(5,field(row,20).substring(11,19));
            statement.setString(6,field(row,19));
            statement.setString(7,field(row,28));
            statement.setString(8,field(row,11));
            try(ResultSet result=statement.executeQuery()){
                if(result.next()){
                    tanggal=result.getString("tgl_kadaluarsa");
                }
            }
        }
        if(tanggal==null||tanggal.trim().equals("")||tanggal.equals("0000-00-00")){
            return "";
        }
        return tanggal.trim();
    }

    private ObjectNode buatCodeableConcept(String system, String code, String display) {
        ObjectNode concept=mapper.createObjectNode();
        ArrayNode coding=concept.putArray("coding");
        ObjectNode item=coding.addObject();
        item.put("system",system);
        item.put("code",code);
        item.put("display",display);
        return concept;
    }

    private void BtnKirimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnKirimActionPerformed
        for(i=0;i<tbObat.getRowCount();i++){
            if(tbObat.getValueAt(i,0).toString().equals("true")&&field(i,27).equals("")&&siapDikirim(i)){
                String urlImmunization=link+"/Immunization";
                String payloadImmunization="";
                try {
                    String error=validasiPayloadImunisasi(i);
                    if(!error.equals("")){
                        throw new IllegalArgumentException(error);
                    }
                    idpasien=cekViaSatuSehat.tampilIDPasien(field(i,5));
                    iddokter=cekViaSatuSehat.tampilIDParktisi(field(i,26));
                    if(idpasien==null||idpasien.trim().equals("")){
                        throw new IllegalArgumentException("Pasien belum memiliki ID SATUSEHAT yang valid.");
                    }
                    if(iddokter==null||iddokter.trim().equals("")){
                        throw new IllegalArgumentException("Dokter penanggung jawab belum memiliki ID Practitioner SATUSEHAT.");
                    }
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
                    payloadImmunization=buatPayloadImunisasi(i,idpasien,iddokter,"");
                    requestEntity = new HttpEntity(payloadImmunization,headers);
                    logRequestImmunization("POST",urlImmunization,payloadImmunization);
                    ResponseEntity<String> hasil=api.getRest().exchange(urlImmunization, HttpMethod.POST, requestEntity, String.class);
                    json=hasil.getBody();
                    logResponseImmunization("POST",urlImmunization,hasil.getStatusCode().value(),json);
                    root = mapper.readTree(json);
                    response = root.path("id");
                    if(response.asText().trim().equals("")){
                        throw new IllegalStateException("SATUSEHAT tidak mengembalikan ID Immunization. Respons: "+json);
                    }
                    String idImmunization=response.asText();
                    if(Sequel.menyimpantf2("satu_sehat_immunization","?,?,?,?,?,?,?","Imunisasi/Vaksin",7,new String[]{
                        field(i,2),field(i,20).substring(0,10),field(i,20).substring(11,19),
                        field(i,11),field(i,19),field(i,28),idImmunization
                    })==true){
                        tbObat.setValueAt(idImmunization,i,27);
                        tbObat.setValueAt(false,i,0);
                    }else{
                        throw new IllegalStateException("Immunization berhasil dibuat di SATUSEHAT dengan ID "+idImmunization+
                                ", tetapi ID gagal disimpan ke database lokal. Jangan kirim ulang sebelum data lokal diperiksa.");
                    }
                } catch (Exception e) {
                    catatErrorImmunization("POST",urlImmunization,payloadImmunization,e);
                    JOptionPane.showMessageDialog(this,"Gagal mengirim Immunization untuk No. Rawat "+field(i,2)+":\n"+
                            pesanErrorImmunization(e),"Pengiriman Immunization",JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }//GEN-LAST:event_BtnKirimActionPerformed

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
        for(i=0;i<tbObat.getRowCount();i++){
            if(tbObat.getValueAt(i,0).toString().equals("true")&&!field(i,27).equals("")&&siapDikirim(i)){
                String urlImmunization=link+"/Immunization/"+field(i,27);
                String payloadImmunization="";
                try {
                    String error=validasiPayloadImunisasi(i);
                    if(!error.equals("")){
                        throw new IllegalArgumentException(error);
                    }
                    idpasien=cekViaSatuSehat.tampilIDPasien(field(i,5));
                    iddokter=cekViaSatuSehat.tampilIDParktisi(field(i,26));
                    if(idpasien==null||idpasien.trim().equals("")){
                        throw new IllegalArgumentException("Pasien belum memiliki ID SATUSEHAT yang valid.");
                    }
                    if(iddokter==null||iddokter.trim().equals("")){
                        throw new IllegalArgumentException("Dokter penanggung jawab belum memiliki ID Practitioner SATUSEHAT.");
                    }
                    headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "Bearer "+api.TokenSatuSehat());
                    payloadImmunization=buatPayloadImunisasi(i,idpasien,iddokter,field(i,27));
                    requestEntity = new HttpEntity(payloadImmunization,headers);
                    logRequestImmunization("PUT",urlImmunization,payloadImmunization);
                    ResponseEntity<String> hasil=api.getRest().exchange(urlImmunization, HttpMethod.PUT, requestEntity, String.class);
                    json=hasil.getBody();
                    logResponseImmunization("PUT",urlImmunization,hasil.getStatusCode().value(),json);
                    root=mapper.readTree(json);
                    if(!root.path("id").asText().trim().equals(field(i,27))){
                        throw new IllegalStateException("Respons SATUSEHAT tidak mengonfirmasi ID Immunization yang diperbarui. Respons: "+json);
                    }
                    tbObat.setValueAt(false,i,0);
                } catch (Exception e) {
                    catatErrorImmunization("PUT",urlImmunization,payloadImmunization,e);
                    JOptionPane.showMessageDialog(this,"Gagal memperbarui Immunization "+field(i,27)+":\n"+
                            pesanErrorImmunization(e),"Pengiriman Immunization",JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }//GEN-LAST:event_BtnUpdateActionPerformed

    private void logRequestImmunization(String method, String url, String payload) {
        System.out.println("[SATUSEHAT Immunization] "+method+" "+url);
        System.out.println("[SATUSEHAT Immunization] Request JSON: "+payload);
    }

    private void logResponseImmunization(String method, String url, int status, String body) {
        System.out.println("[SATUSEHAT Immunization] "+method+" "+url+" -> HTTP "+status);
        System.out.println("[SATUSEHAT Immunization] Response JSON: "+body);
    }

    private void catatErrorImmunization(String method, String url, String payload, Exception error) {
        System.out.println("[SATUSEHAT Immunization] "+method+" "+url+" gagal.");
        if(!payload.equals("")){
            System.out.println("[SATUSEHAT Immunization] Request JSON: "+payload);
        }
        if(error instanceof HttpStatusCodeException){
            HttpStatusCodeException httpError=(HttpStatusCodeException)error;
            System.out.println("[SATUSEHAT Immunization] HTTP "+httpError.getStatusCode().value());
            System.out.println("[SATUSEHAT Immunization] Response body: "+httpError.getResponseBodyAsString());
        }else{
            error.printStackTrace(System.out);
        }
    }

    private String pesanErrorImmunization(Exception error) {
        if(error instanceof HttpStatusCodeException){
            HttpStatusCodeException httpError=(HttpStatusCodeException)error;
            return "HTTP "+httpError.getStatusCode().value()+" "+httpError.getStatusText()+"\n"+
                    httpError.getResponseBodyAsString();
        }
        return error.getMessage()==null?error.toString():error.getMessage();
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
        if(!noRawatSetelahPemberian.trim().equals("")){
            runBackground(() -> {
                tampil();
                try{
                    SwingUtilities.invokeAndWait(() -> {
                        int jumlahSiapDikirim=0;
                        int jumlahPemberianDitemukan=0;
                        for(int baris=0;baris<tbObat.getRowCount();baris++){
                            if(noRawatSetelahPemberian.equals(tbObat.getValueAt(baris,2).toString())
                                    &&pemberianBaru(baris)){
                                jumlahPemberianDitemukan++;
                                if(tbObat.getValueAt(baris,27).toString().trim().equals("")
                                        &&siapDikirim(baris)){
                                    tbObat.setValueAt(true,baris,0);
                                    jumlahSiapDikirim++;
                                }
                            }
                        }
                        if(jumlahSiapDikirim>0){
                            JOptionPane.showMessageDialog(this,jumlahSiapDikirim+
                                    " pemberian vaksin yang baru disimpan siap ditinjau dan dikirim ke SATUSEHAT.");
                            tbObat.requestFocus();
                        }else if(jumlahPemberianDitemukan==0){
                            JOptionPane.showMessageDialog(this,
                                    "Pemberian vaksin baru tidak ditemukan pada daftar. Baris vaksin lain tetap tersedia untuk ditinjau.",
                                    "Pengiriman Vaksin",JOptionPane.WARNING_MESSAGE);
                        }else{
                            JOptionPane.showMessageDialog(this,
                                    "Pemberian vaksin baru ditemukan, tetapi belum memenuhi data wajib untuk dikirim. "
                                    +"Lengkapi data vaksin, Encounter, lokasi, dan dokter. Baris vaksin lain tidak dipilih otomatis.",
                                    "Pengiriman Vaksin",JOptionPane.WARNING_MESSAGE);
                        }
                    });
                }catch(InterruptedException e){
                    Thread.currentThread().interrupt();
                    System.out.println("Notifikasi pemilihan vaksin : "+e);
                }catch(InvocationTargetException e){
                    System.out.println("Notifikasi pemilihan vaksin : "+e.getCause());
                }
            });
        }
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
            SatuSehatKirimVaksin dialog = new SatuSehatKirimVaksin(new javax.swing.JFrame(), true);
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
    private widget.MenuItem ppBersihkan;
    private widget.MenuItem ppPilihSemua;
    private widget.Button BtnEncounter;
    private widget.Table tbObat;
    // End of variables declaration//GEN-END:variables
    
    private void tampil() {
        List<Object[]> dataTampil=new ArrayList<>();
        String noRawatFilter=noRawatSetelahPemberian.trim();
        boolean filterKunjungan=!noRawatFilter.equals("");
        String kataCari=filterKunjungan?"":TCari.getText();
        try{
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "case when ifnull(detail_pemberian_obat.jml,0)>0 then 'Sudah' else reg_periksa.stts end as stts,reg_periksa.status_lanjut,satu_sehat_encounter.id_encounter,satu_sehat_mapping_vaksin.vaksin_code,satu_sehat_mapping_vaksin.vaksin_system,"+
                   "satu_sehat_mapping_vaksin.kode_brng,satu_sehat_mapping_vaksin.vaksin_display,satu_sehat_mapping_vaksin.route_code,satu_sehat_mapping_vaksin.route_system,"+
                   "satu_sehat_mapping_vaksin.route_display,satu_sehat_mapping_vaksin.dose_quantity_code,satu_sehat_mapping_vaksin.dose_quantity_system,"+
                   "satu_sehat_mapping_vaksin.dose_quantity_unit,detail_pemberian_obat.no_batch,"+
                   "detail_pemberian_obat.tgl_perawatan,detail_pemberian_obat.jam,"+
                   "detail_pemberian_obat.jml,'1' as aturan,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,poliklinik.nm_poli,pegawai.nama,pegawai.no_ktp as ktppraktisi,"+
                   "ifnull(satu_sehat_immunization.id_immunization,'') as id_immunization,detail_pemberian_obat.no_faktur "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "left join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join detail_pemberian_obat on detail_pemberian_obat.no_rawat=reg_periksa.no_rawat "+
                   "inner join satu_sehat_mapping_vaksin on satu_sehat_mapping_vaksin.kode_brng=detail_pemberian_obat.kode_brng "+
                   "left join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=reg_periksa.kd_poli "+
                   "left join poliklinik on poliklinik.kd_poli=satu_sehat_mapping_lokasi_ralan.kd_poli "+
                   "left join pegawai on reg_periksa.kd_dokter=pegawai.nik "+
                   "left join satu_sehat_immunization on satu_sehat_immunization.no_rawat=detail_pemberian_obat.no_rawat and satu_sehat_immunization.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and "+
                   "satu_sehat_immunization.jam=detail_pemberian_obat.jam and satu_sehat_immunization.kode_brng=detail_pemberian_obat.kode_brng and "+
                   "satu_sehat_immunization.no_batch=detail_pemberian_obat.no_batch and "+
                   "satu_sehat_immunization.no_faktur=detail_pemberian_obat.no_faktur "+
                   "where ifnull(detail_pemberian_obat.no_batch,'')<>'' and "+
                   (filterKunjungan?"reg_periksa.no_rawat=? ":"reg_periksa.tgl_registrasi between ? and ? ")+
                   (kataCari.equals("")?"":"and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "+
                   "pasien.nm_pasien like ? or pasien.no_ktp like ? or satu_sehat_mapping_vaksin.kode_brng like ? or satu_sehat_mapping_vaksin.vaksin_display like ? or "+
                   "(case when ifnull(detail_pemberian_obat.jml,0)>0 then 'Sudah' else reg_periksa.stts end) like ? or reg_periksa.status_lanjut like ?)"));
            try {
                int parameter=1;
                if(filterKunjungan){
                    ps.setString(parameter++,noRawatFilter);
                }else{
                    ps.setString(parameter++,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                    ps.setString(parameter++,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                }
                if(!kataCari.equals("")){
                    for(int pencarian=0;pencarian<8;pencarian++){
                        ps.setString(parameter++,"%"+kataCari+"%");
                    }
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    dataTampil.add(new Object[]{
                        false,rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00",rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("no_ktp"),rs.getString("stts"),rs.getString("status_lanjut"),rs.getString("id_encounter"),rs.getString("vaksin_code"),rs.getString("vaksin_system"),
                        rs.getString("kode_brng"),rs.getString("vaksin_display"),rs.getString("route_code"),rs.getString("route_system"),rs.getString("route_display"),rs.getString("dose_quantity_code"),
                        rs.getString("dose_quantity_system"),rs.getString("dose_quantity_unit"),rs.getString("no_batch"),rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"+07:00",
                        rs.getString("jml"),rs.getString("aturan"),rs.getString("id_lokasi_satusehat"),rs.getString("nm_poli"),rs.getString("nama"),rs.getString("ktppraktisi"),
                        rs.getString("id_immunization"),rs.getString("no_faktur")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
            
            ps=koneksi.prepareStatement(
                   "select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,pasien.no_ktp,"+
                   "case when ifnull(detail_pemberian_obat.jml,0)>0 then 'Sudah' else reg_periksa.stts end as stts,reg_periksa.status_lanjut,satu_sehat_encounter.id_encounter,satu_sehat_mapping_vaksin.vaksin_code,satu_sehat_mapping_vaksin.vaksin_system,"+
                   "satu_sehat_mapping_vaksin.kode_brng,satu_sehat_mapping_vaksin.vaksin_display,satu_sehat_mapping_vaksin.route_code,satu_sehat_mapping_vaksin.route_system,"+
                   "satu_sehat_mapping_vaksin.route_display,satu_sehat_mapping_vaksin.dose_quantity_code,satu_sehat_mapping_vaksin.dose_quantity_system,"+
                   "satu_sehat_mapping_vaksin.dose_quantity_unit,detail_pemberian_obat.no_batch,"+
                   "detail_pemberian_obat.tgl_perawatan,detail_pemberian_obat.jam,"+
                   "detail_pemberian_obat.jml,'1' as aturan,satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,poliklinik.nm_poli,pegawai.nama,pegawai.no_ktp as ktppraktisi,"+
                   "ifnull(satu_sehat_immunization.id_immunization,'') as id_immunization,detail_pemberian_obat.no_faktur "+
                   "from reg_periksa inner join pasien on reg_periksa.no_rkm_medis=pasien.no_rkm_medis "+
                   "left join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "inner join detail_pemberian_obat on detail_pemberian_obat.no_rawat=reg_periksa.no_rawat "+
                   "inner join satu_sehat_mapping_vaksin on satu_sehat_mapping_vaksin.kode_brng=detail_pemberian_obat.kode_brng "+
                   "left join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=reg_periksa.kd_poli "+
                   "left join poliklinik on poliklinik.kd_poli=satu_sehat_mapping_lokasi_ralan.kd_poli "+
                   "left join pegawai on reg_periksa.kd_dokter=pegawai.nik "+
                   "left join satu_sehat_immunization on satu_sehat_immunization.no_rawat=detail_pemberian_obat.no_rawat and satu_sehat_immunization.tgl_perawatan=detail_pemberian_obat.tgl_perawatan and "+
                   "satu_sehat_immunization.jam=detail_pemberian_obat.jam and satu_sehat_immunization.kode_brng=detail_pemberian_obat.kode_brng and "+
                   "satu_sehat_immunization.no_batch=detail_pemberian_obat.no_batch and "+
                   "satu_sehat_immunization.no_faktur=detail_pemberian_obat.no_faktur "+
                   "where ifnull(detail_pemberian_obat.no_batch,'')='' and "+
                   (filterKunjungan?"reg_periksa.no_rawat=? ":"reg_periksa.tgl_registrasi between ? and ? ")+
                   (kataCari.equals("")?"":"and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "+
                   "pasien.nm_pasien like ? or pasien.no_ktp like ? or satu_sehat_mapping_vaksin.kode_brng like ? or satu_sehat_mapping_vaksin.vaksin_display like ? or "+
                   "(case when ifnull(detail_pemberian_obat.jml,0)>0 then 'Sudah' else reg_periksa.stts end) like ? or reg_periksa.status_lanjut like ?)"));
            try {
                int parameter=1;
                if(filterKunjungan){
                    ps.setString(parameter++,noRawatFilter);
                }else{
                    ps.setString(parameter++,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                    ps.setString(parameter++,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                }
                if(!kataCari.equals("")){
                    for(int pencarian=0;pencarian<8;pencarian++){
                        ps.setString(parameter++,"%"+kataCari+"%");
                    }
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    dataTampil.add(new Object[]{
                        false,rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00",rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("no_ktp"),rs.getString("stts"),rs.getString("status_lanjut"),rs.getString("id_encounter"),rs.getString("vaksin_code"),rs.getString("vaksin_system"),
                        rs.getString("kode_brng"),rs.getString("vaksin_display"),rs.getString("route_code"),rs.getString("route_system"),rs.getString("route_display"),rs.getString("dose_quantity_code"),
                        rs.getString("dose_quantity_system"),rs.getString("dose_quantity_unit"),rs.getString("no_batch"),rs.getString("tgl_perawatan")+"T"+rs.getString("jam")+"+07:00",
                        rs.getString("jml"),rs.getString("aturan"),rs.getString("id_lokasi_satusehat"),rs.getString("nm_poli"),rs.getString("nama"),rs.getString("ktppraktisi"),
                        rs.getString("id_immunization"),rs.getString("no_faktur")
                    });
                }
            } catch (Exception e) {
                System.out.println("Notif : "+e);
            } finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }

            String sqlKunjungan="select reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.no_rawat,reg_periksa.no_rkm_medis,"+
                   "pasien.nm_pasien,pasien.no_ktp,reg_periksa.stts,reg_periksa.status_lanjut,ifnull(satu_sehat_encounter.id_encounter,'') as id_encounter,"+
                   "ifnull(mapping_resep.vaksin_code,'') as vaksin_code,ifnull(mapping_resep.vaksin_system,'') as vaksin_system,"+
                   "ifnull(mapping_resep.kode_brng,'') as kode_brng,"+
                   "ifnull(mapping_resep.vaksin_display,'Kunjungan poli vaksin - belum ada pemberian') as vaksin_display,"+
                   "ifnull(mapping_resep.route_code,'') as route_code,ifnull(mapping_resep.route_system,'') as route_system,"+
                   "ifnull(mapping_resep.route_display,'') as route_display,ifnull(mapping_resep.dose_quantity_code,'') as dose_quantity_code,"+
                   "ifnull(mapping_resep.dose_quantity_system,'') as dose_quantity_system,ifnull(mapping_resep.dose_quantity_unit,'') as dose_quantity_unit,"+
                   "ifnull(satu_sehat_mapping_lokasi_ralan.id_lokasi_satusehat,'') as id_lokasi_satusehat,poliklinik.nm_poli,"+
                   "ifnull(pegawai.nama,'') as nama,ifnull(pegawai.no_ktp,'') as ktppraktisi "+
                   "from reg_periksa inner join pasien on pasien.no_rkm_medis=reg_periksa.no_rkm_medis "+
                   "inner join poliklinik on poliklinik.kd_poli=reg_periksa.kd_poli "+
                   "left join satu_sehat_encounter on satu_sehat_encounter.no_rawat=reg_periksa.no_rawat "+
                   "left join satu_sehat_mapping_lokasi_ralan on satu_sehat_mapping_lokasi_ralan.kd_poli=reg_periksa.kd_poli "+
                   "left join pegawai on pegawai.nik=reg_periksa.kd_dokter "+
                   "left join (select distinct resep_obat.no_rawat,mapping_resep.vaksin_code,mapping_resep.vaksin_system,"+
                   "mapping_resep.kode_brng,mapping_resep.vaksin_display,mapping_resep.route_code,mapping_resep.route_system,"+
                   "mapping_resep.route_display,mapping_resep.dose_quantity_code,mapping_resep.dose_quantity_system,"+
                   "mapping_resep.dose_quantity_unit from resep_obat "+
                   "inner join resep_dokter on resep_dokter.no_resep=resep_obat.no_resep "+
                   "inner join satu_sehat_mapping_vaksin mapping_resep on mapping_resep.kode_brng=resep_dokter.kode_brng) mapping_resep "+
                   "on mapping_resep.no_rawat=reg_periksa.no_rawat "+
                   "where (lower(poliklinik.nm_poli) like '%vaksin%' or lower(poliklinik.nm_poli) like '%imunisasi%' or "+
                   "exists (select 1 from resep_obat inner join resep_dokter on resep_dokter.no_resep=resep_obat.no_resep "+
                   "inner join satu_sehat_mapping_vaksin on satu_sehat_mapping_vaksin.kode_brng=resep_dokter.kode_brng "+
                   "where resep_obat.no_rawat=reg_periksa.no_rawat) "+
                   (filterKunjungan?"or reg_periksa.no_rawat=? ":"")+") "+
                   "and ((mapping_resep.kode_brng is not null and not exists (select 1 from detail_pemberian_obat "+
                   "where detail_pemberian_obat.no_rawat=reg_periksa.no_rawat and "+
                   "detail_pemberian_obat.kode_brng=mapping_resep.kode_brng)) or "+
                   "(mapping_resep.kode_brng is null and not exists (select 1 from detail_pemberian_obat "+
                   "inner join satu_sehat_mapping_vaksin on satu_sehat_mapping_vaksin.kode_brng=detail_pemberian_obat.kode_brng "+
                   "where detail_pemberian_obat.no_rawat=reg_periksa.no_rawat))) "+
                   "and "+(filterKunjungan?"reg_periksa.no_rawat=? ":"reg_periksa.tgl_registrasi between ? and ? ")+
                   (kataCari.equals("")?"":"and (reg_periksa.no_rawat like ? or reg_periksa.no_rkm_medis like ? or "+
                   "pasien.nm_pasien like ? or pasien.no_ktp like ? or poliklinik.nm_poli like ?) ");
            ps=koneksi.prepareStatement(sqlKunjungan);
            try{
                int parameter=1;
                if(filterKunjungan){
                    ps.setString(parameter++,noRawatFilter);
                    ps.setString(parameter++,noRawatFilter);
                }else{
                    ps.setString(parameter++,Valid.SetTgl(DTPCari1.getSelectedItem()+""));
                    ps.setString(parameter++,Valid.SetTgl(DTPCari2.getSelectedItem()+""));
                }
                if(!kataCari.equals("")){
                    for(int pencarian=0;pencarian<5;pencarian++){
                        ps.setString(parameter++,"%"+kataCari+"%");
                    }
                }
                rs=ps.executeQuery();
                while(rs.next()){
                    dataTampil.add(new Object[]{
                        false,rs.getString("tgl_registrasi")+"T"+rs.getString("jam_reg")+"+07:00",
                        rs.getString("no_rawat"),rs.getString("no_rkm_medis"),rs.getString("nm_pasien"),
                        rs.getString("no_ktp"),rs.getString("stts"),rs.getString("status_lanjut"),
                        rs.getString("id_encounter"),rs.getString("vaksin_code"),rs.getString("vaksin_system"),
                        rs.getString("kode_brng"),rs.getString("vaksin_display"),rs.getString("route_code"),
                        rs.getString("route_system"),rs.getString("route_display"),rs.getString("dose_quantity_code"),
                        rs.getString("dose_quantity_system"),rs.getString("dose_quantity_unit"),"","","","",
                        rs.getString("id_lokasi_satusehat"),
                        rs.getString("nm_poli"),rs.getString("nama"),rs.getString("ktppraktisi"),"",""
                    });
                }
            }catch(Exception e){
                System.out.println("Notif : "+e);
            }finally{
                if(rs!=null){
                    rs.close();
                }
                if(ps!=null){
                    ps.close();
                }
            }
        }catch(Exception e){
            System.out.println("Notifikasi : "+e);
        }
        Runnable perbaruiTabel=() -> {
            tabMode.setRowCount(0);
            for(Object[] baris:dataTampil){
                tabMode.addRow(baris);
            }
            LCount.setText(""+tabMode.getRowCount());
        };
        if(SwingUtilities.isEventDispatchThread()){
            perbaruiTabel.run();
        }else{
            try{
                SwingUtilities.invokeAndWait(perbaruiTabel);
            }catch(InterruptedException e){
                Thread.currentThread().interrupt();
                System.out.println("Notifikasi memperbarui daftar vaksin : "+e);
            }catch(InvocationTargetException e){
                System.out.println("Notifikasi memperbarui daftar vaksin : "+e.getCause());
            }
        }
    }

    private boolean siapDikirim(int row) {
        return !field(row,9).equals("")&&!field(row,19).equals("")&&!field(row,20).equals("")
                &&!field(row,21).equals("")&&!field(row,22).equals("");
    }

    public void isCek(){
        BtnKirim.setEnabled(akses.getsatu_sehat_kirim_Immunization());
        BtnUpdate.setEnabled(akses.getsatu_sehat_kirim_Immunization());
        BtnPrint.setEnabled(akses.getsatu_sehat_kirim_Immunization());
        BtnEncounter.setEnabled(akses.getsatu_sehat_kirim_encounter());
    }

    private void kirimEncounterTerpilih() {
        java.util.Set<String> daftarNoRawat=new java.util.LinkedHashSet<>();
        for(int baris=0;baris<tbObat.getRowCount();baris++){
            if(Boolean.TRUE.equals(tbObat.getValueAt(baris,0))){
                String noRawat=field(baris,2);
                if(!noRawat.equals("")){
                    daftarNoRawat.add(noRawat);
                }
            }
        }
        if(daftarNoRawat.isEmpty()&&tbObat.getSelectedRow()>=0){
            int baris=tbObat.convertRowIndexToModel(tbObat.getSelectedRow());
            String noRawat=field(baris,2);
            if(!noRawat.equals("")){
                daftarNoRawat.add(noRawat);
            }
        }
        if(daftarNoRawat.isEmpty()){
            JOptionPane.showMessageDialog(this,"Pilih dahulu kunjungan yang akan dikirim Encounter-nya.",
                    "Encounter SATUSEHAT",JOptionPane.WARNING_MESSAGE);
            return;
        }

        java.util.List<String> daftar=new java.util.ArrayList<>(daftarNoRawat);
        runBackground(() -> {
            StringBuilder ringkasan=new StringBuilder();
            int berhasil=0;
            SatuSehatEncounterReg pengirim=new SatuSehatEncounterReg();
            for(String noRawat:daftar){
                SatuSehatEncounterReg.Hasil hasil=pengirim.kirim(noRawat);
                if(hasil.berhasil){
                    berhasil++;
                }
                ringkasan.append(noRawat).append(" : ").append(hasil.pesan).append('\n');
            }
            tampil();
            final int jumlahBerhasil=berhasil;
            final String detail=ringkasan.toString();
            SwingUtilities.invokeLater(() -> {
                if(isDisplayable()){
                    JOptionPane.showMessageDialog(this,
                            "Berhasil "+jumlahBerhasil+" dari "+daftar.size()+" kunjungan.\n\n"+detail,
                            "Encounter SATUSEHAT",
                            jumlahBerhasil==daftar.size()?JOptionPane.INFORMATION_MESSAGE:JOptionPane.WARNING_MESSAGE);
                }
            });
        });
    }

    private void bukaPemberianVaksinTerpilih() {
        int barisTampilan=tbObat.getSelectedRow();
        if(barisTampilan<0){
            JOptionPane.showMessageDialog(this,"Pilih kunjungan pasien terlebih dahulu.",
                    "Input Pemberian Vaksin",JOptionPane.WARNING_MESSAGE);
            return;
        }

        int baris=tbObat.convertRowIndexToModel(barisTampilan);
        String noRawat=field(baris,2);
        if(noRawat.equals("")){
            JOptionPane.showMessageDialog(this,"Nomor rawat pada baris terpilih tidak tersedia.",
                    "Input Pemberian Vaksin",JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql="select reg_periksa.no_rawat,reg_periksa.no_rkm_medis,pasien.nm_pasien,"+
                "reg_periksa.tgl_registrasi,reg_periksa.jam_reg,reg_periksa.kd_dokter,pegawai.nama "+
                "from reg_periksa inner join pasien on pasien.no_rkm_medis=reg_periksa.no_rkm_medis "+
                "left join pegawai on pegawai.nik=reg_periksa.kd_dokter where reg_periksa.no_rawat=?";
        String noRM="",namaPasien="",tanggal="",jam="",kodeDokter="",namaDokter="";
        try(PreparedStatement statement=koneksi.prepareStatement(sql)){
            statement.setString(1,noRawat);
            try(ResultSet result=statement.executeQuery()){
                if(!result.next()){
                    JOptionPane.showMessageDialog(this,"Data kunjungan "+noRawat+" tidak ditemukan.",
                            "Input Pemberian Vaksin",JOptionPane.ERROR_MESSAGE);
                    return;
                }
                noRM=result.getString("no_rkm_medis");
                namaPasien=result.getString("nm_pasien");
                tanggal=result.getString("tgl_registrasi");
                jam=result.getString("jam_reg");
                kodeDokter=result.getString("kd_dokter");
                namaDokter=result.getString("nama");
            }
        }catch(Exception e){
            System.out.println("Gagal membuka input pemberian vaksin untuk "+noRawat+" : "+e);
            JOptionPane.showMessageDialog(this,"Tidak dapat membuka input pemberian vaksin:\n"+e.getMessage(),
                    "Input Pemberian Vaksin",JOptionPane.ERROR_MESSAGE);
            return;
        }
        DlgPemberianVaksin.buka(noRawat,noRM,namaPasien,tanggal,jam,kodeDokter,namaDokter,
                new Dimension(getWidth(),getHeight()),this);
    }

    private boolean bisaEditBatchSatusehat(int baris) {
        return baris>=0
                &&!field(baris,2).equals("")
                &&!field(baris,11).equals("")
                &&!field(baris,20).equals("")
                &&field(baris,27).equals("")
                &&field(baris,19).equals("");
    }

    private void editBatchSatusehatTerpilih() {
        int baris=tbObat.getSelectedRow();
        if(!akses.getsatu_sehat_kirim_Immunization()||!bisaEditBatchSatusehat(baris)){
            JOptionPane.showMessageDialog(this,
                    "Edit batch hanya tersedia bagi pengguna berwenang, untuk pemberian yang belum memiliki batch dan belum dikirim.",
                    "Edit No. Batch Pemberian",JOptionPane.WARNING_MESSAGE);
            return;
        }

        JTextField inputBatch=new JTextField(24);
        JTextField inputKadaluarsa=new JTextField(12);
        JPanel panel=new JPanel(new java.awt.GridLayout(0,2,6,6));
        panel.add(new JLabel("No. Batch"));
        panel.add(inputBatch);
        panel.add(new JLabel("Tanggal kedaluwarsa (yyyy-MM-dd)"));
        panel.add(inputKadaluarsa);
        panel.add(new JLabel(""));
        panel.add(new JLabel("Batch transaksi diperbarui; saldo stok tidak diubah."));
        int pilihan=JOptionPane.showConfirmDialog(this,panel,"Edit No. Batch Pemberian",
                JOptionPane.OK_CANCEL_OPTION,JOptionPane.QUESTION_MESSAGE);
        if(pilihan!=JOptionPane.OK_OPTION){
            return;
        }

        String noBatch=inputBatch.getText().trim();
        String tanggalKadaluarsa=inputKadaluarsa.getText().trim();
        if(noBatch.isEmpty()){
            JOptionPane.showMessageDialog(this,"No. Batch wajib diisi.",
                    "Edit No. Batch Pemberian",JOptionPane.WARNING_MESSAGE);
            return;
        }
        if(noBatch.length()>20){
            JOptionPane.showMessageDialog(this,"No. Batch maksimal 20 karakter.",
                    "Edit No. Batch Pemberian",JOptionPane.WARNING_MESSAGE);
            return;
        }
        try{
            java.sql.Date tanggalBatch=java.sql.Date.valueOf(tanggalKadaluarsa);
            java.sql.Date tanggalBeri=java.sql.Date.valueOf(field(baris,20).substring(0,10));
            if(tanggalBatch.before(tanggalBeri)){
                JOptionPane.showMessageDialog(this,"Tanggal kedaluwarsa tidak boleh sebelum tanggal pemberian vaksin.",
                        "Edit No. Batch Pemberian",JOptionPane.WARNING_MESSAGE);
                return;
            }
        }catch(IllegalArgumentException e){
            JOptionPane.showMessageDialog(this,"Tanggal kedaluwarsa wajib berformat yyyy-MM-dd.",
                    "Edit No. Batch Pemberian",JOptionPane.WARNING_MESSAGE);
            return;
        }

        try{
            try(Connection transaksi=koneksiDB.newConnection()){
                transaksi.setAutoCommit(false);
                try{
                    hapusCatatanBatchLama(transaksi,baris);
                    int jumlahDiubah=ubahBatchTransaksi(transaksi,baris,noBatch);
                    if(jumlahDiubah!=1){
                        throw new IllegalStateException("Transaksi vaksin tidak ditemukan atau batch sudah berubah. Muat ulang data sebelum mencoba lagi.");
                    }
                    simpanCatatanBatch(transaksi,baris,noBatch,tanggalKadaluarsa);
                    transaksi.commit();
                }catch(Exception e){
                    try{
                        transaksi.rollback();
                    }catch(Exception rollbackError){
                        e.addSuppressed(rollbackError);
                    }
                    throw e;
                }
            }
            JOptionPane.showMessageDialog(this,"Nomor batch transaksi berhasil diperbarui. Saldo stok tidak diubah.",
                    "Edit No. Batch Pemberian",JOptionPane.INFORMATION_MESSAGE);
            runBackground(() ->tampil());
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,"Gagal memperbarui nomor batch transaksi:\n"+e.getMessage(),
                    "Edit No. Batch Pemberian",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusCatatanBatchLama(Connection transaksi,int baris) throws Exception {
        String sql="delete from satu_sehat_pemberian_vaksin where no_rawat=? and tgl_perawatan=? "
                +"and jam=? and kode_brng=? and no_batch=? and no_faktur=?";
        try(PreparedStatement statement=transaksi.prepareStatement(sql)){
            isiParameterKunciPemberian(statement,baris);
            statement.executeUpdate();
        }
    }

    private int ubahBatchTransaksi(Connection transaksi,int baris,String noBatch) throws Exception {
        String sql="update detail_pemberian_obat set no_batch=? where no_rawat=? and tgl_perawatan=? "
                +"and jam=? and kode_brng=? and no_batch=? and no_faktur=? and ifnull(no_batch,'')=''";
        try(PreparedStatement statement=transaksi.prepareStatement(sql)){
            statement.setString(1,noBatch);
            statement.setString(2,field(baris,2));
            statement.setString(3,field(baris,20).substring(0,10));
            statement.setString(4,field(baris,20).substring(11,19));
            statement.setString(5,field(baris,11));
            statement.setString(6,field(baris,19));
            statement.setString(7,field(baris,28));
            return statement.executeUpdate();
        }
    }

    private void simpanCatatanBatch(Connection transaksi,int baris,String noBatch,String tanggalKadaluarsa) throws Exception {
        String sql="insert into satu_sehat_pemberian_vaksin "
                +"(no_rawat,tgl_perawatan,jam,kode_brng,no_batch,no_faktur,tgl_kadaluarsa,dibuat_oleh) "
                +"values(?,?,?,?,?,?,?,?) on duplicate key update tgl_kadaluarsa=values(tgl_kadaluarsa)";
        try(PreparedStatement statement=transaksi.prepareStatement(sql)){
            statement.setString(1,field(baris,2));
            statement.setString(2,field(baris,20).substring(0,10));
            statement.setString(3,field(baris,20).substring(11,19));
            statement.setString(4,field(baris,11));
            statement.setString(5,noBatch);
            statement.setString(6,field(baris,28));
            statement.setDate(7,java.sql.Date.valueOf(tanggalKadaluarsa));
            statement.setString(8,akses.getkode());
            statement.executeUpdate();
        }
    }

    private void isiParameterKunciPemberian(PreparedStatement statement,int baris) throws Exception {
        statement.setString(1,field(baris,2));
        statement.setString(2,field(baris,20).substring(0,10));
        statement.setString(3,field(baris,20).substring(11,19));
        statement.setString(4,field(baris,11));
        statement.setString(5,field(baris,19));
        statement.setString(6,field(baris,28));
    }

    private boolean pemberianBaru(int baris) {
        String tanggalJam=field(baris,20);
        String kodeBrng=field(baris,11);
        String noBatch=field(baris,19);
        String noFaktur=field(baris,28);
        for(KunciPemberianVaksin pemberian:pemberianBaruSetelahInput){
            if(pemberian.cocok(tanggalJam,kodeBrng,noBatch,noFaktur)){
                return true;
            }
        }
        return false;
    }

    public static final class KunciPemberianVaksin {
        private final String tanggalJam;
        private final String kodeBrng;
        private final String noBatch;
        private final String noFaktur;

        public KunciPemberianVaksin(String tanggalPerawatan, String jam,
                String kodeBrng, String noBatch, String noFaktur) {
            this.tanggalJam=nilai(tanggalPerawatan)+"T"+nilai(jam)+"+07:00";
            this.kodeBrng=nilai(kodeBrng);
            this.noBatch=nilai(noBatch);
            this.noFaktur=nilai(noFaktur);
        }

        private boolean cocok(String tanggalJam, String kodeBrng, String noBatch, String noFaktur) {
            return this.tanggalJam.equals(nilai(tanggalJam))
                    && this.kodeBrng.equals(nilai(kodeBrng))
                    && this.noBatch.equals(nilai(noBatch))
                    && this.noFaktur.equals(nilai(noFaktur));
        }

        private static String nilai(String value) {
            return value==null?"":value.trim();
        }
    }
    
    public JTable getTable(){
        return tbObat;
    }

    public void siapkanPengirimanSetelahPemberian(String noRawat, Date tanggal,
            List<KunciPemberianVaksin> pemberianBaru) {
        noRawatSetelahPemberian=noRawat == null ? "" : noRawat.trim();
        tanggalSetelahPemberian=tanggal;
        pemberianBaruSetelahInput=pemberianBaru==null?new ArrayList<>():new ArrayList<>(pemberianBaru);
        TCari.setText(noRawatSetelahPemberian);
        if(tanggalSetelahPemberian!=null){
            DTPCari1.setDate(tanggalSetelahPemberian);
            DTPCari2.setDate(tanggalSetelahPemberian);
        }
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
