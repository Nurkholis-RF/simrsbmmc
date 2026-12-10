package simrskhanza;

import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.BadLocationException;
import javax.swing.text.Element;
import javax.swing.text.html.HTMLDocument;

final class LiveChatPetugas {
    private static final Logger LOGGER = Logger.getLogger(LiveChatPetugas.class.getName());
    private static final int MAX_MESSAGE_LENGTH = 2000;
    private static final int MAX_ATTACHMENT_SIZE = 10 * 1024 * 1024;
    private static final Set<String> ALLOWED_ATTACHMENT_EXTENSIONS = new HashSet<>(Arrays.asList(
            "pdf", "jpg", "jpeg", "png", "gif", "bmp", "webp", "doc", "docx", "xls",
            "xlsx", "ppt", "pptx", "txt", "csv", "rtf", "odt", "ods", "odp"));
    private static final String NOTIFICATION_SOUND_PATH = "suara/livechat.wav";
    private static final Color PRIMARY = new Color(31, 55, 85);
    private static final Color PRIMARY_DARK = new Color(21, 39, 62);
    private static final Color SELECTION = new Color(229, 235, 243);
    private static final Color SURFACE = Color.WHITE;
    private static final Color MUTED = new Color(103, 116, 132);
    private static final Color BORDER = new Color(220, 226, 234);

    private final JFrame owner;
    private final JPanel footer;
    private final JToggleButton toggleButton;
    private final DefaultListModel<ChatUser> chatUsersModel = new DefaultListModel<>();
    private final JList<ChatUser> chatUsers = new JList<ChatUser>(chatUsersModel) {
        @Override
        public String getToolTipText(MouseEvent event) {
            int index = locationToIndex(event.getPoint());
            Rectangle cellBounds = index < 0 ? null : getCellBounds(index, index);
            if (cellBounds == null || !cellBounds.contains(event.getPoint())) {
                return null;
            }
            return getModel().getElementAt(index).name;
        }
    };
    private final Map<Long, String> attachmentNames = new HashMap<>();
    private final Set<Long> displayedMessageIds = Collections.synchronizedSet(new HashSet<>());
    private final JEditorPane conversation = new JEditorPane();
    private final JTextArea messageInput = new JTextArea(3, 20);
    private final JButton attachmentButton = new JButton("Lampiran");
    private final JButton sendButton = new JButton("Kirim");
    private final javax.swing.JLabel statusLabel = new javax.swing.JLabel(
            "Pilih pengguna untuk memulai obrolan.");
    private final JPanel dialogHeader = new JPanel(new BorderLayout());
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "LiveChatPetugas");
        thread.setDaemon(true);
        return thread;
    });
    private final JDialog dialog;
    private ScheduledFuture<?> pollingTask;
    private volatile String userId = "";
    private volatile String chatSessionId = "";
    private volatile String selectedPeerId = "";
    private volatile long lastIncomingMessageId;
    private volatile boolean conversationInitialized;
    private volatile boolean active;
    private volatile boolean closed;
    private volatile long sessionGeneration;
    private volatile boolean presenceHasSessionId;
    private volatile boolean presenceHasUserName;

    LiveChatPetugas(JFrame owner, JPanel footer, JToggleButton toggleButton) {
        this.owner = owner;
        this.footer = footer;
        this.toggleButton = toggleButton;
        dialog = new JDialog(owner, "Obrolan", false) {
            @Override
            public void setLocationRelativeTo(Component component) {
                // frmUtama centers every visible JDialog on mouse movement.
                if (isVisible()) {
                    return;
                }
                super.setLocationRelativeTo(component);
            }
        };
        dialog.setUndecorated(true);
        dialog.setLocationByPlatform(false);
        dialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        dialog.setContentPane(createContent());
        dialog.setSize(720, 500);
        dialog.setMinimumSize(new Dimension(620, 380));
        installToggleButton();
        installWindowListeners();
    }

    void start(String id) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new SQLException("ID login tidak tersedia untuk memulai obrolan.");
        }
        stop();
        userId = id.trim();
        chatSessionId = UUID.randomUUID().toString();
        initializeTables();
        final long generation = ++sessionGeneration;
        lastIncomingMessageId = getLatestIncomingMessageId(userId);
        active = true;
        closed = false;
        toggleButton.setEnabled(true);
        toggleButton.setSelected(false);
        setStatus("Memuat daftar pengguna...");
        pollingTask = worker.scheduleWithFixedDelay(() -> poll(generation), 0, 3, TimeUnit.SECONDS);
    }

    void stop() {
        active = false;
        sessionGeneration++;
        if (pollingTask != null) {
            pollingTask.cancel(false);
            pollingTask = null;
        }
        userId = "";
        chatSessionId = "";
        presenceHasSessionId = false;
        selectedPeerId = "";
        lastIncomingMessageId = 0;
        conversationInitialized = false;
        toggleButton.setSelected(false);
        toggleButton.setEnabled(false);
        toggleButton.setText("Obrolan");
        dialog.setVisible(false);
        chatUsersModel.clear();
        clearConversation();
        messageInput.setEnabled(false);
        attachmentButton.setEnabled(false);
        sendButton.setEnabled(false);
        setStatus("Login untuk menggunakan obrolan.");
    }

    void close() {
        stop();
        closed = true;
        worker.shutdownNow();
        dialog.dispose();
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(SURFACE);
        content.setBorder(BorderFactory.createLineBorder(BORDER));
        createDialogHeader();
        content.add(dialogHeader, BorderLayout.NORTH);

        chatUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        chatUsers.setToolTipText("");
        chatUsers.setBackground(SURFACE);
        chatUsers.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chatUsers.setFixedCellHeight(42);
        chatUsers.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        chatUsers.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ChatUser) {
                    ChatUser user = (ChatUser) value;
                    setText("<html>" + escapeHtml(user.name)
                            + (user.isOnline ? " <font color='#2e9d55'>&#10003;</font>" : "")
                            + (user.unreadCount > 0 ? " (" + user.unreadCount + ")" : "")
                            + "</html>");
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
                setBackground(isSelected ? SELECTION : SURFACE);
                setForeground(isSelected ? PRIMARY_DARK : new Color(47, 62, 67));
                return this;
            }
        });
        chatUsers.addListSelectionListener((ListSelectionEvent event) -> {
            if (!event.getValueIsAdjusting()) {
                ChatUser selected = chatUsers.getSelectedValue();
                if (selected != null && !selected.id.equals(selectedPeerId)) {
                    selectedPeerId = selected.id;
                    conversationInitialized = false;
                    clearConversation();
                    messageInput.setEnabled(true);
                    attachmentButton.setEnabled(true);
                    sendButton.setEnabled(true);
                    setStatus("Memuat percakapan dengan " + selected.name + "...");
                    long generation = sessionGeneration;
                    worker.execute(() -> loadConversation(selected, generation));
                }
            }
        });

        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBackground(SURFACE);
        usersPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));
        JLabel usersTitle = new JLabel("PENGGUNA OBROLAN");
        usersTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        usersTitle.setForeground(MUTED);
        usersTitle.setBorder(BorderFactory.createEmptyBorder(14, 12, 10, 8));
        usersPanel.add(usersTitle, BorderLayout.NORTH);
        JScrollPane usersScrollPane = new JScrollPane(chatUsers);
        usersScrollPane.setBorder(BorderFactory.createEmptyBorder());
        usersScrollPane.getViewport().setBackground(SURFACE);
        usersPanel.add(usersScrollPane, BorderLayout.CENTER);

        conversation.setContentType("text/html");
        conversation.setEditable(false);
        conversation.setFont(new Font("SansSerif", Font.PLAIN, 13));
        conversation.setForeground(new Color(47, 62, 67));
        conversation.setBackground(new Color(248, 250, 250));
        conversation.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        clearConversation();
        conversation.addHyperlinkListener(event -> {
            if (event.getEventType() == HyperlinkEvent.EventType.ACTIVATED) {
                downloadAttachment(event.getDescription());
            }
        });
        JPanel chatPanel = new JPanel(new BorderLayout());
        chatPanel.setBackground(SURFACE);
        JLabel conversationTitle = new JLabel("Percakapan");
        conversationTitle.setFont(new Font("SansSerif", Font.BOLD, 14));
        conversationTitle.setForeground(new Color(47, 62, 67));
        conversationTitle.setBorder(BorderFactory.createEmptyBorder(12, 14, 11, 10));
        chatPanel.add(conversationTitle, BorderLayout.NORTH);
        JScrollPane conversationScrollPane = new JScrollPane(conversation);
        conversationScrollPane.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0, BORDER));
        conversationScrollPane.getViewport().setBackground(conversation.getBackground());
        chatPanel.add(conversationScrollPane, BorderLayout.CENTER);

        JPanel composePanel = new JPanel(new BorderLayout(8, 0));
        composePanel.setBackground(SURFACE);
        composePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        messageInput.setFont(new Font("SansSerif", Font.PLAIN, 13));
        messageInput.setLineWrap(true);
        messageInput.setWrapStyleWord(true);
        messageInput.setBorder(BorderFactory.createEmptyBorder(7, 9, 7, 9));
        JScrollPane messageInputScrollPane = new JScrollPane(messageInput);
        messageInputScrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        messageInputScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        composePanel.add(messageInputScrollPane, BorderLayout.CENTER);
        attachmentButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        attachmentButton.setToolTipText("Kirim PDF, foto, dokumen, atau berkas lain yang didukung (maksimal 10 MB)");
        attachmentButton.setEnabled(false);
        attachmentButton.addActionListener(event -> chooseAttachment());
        composePanel.add(attachmentButton, BorderLayout.WEST);
        sendButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(PRIMARY);
        sendButton.setFocusPainted(false);
        sendButton.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        sendButton.setPreferredSize(new Dimension(76, 36));
        composePanel.add(sendButton, BorderLayout.EAST);
        messageInput.setEnabled(false);
        sendButton.setEnabled(false);
        sendButton.addActionListener(event -> sendMessage());
        chatPanel.add(composePanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, usersPanel, chatPanel);
        splitPane.setResizeWeight(0.36);
        splitPane.setDividerLocation(260);
        splitPane.setDividerSize(1);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setBackground(SURFACE);
        content.add(splitPane, BorderLayout.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusLabel.setForeground(MUTED);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 9, 12));
        statusLabel.setBackground(new Color(248, 250, 250));
        statusLabel.setOpaque(true);
        content.add(statusLabel, BorderLayout.SOUTH);
        return content;
    }

    private void createDialogHeader() {
        dialogHeader.setBackground(PRIMARY);
        dialogHeader.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 10));
        JPanel titles = new JPanel(new BorderLayout(0, 3));
        titles.setOpaque(false);
        JLabel title = new JLabel("Obrolan");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Kirim dan terima pesan serta lampiran");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subtitle.setForeground(new Color(220, 228, 239));
        titles.add(title, BorderLayout.NORTH);
        titles.add(subtitle, BorderLayout.SOUTH);
        JButton closeButton = new JButton("x");
        closeButton.setFont(new Font("SansSerif", Font.BOLD, 16));
        closeButton.setForeground(Color.WHITE);
        closeButton.setContentAreaFilled(false);
        closeButton.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        closeButton.setFocusPainted(false);
        closeButton.setToolTipText("Tutup obrolan");
        closeButton.addActionListener(event -> hideDialog());
        dialogHeader.add(titles, BorderLayout.CENTER);
        dialogHeader.add(closeButton, BorderLayout.EAST);
    }

    private void installToggleButton() {
        Component[] existingComponents = footer.getComponents();
        footer.removeAll();
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 1));
        statusPanel.setOpaque(false);
        for (Component component : existingComponents) {
            statusPanel.add(component);
        }
        footer.setLayout(new BorderLayout());
        footer.add(statusPanel, BorderLayout.CENTER);

        toggleButton.setEnabled(false);
        toggleButton.setFocusable(false);
        toggleButton.setToolTipText("Tampilkan atau sembunyikan obrolan");
        toggleButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        toggleButton.setForeground(Color.WHITE);
        toggleButton.setBackground(PRIMARY);
        toggleButton.setOpaque(true);
        toggleButton.setFocusPainted(false);
        toggleButton.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        toggleButton.setPreferredSize(new Dimension(175, 30));
        toggleButton.setRolloverEnabled(true);
        toggleButton.addActionListener(event -> {
            if (toggleButton.isSelected()) {
                showDialog();
            } else {
                hideDialog();
            }
        });
        toggleButton.addItemListener(event -> toggleButton.setBackground(
                toggleButton.isSelected() ? PRIMARY_DARK : PRIMARY));
        footer.add(toggleButton, BorderLayout.EAST);
        footer.revalidate();
        footer.repaint();
    }

    private void installWindowListeners() {
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                hideDialog();
            }

            @Override
            public void windowClosed(WindowEvent event) {
                toggleButton.setSelected(false);
            }

        });
        owner.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentMoved(ComponentEvent event) {
                repositionDialog();
            }

            @Override
            public void componentResized(ComponentEvent event) {
                repositionDialog();
            }
        });
    }

    private void showDialog() {
        if (!active) {
            toggleButton.setSelected(false);
            return;
        }
        dialog.setLocation(calculateDialogLocation());
        dialog.setVisible(true);
        repositionDialog();
        dialog.toFront();
        SwingUtilities.invokeLater(this::repositionDialog);
        long generation = sessionGeneration;
        worker.execute(() -> {
            try {
                refreshChatUsers(generation);
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal memperbarui daftar pengguna obrolan.", ex);
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation)) {
                        setStatus("Gagal memuat daftar pengguna: " + ex.getMessage());
                    }
                });
            }
        });
    }

    private void repositionDialog() {
        if (!dialog.isVisible() || !toggleButton.isShowing()) {
            return;
        }
        Point location = calculateDialogLocation();
        if (!location.equals(dialog.getLocation())) {
            dialog.setLocation(location);
        }
    }

    private int getDatabaseAttachmentLimit(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("select @@max_allowed_packet")) {
            if (!result.next()) {
                throw new SQLException("Batas ukuran paket database tidak tersedia.");
            }
            long packetLimit = result.getLong(1) - 65536;
            return (int) Math.max(0, Math.min(MAX_ATTACHMENT_SIZE, packetLimit));
        }
    }

    private Point calculateDialogLocation() {
        Point buttonLocation = toggleButton.getLocationOnScreen();
        GraphicsConfiguration configuration = toggleButton.getGraphicsConfiguration();
        Rectangle screen = configuration == null
                ? new Rectangle(Toolkit.getDefaultToolkit().getScreenSize())
                : configuration.getBounds();
        Insets insets = configuration == null
                ? new Insets(0, 0, 0, 0)
                : Toolkit.getDefaultToolkit().getScreenInsets(configuration);
        int minX = screen.x + insets.left;
        int minY = screen.y + insets.top;
        int maxX = screen.x + screen.width - insets.right;
        int maxY = screen.y + screen.height - insets.bottom;
        int x = buttonLocation.x + toggleButton.getWidth() - dialog.getWidth();
        int y = buttonLocation.y - dialog.getHeight() - 8;
        x = Math.max(minX, Math.min(x, maxX - dialog.getWidth()));
        y = Math.max(minY, Math.min(y, maxY - dialog.getHeight()));
        return new Point(x, y);
    }

    private void hideDialog() {
        dialog.setVisible(false);
        toggleButton.setSelected(false);
    }

    private void initializeTables() throws SQLException {
        try (Connection connection = getConnection();
                Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "create table if not exists livechat_message ("
                    + "message_id bigint not null auto_increment primary key,"
                    + "sender_id varchar(50) not null,"
                    + "receiver_id varchar(50) not null,"
                    + "message_text text not null,"
                    + "sent_at timestamp not null default current_timestamp,"
                    + "read_at timestamp null default null,"
                    + "key idx_livechat_message_conversation (sender_id, receiver_id, message_id),"
                    + "key idx_livechat_message_unread (receiver_id, read_at)"
                    + ") engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci");
            statement.executeUpdate(
                    "create table if not exists livechat_attachment ("
                    + "attachment_id bigint not null auto_increment primary key,"
                    + "message_id bigint not null,"
                    + "file_name varchar(255) not null,"
                    + "file_size int unsigned not null,"
                    + "file_data mediumblob not null,"
                    + "unique key idx_livechat_attachment_message (message_id)"
                    + ") engine=InnoDB default charset=utf8mb4");
            statement.executeUpdate(
                    "create table if not exists livechat_presence ("
                    + "user_id varchar(50) not null primary key,"
                    + "last_seen timestamp not null default current_timestamp,"
                    + "key idx_livechat_presence_seen (last_seen)"
                    + ") engine=InnoDB default charset=utf8mb4");
            presenceHasSessionId = hasColumn(connection, "livechat_presence", "session_id");
            presenceHasUserName = hasColumn(connection, "livechat_presence", "user_name");
        }
    }

    private boolean hasColumn(Connection connection, String tableName, String columnName) throws SQLException {
        DatabaseMetaData metadata = connection.getMetaData();
        String catalog = connection.getCatalog();
        try (ResultSet columns = metadata.getColumns(catalog, null, tableName, null)) {
            while (columns.next()) {
                if (columnName.equalsIgnoreCase(columns.getString("COLUMN_NAME"))) {
                    return true;
                }
            }
        }
        try (ResultSet columns = metadata.getColumns(catalog, null, tableName.toUpperCase(Locale.ROOT), null)) {
            while (columns.next()) {
                if (columnName.equalsIgnoreCase(columns.getString("COLUMN_NAME"))) {
                    return true;
                }
            }
        }
        return false;
    }

    private void poll(long generation) {
        if (!isCurrentSession(generation)) {
            return;
        }
        try {
            updatePresence(generation);
            notifyForIncomingMessages(generation);
            refreshChatUsers(generation);
            refreshSelectedConversation(generation);
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Gagal memperbarui obrolan.", ex);
            SwingUtilities.invokeLater(() -> {
                if (isCurrentSession(generation)) {
                    setStatus("Obrolan terputus: " + ex.getMessage());
                }
            });
        }
    }

    private void updatePresence(long generation) throws SQLException {
        if (!isCurrentSession(generation)) {
            return;
        }
        StringBuilder columns = new StringBuilder("user_id");
        StringBuilder values = new StringBuilder("?");
        StringBuilder updates = new StringBuilder("last_seen=current_timestamp");
        if (presenceHasUserName) {
            columns.append(",user_name");
            values.append(",?");
            updates.append(",user_name=values(user_name)");
        }
        if (presenceHasSessionId) {
            columns.append(",session_id");
            values.append(",?");
            updates.append(",session_id=values(session_id)");
        }
        columns.append(",last_seen");
        values.append(",current_timestamp");
        String query = "insert into livechat_presence (" + columns + ") values (" + values + ") "
                + "on duplicate key update " + updates;
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            int parameterIndex = 1;
            statement.setString(parameterIndex++, userId);
            if (presenceHasUserName) {
                statement.setString(parameterIndex++, userId);
            }
            if (presenceHasSessionId) {
                statement.setString(parameterIndex, chatSessionId);
            }
            statement.executeUpdate();
        }
    }

    private long getLatestIncomingMessageId(String currentUserId) throws SQLException {
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(
                "select max(message_id) from livechat_message where receiver_id=? and sender_id<>?")) {
            statement.setString(1, currentUserId);
            statement.setString(2, currentUserId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : 0;
            }
        }
    }

    private void notifyForIncomingMessages(long generation) throws SQLException {
        if (!isCurrentSession(generation)) {
            return;
        }
        long latestMessageId = getLatestIncomingMessageId(userId);
        if (!isCurrentSession(generation)) {
            return;
        }
        if (latestMessageId <= lastIncomingMessageId) {
            return;
        }
        lastIncomingMessageId = latestMessageId;
        playNotificationSound();
    }

    private void playNotificationSound() {
        Clip clip = null;
        File soundFile = new File(NOTIFICATION_SOUND_PATH);
        URL soundUrl = null;
        try {
            if (soundFile.isFile()) {
                soundUrl = soundFile.toURI().toURL();
            } else {
                soundUrl = LiveChatPetugas.class.getResource("/" + NOTIFICATION_SOUND_PATH);
            }
            if (soundUrl == null) {
                throw new IOException("File suara tidak ditemukan: "
                        + soundFile.getAbsolutePath());
            }
            try (AudioInputStream audio = AudioSystem.getAudioInputStream(soundUrl)) {
                clip = AudioSystem.getClip();
                clip.open(audio);
                Clip playingClip = clip;
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        playingClip.close();
                    }
                });
                clip.start();
            }
        } catch (IOException | LineUnavailableException | UnsupportedAudioFileException ex) {
            if (clip != null) {
                clip.close();
            }
            LOGGER.log(Level.WARNING,
                    "Tidak dapat memutar suara notifikasi obrolan dari "
                    + (soundUrl == null ? soundFile.getAbsolutePath() : soundUrl), ex);
        }
    }

    private void refreshChatUsers(long generation) throws SQLException {
        if (!isCurrentSession(generation)) {
            return;
        }
        String currentUserId = userId;
        List<ChatUser> users = new ArrayList<>();
        String query = "select peers.user_id,coalesce(max(peers.user_name),peers.user_id) as user_name,"
                + "(select max(recent.message_id) from livechat_message recent "
                + "where (recent.sender_id=peers.user_id and recent.receiver_id=?) "
                + "or (recent.sender_id=? and recent.receiver_id=peers.user_id)) as latest_message_id,"
                + "(select count(*) from livechat_message unread_message "
                + "where unread_message.sender_id=peers.user_id and unread_message.receiver_id=? "
                + "and unread_message.read_at is null) as unread_count,"
                + "exists (select 1 from livechat_presence presence where presence.user_id=peers.user_id "
                + "and presence.last_seen>=current_timestamp-interval 15 second) as is_online "
                + "from (select convert(dokter.kd_dokter using utf8mb4) collate utf8mb4_unicode_ci as user_id,"
                + "convert(dokter.nm_dokter using utf8mb4) collate utf8mb4_unicode_ci as user_name "
                + "from dokter union all "
                + "select convert(pegawai.nik using utf8mb4) collate utf8mb4_unicode_ci,"
                + "convert(pegawai.nama using utf8mb4) collate utf8mb4_unicode_ci from pegawai union all "
                + "select convert(sender_id using utf8mb4) collate utf8mb4_unicode_ci,"
                + "convert(sender_id using utf8mb4) collate utf8mb4_unicode_ci "
                + "from livechat_message where receiver_id=? union all "
                + "select convert(receiver_id using utf8mb4) collate utf8mb4_unicode_ci,"
                + "convert(receiver_id using utf8mb4) collate utf8mb4_unicode_ci "
                + "from livechat_message where sender_id=?) peers "
                + "where peers.user_id is not null and peers.user_id<>? "
                + "group by peers.user_id order by latest_message_id desc,user_name";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, currentUserId);
            statement.setString(2, currentUserId);
            statement.setString(3, currentUserId);
            statement.setString(4, currentUserId);
            statement.setString(5, currentUserId);
            statement.setString(6, currentUserId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    users.add(new ChatUser(result.getString("user_id"),
                            result.getString("user_name"), result.getInt("unread_count"),
                            result.getBoolean("is_online")));
                }
            }
        }
        SwingUtilities.invokeLater(() -> {
            if (isCurrentSession(generation)) {
                updateChatUsers(users);
            }
        });
    }

    private void updateChatUsers(List<ChatUser> users) {
        if (!active) {
            return;
        }
        String selectedId = selectedPeerId;
        boolean sameOrder = chatUsersModel.getSize() == users.size();
        if (sameOrder) {
            for (int i = 0; i < users.size(); i++) {
                if (!chatUsersModel.get(i).id.equals(users.get(i).id)) {
                    sameOrder = false;
                    break;
                }
            }
        }
        if (!sameOrder) {
            chatUsersModel.clear();
        }
        ChatUser selectedUser = null;
        for (int i = 0; i < users.size(); i++) {
            ChatUser user = users.get(i);
            if (!sameOrder) {
                chatUsersModel.addElement(user);
            } else {
                ChatUser current = chatUsersModel.get(i);
                if (!current.name.equals(user.name) || current.unreadCount != user.unreadCount
                        || current.isOnline != user.isOnline) {
                    chatUsersModel.set(i, user);
                }
            }
            if (user.id.equals(selectedId)) {
                selectedUser = chatUsersModel.get(i);
            }
        }
        if (selectedUser != null) {
            chatUsers.setSelectedValue(selectedUser, true);
            messageInput.setEnabled(true);
            attachmentButton.setEnabled(true);
            sendButton.setEnabled(true);
        } else if (!selectedId.isEmpty()) {
            messageInput.setEnabled(false);
            attachmentButton.setEnabled(false);
            sendButton.setEnabled(false);
            setStatus("Pengguna tidak ditemukan.");
        } else if (!users.isEmpty()) {
            setStatus("Pilih pengguna untuk memulai obrolan.");
        } else {
            setStatus("Belum ada pengguna lain yang terdaftar.");
        }
        int unread = 0;
        for (ChatUser user : users) {
            unread += user.unreadCount;
        }
        toggleButton.setText("Obrolan (" + users.size()
                + (unread > 0 ? ", " + unread + " baru" : "") + ")");
    }

    private void loadConversation(ChatUser peer, long generation) {
        loadConversation(peer, generation, false);
    }

    private void loadConversation(ChatUser peer, long generation, boolean afterSend) {
        if (!isCurrentSession(generation) || !peer.id.equals(selectedPeerId)) {
            return;
        }
        String currentUserId = userId;
        List<ChatMessage> messages = new ArrayList<>();
        String query = "select message.message_id,message.sender_id,message.message_text,message.sent_at,"
                + "attachment.attachment_id,attachment.file_name from livechat_message message "
                + "left join livechat_attachment attachment on attachment.message_id=message.message_id "
                + "where ((message.sender_id=? and message.receiver_id=?) "
                + "or (message.sender_id=? and message.receiver_id=?)) "
                + "order by message.message_id asc";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, currentUserId);
                statement.setString(2, peer.id);
                statement.setString(3, peer.id);
                statement.setString(4, currentUserId);
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        messages.add(new ChatMessage(result.getLong("message_id"),
                                result.getString("sender_id"), result.getString("message_text"),
                                result.getTimestamp("sent_at"), result.getLong("attachment_id"),
                                result.getString("file_name")));
                    }
                }
                if (isCurrentSession(generation) && peer.id.equals(selectedPeerId)) {
                    markConversationRead(connection, peer.id, currentUserId);
                }
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation) && peer.id.equals(selectedPeerId)) {
                        clearConversation();
                        for (ChatMessage message : messages) {
                            appendMessage(message);
                        }
                        conversationInitialized = true;
                        conversation.setCaretPosition(conversation.getDocument().getLength());
                        setStatus(afterSend ? "Pesan berhasil dikirim."
                                : "Percakapan dengan " + peer.name);
                    }
                });
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Gagal memuat percakapan obrolan.", ex);
            SwingUtilities.invokeLater(() -> {
                if (isCurrentSession(generation) && peer.id.equals(selectedPeerId)) {
                    setStatus((afterSend
                            ? "Terkirim, tetapi tampilan gagal diperbarui: "
                            : "Gagal memuat percakapan: ") + ex.getMessage());
                }
            });
        }
    }

    private void refreshSelectedConversation(long generation) throws SQLException {
        String peerId = selectedPeerId;
        if (!isCurrentSession(generation) || peerId.isEmpty() || !conversationInitialized) {
            return;
        }
        String currentUserId = userId;
        List<ChatMessage> messages = new ArrayList<>();
        String query = "select message.message_id,message.sender_id,message.message_text,message.sent_at,"
                + "attachment.attachment_id,attachment.file_name from livechat_message message "
                + "left join livechat_attachment attachment on attachment.message_id=message.message_id "
                + "where ((message.sender_id=? and message.receiver_id=?) "
                + "or (message.sender_id=? and message.receiver_id=?)) "
                + "order by message.message_id asc";
        try (Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, currentUserId);
            statement.setString(2, peerId);
            statement.setString(3, peerId);
            statement.setString(4, currentUserId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    messages.add(new ChatMessage(result.getLong("message_id"),
                            result.getString("sender_id"), result.getString("message_text"),
                            result.getTimestamp("sent_at"), result.getLong("attachment_id"),
                            result.getString("file_name")));
                }
            }
            boolean hasNewMessage = false;
            for (ChatMessage message : messages) {
                if (!displayedMessageIds.contains(message.id)) {
                    hasNewMessage = true;
                    break;
                }
            }
            if (hasNewMessage && isCurrentSession(generation) && peerId.equals(selectedPeerId)) {
                markConversationRead(connection, peerId, currentUserId);
                SwingUtilities.invokeLater(() -> {
                    if (!isCurrentSession(generation) || !peerId.equals(selectedPeerId)) {
                        return;
                    }
                    clearConversation();
                    for (ChatMessage message : messages) {
                        appendMessage(message);
                    }
                    conversation.setCaretPosition(conversation.getDocument().getLength());
                });
            }
        }
    }

    private void markConversationRead(Connection connection, String peerId, String currentUserId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "update livechat_message set read_at=current_timestamp "
                + "where sender_id=? and receiver_id=? and read_at is null")) {
            statement.setString(1, peerId);
            statement.setString(2, currentUserId);
            statement.executeUpdate();
        }
    }

    private void appendMessage(ChatMessage message) {
        String sender = message.senderId.equals(userId) ? "Saya" : displayNameForSelectedPeer();
        String time = new SimpleDateFormat("HH:mm").format(message.sentAt);
        String text = escapeHtml(message.text).replace("\r\n", "\n").replace("\r", "\n")
                .replace("\n", "<br>");
        StringBuilder html = new StringBuilder("<div style='margin-bottom:8px'>")
                .append("<span style='color:#677484'>").append(time).append("</span> ")
                .append("<b>").append(escapeHtml(sender)).append("</b>: ").append(text);
        if (message.attachmentId > 0) {
            attachmentNames.put(message.attachmentId, message.fileName);
            html.append("<br><a href='attachment:").append(message.attachmentId)
                    .append("'>Unduh berkas: ").append(escapeHtml(message.fileName)).append("</a>");
        }
        html.append("</div>");
        try {
            HTMLDocument document = (HTMLDocument) conversation.getDocument();
            Element body = null;
            Element root = document.getDefaultRootElement();
            for (int i = 0; i < root.getElementCount(); i++) {
                Element child = root.getElement(i);
                if ("body".equalsIgnoreCase(child.getName())) {
                    body = child;
                    break;
                }
            }
            if (body == null) {
                LOGGER.log(Level.WARNING, "Elemen body percakapan obrolan tidak ditemukan.");
                return;
            }
            document.insertBeforeEnd(body, html.toString());
            displayedMessageIds.add(message.id);
        } catch (BadLocationException ex) {
            LOGGER.log(Level.WARNING, "Gagal menampilkan pesan obrolan.", ex);
        } catch (IOException ex) {
            LOGGER.log(Level.WARNING, "Gagal menampilkan pesan obrolan.", ex);
        }
    }

    private void clearConversation() {
        attachmentNames.clear();
        displayedMessageIds.clear();
        conversation.setText("<html><body style='font-family:SansSerif;font-size:10pt;"
                + "background-color:#f8fafa'></body></html>");
    }

    private String escapeHtml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    private void chooseAttachment() {
        if (!isCurrentSession(sessionGeneration) || selectedPeerId.isEmpty()) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih berkas untuk dikirim");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Dokumen dan gambar", "pdf", "jpg", "jpeg", "png", "gif", "bmp", "webp",
                "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv", "rtf",
                "odt", "ods", "odp"));
        if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
            sendAttachment(chooser.getSelectedFile());
        }
    }

    private void sendAttachment(File file) {
        String peerId = selectedPeerId;
        long generation = sessionGeneration;
        String currentUserId = userId;
        String peerName = displayNameForSelectedPeer();
        if (!isCurrentSession(generation) || peerId.isEmpty()) {
            return;
        }
        String fileName = sanitizeFileName(file.getName());
        if (!isAllowedAttachment(fileName)) {
            JOptionPane.showMessageDialog(dialog,
                    "Tipe berkas tidak didukung. Pilih PDF, foto, dokumen Office, atau teks.",
                    "Tipe berkas tidak didukung", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (file.length() > MAX_ATTACHMENT_SIZE) {
            JOptionPane.showMessageDialog(dialog,
                    "Ukuran berkas maksimal 10 MB.", "Berkas terlalu besar",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        attachmentButton.setEnabled(false);
        setStatus("Mengirim berkas " + fileName + "...");
        worker.execute(() -> {
            try {
                byte[] data = readAttachment(file);
                if (!isCurrentSession(generation)) {
                    return;
                }
                storeAttachment(currentUserId, peerId, fileName, data);
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation)) {
                        if (peerId.equals(selectedPeerId)) {
                            attachmentButton.setEnabled(true);
                            setStatus("Berkas terkirim: " + fileName);
                        }
                    }
                });
                loadConversation(new ChatUser(peerId, peerName, 0), generation, true);
                try {
                    refreshChatUsers(generation);
                } catch (SQLException ex) {
                    LOGGER.log(Level.WARNING,
                            "Gagal memperbarui daftar pengguna setelah mengirim lampiran.", ex);
                }
            } catch (IOException | SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal mengirim berkas obrolan.", ex);
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation) && peerId.equals(selectedPeerId)) {
                        attachmentButton.setEnabled(true);
                        setStatus("Berkas gagal dikirim: " + ex.getMessage());
                    }
                });
            }
        });
    }

    private byte[] readAttachment(File file) throws IOException {
        try (FileInputStream input = new FileInputStream(file);
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int total = 0;
            int count;
            while ((count = input.read(buffer)) != -1) {
                total += count;
                if (total > MAX_ATTACHMENT_SIZE) {
                    throw new IOException("Ukuran berkas maksimal 10 MB.");
                }
                output.write(buffer, 0, count);
            }
            if (total == 0) {
                throw new IOException("Berkas kosong tidak dapat dikirim.");
            }
            return output.toByteArray();
        }
    }

    private boolean isAllowedAttachment(String fileName) {
        int extensionIndex = fileName.lastIndexOf('.');
        if (extensionIndex < 0 || extensionIndex == fileName.length() - 1) {
            return false;
        }
        return ALLOWED_ATTACHMENT_EXTENSIONS.contains(
                fileName.substring(extensionIndex + 1).toLowerCase(Locale.ROOT));
    }

    private String sanitizeFileName(String fileName) {
        String sanitized = fileName.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        if (sanitized.length() > 255) {
            sanitized = sanitized.substring(sanitized.length() - 255);
        }
        return sanitized.isEmpty() ? "lampiran" : sanitized;
    }

    private void storeAttachment(String senderId, String receiverId, String fileName, byte[] data)
            throws SQLException {
        try (Connection connection = koneksiDB.newConnection()) {
            if (data.length > getDatabaseAttachmentLimit(connection)) {
                throw new SQLException("Ukuran berkas melebihi batas yang didukung database.");
            }
            connection.setAutoCommit(false);
            try {
                long messageId;
                try (PreparedStatement message = connection.prepareStatement(
                        "insert into livechat_message (sender_id,receiver_id,message_text) values (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    message.setString(1, senderId);
                    message.setString(2, receiverId);
                    message.setString(3, "Berkas: " + fileName);
                    message.executeUpdate();
                    try (ResultSet keys = message.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("ID pesan lampiran tidak berhasil dibuat.");
                        }
                        messageId = keys.getLong(1);
                    }
                }
                try (PreparedStatement attachment = connection.prepareStatement(
                        "insert into livechat_attachment (message_id,file_name,file_size,file_data) "
                        + "values (?,?,?,?)")) {
                    attachment.setLong(1, messageId);
                    attachment.setString(2, fileName);
                    attachment.setInt(3, data.length);
                    attachment.setBytes(4, data);
                    attachment.executeUpdate();
                }
                connection.commit();
            } catch (SQLException ex) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    private void downloadAttachment(String link) {
        if (link == null || !link.startsWith("attachment:")) {
            return;
        }
        long attachmentId;
        try {
            attachmentId = Long.parseLong(link.substring("attachment:".length()));
        } catch (NumberFormatException ex) {
            return;
        }
        String peerId = selectedPeerId;
        String currentUserId = userId;
        long generation = sessionGeneration;
        if (!isCurrentSession(generation) || peerId.isEmpty()) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan lampiran");
        String fileName = attachmentNames.get(attachmentId);
        if (fileName != null) {
            chooser.setSelectedFile(new File(sanitizeFileName(fileName)));
        }
        if (chooser.showSaveDialog(dialog) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destination = chooser.getSelectedFile();
        worker.execute(() -> {
            try {
                String query = "select attachment.file_name,attachment.file_size,attachment.file_data "
                        + "from livechat_attachment attachment join livechat_message message "
                        + "on message.message_id=attachment.message_id where attachment.attachment_id=? "
                        + "and ((message.sender_id=? and message.receiver_id=?) "
                        + "or (message.sender_id=? and message.receiver_id=?))";
                byte[] data;
                try (Connection connection = getConnection();
                        PreparedStatement statement = connection.prepareStatement(query)) {
                    statement.setLong(1, attachmentId);
                    statement.setString(2, currentUserId);
                    statement.setString(3, peerId);
                    statement.setString(4, peerId);
                    statement.setString(5, currentUserId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Lampiran tidak ditemukan atau akses tidak diizinkan.");
                        }
                        int size = result.getInt("file_size");
                        if (size <= 0 || size > MAX_ATTACHMENT_SIZE) {
                            throw new SQLException("Ukuran lampiran tidak valid.");
                        }
                        data = result.getBytes("file_data");
                        if (data == null || data.length != size) {
                            throw new SQLException("Data lampiran tidak lengkap.");
                        }
                    }
                }
                if (!isCurrentSession(generation)) {
                    return;
                }
                Files.write(destination.toPath(), data);
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation)) {
                        setStatus("Lampiran disimpan: " + destination.getName());
                    }
                });
            } catch (IOException | SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal mengunduh lampiran obrolan.", ex);
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation)) {
                        setStatus("Lampiran gagal diunduh: " + ex.getMessage());
                    }
                });
            }
        });
    }

    private String displayNameForSelectedPeer() {
        ChatUser selected = chatUsers.getSelectedValue();
        return selected == null ? "Pengguna" : selected.name;
    }

    private void sendMessage() {
        String peerId = selectedPeerId;
        final long generation = sessionGeneration;
        String currentUserId = userId;
        String peerName = displayNameForSelectedPeer();
        String text = messageInput.getText().trim();
        if (!isCurrentSession(generation) || peerId.isEmpty() || text.isEmpty()) {
            return;
        }
        if (text.length() > MAX_MESSAGE_LENGTH) {
            JOptionPane.showMessageDialog(dialog,
                    "Pesan maksimal " + MAX_MESSAGE_LENGTH + " karakter.",
                    "Pesan terlalu panjang", JOptionPane.WARNING_MESSAGE);
            return;
        }
        messageInput.setEnabled(false);
        sendButton.setEnabled(false);
        setStatus("Mengirim pesan...");
        worker.execute(() -> {
            if (!isCurrentSession(generation)) {
                return;
            }
            try {
                try (Connection connection = getConnection();
                        PreparedStatement statement = connection.prepareStatement(
                            "insert into livechat_message (sender_id,receiver_id,message_text) values (?,?,?)")) {
                    statement.setString(1, currentUserId);
                    statement.setString(2, peerId);
                    statement.setString(3, text);
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Pesan tidak berhasil disimpan.");
                    }
                }
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation) && peerId.equals(selectedPeerId)) {
                        if (text.equals(messageInput.getText().trim())) {
                            messageInput.setText("");
                        }
                        messageInput.setEnabled(true);
                        sendButton.setEnabled(true);
                        messageInput.requestFocusInWindow();
                    }
                });
                loadConversation(new ChatUser(peerId, peerName, 0), generation, true);
                try {
                    refreshChatUsers(generation);
                } catch (SQLException ex) {
                    LOGGER.log(Level.WARNING, "Gagal memperbarui daftar pengguna setelah mengirim pesan.", ex);
                    SwingUtilities.invokeLater(() -> {
                        if (isCurrentSession(generation) && peerId.equals(selectedPeerId)) {
                            setStatus("Pesan terkirim, tetapi daftar pengguna gagal diperbarui: "
                                    + ex.getMessage());
                        }
                    });
                }
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal mengirim pesan obrolan.", ex);
                SwingUtilities.invokeLater(() -> {
                    if (isCurrentSession(generation) && peerId.equals(selectedPeerId)) {
                        messageInput.setEnabled(true);
                        sendButton.setEnabled(true);
                        setStatus("Pesan gagal dikirim: " + ex.getMessage());
                    }
                });
            }
        });
    }

    private boolean isCurrentSession(long generation) {
        return active && !closed && sessionGeneration == generation;
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private Connection getConnection() throws SQLException {
        Connection connection = koneksiDB.newConnection();
        if (connection == null || connection.isClosed()) {
            throw new SQLException("Koneksi database obrolan tidak tersedia.");
        }
        return connection;
    }

    private static final class ChatUser {
        private final String id;
        private final String name;
        private final int unreadCount;
        private final boolean isOnline;

        private ChatUser(String id, String name, int unreadCount) {
            this(id, name, unreadCount, false);
        }

        private ChatUser(String id, String name, int unreadCount, boolean isOnline) {
            this.id = id;
            this.name = name == null || name.trim().isEmpty() ? id : name;
            this.unreadCount = unreadCount;
            this.isOnline = isOnline;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final class ChatMessage {
        private final long id;
        private final String senderId;
        private final String text;
        private final Date sentAt;
        private final long attachmentId;
        private final String fileName;

        private ChatMessage(long id, String senderId, String text, Timestamp sentAt,
                long attachmentId, String fileName) {
            this.id = id;
            this.senderId = senderId;
            this.text = text;
            this.sentAt = sentAt == null ? new Date() : new Date(sentAt.getTime());
            this.attachmentId = attachmentId;
            this.fileName = fileName;
        }
    }
}
