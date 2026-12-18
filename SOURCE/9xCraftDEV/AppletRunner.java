import java.awt.event.*;
import java.applet.*;
import java.awt.*;
import java.net.*;
import java.io.*;
import java.util.*;
import java.lang.reflect.*;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.jar.JarEntry;
import javax.swing.*;
import javax.swing.table.*;

public class AppletRunner {

private static final boolean DARK_MODE = Boolean.getBoolean("9xcraft.darkMode");
private static final Color DARK_BACKGROUND = new Color(32, 32, 32);
private static final Color DARK_PANEL = new Color(39, 39, 39);
private static final Color DARK_CONTROL = new Color(58, 58, 58);
private static final Color DARK_FOREGROUND = new Color(235, 235, 235);
private static final Color DARK_MUTED = new Color(175, 175, 175);

private static void styleDialog(Dialog dialog) {
    if (DARK_MODE) {
        dialog.setBackground(DARK_BACKGROUND);
        dialog.setForeground(DARK_FOREGROUND);
    }
}

private static void styleFrame(Frame frame) {
    if (DARK_MODE) {
        frame.setBackground(DARK_BACKGROUND);
        frame.setForeground(DARK_FOREGROUND);
    }
}

private static void stylePanel(Panel panel) {
    if (DARK_MODE) {
        panel.setBackground(DARK_PANEL);
        panel.setForeground(DARK_FOREGROUND);
    }
}

private static void styleLabel(Label label) {
    if (DARK_MODE) {
        label.setBackground(DARK_PANEL);
        label.setForeground(DARK_FOREGROUND);
    }
}

private static void styleTextField(TextField field) {
    if (DARK_MODE) {
        field.setBackground(DARK_CONTROL);
        field.setForeground(DARK_FOREGROUND);
        field.setCaretPosition(field.getText().length());
    }
}

private static void styleButton(Button button) {
    if (DARK_MODE) {
        button.setBackground(DARK_CONTROL);
        button.setForeground(DARK_FOREGROUND);
    }
}

private static void styleSwingButton(javax.swing.JButton button) {
    button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
    button.setBackground(DARK_MODE ? DARK_CONTROL : new Color(238, 238, 238));
    button.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
    button.setOpaque(true);
    button.setContentAreaFilled(true);
    button.setBorderPainted(true);
    button.setFocusPainted(false);
    button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
        javax.swing.BorderFactory.createLineBorder(
            DARK_MODE ? new Color(92, 92, 92) : new Color(150, 150, 150)),
        javax.swing.BorderFactory.createEmptyBorder(
            ZoomSupport.scale(2), ZoomSupport.scale(7),
            ZoomSupport.scale(2), ZoomSupport.scale(7))));
}

private static void styleSwingTextField(javax.swing.JTextField field) {
    field.setBackground(DARK_MODE ? DARK_CONTROL : Color.WHITE);
    field.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
    field.setCaretColor(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
    field.setSelectionColor(DARK_MODE ? new Color(76, 105, 145) : new Color(170, 200, 235));
    field.setSelectedTextColor(Color.WHITE);
    field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
        javax.swing.BorderFactory.createLineBorder(
            DARK_MODE ? new Color(92, 92, 92) : new Color(160, 160, 160)),
        javax.swing.BorderFactory.createEmptyBorder(ZoomSupport.scale(3), ZoomSupport.scale(5),
            ZoomSupport.scale(3), ZoomSupport.scale(5))));
}

private static javax.swing.JButton createScrollArrowButton(int direction) {
    Color background = DARK_MODE ? DARK_CONTROL : new Color(225, 225, 225);
    Color shadow = DARK_MODE ? new Color(78, 78, 78) : new Color(180, 180, 180);
    Color darkShadow = DARK_MODE ? new Color(24, 24, 24) : new Color(125, 125, 125);
    Color highlight = DARK_MODE ? DARK_FOREGROUND : Color.WHITE;
    return new javax.swing.plaf.basic.BasicArrowButton(
        direction, background, shadow, darkShadow, highlight);
}

private static void styleSwingScrollPane(javax.swing.JScrollPane scroll) {
    Color background = DARK_MODE ? DARK_BACKGROUND : new Color(238, 238, 238);
    Color track = DARK_MODE ? new Color(32, 32, 32) : new Color(235, 235, 235);
    Color thumb = DARK_MODE ? new Color(88, 88, 88) : new Color(190, 190, 190);
    Color thumbBorder = DARK_MODE ? new Color(118, 118, 118) : new Color(150, 150, 150);
    scroll.setBackground(background);
    scroll.getViewport().setBackground(DARK_MODE ? DARK_PANEL : Color.WHITE);
    scroll.getViewport().setOpaque(true);
    scroll.setBorder(javax.swing.BorderFactory.createLineBorder(
        DARK_MODE ? new Color(78, 78, 78) : new Color(190, 190, 190)));
    javax.swing.JScrollBar[] bars = new javax.swing.JScrollBar[] {
        scroll.getVerticalScrollBar(), scroll.getHorizontalScrollBar()
    };
    for (int i = 0; i < bars.length; i++) {
        final Color barTrack = track;
        final Color barThumb = thumb;
        final Color barThumbBorder = thumbBorder;
        bars[i].setBackground(background);
        bars[i].setForeground(DARK_MODE ? DARK_FOREGROUND : Color.DARK_GRAY);
        bars[i].setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            protected void configureScrollBarColors() {
                trackColor = barTrack;
                thumbColor = barThumb;
                thumbDarkShadowColor = barThumbBorder;
                thumbHighlightColor = barThumbBorder;
                trackHighlightColor = barTrack;
            }
            protected javax.swing.JButton createDecreaseButton(int orientation) {
                return createScrollArrowButton(orientation);
            }
            protected javax.swing.JButton createIncreaseButton(int orientation) {
                return createScrollArrowButton(orientation);
            }
        });
    }
    javax.swing.JPanel corner = new javax.swing.JPanel();
    corner.setBackground(background);
    scroll.setCorner(javax.swing.JScrollPane.LOWER_RIGHT_CORNER, corner);
}

static class ServerEntry {
    String name;
    String address;
    boolean online;

    ServerEntry(String n, String a) {
        name = n;
        address = a;
        online = false;
    }

    void checkOnlineAsync(final Panel entry) {
        new Thread(new Runnable() {
            public void run() {
                online = AppletRunner.isServerOnline(address);
                entry.repaint();
            }
        }).start();
    }
}

private static File getServerFile() {
    return new File("servers.txt");
}

private static java.util.List loadServers() {
    java.util.List list = new ArrayList();

    try {
        File f = getServerFile();
        if (!f.exists()) return list;

        BufferedReader br = new BufferedReader(new FileReader(f));
        String line;

        while ((line = br.readLine()) != null) {
            if (line.contains("|")) {
                String[] p = line.split("\\|");
                list.add(new ServerEntry(p[0], p[1]));
            }
        }

        br.close();
    } catch (Exception ignored) {}

    return list;
}

private static void saveServer(ServerEntry entry) {
    try {
        FileWriter fw = new FileWriter(getServerFile(), true);
        fw.write(entry.name + "|" + entry.address + "\n");
        fw.close();
    } catch (Exception ignored) {}
}

private static String askServerName() {

    final Dialog dialog = new Dialog((Frame)null, "Server Name", true);
    dialog.setLayout(new BorderLayout());
    dialog.setResizable(false);
    dialog.setSize(300,120);
    dialog.setLocationRelativeTo(null);
    styleDialog(dialog);

    Label label = new Label("How will this server be called?", Label.CENTER);
    styleLabel(label);
    final TextField field = new TextField("");
    styleTextField(field);

    final String[] result = {null};

    Panel buttons = new Panel();
    stylePanel(buttons);

    Button cancel = new Button("Cancel");
    Button next = new Button("Next");
    styleButton(cancel);
    styleButton(next);

    cancel.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            dialog.dispose();
        }
    });

    next.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            String text = field.getText().trim();
            if (text.length() >= 3) {
                result[0] = text;
                dialog.dispose();
            }
        }
    });

    buttons.add(cancel);
    buttons.add(next);

    dialog.add(label, BorderLayout.NORTH);
    dialog.add(field, BorderLayout.CENTER);
    dialog.add(buttons, BorderLayout.SOUTH);

    ZoomSupport.scaleAwtWindow(dialog);
    dialog.setLocationRelativeTo(null);
    dialog.setVisible(true);

    return result[0];
}

private static boolean isServerOnline(String address) {

    try {

        String host = address;
        int port = 25565;

        if (address.contains(":")) {
            String[] parts = address.split(":");
            host = parts[0];
            port = Integer.parseInt(parts[1]);
        }

        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 1500);
        socket.close();

        return true;

    } catch (Exception e) {
        return false;
    }
}

private static boolean isServerOnline(String host, int port) {
    if (host == null || host.trim().length() == 0 || port <= 0) return false;
    Socket socket = null;
    try {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 1500);
        return true;
    } catch (Exception e) {
        return false;
    } finally {
        if (socket != null) try { socket.close(); } catch (Exception ignored) {}
    }
}

private static Panel createServerEntry(
    final ServerEntry s,
    final Frame frame,
    final String[] result,
    final java.util.List servers,
    final Panel listPanel) {

final Panel entry = new Panel(new BorderLayout()) {
    public void paint(Graphics g) {
        super.paint(g);

        g.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 14)));
        g.setColor(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
        g.drawString(s.name, ZoomSupport.scale(10), ZoomSupport.scale(20));

        g.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
        g.setColor(DARK_MODE ? DARK_MUTED : Color.DARK_GRAY);
        g.drawString(s.address, ZoomSupport.scale(10), ZoomSupport.scale(40));

        g.setColor(s.online ? Color.GREEN : Color.RED);
        g.fillOval(getWidth() - ZoomSupport.scale(40), ZoomSupport.scale(24), ZoomSupport.scale(10), ZoomSupport.scale(10));

        g.setColor(DARK_MODE ? new Color(78, 78, 78) : Color.LIGHT_GRAY);
        g.drawLine(0, getHeight() - ZoomSupport.scale(1), getWidth(), getHeight() - ZoomSupport.scale(1));

    }
        public Dimension getPreferredSize() {
    return new Dimension(listPanel.getWidth(), ZoomSupport.scale(60));
}
};

Button delete = new Button("X");
delete.setForeground(Color.RED);
delete.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(20, 60)));
delete.setCursor(new Cursor(Cursor.HAND_CURSOR));
delete.setBackground(DARK_MODE ? DARK_CONTROL : new Color(240,240,240));
if (DARK_MODE) delete.setForeground(new Color(255, 105, 105));
Panel right = new Panel(new BorderLayout());
right.setBackground(DARK_MODE ? DARK_PANEL : Color.WHITE);
right.add(delete, BorderLayout.SOUTH);
entry.add(right, BorderLayout.EAST);
if (!s.online) {
    s.checkOnlineAsync(entry);
}

    entry.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(20, 60)));

    entry.setBackground(DARK_MODE ? DARK_PANEL : Color.WHITE);
    entry.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
    entry.setCursor(new Cursor(Cursor.HAND_CURSOR));

    entry.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent e) {
            entry.setBackground(DARK_MODE ? new Color(58, 58, 58) : new Color(210,210,210));
            entry.repaint();
        }

        public void mouseExited(MouseEvent e) {
            entry.setBackground(DARK_MODE ? DARK_PANEL : Color.WHITE);
            entry.repaint();
        }

        public void mouseClicked(MouseEvent e) {
            result[0] = s.address;
            frame.setVisible(false);
            frame.dispose();
        }
    });

    delete.addMouseListener(new MouseAdapter() {
    public void mouseClicked(MouseEvent e) {
        e.consume();
    }
});

    delete.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
servers.remove(s);
listPanel.remove(entry);

listPanel.setPreferredSize(new Dimension(
    listPanel.getParent().getWidth() - ZoomSupport.scale(300),
    listPanel.getComponentCount() * ZoomSupport.scale(60)
));

saveAllServers(servers);

Container parent = listPanel.getParent();
while (parent != null) {
    parent.validate();
    parent.doLayout();
    parent = parent.getParent();
}

listPanel.repaint();
    }
});

    return entry;
}

private static void saveAllServers(java.util.List servers) {
    try {
        FileWriter fw = new FileWriter(getServerFile(), false);

        for (Object o : servers) {
            ServerEntry s = (ServerEntry)o;
            fw.write(s.name + "|" + s.address + "\n");
        }

        fw.close();
    } catch (Exception ignored) {}
}

private static String askServerAddress() {

    final Dialog dialog = new Dialog((Frame)null, "Server Address", true);
    dialog.setLayout(new BorderLayout());
    dialog.setResizable(false);
    dialog.setSize(360,120);
    dialog.setLocationRelativeTo(null);
    styleDialog(dialog);

    Label label = new Label("Enter server address (example: mc.example.com:25565)", Label.CENTER);
    styleLabel(label);

    final TextField field = new TextField("");
    styleTextField(field);

    final String[] result = {null};

    Panel buttons = new Panel();
    stylePanel(buttons);

    Button cancel = new Button("Cancel");
    Button add = new Button("Add");
    styleButton(cancel);
    styleButton(add);

    cancel.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            dialog.dispose();
        }
    });

    add.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            String text = field.getText().trim();
            if (text.length() > 0) {
                result[0] = text;
                dialog.dispose();
            }
        }
    });

    buttons.add(cancel);
    buttons.add(add);

    dialog.add(label, BorderLayout.NORTH);
    dialog.add(field, BorderLayout.CENTER);
    dialog.add(buttons, BorderLayout.SOUTH);

    ZoomSupport.scaleAwtWindow(dialog);
    dialog.setLocationRelativeTo(null);
    dialog.setVisible(true);

    return result[0];
}


private static final int GAMEMODE_CANCELLED = 0;
private static final int GAMEMODE_SINGLEPLAYER = 1;
private static final int GAMEMODE_MULTIPLAYER = 2;

private static ImageIcon loadGamemodeIcon(String name) {
    Image image = LauncherResources.getImage("/" + name);
    if (image == null) return null;
    ImageIcon source = new ImageIcon(image);
    int sourceWidth = source.getIconWidth();
    int sourceHeight = source.getIconHeight();
    if (sourceWidth <= 0 || sourceHeight <= 0) return null;
    int targetWidth = ZoomSupport.scale(212);
    int targetHeight = Math.max(1, Math.round(sourceHeight * (targetWidth / (float)sourceWidth)));
    if (sourceWidth == targetWidth && sourceHeight == targetHeight) return source;
    Image scaled = source.getImage().getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
    return new ImageIcon(scaled);
}

private static JButton createGamemodeButton(String normalName, String hoverName, String pressedName, String fallbackText) {
    final ImageIcon normal = loadGamemodeIcon(normalName);
    final ImageIcon hover = loadGamemodeIcon(hoverName);
    final ImageIcon pressed = loadGamemodeIcon(pressedName);
    JButton button = new JButton(normal);
    if (normal == null) button.setText(fallbackText);
    button.setPreferredSize(new Dimension(ZoomSupport.scale(212), normal == null ? ZoomSupport.scale(34) : normal.getIconHeight()));
    button.setMinimumSize(button.getPreferredSize());
    button.setMaximumSize(button.getPreferredSize());
    button.setAlignmentX(Component.CENTER_ALIGNMENT);
    button.setBorderPainted(false);
    button.setContentAreaFilled(false);
    button.setFocusPainted(false);
    button.setOpaque(false);
    button.setFocusable(false);
    button.setRolloverEnabled(true);
    if (hover != null) button.setRolloverIcon(hover);
    if (pressed != null) button.setPressedIcon(pressed);
    return button;
}

private static int showGamemodeChooser() {
    final int[] result = { GAMEMODE_CANCELLED };
    final JDialog dialog = new JDialog((Frame)null, "Select Gamemode", true);
    dialog.setResizable(false);
    dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

    JPanel content = new JPanel();
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setBackground(DARK_MODE ? DARK_BACKGROUND : new Color(238, 238, 238));
    content.setBorder(BorderFactory.createEmptyBorder(
        ZoomSupport.scale(3), 0, 0, 0));

    ImageIcon titleIcon = loadGamemodeIcon("gamemodetext.png");
    JLabel title = titleIcon == null ? new JLabel("Select your Gamemode.", SwingConstants.CENTER) : new JLabel(titleIcon);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);
    title.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
    content.add(title);
    content.add(Box.createVerticalStrut(ZoomSupport.scale(5)));

    JButton singleButton = createGamemodeButton(
        "single.jpg", "single_hover.jpg", "single_pressed.jpg", "Singleplayer");
    singleButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            playServerButtonSound();
            result[0] = GAMEMODE_SINGLEPLAYER;
            dialog.dispose();
        }
    });
    content.add(singleButton);
    content.add(Box.createVerticalStrut(ZoomSupport.scale(5)));

    JButton multiButton = createGamemodeButton(
        "multi.jpg", "multi_hover.jpg", "multi_pressed.jpg", "Multiplayer");
    multiButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            playServerButtonSound();
            result[0] = GAMEMODE_MULTIPLAYER;
            dialog.dispose();
        }
    });
    content.add(multiButton);
    content.add(Box.createVerticalStrut(ZoomSupport.scale(5)));

    dialog.setContentPane(content);
    dialog.pack();
    Dimension packedSize = dialog.getSize();
    Dimension baseSize = ZoomSupport.scaleDimension(new Dimension(230, 150));
    dialog.setSize(Math.max(packedSize.width, baseSize.width),
        Math.max(packedSize.height, baseSize.height));
    dialog.setLocationRelativeTo(null);
    dialog.setVisible(true);
    return result[0];
}

private static ServerSelection openServerBrowser() {
    final ClassiCubeBrowserDialog dialog = new ClassiCubeBrowserDialog();
    dialog.setLocationRelativeTo(null);
    dialog.setVisible(true);
    while (dialog.isDisplayable()) {
        try {
            Thread.sleep(50L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            dialog.dispose();
            break;
        }
    }
    return dialog.result;
}

private static class ServerSelection {
    String host;
    int port;
    String mppass;
    String username;

    ServerSelection(String serverHost, int serverPort, String serverPass, String serverUsername) {
        host = serverHost;
        port = serverPort;
        mppass = serverPass == null || serverPass.length() == 0 ? "0" : serverPass;
        username = serverUsername;
    }

    static ServerSelection fromAddress(String address, String serverUsername) {
        if (address == null) return null;
        String value = address.trim();
        if (value.length() == 0) return null;
        String host = value;
        int port = 25565;
        if (value.startsWith("[")) {
            int close = value.indexOf(']');
            if (close > 0) {
                host = value.substring(1, close);
                if (close + 1 < value.length() && value.charAt(close + 1) == ':') {
                    try { port = Integer.parseInt(value.substring(close + 2)); }
                    catch (NumberFormatException ignored) {}
                }
            }
        } else {
            int colon = value.lastIndexOf(':');
            if (colon > 0 && value.indexOf(':') == colon) {
                host = value.substring(0, colon);
                try { port = Integer.parseInt(value.substring(colon + 1)); }
                catch (NumberFormatException ignored) { port = 25565; }
            }
        }
        return new ServerSelection(host, port, "0", serverUsername);
    }
}

private static class ClassiCubeBrowserDialog extends javax.swing.JFrame {
    private final javax.swing.table.DefaultTableModel serverModel =
        new javax.swing.table.DefaultTableModel(
            new Object[] { "Server", "Players", "Country", "Software", "Online" }, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
    private final javax.swing.JTable serverTable = new javax.swing.JTable(serverModel);
    private final javax.swing.JLabel listStatus = new javax.swing.JLabel("Loading the ClassiCube server list...");
    private final javax.swing.JLabel selectedStatus = new javax.swing.JLabel("Select a ClassiCube server; double-click to join.");
    private final javax.swing.JButton refreshButton = new javax.swing.JButton("Refresh");
    private final javax.swing.JTextField serverSearchField = new javax.swing.JTextField();
    private final javax.swing.JButton searchButton = new javax.swing.JButton("Search");
    private final javax.swing.JButton clearSearchButton = new javax.swing.JButton("X");
    private final javax.swing.JLabel authStatus = new javax.swing.JLabel("Not logged in.");
    private final javax.swing.JButton loginButton = new javax.swing.JButton("Log in");
    private final javax.swing.JPanel customListPanel = new javax.swing.JPanel();
    private final java.util.List<ClassiCubeAuth.ServerInfo> classiCubeServers =
        new java.util.ArrayList<ClassiCubeAuth.ServerInfo>();
    private final java.util.List<ClassiCubeAuth.ServerInfo> displayedClassiCubeServers =
        new java.util.ArrayList<ClassiCubeAuth.ServerInfo>();
    private final java.util.List<ServerEntry> customServers = loadServers();
    private String classiCubeUsername;
    private String classiCubeSession;
    private int refreshGeneration;
    private int tableGeneration;
    private String appliedServerSearch = "";
    private final java.util.concurrent.ExecutorService pingExecutor =
        java.util.concurrent.Executors.newFixedThreadPool(8, new java.util.concurrent.ThreadFactory() {
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, "9xCraft ClassiCube Ping");
                thread.setDaemon(true);
                return thread;
            }
        });
    private ServerSelection result;

    ClassiCubeBrowserDialog() {
        super("Servers");
        setResizable(false);
        setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        setSize(ZoomSupport.scaleDimension(new Dimension(600, 450)));
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent e) {
                pingExecutor.shutdownNow();
            }
        });

        String[] credentials = loadClassiCubeCredentials();
        classiCubeUsername = credentials[0];
        classiCubeSession = credentials[1];

        final javax.swing.JPanel content = new javax.swing.JPanel(new BorderLayout(0, ZoomSupport.scale(6)));
        content.setBorder(javax.swing.BorderFactory.createEmptyBorder(
            ZoomSupport.scale(9), ZoomSupport.scale(9),
            ZoomSupport.scale(9), ZoomSupport.scale(9)));
        content.setBackground(DARK_MODE ? DARK_BACKGROUND : new Color(238, 238, 238));
        customListPanel.setOpaque(true);

        javax.swing.JPanel top = new javax.swing.JPanel(new BorderLayout(ZoomSupport.scale(8), 0));
        top.setOpaque(false);
        listStatus.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.DARK_GRAY);
        listStatus.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
        styleSwingButton(refreshButton);
        refreshButton.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(78, 27)));
        top.add(listStatus, BorderLayout.CENTER);
        top.add(refreshButton, BorderLayout.EAST);

        styleSwingTextField(serverSearchField);
        serverSearchField.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
        serverSearchField.setToolTipText("Search server name, address, country, or software");
        styleSwingButton(searchButton);
        searchButton.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(68, 27)));
        searchButton.setText("Search");
        styleSwingButton(clearSearchButton);
        clearSearchButton.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(27, 27)));
        clearSearchButton.setMinimumSize(clearSearchButton.getPreferredSize());
        clearSearchButton.setMaximumSize(clearSearchButton.getPreferredSize());
        clearSearchButton.setMargin(new java.awt.Insets(0, 0, 0, 0));
        javax.swing.JPanel searchActions = new javax.swing.JPanel(new BorderLayout(ZoomSupport.scale(4), 0));
        searchActions.setOpaque(false);
        searchActions.add(searchButton, BorderLayout.CENTER);
        searchActions.add(clearSearchButton, BorderLayout.EAST);
        javax.swing.JPanel searchPanel = new javax.swing.JPanel(new BorderLayout(ZoomSupport.scale(5), 0));
        searchPanel.setOpaque(false);
        searchPanel.add(serverSearchField, BorderLayout.CENTER);
        searchPanel.add(searchActions, BorderLayout.EAST);
        javax.swing.JPanel serverHeader = new javax.swing.JPanel(new BorderLayout(0, ZoomSupport.scale(5)));
        serverHeader.setOpaque(false);
        serverHeader.add(top, BorderLayout.NORTH);
        serverHeader.add(searchPanel, BorderLayout.SOUTH);

        serverTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        serverTable.getTableHeader().setReorderingAllowed(false);
        serverTable.setRowHeight(ZoomSupport.scale(22));
        serverTable.setBackground(DARK_MODE ? DARK_PANEL : Color.WHITE);
        serverTable.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
        serverTable.setGridColor(DARK_MODE ? new Color(78, 78, 78) : new Color(210, 210, 210));
        serverTable.getTableHeader().setBackground(DARK_MODE ? DARK_CONTROL : new Color(225, 225, 225));
        serverTable.getTableHeader().setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
        serverTable.getColumnModel().getColumn(4).setPreferredWidth(ZoomSupport.scale(58));
        serverTable.getColumnModel().getColumn(4).setMaxWidth(ZoomSupport.scale(72));
        serverTable.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value, boolean selected,
                    boolean focus, int row, int column) {
                javax.swing.JLabel label = (javax.swing.JLabel)super.getTableCellRendererComponent(
                    table, value, selected, focus, row, column);
                label.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                if (!selected) {
                    String text = value == null ? "" : value.toString();
                    label.setForeground("Online".equals(text) ? new Color(0, 190, 65) :
                        ("Offline".equals(text) ? Color.RED : (DARK_MODE ? DARK_MUTED : Color.GRAY)));
                }
                return label;
            }
        });

        javax.swing.JScrollPane serverScroll = new javax.swing.JScrollPane(serverTable);
        serverScroll.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(580, 185)));
        serverScroll.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        serverScroll.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        styleSwingScrollPane(serverScroll);

        javax.swing.JPanel serverPanel = new javax.swing.JPanel(new BorderLayout(0, ZoomSupport.scale(4)));
        serverPanel.setOpaque(false);
        serverPanel.add(serverHeader, BorderLayout.NORTH);
        serverPanel.add(serverScroll, BorderLayout.CENTER);

        selectedStatus.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.DARK_GRAY);
        selectedStatus.setBorder(javax.swing.BorderFactory.createEmptyBorder(
            ZoomSupport.scale(2), ZoomSupport.scale(2), ZoomSupport.scale(2), ZoomSupport.scale(2)));

        customListPanel.setLayout(new javax.swing.BoxLayout(customListPanel, javax.swing.BoxLayout.Y_AXIS));
        customListPanel.setBackground(DARK_MODE ? DARK_BACKGROUND : new Color(238, 238, 238));
        rebuildCustomRows();

        javax.swing.JScrollPane customScroll = new javax.swing.JScrollPane(customListPanel);
        customScroll.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        customScroll.setVerticalScrollBarPolicy(javax.swing.JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        customScroll.getViewport().setBackground(DARK_MODE ? DARK_BACKGROUND : new Color(238, 238, 238));
        customScroll.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(580, 70)));
        styleSwingScrollPane(customScroll);

        javax.swing.JPanel lower = new javax.swing.JPanel();
        lower.setOpaque(false);
        lower.setLayout(new javax.swing.BoxLayout(lower, javax.swing.BoxLayout.Y_AXIS));
        lower.add(selectedStatus);
        lower.add(customScroll);
        lower.add(createAuthorizationPanel());

        content.add(serverPanel, BorderLayout.CENTER);
        content.add(lower, BorderLayout.SOUTH);
        setContentPane(content);

        refreshButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                refreshServers();
            }
        });
        searchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                applyServerSearch();
            }
        });
        serverSearchField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                applyServerSearch();
            }
        });
        clearSearchButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                serverSearchField.setText("");
                applyServerSearch();
                serverSearchField.requestFocusInWindow();
            }
        });

        serverTable.getSelectionModel().addListSelectionListener(
            new javax.swing.event.ListSelectionListener() {
                public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                    if (!e.getValueIsAdjusting()) updateSelectedServerStatus();
                }
            });

        serverTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() >= 2) joinSelectedClassiCubeServer();
            }
        });
        serverTable.getInputMap(javax.swing.JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(
            javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "joinSelectedClassiCubeServer");
        serverTable.getActionMap().put("joinSelectedClassiCubeServer", new javax.swing.AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                joinSelectedClassiCubeServer();
            }
        });

        updateLoginControls();
        refreshServers();
    }

    private javax.swing.JPanel createAuthorizationPanel() {
        javax.swing.JPanel panel = new javax.swing.JPanel(new BorderLayout(0, ZoomSupport.scale(4)));
        panel.setOpaque(false);

        javax.swing.JLabel instructions = new javax.swing.JLabel(
            "Login with your ClassiCube account to authorize for servers marked as Online Mode:");
        instructions.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
        instructions.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 12)));

        javax.swing.JPanel buttons = new javax.swing.JPanel(new BorderLayout(ZoomSupport.scale(8), 0));
        buttons.setOpaque(false);

        javax.swing.JButton customButton = new javax.swing.JButton("Custom entry..");
        styleSwingButton(customButton);
        customButton.setFocusable(false);
        customButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                String name = askServerName();
                if (name == null) return;
                String address = askServerAddress();
                if (address == null) return;
                ServerEntry entry = new ServerEntry(name, address);
                saveServer(entry);
                customServers.add(entry);
                rebuildCustomRows();
            }
        });

        styleSwingButton(loginButton);
        loginButton.setFocusable(false);
        loginButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                if (classiCubeSession != null && classiCubeSession.length() > 0) {
                    classiCubeUsername = "";
                    classiCubeSession = "";
                    try {
                        saveClassiCubeCredentials(classiCubeUsername, classiCubeSession);
                        authStatus.setText("Logged out of ClassiCube.");
                    } catch (Exception ex) {
                        authStatus.setText("Could not save the ClassiCube logout: " + ex.getMessage());
                    }
                    updateLoginControls();
                    refreshServers();
                } else {
                    showClassiCubeLoginDialog();
                }
            }
        });

        javax.swing.JButton directButton = new javax.swing.JButton("Direct Connect..");
        styleSwingButton(directButton);
        directButton.setFocusable(false);
        directButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                String address = askServerIP(null);
                if (address != null && address.trim().length() > 0) {
                    result = ServerSelection.fromAddress(address, null);
                    dispose();
                }
            }
        });

        buttons.add(customButton, BorderLayout.WEST);
        buttons.add(loginButton, BorderLayout.CENTER);
        buttons.add(directButton, BorderLayout.EAST);

        authStatus.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.DARK_GRAY);
        authStatus.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
        panel.add(instructions, BorderLayout.NORTH);
        panel.add(buttons, BorderLayout.CENTER);
        panel.add(authStatus, BorderLayout.SOUTH);
        return panel;
    }

    private void updateLoginControls() {
        boolean loggedIn = classiCubeSession != null && classiCubeSession.length() > 0;
        loginButton.setText(loggedIn ? "Log out" : "Log in");
        if (loggedIn) {
            if (classiCubeUsername == null || classiCubeUsername.length() == 0) {
                authStatus.setText("ClassiCube session saved.");
            } else {
                authStatus.setText("Authorized as " + classiCubeUsername + ".");
            }
        } else if (authStatus.getText() == null || authStatus.getText().length() == 0 ||
                   authStatus.getText().startsWith("Authorized as")) {
            authStatus.setText("Not logged in.");
        }
    }

    private void showClassiCubeLoginDialog() {
        final javax.swing.JDialog dialog = new javax.swing.JDialog(this, "ClassiCube Sign In", true);
        dialog.setResizable(false);

        final javax.swing.JTextField usernameField = new javax.swing.JTextField(
            classiCubeUsername == null ? "" : classiCubeUsername, 22);
        final javax.swing.JPasswordField passwordField = new javax.swing.JPasswordField(22);
        final javax.swing.JLabel codeLabel = new javax.swing.JLabel("Email login code:");
        final javax.swing.JTextField codeField = new javax.swing.JTextField(22);
        codeLabel.setVisible(false);
        codeField.setVisible(false);

        final javax.swing.JLabel status = new javax.swing.JLabel("Enter your ClassiCube username and password.");
        final javax.swing.JButton continueButton = new javax.swing.JButton("Continue");
        final javax.swing.JButton cancelButton = new javax.swing.JButton("Cancel");

        javax.swing.JPanel fields = new javax.swing.JPanel(new java.awt.GridLayout(3, 2, ZoomSupport.scale(6), ZoomSupport.scale(6)));
        fields.add(new javax.swing.JLabel("Username:"));
        fields.add(usernameField);
        fields.add(new javax.swing.JLabel("Password:"));
        fields.add(passwordField);
        fields.add(codeLabel);
        fields.add(codeField);

        javax.swing.JPanel buttonPanel = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        buttonPanel.add(cancelButton);
        buttonPanel.add(continueButton);

        javax.swing.JPanel body = new javax.swing.JPanel(new BorderLayout(0, ZoomSupport.scale(9)));
        body.setBorder(javax.swing.BorderFactory.createEmptyBorder(
            ZoomSupport.scale(12), ZoomSupport.scale(12), ZoomSupport.scale(10), ZoomSupport.scale(12)));
        body.add(status, BorderLayout.NORTH);
        body.add(fields, BorderLayout.CENTER);
        body.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setDefaultCloseOperation(javax.swing.JDialog.DO_NOTHING_ON_CLOSE);
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (continueButton.isEnabled()) {
                    passwordField.setText("");
                    dialog.dispose();
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!continueButton.isEnabled()) return;
                passwordField.setText("");
                dialog.dispose();
            }
        });

        continueButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                final String username = usernameField.getText().trim();
                final char[] password = passwordField.getPassword();
                final String code = codeField.isVisible() ? codeField.getText().trim() : "";
                if (username.length() == 0 || password.length == 0) {
                    java.util.Arrays.fill(password, '\0');
                    status.setText("Enter both your username and password.");
                    return;
                }

                continueButton.setEnabled(false);
                cancelButton.setEnabled(false);
                usernameField.setEnabled(false);
                passwordField.setEnabled(false);
                codeField.setEnabled(false);
                status.setText("Contacting ClassiCube...");

                Thread worker = new Thread(new Runnable() {
                    public void run() {
                        final ClassiCubeAuth.LoginResult result;
                        final String failure;
                        ClassiCubeAuth.LoginResult attempt = null;
                        String problem = null;
                        try {
                            attempt = ClassiCubeAuth.login(username, password, code);
                        } catch (Exception ex) {
                            problem = (ex.getMessage() == null ? ex.toString() : ex.getMessage()) +
                                ClassiCubeAuth.getJava6SslWarning(ex);
                        } finally {
                            java.util.Arrays.fill(password, '\0');
                        }
                        result = attempt;
                        failure = problem;

                        javax.swing.SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                if (failure != null) {
                                    status.setText(failure);
                                    reenableLoginFields(continueButton, cancelButton, usernameField, passwordField, codeField);
                                    return;
                                }
                                if (result != null && result.requiresMfa) {
                                    codeLabel.setVisible(true);
                                    codeField.setVisible(true);
                                    status.setText("ClassiCube sent a login code to your account email. Enter it above.");
                                    dialog.setSize(ZoomSupport.scaleDimension(new Dimension(410, 225)));
                                    dialog.validate();
                                    reenableLoginFields(continueButton, cancelButton, usernameField, passwordField, codeField);
                                    codeField.requestFocusInWindow();
                                    return;
                                }
                                if (result != null && result.authenticated &&
                                    result.sessionCookie != null && result.sessionCookie.length() > 0) {
                                    classiCubeUsername = result.username == null || result.username.length() == 0
                                        ? username : result.username;
                                    classiCubeSession = result.sessionCookie;
                                    try {
                                        saveClassiCubeCredentials(classiCubeUsername, classiCubeSession);
                                        authStatus.setText(result.message == null ? "ClassiCube authorization saved." : result.message);
                                        updateLoginControls();
                                        passwordField.setText("");
                                        dialog.dispose();
                                        refreshServers();
                                    } catch (Exception ex) {
                                        status.setText("Signed in, but could not save the session: " + ex.getMessage());
                                        reenableLoginFields(continueButton, cancelButton, usernameField, passwordField, codeField);
                                    }
                                    return;
                                }
                                status.setText(result == null ? "ClassiCube sign-in did not complete." : result.message);
                                reenableLoginFields(continueButton, cancelButton, usernameField, passwordField, codeField);
                            }
                        });
                    }
                }, "9xCraft ClassiCube Authentication");
                worker.setDaemon(true);
                worker.start();
            }
        });

        dialog.getRootPane().setDefaultButton(continueButton);
        dialog.setContentPane(body);
        dialog.setSize(ZoomSupport.scaleDimension(new Dimension(410, 190)));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void reenableLoginFields(javax.swing.JButton continueButton,
                                     javax.swing.JButton cancelButton,
                                     javax.swing.JTextField usernameField,
                                     javax.swing.JPasswordField passwordField,
                                     javax.swing.JTextField codeField) {
        continueButton.setEnabled(true);
        cancelButton.setEnabled(true);
        usernameField.setEnabled(true);
        passwordField.setEnabled(true);
        codeField.setEnabled(true);
    }

    private void refreshServers() {
        final int generation = ++refreshGeneration;
        final String session = classiCubeSession;
        refreshButton.setEnabled(false);
        listStatus.setText("Loading the ClassiCube server list...");
        Thread worker = new Thread(new Runnable() {
            public void run() {
                final java.util.List<ClassiCubeAuth.ServerInfo> loaded;
                final String message;
                try {
                    if (session != null && session.length() > 0) {
                        ClassiCubeAuth.SessionStatus sessionStatus = ClassiCubeAuth.getSessionStatus(session);
                        if (sessionStatus.authenticated) {
                            loaded = ClassiCubeAuth.fetchServers(session);
                            int passesAvailable = 0;
                            for (int i = 0; i < loaded.size(); i++) {
                                ClassiCubeAuth.ServerInfo server = loaded.get(i);
                                if (server.mppass != null && server.mppass.length() > 0) passesAvailable++;
                            }
                            if (passesAvailable > 0) {
                                message = "ClassiCube authentication passes are available for " +
                                    passesAvailable + " of " + loaded.size() + " server(s).";
                            } else {
                                message = "Signed in, but no authentication passes were returned. Verify your account email.";
                            }
                        } else {
                            loaded = ClassiCubeAuth.fetchPublicServers();
                            message = "The saved ClassiCube session has expired. Log in again for authenticated details.";
                        }
                    } else {
                        loaded = ClassiCubeAuth.fetchPublicServers();
                        message = "Public server list loaded. Log in below for authenticated connection details.";
                    }
                    javax.swing.SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (generation != refreshGeneration) return;
                            classiCubeServers.clear();
                            classiCubeServers.addAll(loaded);
                            rebuildClassiCubeRows();
                            listStatus.setText(message);
                            if (appliedServerSearch.length() > 0 && displayedClassiCubeServers.size() == 0) {
                                selectedStatus.setText("No servers match the current search.");
                            } else {
                                selectedStatus.setText("Select a ClassiCube server; double-click to join.");
                            }
                            refreshButton.setEnabled(true);
                        }
                    });
                } catch (final Exception ex) {
                    javax.swing.SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (generation != refreshGeneration) return;
                            listStatus.setText("Could not load ClassiCube servers: " +
                                (ex.getMessage() == null ? ex.toString() : ex.getMessage()) +
                                ClassiCubeAuth.getJava6SslWarning(ex));
                            refreshButton.setEnabled(true);
                        }
                    });
                }
            }
        }, "9xCraft ClassiCube Server List");
        worker.setDaemon(true);
        worker.start();
    }

    private boolean matchesServerSearch(ClassiCubeAuth.ServerInfo server, String query) {
        if (query == null || query.length() == 0) return true;
        String[] values = new String[] {
            server.name, server.ip, server.country, server.software,
            String.valueOf(server.players), String.valueOf(server.maxPlayers),
            server.port > 0 ? String.valueOf(server.port) : ""
        };
        for (int i = 0; i < values.length; i++) {
            if (values[i] != null && values[i].toLowerCase(java.util.Locale.ENGLISH).indexOf(query) >= 0) {
                return true;
            }
        }
        return false;
    }

    private void applyServerSearch() {
        appliedServerSearch = serverSearchField.getText() == null
            ? "" : serverSearchField.getText().trim().toLowerCase(java.util.Locale.ENGLISH);
        rebuildClassiCubeRows();
        if (appliedServerSearch.length() > 0 && displayedClassiCubeServers.size() == 0) {
            selectedStatus.setText("No servers match the current search.");
        } else if (appliedServerSearch.length() > 0) {
            selectedStatus.setText("Showing " + displayedClassiCubeServers.size() + " of " +
                classiCubeServers.size() + " servers. Select a server; double-click to join.");
        } else {
            selectedStatus.setText("Select a ClassiCube server; double-click to join.");
        }
    }

    private void rebuildClassiCubeRows() {
        int generation = ++tableGeneration;
        displayedClassiCubeServers.clear();
        serverModel.setRowCount(0);
        serverTable.clearSelection();
        for (int i = 0; i < classiCubeServers.size(); i++) {
            ClassiCubeAuth.ServerInfo server = classiCubeServers.get(i);
            if (!matchesServerSearch(server, appliedServerSearch)) continue;
            int row = displayedClassiCubeServers.size();
            displayedClassiCubeServers.add(server);
            String players = server.players + "/" + server.maxPlayers;
            serverModel.addRow(new Object[] {
                server.name == null ? "(Unnamed server)" : server.name,
                players,
                server.country == null ? "" : server.country,
                server.software == null ? "" : server.software,
                server.ip == null || server.ip.length() == 0 || server.port <= 0 ? "-" : "Checking"
            });
            if (server.ip != null && server.ip.length() > 0 && server.port > 0) {
                pingClassiCubeServer(server, row, refreshGeneration, generation);
            }
        }
        serverTable.revalidate();
        serverTable.repaint();
    }

    private void pingClassiCubeServer(final ClassiCubeAuth.ServerInfo server,
                                      final int row, final int generation, final int visibleGeneration) {
        Thread ping = new Thread(new Runnable() {
            public void run() {
                final boolean online = isServerOnline(server.ip, server.port);
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        if (generation != refreshGeneration || visibleGeneration != tableGeneration ||
                            row < 0 || row >= serverModel.getRowCount()) return;
                        serverModel.setValueAt(online ? "Online" : "Offline", row, 4);
                    }
                });
            }
        }, "9xCraft ClassiCube Server Ping");
        pingExecutor.execute(ping);
    }

    private void updateSelectedServerStatus() {
        int selected = serverTable.getSelectedRow();
        if (selected < 0 || selected >= displayedClassiCubeServers.size()) {
            if (!(appliedServerSearch.length() > 0 && displayedClassiCubeServers.size() == 0)) {
                selectedStatus.setText("Select a ClassiCube server; double-click to join.");
            }
            return;
        }
        ClassiCubeAuth.ServerInfo server = displayedClassiCubeServers.get(selected);
        if (server.ip != null && server.ip.length() > 0 && server.port > 0) {
            selectedStatus.setText("Selected: " + server.name + " — " + server.ip + ":" + server.port +
                (server.mppass != null && server.mppass.length() > 0
                    ? " (authentication pass available; double-click to join)"
                    : " (double-click to join)"));
        } else {
            selectedStatus.setText("Selected: " + server.name + " (server connection details unavailable)");
        }
    }

    private void joinSelectedClassiCubeServer() {
        int selected = serverTable.getSelectedRow();
        if (selected < 0 || selected >= displayedClassiCubeServers.size()) return;
        ClassiCubeAuth.ServerInfo server = displayedClassiCubeServers.get(selected);
        if (server.ip == null || server.ip.length() == 0 || server.port <= 0) {
            javax.swing.JOptionPane.showMessageDialog(this,
                "ClassiCube did not provide connection details for this server. Refresh the list and try again.",
                "Server Details", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String pass = server.mppass;
        if ((pass == null || pass.length() == 0) && classiCubeSession != null &&
            classiCubeSession.length() > 0 && server.hash != null) {
            try {
                ClassiCubeAuth.ServerInfo details = ClassiCubeAuth.fetchServer(classiCubeSession, server.hash);
                if (details != null) {
                    if (details.ip != null && details.ip.length() > 0) server.ip = details.ip;
                    if (details.port > 0) server.port = details.port;
                    pass = details.mppass;
                }
            } catch (Exception ex) {
                authStatus.setText("Could not retrieve authenticated server details: " + ex.getMessage());
                return;
            }
        }
        result = new ServerSelection(server.ip, server.port, pass, classiCubeUsername);
        dispose();
    }

    private void rebuildCustomRows() {
        customListPanel.removeAll();
        if (customServers.size() == 0) {
            javax.swing.JLabel empty = new javax.swing.JLabel("No custom servers saved. Use Custom entry.. to add one.");
            empty.setForeground(DARK_MODE ? DARK_MUTED : Color.GRAY);
            empty.setBorder(javax.swing.BorderFactory.createEmptyBorder(ZoomSupport.scale(6), ZoomSupport.scale(8), ZoomSupport.scale(6), ZoomSupport.scale(8)));
            customListPanel.add(empty);
        } else {
            for (int i = 0; i < customServers.size(); i++) {
                customListPanel.add(createCustomServerRow((ServerEntry)customServers.get(i)));
            }
        }
        int height = Math.max(ZoomSupport.scale(70), customServers.size() * ZoomSupport.scale(38));
        customListPanel.setPreferredSize(new Dimension(ZoomSupport.scale(560), height));
        customListPanel.revalidate();
        customListPanel.repaint();
    }

    private class ServerStatusIndicator extends javax.swing.JComponent {
        private boolean online;

        ServerStatusIndicator() {
            setPreferredSize(ZoomSupport.scaleDimension(new Dimension(16, 38)));
            setMinimumSize(getPreferredSize());
            setMaximumSize(getPreferredSize());
        }

        void setOnline(boolean value) {
            online = value;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int diameter = ZoomSupport.scale(10);
            int x = (getWidth() - diameter) / 2;
            int y = (getHeight() - diameter) / 2;
            g.setColor(online ? new Color(0, 190, 65) : Color.RED);
            g.fillOval(x, y, diameter, diameter);
        }
    }

    private javax.swing.JPanel createCustomServerRow(final ServerEntry server) {
        final javax.swing.JPanel row = new javax.swing.JPanel(new BorderLayout(ZoomSupport.scale(6), 0));
        row.setBackground(DARK_MODE ? DARK_PANEL : Color.WHITE);
        row.setBorder(javax.swing.BorderFactory.createMatteBorder(
            0, 0, ZoomSupport.scale(1), 0,
            DARK_MODE ? new Color(78, 78, 78) : Color.LIGHT_GRAY));

        javax.swing.JPanel textPanel = new javax.swing.JPanel(new java.awt.GridLayout(2, 1));
        textPanel.setOpaque(false);
        final javax.swing.JLabel nameLabel = new javax.swing.JLabel(server.name);
        nameLabel.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 12)));
        nameLabel.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
        final javax.swing.JLabel addressLabel = new javax.swing.JLabel(server.address);
        addressLabel.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 11)));
        addressLabel.setForeground(DARK_MODE ? DARK_MUTED : Color.DARK_GRAY);
        textPanel.add(nameLabel);
        textPanel.add(addressLabel);

        final ServerStatusIndicator indicator = new ServerStatusIndicator();
        final javax.swing.JButton delete = new javax.swing.JButton("X") {
            protected void paintComponent(Graphics g) {
                Graphics copy = g.create();
                boolean pressed = getModel().isPressed();
                boolean rollover = getModel().isRollover();
                Color background = DARK_MODE
                    ? (pressed ? new Color(43, 43, 43) : (rollover ? new Color(72, 72, 72) : DARK_CONTROL))
                    : (pressed ? new Color(205, 205, 205) : (rollover ? new Color(248, 248, 248) : new Color(232, 232, 232)));
                copy.setColor(background);
                copy.fillRect(0, 0, getWidth(), getHeight());
                copy.setColor(DARK_MODE ? new Color(105, 105, 105) : new Color(155, 155, 155));
                copy.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                copy.setFont(getFont());
                copy.setColor(DARK_MODE ? new Color(255, 105, 105) : Color.RED);
                FontMetrics metrics = copy.getFontMetrics();
                String label = "X";
                int x = (getWidth() - metrics.stringWidth(label)) / 2;
                int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                copy.drawString(label, x, y);
                copy.dispose();
            }
        };
        delete.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 12)));
        delete.setFocusable(false);
        delete.setRolloverEnabled(true);
        delete.setContentAreaFilled(false);
        delete.setBorderPainted(false);
        delete.setOpaque(false);
        delete.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(24, 38)));
        delete.setMinimumSize(delete.getPreferredSize());
        delete.setMaximumSize(delete.getPreferredSize());
        delete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playServerButtonSound();
                customServers.remove(server);
                saveAllServers(customServers);
                rebuildCustomRows();
            }
        });

        javax.swing.JPanel right = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, ZoomSupport.scale(5), 0));
        right.setOpaque(false);
        right.add(indicator);
        right.add(delete);

        row.add(textPanel, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        row.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(560, 38)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, ZoomSupport.scale(38)));
        row.setCursor(new Cursor(Cursor.HAND_CURSOR));

        MouseAdapter choose = new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                result = ServerSelection.fromAddress(server.address, null);
                dispose();
            }
        };
        row.addMouseListener(choose);
        textPanel.addMouseListener(choose);
        nameLabel.addMouseListener(choose);
        addressLabel.addMouseListener(choose);

        final String address = server.address;
        Thread ping = new Thread(new Runnable() {
            public void run() {
                final boolean online = isServerOnline(address);
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        indicator.setOnline(online);
                    }
                });
            }
        }, "9xCraft Custom Server Ping");
        ping.setDaemon(true);
        ping.start();
        return row;
    }
}

private static String[] loadClassiCubeCredentials() {
    String username = readClassiCubeOption("classiCubeUsername");
    String session = readClassiCubeOption("classiCubeSession");
    return new String[] { username == null ? "" : username, session == null ? "" : session };
}

private static String readClassiCubeOption(String key) {
    File file = new File(NineXCraftLauncher.getLauncherDirectory(), "options.txt");
    BufferedReader reader = null;
    try {
        reader = new BufferedReader(new FileReader(file));
        String prefix = key + "=";
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.startsWith(prefix)) return line.substring(prefix.length()).trim();
        }
    } catch (Exception ignored) {
    } finally {
        if (reader != null) try { reader.close(); } catch (Exception ignored) {}
    }
    return "";
}

private static synchronized void saveClassiCubeCredentials(String username, String session) throws IOException {
    File file = new File(NineXCraftLauncher.getLauncherDirectory(), "options.txt");
    java.util.List<String> lines = new java.util.ArrayList<String>();
    if (file.isFile()) {
        BufferedReader reader = new BufferedReader(new FileReader(file));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith("classiCubeUsername=") &&
                    !line.startsWith("classiCubeSession=")) {
                    lines.add(line);
                }
            }
        } finally {
            reader.close();
        }
    }
    lines.add("classiCubeUsername=" + (username == null ? "" : username));
    lines.add("classiCubeSession=" + (session == null ? "" : session));
    PrintWriter writer = new PrintWriter(new FileWriter(file));
    try {
        for (int i = 0; i < lines.size(); i++) writer.println(lines.get(i));
    } finally {
        writer.close();
    }
}

private static void playServerButtonSound() {
    Thread soundThread = new Thread(new Runnable() {
        public void run() {
            java.io.InputStream raw = LauncherResources.getAssetStream("/button2.wav");
            if (raw == null) return;
            javax.sound.sampled.AudioInputStream audio = null;
            javax.sound.sampled.Clip clip = null;
            try {
                audio = javax.sound.sampled.AudioSystem.getAudioInputStream(new java.io.BufferedInputStream(raw));
                clip = javax.sound.sampled.AudioSystem.getClip();
                final javax.sound.sampled.Clip playback = clip;
                playback.addLineListener(new javax.sound.sampled.LineListener() {
                    public void update(javax.sound.sampled.LineEvent event) {
                        if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) playback.close();
                    }
                });
                playback.open(audio);
                audio.close();
                audio = null;
                playback.start();
            } catch (Exception ignored) {
                if (clip != null) try { clip.close(); } catch (Exception ignoredAgain) {}
                try { raw.close(); } catch (Exception ignoredAgain) {}
                if (audio != null) try { audio.close(); } catch (Exception ignoredAgain) {}
            }
        }
    }, "9xCraft Server Button Sound");
    soundThread.setDaemon(true);
    soundThread.start();
}


private static String askServerIP(Frame parent) {

    final Dialog dialog = new Dialog(parent, "Server", true);
    dialog.setLayout(new BorderLayout());
    dialog.setResizable(false);
    dialog.setSize(300,120);
    dialog.setLocationRelativeTo(null);
    styleDialog(dialog);

    Label label = new Label("Enter server IP, leave blank for offline play", Label.CENTER);
    styleLabel(label);

    final TextField field = new TextField("");
    field.setForeground(DARK_MODE ? DARK_MUTED : Color.GRAY);
    field.setText("0.0.0.0");
    styleTextField(field);
    if (DARK_MODE) field.setForeground(DARK_MUTED);

    field.addFocusListener(new FocusAdapter() {
        public void focusGained(FocusEvent e) {
            if (field.getText().equals("0.0.0.0")) {
                field.setText("");
                field.setForeground(DARK_MODE ? DARK_FOREGROUND : Color.BLACK);
            }
        }
    });

    Button connect = new Button("Connect");
    styleButton(connect);

    final String[] result = {""};

    connect.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            String text = field.getText().trim();
            if (!text.equals("0.0.0.0")) result[0] = text;
            dialog.dispose();
        }
    });

    Panel center = new Panel(new BorderLayout());
    stylePanel(center);
    center.add(field, BorderLayout.CENTER);

    Panel bottom = new Panel();
    stylePanel(bottom);
    bottom.add(connect);

    dialog.add(label, BorderLayout.NORTH);
    dialog.add(center, BorderLayout.CENTER);
    dialog.add(bottom, BorderLayout.SOUTH);

    ZoomSupport.scaleAwtWindow(dialog);
    dialog.setLocationRelativeTo(null);
    dialog.setVisible(true);

    return result[0];
}

private static void waitForResize(Frame frame) {

    final Canvas canvas = new Canvas() {
        public void paint(Graphics g) {
            g.setColor(Color.WHITE);
            String text = "Resize the window to your liking, then click the screen to start..";
            FontMetrics fm = g.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(text)) / 2;
            int y = getHeight() / 2;
            g.drawString(text, x, y);
        }
    };

    canvas.setBackground(Color.BLACK);
    canvas.setFont(ZoomSupport.scaleFont(canvas.getFont()));

    canvas.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            canvas.setVisible(false);
        }
    });

    frame.add(canvas, BorderLayout.CENTER);
    frame.validate();

    canvas.setVisible(true);

    while (canvas.isVisible()) {
        try { Thread.sleep(50); } catch (Exception ignored) {}
    }

    frame.remove(canvas);
}

    public static void main(String[] args) {
        try {
            ZoomSupport.configureFromSystemProperty();

            if (args.length < 5) {
                System.out.println("Usage: AppletRunner <jar> <user> <width> <height> <fullscreen>");
                return;
            }

            final String jarPath = args[0];
            final String username = args[1];
            final int width = Integer.parseInt(args[2]);
            final int height = Integer.parseInt(args[3]);
            final boolean fullscreen = Boolean.parseBoolean(args[4]);
            final String sessionId = args.length > 8 && args[8] != null && args[8].length() > 0 ? args[8] : "-";

            String jarName;
            if (args.length > 7 && args[7] != null && args[7].length() > 0) {
                jarName = args[7].toLowerCase();
            } else {
                jarName = new File(jarPath).getName().toLowerCase();
            }

            URL[] modUrls = new URL[0];
            if (args.length > 6 && Boolean.valueOf(args[6]).booleanValue() && args.length > 5) {
                modUrls = ModSupport.getModUrls(new File(args[5]));
            }

            URL[] urls = new URL[modUrls.length + 1];
            urls[0] = new File(jarPath).toURI().toURL();
            System.arraycopy(modUrls, 0, urls, 1, modUrls.length);
            URLClassLoader loader = new URLClassLoader(urls);

            Class appletClass = null;

            try {
                JarFile jarFile = new JarFile(jarPath);
                Manifest manifest = jarFile.getManifest();

                if (manifest != null) {
                    String mainClassName = manifest.getMainAttributes().getValue("Main-Class");
                    if (mainClassName != null && mainClassName.trim().length() > 0) {
                        if (mainClassName.trim().equals("net.minecraft.client.Minecraft")) {
                            System.out.println("Detected standalone Minecraft class, redirecting to MinecraftApplet");
                            mainClassName = "net.minecraft.client.MinecraftApplet";
                        }

                        try {
                            appletClass = loader.loadClass(mainClassName.trim());
                            System.out.println("Loaded main class from manifest: " + mainClassName);
                        } catch (ClassNotFoundException e) {
                            System.out.println("Manifest main class not found: " + mainClassName);
                        }
                    }
                }

                jarFile.close();
            } catch (Exception e) {
                System.out.println("Could not read manifest: " + e.getMessage());
            }

            if (appletClass == null) {
                try {
                    appletClass = loader.loadClass("net.minecraft.client.MinecraftApplet");
                } catch (ClassNotFoundException ignored) {}
            }

            if (appletClass == null) {
                try {
                    Class rubyClass = loader.loadClass("com.mojang.minecraft.RubyDung");
                    Object rubyInstance = rubyClass.newInstance();
                    Method runMethod = rubyClass.getMethod("run", new Class[0]);
                    runMethod.invoke(rubyInstance, new Object[0]);
                    return;
                } catch (ClassNotFoundException ignored) {}
            }

            if (appletClass == null) {
                try {
                    appletClass = loader.loadClass("com.mojang.minecraft.MinecraftApplet");
                } catch (ClassNotFoundException ignored) {}
            }

            if (appletClass == null) {
                try {
                    appletClass = loader.loadClass("M");
                } catch (ClassNotFoundException ignored) {}
            }

            if (appletClass == null) {
                Class rubyClass = loader.loadClass("com.mojang.rubydung.RubyDung");
                Object rubyInstance = rubyClass.newInstance();
                Method runMethod = rubyClass.getMethod("run", new Class[0]);
                runMethod.invoke(rubyInstance, new Object[0]);
                return;
            }

            final Applet applet = (Applet) appletClass.newInstance();

            final HashMap params = new HashMap();
            params.put("username", username);
            params.put("sessionid", sessionId);
            params.put("mppass", "0");
            params.put("fullscreen", String.valueOf(fullscreen));
            params.put("stand-alone", "true");
            params.put("haspaid", sessionId.startsWith("token:") ? "true" : "false");

            boolean jarLooksIndev = jarName.contains("2010");

            boolean classicMultiplayer =
                   jarName.contains("0.0.15") ||
                   jarName.contains("0.0.16") ||
                   jarName.contains("0.0.17") ||
                   jarName.contains("0.0.18") ||
                   jarName.contains("0.0.19") ||
                   jarName.contains("0.0.2") ||
                   jarName.contains("0.24") ||
                   jarName.contains("0.25") ||
                   jarName.contains("0.26") ||
                   jarName.contains("0.27") ||
                   jarName.contains("0.28") ||
                   jarName.contains("0.29") ||
                   jarName.contains("0.30") ||
                   jarName.contains("200912");

            if (classicMultiplayer && !jarLooksIndev) {
                int selectedGamemode = showGamemodeChooser();
                if (selectedGamemode == GAMEMODE_CANCELLED) {
                    System.exit(0);
                    return;
                }
                System.setProperty("9xcraft.classic.multiplayer",
                    selectedGamemode == GAMEMODE_MULTIPLAYER ? "true" : "false");

                if (selectedGamemode == GAMEMODE_MULTIPLAYER) {
                    ServerSelection selectedServer = openServerBrowser();

                    if (selectedServer != null && selectedServer.host != null &&
                        selectedServer.host.length() > 0) {
                        params.put("server", selectedServer.host);
                        params.put("port", String.valueOf(selectedServer.port));
                        params.put("mppass", selectedServer.mppass == null ? "0" : selectedServer.mppass);
                        if (selectedServer.username != null && selectedServer.username.length() > 0) {
                            params.put("username", selectedServer.username);
                        }
                        System.out.println("9xcraft_mode: multiplayer");
                        System.out.println("Connecting to " + selectedServer.host + ":" + selectedServer.port);
                    } else {
                        System.setProperty("9xcraft.classic.multiplayer", "false");
                        System.out.println("9xcraft_mode: singleplayer");
                        System.out.println("No server entered; launching offline.");
                    }
                } else {
                    System.out.println("9xcraft_mode: singleplayer");
                }
            }

            final ForgeAppletFrame frame = new ForgeAppletFrame("Minecraft");
            frame.setLayout(new BorderLayout());

            if (fullscreen) {
                frame.setUndecorated(true);
                frame.setResizable(false);
                Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
                frame.setSize(screen.width, screen.height);
                frame.setLocation(0, 0);
            } else {
                frame.setSize(width, height);
                frame.setLocationRelativeTo(null);
            }

            frame.addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent e) {
                    try {
                        Applet activeApplet = frame.getCurrentApplet();
                        if (activeApplet != null) {
                            activeApplet.stop();
                            activeApplet.destroy();
                        }
                    } catch (Throwable ignored) {}
                    frame.dispose();
                    System.exit(0);
                }
            });

            final AppletStub appletStub = new AppletStub() {
                public boolean isActive() { return true; }

                public URL getDocumentBase() {
                    try { return new URL("http://minecraft.net/game/"); }
                    catch (Exception e) { return null; }
                }

                public URL getCodeBase() {
                    try { return new URL("http://minecraft.net/game/"); }
                    catch (Exception e) { return null; }
                }

                public String getParameter(String name) {
                    return (String) params.get(name);
                }

                public AppletContext getAppletContext() {
                    return new AppletContext() {
                        public Applet getApplet(String name) { return null; }
                        public Enumeration getApplets() { return null; }
                        public AudioClip getAudioClip(URL url) { return null; }
                        public Image getImage(URL url) { return null; }
                        public void showDocument(URL url) {}
                        public void showDocument(URL url, String target) {}
                        public void showStatus(String status) {}
                        public void setStream(String key, InputStream stream) {}
                        public InputStream getStream(String key) { return null; }
                        public Iterator getStreamKeys() { return null; }
                    };
                }

                public void appletResize(int w, int h) {
                    frame.setSize(w, h);
                }
            };

            frame.setAppletStub(appletStub);
            frame.setCurrentApplet(applet);
            applet.setStub(appletStub);
            System.setProperty("minecraft.applet.WrapperClass", "AppletRunner$ForgeAppletFrame");
            applet.setBackground(Color.BLACK);
            frame.setVisible(true);
            frame.validate();
            frame.repaint();
            applet.setSize(width, height);

            boolean classic =
                   jarName.contains("0.0.") ||
                   jarName.contains("0.0.1") ||
                   jarName.contains("0.0.2") ||
                   jarName.contains("0.24") ||
                   jarName.contains("0.25") ||
                   jarName.contains("0.26") ||
                   jarName.contains("0.27") ||
                   jarName.contains("0.28") ||
                   jarName.contains("0.29") ||
                   jarName.contains("0.30");

            boolean indev =
                   jarName.contains("1207") ||
                   jarName.contains("1223") ||
                   jarName.contains("1231") ||
                   jarName.contains("20100104") ||
                   jarName.contains("20100105") ||
                   jarName.contains("20100106") ||
                   jarName.contains("20100107") ||
                   jarName.contains("20100108") ||
                   jarName.contains("20100109") ||
                   jarName.contains("20100110");

            if (classic || indev) {
                waitForResize(frame);
            }

            frame.add(applet, BorderLayout.CENTER);
            frame.validate();
            applet.init();
            applet.start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class ForgeAppletFrame extends Frame {
        private AppletStub appletStub;
        private Applet currentApplet;

        public ForgeAppletFrame(String title) {
            super(title);
        }

        public void setAppletStub(AppletStub stub) {
            appletStub = stub;
        }

        public void setCurrentApplet(Applet applet) {
            currentApplet = applet;
        }

        public Applet getCurrentApplet() {
            return currentApplet;
        }

        public void replace(Applet applet) {
            removeAll();
            setLayout(new BorderLayout());
            if (appletStub != null) {
                applet.setStub(appletStub);
            }
            currentApplet = applet;
            applet.setSize(getWidth(), getHeight());
            add(applet, BorderLayout.CENTER);
            validate();
            applet.init();
            applet.start();
            validate();
            repaint();
        }
    }

}
