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
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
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
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;

final class LiveChatPetugas {
    private static final Logger LOGGER = Logger.getLogger(LiveChatPetugas.class.getName());
    private static final int MAX_MESSAGE_LENGTH = 2000;
    private static final int PRESENCE_TIMEOUT_SECONDS = 45;
    private static final int MESSAGE_HISTORY_LIMIT = 50;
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
    private final DefaultListModel<ChatUser> onlineUsersModel = new DefaultListModel<>();
    private final JList<ChatUser> onlineUsers = new JList<>(onlineUsersModel);
    private final JTextArea conversation = new JTextArea();
    private final JTextField messageInput = new JTextField();
    private final JButton sendButton = new JButton("Kirim");
    private final javax.swing.JLabel statusLabel = new javax.swing.JLabel("Pilih petugas atau dokter online.");
    private final JPanel dialogHeader = new JPanel(new BorderLayout());
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(runnable -> {
        Thread thread = new Thread(runnable, "LiveChatPetugas");
        thread.setDaemon(true);
        return thread;
    });
    private final JDialog dialog;
    private ScheduledFuture<?> pollingTask;
    private volatile String userId = "";
    private volatile String userName = "";
    private volatile String sessionId = "";
    private volatile String selectedPeerId = "";
    private volatile long lastMessageId;
    private volatile long lastIncomingMessageId;
    private volatile boolean conversationInitialized;
    private volatile boolean active;
    private volatile boolean closed;

    LiveChatPetugas(JFrame owner, JPanel footer, JToggleButton toggleButton) {
        this.owner = owner;
        this.footer = footer;
        this.toggleButton = toggleButton;
        dialog = new JDialog(owner, "Live Chat Petugas", false) {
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
        dialog.setSize(500, 500);
        dialog.setMinimumSize(new Dimension(440, 380));
        installToggleButton();
        installWindowListeners();
    }

    void start(String id, String name) throws SQLException {
        if (id == null || id.trim().isEmpty()) {
            throw new SQLException("ID login tidak tersedia untuk memulai live chat.");
        }
        stop();
        userId = id.trim();
        userName = name == null || name.trim().isEmpty() ? userId : name.trim();
        sessionId = UUID.randomUUID().toString();
        initializeTables();
        lastIncomingMessageId = getLatestIncomingMessageId();
        active = true;
        closed = false;
        toggleButton.setEnabled(true);
        toggleButton.setSelected(false);
        setStatus("Menghubungkan live chat...");
        pollingTask = worker.scheduleWithFixedDelay(this::poll, 0, 3, TimeUnit.SECONDS);
    }

    void stop() {
        active = false;
        if (pollingTask != null) {
            pollingTask.cancel(false);
            pollingTask = null;
        }
        if (!sessionId.isEmpty()) {
            try {
                Connection connection = getConnection();
                try (PreparedStatement statement = connection.prepareStatement(
                            "delete from livechat_presence where session_id=?")) {
                    statement.setString(1, sessionId);
                    statement.executeUpdate();
                }
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Tidak dapat menghapus status online live chat.", ex);
            }
        }
        sessionId = "";
        userId = "";
        userName = "";
        selectedPeerId = "";
        lastMessageId = 0;
        lastIncomingMessageId = 0;
        conversationInitialized = false;
        toggleButton.setSelected(false);
        toggleButton.setEnabled(false);
        toggleButton.setText("Chat Petugas");
        dialog.setVisible(false);
        onlineUsersModel.clear();
        conversation.setText("");
        messageInput.setEnabled(false);
        sendButton.setEnabled(false);
        setStatus("Login untuk menggunakan live chat.");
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

        onlineUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        onlineUsers.setBackground(SURFACE);
        onlineUsers.setFont(new Font("SansSerif", Font.PLAIN, 12));
        onlineUsers.setFixedCellHeight(42);
        onlineUsers.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
        onlineUsers.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ChatUser) {
                    ChatUser user = (ChatUser) value;
                    setText(user.name + (user.unreadCount > 0 ? " (" + user.unreadCount + ")" : ""));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
                setBackground(isSelected ? SELECTION : SURFACE);
                setForeground(isSelected ? PRIMARY_DARK : new Color(47, 62, 67));
                return this;
            }
        });
        onlineUsers.addListSelectionListener((ListSelectionEvent event) -> {
            if (!event.getValueIsAdjusting()) {
                ChatUser selected = onlineUsers.getSelectedValue();
                if (selected != null && !selected.id.equals(selectedPeerId)) {
                    selectedPeerId = selected.id;
                    lastMessageId = 0;
                    conversationInitialized = false;
                    conversation.setText("");
                    messageInput.setEnabled(true);
                    sendButton.setEnabled(true);
                    setStatus("Memuat percakapan dengan " + selected.name + "...");
                    worker.execute(() -> loadConversation(selected));
                }
            }
        });

        JPanel usersPanel = new JPanel(new BorderLayout());
        usersPanel.setBackground(SURFACE);
        usersPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));
        JLabel usersTitle = new JLabel("PETUGAS ONLINE");
        usersTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        usersTitle.setForeground(MUTED);
        usersTitle.setBorder(BorderFactory.createEmptyBorder(14, 12, 10, 8));
        usersPanel.add(usersTitle, BorderLayout.NORTH);
        JScrollPane usersScrollPane = new JScrollPane(onlineUsers);
        usersScrollPane.setBorder(BorderFactory.createEmptyBorder());
        usersScrollPane.getViewport().setBackground(SURFACE);
        usersPanel.add(usersScrollPane, BorderLayout.CENTER);

        conversation.setEditable(false);
        conversation.setLineWrap(true);
        conversation.setWrapStyleWord(true);
        conversation.setFont(new Font("SansSerif", Font.PLAIN, 13));
        conversation.setForeground(new Color(47, 62, 67));
        conversation.setBackground(new Color(248, 250, 250));
        conversation.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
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
        messageInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        composePanel.add(messageInput, BorderLayout.CENTER);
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
        messageInput.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_ENTER && !event.isShiftDown()) {
                    event.consume();
                    sendMessage();
                }
            }
        });
        chatPanel.add(composePanel, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, usersPanel, chatPanel);
        splitPane.setResizeWeight(0.30);
        splitPane.setDividerLocation(150);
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
        JLabel title = new JLabel("Live Chat");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Terhubung dengan petugas dan dokter");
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
        closeButton.setToolTipText("Tutup live chat");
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
        toggleButton.setToolTipText("Tampilkan atau sembunyikan live chat petugas");
        toggleButton.setFont(new Font("SansSerif", Font.BOLD, 11));
        toggleButton.setForeground(Color.WHITE);
        toggleButton.setBackground(PRIMARY);
        toggleButton.setOpaque(true);
        toggleButton.setFocusPainted(false);
        toggleButton.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        toggleButton.setPreferredSize(new Dimension(160, 30));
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
        worker.execute(() -> {
            try {
                refreshOnlineUsers();
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal memperbarui daftar petugas online.", ex);
                SwingUtilities.invokeLater(() -> setStatus("Gagal memuat daftar online: " + ex.getMessage()));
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
        Connection connection = getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "create table if not exists livechat_presence ("
                    + "session_id varchar(36) not null primary key,"
                    + "user_id varchar(50) not null,"
                    + "user_name varchar(150) not null,"
                    + "last_seen timestamp not null default current_timestamp,"
                    + "key idx_livechat_presence_user (user_id),"
                    + "key idx_livechat_presence_last_seen (last_seen)"
                    + ") engine=InnoDB default charset=latin1 collate=latin1_swedish_ci");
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
                    + ") engine=InnoDB default charset=latin1 collate=latin1_swedish_ci");
        }
    }

    private void poll() {
        if (!active || closed) {
            return;
        }
        try {
            updatePresence();
            notifyForIncomingMessages();
            refreshOnlineUsers();
            refreshSelectedConversation();
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Gagal memperbarui live chat.", ex);
            SwingUtilities.invokeLater(() -> setStatus("Live chat terputus: " + ex.getMessage()));
        }
    }

    private void updatePresence() throws SQLException {
        Connection connection = getConnection();
        try (PreparedStatement statement = connection.prepareStatement(
                        "insert into livechat_presence (session_id,user_id,user_name,last_seen) "
                        + "values (?,?,?,current_timestamp) on duplicate key update "
                        + "user_id=values(user_id),user_name=values(user_name),last_seen=current_timestamp")) {
            statement.setString(1, sessionId);
            statement.setString(2, userId);
            statement.setString(3, userName);
            statement.executeUpdate();
        }
    }

    private long getLatestIncomingMessageId() throws SQLException {
        Connection connection = getConnection();
        try (PreparedStatement statement = connection.prepareStatement(
                "select max(message_id) from livechat_message where receiver_id=? and sender_id<>?")) {
            statement.setString(1, userId);
            statement.setString(2, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getLong(1) : 0;
            }
        }
    }

    private void notifyForIncomingMessages() throws SQLException {
        long latestMessageId = getLatestIncomingMessageId();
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
                    "Tidak dapat memutar suara notifikasi live chat dari "
                    + (soundUrl == null ? soundFile.getAbsolutePath() : soundUrl), ex);
        }
    }

    private void refreshOnlineUsers() throws SQLException {
        List<ChatUser> users = new ArrayList<>();
        String query = "select presence.user_id,max(presence.user_name) as user_name,"
                + "(select count(*) from livechat_message message where message.sender_id=presence.user_id "
                + "and message.receiver_id=? and message.read_at is null) as unread_count "
                + "from livechat_presence presence where presence.last_seen>=date_sub(current_timestamp,interval "
                + PRESENCE_TIMEOUT_SECONDS + " second) and presence.user_id<>? "
                + "group by presence.user_id order by user_name";
        Connection connection = getConnection();
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, userId);
            statement.setString(2, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    users.add(new ChatUser(result.getString("user_id"),
                            result.getString("user_name"), result.getInt("unread_count")));
                }
            }
        }
        SwingUtilities.invokeLater(() -> updateOnlineUsers(users));
    }

    private void updateOnlineUsers(List<ChatUser> users) {
        if (!active) {
            return;
        }
        String selectedId = selectedPeerId;
        boolean sameOrder = onlineUsersModel.getSize() == users.size();
        if (sameOrder) {
            for (int i = 0; i < users.size(); i++) {
                if (!onlineUsersModel.get(i).id.equals(users.get(i).id)) {
                    sameOrder = false;
                    break;
                }
            }
        }
        if (!sameOrder) {
            onlineUsersModel.clear();
        }
        ChatUser selectedUser = null;
        for (int i = 0; i < users.size(); i++) {
            ChatUser user = users.get(i);
            if (!sameOrder) {
                onlineUsersModel.addElement(user);
            } else {
                ChatUser current = onlineUsersModel.get(i);
                if (!current.name.equals(user.name) || current.unreadCount != user.unreadCount) {
                    onlineUsersModel.set(i, user);
                }
            }
            if (user.id.equals(selectedId)) {
                selectedUser = user;
            }
        }
        if (selectedUser != null) {
            onlineUsers.setSelectedValue(selectedUser, true);
        } else if (!selectedId.isEmpty()) {
            selectedPeerId = "";
            lastMessageId = 0;
            conversationInitialized = false;
            messageInput.setEnabled(false);
            sendButton.setEnabled(false);
            setStatus("Petugas atau dokter tersebut sudah tidak online.");
        } else if (!users.isEmpty()) {
            setStatus("Pilih petugas atau dokter online untuk memulai chat.");
        } else {
            setStatus("Belum ada petugas atau dokter lain yang online.");
        }
        int unread = 0;
        for (ChatUser user : users) {
            unread += user.unreadCount;
        }
        toggleButton.setText("Chat Petugas (" + users.size()
                + (unread > 0 ? ", " + unread + " baru" : "") + ")");
    }

    private void loadConversation(ChatUser peer) {
        if (!active || !peer.id.equals(selectedPeerId)) {
            return;
        }
        List<ChatMessage> messages = new ArrayList<>();
        String query = "select message_id,sender_id,message_text,sent_at from livechat_message "
                + "where ((sender_id=? and receiver_id=?) or (sender_id=? and receiver_id=?)) "
                + "order by message_id desc limit " + MESSAGE_HISTORY_LIMIT;
        try {
            Connection connection = getConnection();
            try (PreparedStatement statement = connection.prepareStatement(query)) {
                statement.setString(1, userId);
                statement.setString(2, peer.id);
                statement.setString(3, peer.id);
                statement.setString(4, userId);
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        messages.add(new ChatMessage(result.getLong("message_id"),
                                result.getString("sender_id"), result.getString("message_text"),
                                result.getTimestamp("sent_at")));
                    }
                }
                Collections.reverse(messages);
                markConversationRead(connection, peer.id);
                SwingUtilities.invokeLater(() -> {
                    if (active && peer.id.equals(selectedPeerId)) {
                        conversation.setText("");
                        lastMessageId = 0;
                        for (ChatMessage message : messages) {
                            appendMessage(message);
                        }
                        conversationInitialized = true;
                        conversation.setCaretPosition(conversation.getDocument().getLength());
                        setStatus("Percakapan dengan " + peer.name);
                    }
                });
            }
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Gagal memuat percakapan live chat.", ex);
            SwingUtilities.invokeLater(() -> setStatus("Gagal memuat percakapan: " + ex.getMessage()));
        }
    }

    private void refreshSelectedConversation() throws SQLException {
        String peerId = selectedPeerId;
        if (!active || peerId.isEmpty() || !conversationInitialized) {
            return;
        }
        List<ChatMessage> messages = new ArrayList<>();
        String query = "select message_id,sender_id,message_text,sent_at from livechat_message "
                + "where ((sender_id=? and receiver_id=?) or (sender_id=? and receiver_id=?)) "
                + "and message_id>? order by message_id";
        Connection connection = getConnection();
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, userId);
            statement.setString(2, peerId);
            statement.setString(3, peerId);
            statement.setString(4, userId);
            statement.setLong(5, lastMessageId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    messages.add(new ChatMessage(result.getLong("message_id"),
                            result.getString("sender_id"), result.getString("message_text"),
                            result.getTimestamp("sent_at")));
                }
            }
            if (!messages.isEmpty()) {
                markConversationRead(connection, peerId);
                SwingUtilities.invokeLater(() -> {
                    if (!active || !peerId.equals(selectedPeerId)) {
                        return;
                    }
                    for (ChatMessage message : messages) {
                        appendMessage(message);
                    }
                    conversation.setCaretPosition(conversation.getDocument().getLength());
                });
            }
        }
    }

    private void markConversationRead(Connection connection, String peerId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "update livechat_message set read_at=current_timestamp "
                + "where sender_id=? and receiver_id=? and read_at is null")) {
            statement.setString(1, peerId);
            statement.setString(2, userId);
            statement.executeUpdate();
        }
    }

    private void appendMessage(ChatMessage message) {
        String sender = message.senderId.equals(userId) ? "Saya" : displayNameForSelectedPeer();
        String time = new SimpleDateFormat("HH:mm").format(message.sentAt);
        conversation.append(time + "  " + sender + ": " + message.text + "\n");
        lastMessageId = Math.max(lastMessageId, message.id);
    }

    private String displayNameForSelectedPeer() {
        ChatUser selected = onlineUsers.getSelectedValue();
        return selected == null ? "Petugas" : selected.name;
    }

    private void sendMessage() {
        String peerId = selectedPeerId;
        String text = messageInput.getText().trim();
        if (!active || peerId.isEmpty() || text.isEmpty()) {
            return;
        }
        if (text.length() > MAX_MESSAGE_LENGTH) {
            JOptionPane.showMessageDialog(dialog,
                    "Pesan maksimal " + MAX_MESSAGE_LENGTH + " karakter.",
                    "Pesan terlalu panjang", JOptionPane.WARNING_MESSAGE);
            return;
        }
        messageInput.setText("");
        messageInput.setEnabled(false);
        sendButton.setEnabled(false);
        worker.execute(() -> {
            try {
                Connection connection = getConnection();
                try (PreparedStatement statement = connection.prepareStatement(
                            "insert into livechat_message (sender_id,receiver_id,message_text) values (?,?,?)")) {
                    statement.setString(1, userId);
                    statement.setString(2, peerId);
                    statement.setString(3, text);
                    statement.executeUpdate();
                }
                SwingUtilities.invokeLater(() -> {
                    if (active && peerId.equals(selectedPeerId)) {
                        messageInput.setEnabled(true);
                        sendButton.setEnabled(true);
                        messageInput.requestFocusInWindow();
                    }
                });
                refreshSelectedConversation();
                refreshOnlineUsers();
            } catch (SQLException ex) {
                LOGGER.log(Level.WARNING, "Gagal mengirim pesan live chat.", ex);
                SwingUtilities.invokeLater(() -> {
                    if (active && peerId.equals(selectedPeerId)) {
                        messageInput.setText(text);
                        messageInput.setEnabled(true);
                        sendButton.setEnabled(true);
                        setStatus("Pesan gagal dikirim: " + ex.getMessage());
                    }
                });
            }
        });
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    private Connection getConnection() throws SQLException {
        Connection connection = koneksiDB.condb();
        if (connection == null || connection.isClosed()) {
            throw new SQLException("Koneksi database live chat tidak tersedia.");
        }
        return connection;
    }

    private static final class ChatUser {
        private final String id;
        private final String name;
        private final int unreadCount;

        private ChatUser(String id, String name, int unreadCount) {
            this.id = id;
            this.name = name == null || name.trim().isEmpty() ? id : name;
            this.unreadCount = unreadCount;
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

        private ChatMessage(long id, String senderId, String text, Timestamp sentAt) {
            this.id = id;
            this.senderId = senderId;
            this.text = text;
            this.sentAt = sentAt == null ? new Date() : new Date(sentAt.getTime());
        }
    }
}
