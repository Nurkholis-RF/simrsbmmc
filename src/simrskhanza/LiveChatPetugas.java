package simrskhanza;

import fungsi.koneksiDB;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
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
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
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

    private final JFrame owner;
    private final JPanel footer;
    private final JToggleButton toggleButton;
    private final DefaultListModel<ChatUser> onlineUsersModel = new DefaultListModel<>();
    private final JList<ChatUser> onlineUsers = new JList<>(onlineUsersModel);
    private final JTextArea conversation = new JTextArea();
    private final JTextField messageInput = new JTextField();
    private final JButton sendButton = new JButton("Kirim");
    private final javax.swing.JLabel statusLabel = new javax.swing.JLabel("Pilih petugas atau dokter online.");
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
    private volatile boolean conversationInitialized;
    private volatile boolean active;
    private volatile boolean closed;

    LiveChatPetugas(JFrame owner, JPanel footer, JToggleButton toggleButton) {
        this.owner = owner;
        this.footer = footer;
        this.toggleButton = toggleButton;
        dialog = new JDialog(owner, "Live Chat Petugas", false);
        dialog.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        dialog.setContentPane(createContent());
        dialog.setSize(560, 440);
        dialog.setMinimumSize(new Dimension(480, 360));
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
        JPanel content = new JPanel(new BorderLayout(6, 6));
        content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        onlineUsers.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        onlineUsers.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ChatUser) {
                    ChatUser user = (ChatUser) value;
                    setText(user.name + (user.unreadCount > 0 ? " (" + user.unreadCount + ")" : ""));
                }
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
        usersPanel.setBorder(BorderFactory.createTitledBorder("Sedang online"));
        usersPanel.add(new JScrollPane(onlineUsers), BorderLayout.CENTER);

        conversation.setEditable(false);
        conversation.setLineWrap(true);
        conversation.setWrapStyleWord(true);
        conversation.setBackground(new Color(250, 252, 250));
        JPanel chatPanel = new JPanel(new BorderLayout(4, 4));
        chatPanel.setBorder(BorderFactory.createTitledBorder("Percakapan"));
        chatPanel.add(new JScrollPane(conversation), BorderLayout.CENTER);

        JPanel composePanel = new JPanel(new BorderLayout(4, 0));
        composePanel.add(messageInput, BorderLayout.CENTER);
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
        splitPane.setResizeWeight(0.32);
        splitPane.setDividerLocation(175);
        content.add(splitPane, BorderLayout.CENTER);
        content.add(statusLabel, BorderLayout.SOUTH);
        return content;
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
        toggleButton.setPreferredSize(new Dimension(150, 23));
        toggleButton.addActionListener(event -> {
            if (toggleButton.isSelected()) {
                showDialog();
            } else {
                dialog.setVisible(false);
            }
        });
        footer.add(toggleButton, BorderLayout.EAST);
        footer.revalidate();
        footer.repaint();
    }

    private void installWindowListeners() {
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                toggleButton.setSelected(false);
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
        repositionDialog();
        dialog.setVisible(true);
        dialog.toFront();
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
        Point buttonLocation = toggleButton.getLocationOnScreen();
        int x = buttonLocation.x + toggleButton.getWidth() - dialog.getWidth();
        int y = buttonLocation.y - dialog.getHeight() - 4;
        dialog.setLocation(Math.max(0, x), Math.max(0, y));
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
                    + ") engine=InnoDB default charset=utf8mb4");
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
                    + ") engine=InnoDB default charset=utf8mb4");
        }
    }

    private void poll() {
        if (!active || closed) {
            return;
        }
        try {
            updatePresence();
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
        onlineUsersModel.clear();
        ChatUser selectedUser = null;
        for (ChatUser user : users) {
            onlineUsersModel.addElement(user);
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
