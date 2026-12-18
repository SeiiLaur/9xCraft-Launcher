import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Vector;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.net.URL;
import java.net.URLClassLoader;
import java.lang.reflect.*;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import javax.sound.midi.*;
import javax.sound.sampled.*;
import java.util.HashMap;
import java.util.Locale;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.net.URLDecoder;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Enumeration;
import java.util.IdentityHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.awt.Insets;
import java.awt.Graphics2D;
import java.awt.Point;
import javax.swing.JProgressBar;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.text.SimpleDateFormat;
import java.util.TimeZone;


public class NineXCraftLauncher extends JFrame {

public static boolean keepLogWindowGlobal = false;

private JLabel folderWarningLabel;
private Timer folderWarningTimer;

    private JComboBox versionBox;
private static final String VERSION_RELAY_URL = "http://9xcraft.org/version-relay.php";
private Map<String, DownloadableVersion> downloadableVersions = new LinkedHashMap<String, DownloadableVersion>();
private Set<String> installedVersionNames = new HashSet<String>();
private boolean versionCatalogLoaded = false;
private boolean versionCatalogLoading = false;
private boolean versionCatalogFailurePromptShown = false;
private boolean versionCatalogPopupVisible = false;
private boolean versionCatalogRefreshPending = false;
private boolean updatingVersionBox = false;
private boolean versionDownloadPending = false;
private String committedSelectedVersion = null;
private Map<String, InstanceConfig> instanceConfigs = new LinkedHashMap<String, InstanceConfig>();
private JTextField userField = new StoneField("Player");
private JTextField widthField = new StoneField("854");
private JTextField heightField = new StoneField("480");
private JTextField minMemField = new StoneField("128");
private JTextField maxMemField = new StoneField("256");

    private JCheckBox keepLevelDat = new JCheckBox("Keep level.dat file (RubyDung)");
    private JCheckBox keepLogOpen = new JCheckBox("Keep log window open");
    private JCheckBox fullscreenBox = new JCheckBox("Fullscreen");
    private JCheckBox standaloneMode = new JCheckBox("Use Standalone Mode");
    private JCheckBox useBetacraftProxy = new JCheckBox("Use Betacraft Proxy");
    private JCheckBox showDownloadableVersions = new JCheckBox("Show Downloadable Versions", true);
    private JCheckBox showPreReleases = new JCheckBox("Show Pre-Releases", false);

    private File optionsFile = new File(getLauncherDirectory(), "options.txt");
    private File javaConfigFile = new File(getLauncherDirectory(), "java.txt");

    private String customJavaPath = null;
    public static String customJvmArgs = "";
private String selectedSkin = "DEFAULT";
private File skinsDirectory = getLauncherSkinsDirectory();
private boolean darkMode = true;
private JMenuItem darkModeItem;
private String zoomMode = "MEDIUM";
private boolean dontShowModsReminder = false;
private boolean terminalMode = false;
private Process terminalProcess;
private Thread terminalCleanupThread;
private static String[] launcherStartupArguments = new String[0];
private static final Object LAUNCH_PREPARATION_LOCK = new Object();

private java.util.List<String> recentJars = new ArrayList<String>();
private static final int MAX_RECENT = 5;

private static String readStartupZoomMode() {
    String saved = readOptionValue("zoom", "MEDIUM");
    String scaleVersion = readOptionValue("zoomScaleVersion", "1");
    if (!"2".equals(scaleVersion)) {
        if ("SMALL".equalsIgnoreCase(saved)) saved = "TINY";
        else if ("LARGE".equalsIgnoreCase(saved)) saved = "HUGE";
    }
    return ZoomSupport.normalizeMode(saved);
}

private static class DownloadableVersion {
    String id;
    String name;
    String era;
    boolean preRelease;
    DownloadableVersion(String versionId, String displayName, String versionEra, boolean isPreRelease) {
        id = versionId;
        name = displayName;
        era = versionEra;
        preRelease = isPreRelease;
    }
}

private static class InstanceConfig {
    boolean enabled;
    String minMem = "128";
    String maxMem = "256";
    boolean keepLevelDat;
    boolean standaloneMode;
    boolean useBetacraftProxy;
    String javaPath;
    String jvmArgs = "";
    InstanceConfig copy() {
        InstanceConfig value = new InstanceConfig();
        value.enabled = enabled;
        value.minMem = minMem;
        value.maxMem = maxMem;
        value.keepLevelDat = keepLevelDat;
        value.standaloneMode = standaloneMode;
        value.useBetacraftProxy = useBetacraftProxy;
        value.javaPath = javaPath;
        value.jvmArgs = jvmArgs;
        return value;
    }
}

static {
    ZoomSupport.configure(readStartupZoomMode());
    DarkMode.apply(Boolean.valueOf(readOptionValue("darkMode", "true")).booleanValue());
}

    public NineXCraftLauncher() {
        this(false);
    }

    private NineXCraftLauncher(boolean useTerminalMode) {
        super("9xCraft Launcher");
        terminalMode = useTerminalMode;

        darkMode = Boolean.valueOf(readOptionValue("darkMode", "true")).booleanValue();
        zoomMode = readStartupZoomMode();
        ZoomSupport.configure(zoomMode);
        if (terminalMode) {
            loadJavaConfig();
            loadTerminalOptions();
            return;
        }

        setSize(ZoomSupport.scaleDimension(new Dimension(460, 420)));
setResizable(false);
setLocationRelativeTo(null);
setExtendedState(JFrame.NORMAL);
setContentPane(new JPanel() {

    Image lightDirt = LauncherResources.getImage("/1.png");
    Image darkDirt = LauncherResources.getImage("/3.png");

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Image dirt = darkMode && darkDirt != null ? darkDirt : lightDirt;
        int tileSize = ZoomSupport.scale(64);

        if (dirt != null) {
            for (int x = 0; x < getWidth(); x += tileSize) {
                for (int y = 0; y < getHeight(); y += tileSize) {
                    g.drawImage(dirt, x, y, tileSize, tileSize, this);
                }
            }
        }
    }
});

getContentPane().setLayout(new BorderLayout());

createMenuBar();

JPanel center = new JPanel() {

    Image lightStone = LauncherResources.getImage("/0.png");
    Image darkStone = LauncherResources.getImage("/2.png");

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Image stone = DarkMode.isEnabled() && darkStone != null ? darkStone : lightStone;
        if (stone != null) {
            int tileSize = ZoomSupport.scale(64);
            for (int x = 0; x < getWidth(); x += tileSize) {
                for (int y = 0; y < getHeight(); y += tileSize) {
                    g.drawImage(stone, x, y, tileSize, tileSize, this);
                }
            }
        }
    }
};

center.setLayout(new GridLayout(8,2));
center.setOpaque(false);

Image headerImage = LauncherResources.getImage("/header.png");
if (headerImage != null) {

    JPanel headerPanel = new JPanel() {

        private Image shadow = LauncherResources.getImage("/17.png");

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int width = getWidth();
            int height = getHeight();
            if (shadow != null) {
                int shadowHeight = ZoomSupport.scale(shadow.getHeight(null));
                g.drawImage(shadow, 0, height - shadowHeight, width, shadowHeight, null);
            }
        }
    };

    headerPanel.setLayout(new BorderLayout());
    headerPanel.setOpaque(false);

    JLabel header = new JLabel(ZoomSupport.scaleImageIcon(new ImageIcon(headerImage)));
    header.setHorizontalAlignment(SwingConstants.CENTER);

    headerPanel.add(header, BorderLayout.CENTER);

    add(headerPanel, BorderLayout.NORTH);
}

versionBox = new JComboBox(loadVersions());
versionBox.setMaximumRowCount(4);

versionBox.setBorder(BorderFactory.createEmptyBorder());
versionBox.setUI(createVersionBoxUI());
versionBox.setFocusable(false);

versionBox.setRenderer(new ListCellRenderer() {
    private Image stone = LauncherResources.getImage("/stone_box.jpg");
    private ImageIcon downloadedIcon = LauncherResources.getScaledIcon("/download.png");
    private ImageIcon storageIcon = LauncherResources.getScaledIcon("/storage.png");
    public Component getListCellRendererComponent(JList list, Object value, int index,
            boolean isSelected, boolean cellHasFocus) {
        String actual = value == null ? "" : value.toString();
        String display = actual;
        if (display.length() == 0 && index == -1) display = "Select a version..";
        else if (display.length() > 22) display = display.substring(0,22) + "...";
        final boolean mainDisplay = index == -1;
        final boolean selectedValue = isSelected;
        final int renderIndex = index;
        final JList renderList = list;
        JPanel row = new JPanel(mainDisplay ? new BorderLayout(0,0) : new FlowLayout(FlowLayout.LEFT, ZoomSupport.scale(2), 0)) {
            protected void paintComponent(Graphics graphics) {
                if (renderIndex == -1) {
                    if (stone != null) graphics.drawImage(stone,0,0,getWidth(),getHeight(),this);
                } else if (selectedValue) {
                    graphics.setColor(renderList.getSelectionBackground()); graphics.fillRect(0,0,getWidth(),getHeight());
                } else {
                    graphics.setColor(renderList.getBackground()); graphics.fillRect(0,0,getWidth(),getHeight());
                }
                super.paintComponent(graphics);
            }
        };
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(0, ZoomSupport.scale(6), 0, ZoomSupport.scale(mainDisplay ? 5 : 3)));
        JLabel name = new JLabel(display);
        name.setFont(list.getFont());
        name.setForeground(mainDisplay || darkMode || selectedValue ? Color.WHITE : Color.BLACK);
        name.setOpaque(false);
        if (mainDisplay) row.add(name, BorderLayout.CENTER); else row.add(name);
        boolean downloaded = actual.length() > 0 && !"No Versions Found".equals(actual) && isVersionInstalledCached(actual);
        if (downloaded) {
            boolean downloadableEntry = showDownloadableVersions.isSelected()
                && downloadableVersions.containsKey(actual);
            ImageIcon statusIcon = downloadableEntry ? downloadedIcon : storageIcon;
            if (statusIcon != null) {
                JLabel icon = new JLabel(statusIcon);
                icon.setOpaque(false);
                if (mainDisplay) row.add(icon, BorderLayout.EAST); else row.add(icon);
            }
        }
        return row;
    }
});

center.add(new OutlineLabel("Minecraft Version:"));
JPanel versionSelectionPanel = new JPanel(new BorderLayout(0, 0));
versionSelectionPanel.setOpaque(false);
versionSelectionPanel.add(versionBox, BorderLayout.CENTER);
ImageIcon configButtonIcon = LauncherResources.getScaledIcon("/config.png");
JButton configureInstanceButton = new JButton(configButtonIcon);
if (configButtonIcon == null) configureInstanceButton.setText("\u2699");
int instanceButtonSize = ZoomSupport.scale(24);
Dimension instanceButtonDimension = new Dimension(instanceButtonSize, instanceButtonSize);
configureInstanceButton.setPreferredSize(instanceButtonDimension);
configureInstanceButton.setMinimumSize(instanceButtonDimension);
configureInstanceButton.setMaximumSize(instanceButtonDimension);
configureInstanceButton.setMargin(new Insets(0, 0, 0, 0));
configureInstanceButton.setBorder(BorderFactory.createEmptyBorder());
configureInstanceButton.setBorderPainted(false);
configureInstanceButton.setContentAreaFilled(false);
configureInstanceButton.setFocusable(false);
configureInstanceButton.setToolTipText("Configure selected instance");
configureInstanceButton.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        playLauncherButtonSound();
        openInstanceConfigurationWindow();
    }
});
versionSelectionPanel.add(configureInstanceButton, BorderLayout.EAST);
center.add(versionSelectionPanel);

center.add(new OutlineLabel("Username:"));
JPanel usernamePanel = new JPanel(new BorderLayout(0, 0));
usernamePanel.setOpaque(false);
usernamePanel.add(userField, BorderLayout.CENTER);
center.add(usernamePanel);

center.add(new OutlineLabel("Width:"));
center.add(widthField);

center.add(new OutlineLabel("Height:"));
center.add(heightField);

center.add(new OutlineLabel("Min Memory (MB):"));
center.add(minMemField);

center.add(new OutlineLabel("Max Memory (MB):"));
center.add(maxMemField);

center.add(useBetacraftProxy);
center.add(standaloneMode);

fullscreenBox.setForeground(Color.WHITE);
fullscreenBox.setOpaque(false);
center.add(fullscreenBox);

useBetacraftProxy.setForeground(Color.WHITE);
standaloneMode.setForeground(Color.WHITE);
keepLogOpen.setForeground(Color.WHITE);
keepLogOpen.setOpaque(false);
useBetacraftProxy.setOpaque(false);
standaloneMode.setOpaque(false);
center.add(keepLogOpen);

add(center, BorderLayout.CENTER);

final ImageIcon normalIcon = LauncherResources.getScaledIcon("/launch_button.jpg");
final ImageIcon hoverIcon = LauncherResources.getScaledIcon("/launch_button_hover.jpg");
final ImageIcon pressIcon = LauncherResources.getScaledIcon("/launch_button_pressed.jpg");

final JButton launchButton = new JButton(normalIcon);
if (normalIcon == null) {
    launchButton.setText("Launch");
    launchButton.setForeground(Color.WHITE);
    launchButton.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 15)));
    launchButton.setPreferredSize(new Dimension(ZoomSupport.scale(150), ZoomSupport.scale(44)));
} else {
    launchButton.setPreferredSize(new Dimension(
            normalIcon.getIconWidth(),
            normalIcon.getIconHeight()
    ));
}

launchButton.setContentAreaFilled(false);
launchButton.setBorderPainted(false);
launchButton.setFocusPainted(false);
launchButton.setOpaque(false);

launchButton.addMouseListener(new MouseAdapter() {

    public void mouseEntered(MouseEvent e) {
        if (hoverIcon != null) launchButton.setIcon(hoverIcon);
    }

    public void mouseExited(MouseEvent e) {
        if (normalIcon != null) launchButton.setIcon(normalIcon);
    }

    public void mousePressed(MouseEvent e) {
        if (pressIcon != null) launchButton.setIcon(pressIcon);
    }

    public void mouseReleased(MouseEvent e) {
        if (normalIcon != null) launchButton.setIcon(normalIcon);
    }
});

folderWarningLabel = new JLabel("", SwingConstants.CENTER);
folderWarningLabel.setForeground(Color.RED);
folderWarningLabel.setVisible(false);
folderWarningLabel.setText("");

final JPanel launchPanel = new JPanel();
launchPanel.setOpaque(false);
launchPanel.setLayout(new BoxLayout(launchPanel, BoxLayout.Y_AXIS));
folderWarningLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

final int footerCharacterHeight = ZoomSupport.scale(60);
final int footerCharacterWidth = Math.round(footerCharacterHeight * 130.0f / 112.0f);
final Image footerCharacter = LauncherResources.getImage("/Yumiko.png");
final JPanel footerCharacterSlot = new JPanel();
footerCharacterSlot.setOpaque(false);
footerCharacterSlot.setPreferredSize(new Dimension(footerCharacterWidth, ZoomSupport.scale(1)));
footerCharacterSlot.setMinimumSize(footerCharacterSlot.getPreferredSize());
footerCharacterSlot.setMaximumSize(footerCharacterSlot.getPreferredSize());

final ImageIcon websiteInfoSource = LauncherResources.getIcon("/websiteinfo.png");
final int websiteInfoWidth = ZoomSupport.scale(88);
final int websiteInfoHeight = websiteInfoSource == null ? ZoomSupport.scale(44) :
    Math.max(1, Math.round(websiteInfoSource.getIconHeight() * (websiteInfoWidth / (float)Math.max(1, websiteInfoSource.getIconWidth()))));
final JPanel websiteText = new JPanel(new BorderLayout());
websiteText.setOpaque(false);
if (websiteInfoSource != null) {
    Image websiteInfoImage = websiteInfoSource.getImage().getScaledInstance(websiteInfoWidth, websiteInfoHeight, Image.SCALE_SMOOTH);
    JLabel websiteInfoLabel = new JLabel(new ImageIcon(websiteInfoImage));
    websiteInfoLabel.setHorizontalAlignment(SwingConstants.CENTER);
    websiteInfoLabel.setVerticalAlignment(SwingConstants.CENTER);
    websiteText.add(websiteInfoLabel, BorderLayout.CENTER);
} else {
    JLabel websiteInfoFallback = new JLabel("9xcraft.org", SwingConstants.CENTER);
    websiteInfoFallback.setForeground(Color.WHITE);
    websiteInfoFallback.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 8)));
    websiteText.add(websiteInfoFallback, BorderLayout.CENTER);
}
Dimension websiteInfoSize = new Dimension(websiteInfoWidth, websiteInfoHeight);
websiteText.setPreferredSize(websiteInfoSize);
websiteText.setMinimumSize(websiteInfoSize);
websiteText.setMaximumSize(websiteInfoSize);

final ImageIcon linkButtonNormalSource = LauncherResources.getIcon("/linkbutton.png");
final ImageIcon linkButtonHoverSource = LauncherResources.getIcon("/linkbuttondown.png");
final int linkButtonWidth = ZoomSupport.scale(34);
final int linkButtonHeight = ZoomSupport.scale(31);
final ImageIcon linkButtonNormal = linkButtonNormalSource == null ? null : new ImageIcon(
    linkButtonNormalSource.getImage().getScaledInstance(linkButtonWidth, linkButtonHeight, Image.SCALE_FAST));
final ImageIcon linkButtonHover = linkButtonHoverSource == null ? linkButtonNormal : new ImageIcon(
    linkButtonHoverSource.getImage().getScaledInstance(linkButtonWidth, linkButtonHeight, Image.SCALE_FAST));
final JButton linkButton = new JButton(linkButtonNormal);
linkButton.setPreferredSize(new Dimension(linkButtonWidth, linkButtonHeight));
linkButton.setMinimumSize(linkButton.getPreferredSize());
linkButton.setMaximumSize(linkButton.getPreferredSize());
linkButton.setContentAreaFilled(false);
linkButton.setBorderPainted(false);
linkButton.setFocusPainted(false);
linkButton.setOpaque(false);
linkButton.setToolTipText("Open http://9xcraft.org");
linkButton.addMouseListener(new MouseAdapter() {
    public void mouseEntered(MouseEvent e) {
        if (linkButtonHover != null) linkButton.setIcon(linkButtonHover);
    }
    public void mouseExited(MouseEvent e) {
        linkButton.setIcon(linkButtonNormal);
    }
});
linkButton.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { openLauncherWebsite(); }
});

final int footerTextWidth = ZoomSupport.scale(260);
final int footerAlignmentOffset = ZoomSupport.scale(-10);
final Dimension launchButtonSize = launchButton.getPreferredSize();
launchButton.setMinimumSize(launchButtonSize);
launchButton.setMaximumSize(launchButtonSize);

final int launchButtonSlotWidth = footerTextWidth + footerAlignmentOffset;
final int normalLaunchIconWidth = normalIcon == null ? launchButtonSize.width : normalIcon.getIconWidth();
final int originalLaunchAvailableSpace = Math.max(0,
    launchButtonSlotWidth - normalLaunchIconWidth);
final int originalLaunchLeftGap = Math.max(0, originalLaunchAvailableSpace - ZoomSupport.scale(20));
final int originalLaunchCenterX = originalLaunchLeftGap + normalLaunchIconWidth / 2;
final int availableSpace = Math.max(0, launchButtonSlotWidth - launchButtonSize.width);
final int leftGap = Math.max(0, Math.min(availableSpace,
    originalLaunchCenterX - launchButtonSize.width / 2));
final int rightGap = availableSpace - leftGap;

final int launchActionHeight = Math.max(ZoomSupport.scale(44),
    Math.max(footerCharacterHeight, websiteInfoHeight));
final int linkButtonVerticalRoom = launchActionHeight - linkButtonHeight;
if (linkButtonVerticalRoom > 0) {
    float linkButtonAlignmentY = (linkButtonVerticalRoom / 2.0f +
        ZoomSupport.scale(10)) / (float)linkButtonVerticalRoom;
    linkButton.setAlignmentY(Math.max(0.0f, Math.min(1.0f, linkButtonAlignmentY)));
}

final JPanel launchActionRow = new JPanel();
launchActionRow.setOpaque(false);
launchActionRow.setLayout(new BoxLayout(launchActionRow, BoxLayout.X_AXIS));
launchActionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

final JPanel launchButtonSlot = new JPanel();
launchButtonSlot.setOpaque(false);
launchButtonSlot.setLayout(new BoxLayout(launchButtonSlot, BoxLayout.X_AXIS));
launchButtonSlot.setAlignmentY(Component.CENTER_ALIGNMENT);
launchButton.setAlignmentY(Component.CENTER_ALIGNMENT);
launchButtonSlot.add(Box.createHorizontalStrut(leftGap));
launchButtonSlot.add(launchButton);
launchButtonSlot.add(Box.createHorizontalStrut(rightGap));

Dimension slotSize = new Dimension(launchButtonSlotWidth, launchActionHeight);
launchButtonSlot.setPreferredSize(slotSize);
launchButtonSlot.setMinimumSize(slotSize);
launchButtonSlot.setMaximumSize(slotSize);

launchActionRow.add(launchButtonSlot);
launchActionRow.add(footerCharacterSlot);
launchActionRow.add(Box.createHorizontalStrut(ZoomSupport.scale(2)));
launchActionRow.add(websiteText);
launchActionRow.add(Box.createHorizontalStrut(ZoomSupport.scale(2)));
launchActionRow.add(linkButton);
launchActionRow.setPreferredSize(new Dimension(ZoomSupport.scale(460), launchActionHeight));
launchActionRow.setMinimumSize(launchActionRow.getPreferredSize());
launchActionRow.setMaximumSize(launchActionRow.getPreferredSize());

launchPanel.add(folderWarningLabel);
launchPanel.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(3))));
launchPanel.add(launchActionRow);
launchPanel.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(2))));

final Font footerFont = ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 9));
final FontMetrics footerMetrics = getFontMetrics(footerFont);
final int footerHeight = footerMetrics.getHeight() + ZoomSupport.scale(4);
JLabel footer = new OutlineLabel(
    "VER_114R121826; Distributed by Yumiko; December 2026",
    Color.WHITE,
    Color.BLACK
);
footer.setFont(footerFont);
footer.setHorizontalAlignment(SwingConstants.LEFT);
footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
footer.setPreferredSize(new Dimension(footerTextWidth, footerHeight));
footer.setMinimumSize(footer.getPreferredSize());
footer.setMaximumSize(footer.getPreferredSize());

final JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
footerPanel.setOpaque(false);
footerPanel.add(footer);

JPanel bottomPanel = new JPanel() {
    private Image shadow = LauncherResources.getIconImage("/17.png");

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (shadow != null) {
            int width = getWidth();
            int shadowHeight = ZoomSupport.scale(shadow.getHeight(null));
            g.drawImage(shadow, 0, 0, width, shadowHeight,
                    0, shadow.getHeight(null), 1, 0, null);
        }
    }

    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (footerCharacter != null) {
            Point characterPoint = SwingUtilities.convertPoint(footerCharacterSlot, 0, 0, this);
            g.drawImage(footerCharacter, characterPoint.x, getHeight() - footerCharacterHeight,
                footerCharacterWidth, footerCharacterHeight, this);
        }
    }
};

bottomPanel.setLayout(new BorderLayout());
bottomPanel.setOpaque(false);
bottomPanel.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(-2), 0, 0, 0));
bottomPanel.add(launchPanel, BorderLayout.CENTER);
bottomPanel.add(footerPanel, BorderLayout.SOUTH);

add(bottomPanel, BorderLayout.SOUTH);

        launchButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                saveOptions();
                launchGame();
            }
        });

        loadOptions();
        refreshInstalledVersionCache();
        Object startupVersion = versionBox.getSelectedItem();
        if (startupVersion != null && !isVersionInstalledCached(startupVersion.toString())) versionBox.setSelectedIndex(-1);
        committedSelectedVersion = versionBox.getSelectedItem() == null ? null : versionBox.getSelectedItem().toString();
        versionBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (updatingVersionBox) return;
                Object selected = versionBox.getSelectedItem();
                if (selected == null) { committedSelectedVersion = null; return; }
                String selectedName = selected.toString();
                if ("No Versions Found".equals(selectedName)) { restoreCommittedVersionSelection(); return; }
                refreshInstalledVersionCache();
                if (isVersionInstalledCached(selectedName)) {
                    committedSelectedVersion = selectedName;
                    playLauncherButtonSound();
                    return;
                }
                DownloadableVersion remote = downloadableVersions.get(selectedName);
                if (remote != null) {
                    playLauncherButtonSound();
                    requestVersionDownload(selectedName, remote);
                } else {
                    committedSelectedVersion = selectedName;
                    playLauncherButtonSound();
                }
            }
        });
        versionBox.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                versionCatalogPopupVisible = true;
                if (!versionCatalogLoaded) loadDownloadableVersionCatalog();
            }
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) { finishVersionCatalogPopup(); }
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
                SwingUtilities.invokeLater(new Runnable() { public void run() { finishVersionCatalogPopup(); } });
            }
        });
        installCheckboxSound(fullscreenBox);
        installCheckboxSound(keepLogOpen);
        installCheckboxSound(keepLevelDat);
        installCheckboxSound(standaloneMode);
        installCheckboxSound(useBetacraftProxy);
        installCheckboxSound(showDownloadableVersions);
        installCheckboxSound(showPreReleases);
        showDownloadableVersions.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveOptions(); refreshVersionBoxList(null); }
        });
        showPreReleases.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveOptions(); refreshVersionBoxList(null); }
        });
        standaloneMode.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveOptions(); }
        });
        useBetacraftProxy.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveOptions(); }
        });
        loadJavaConfig();
        loadDownloadableVersionCatalog();
        refreshVersionBoxUI();
        updateDarkModeMenuText();

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                saveOptions();
                dispose();
                System.exit(0);
            }
        });

        if (!terminalMode) {
    setVisible(true);
    SwingUtilities.invokeLater(new Runnable() {
        public void run() {
            getRootPane().requestFocusInWindow();
        }
    });
}
    }

    
    
    
    
    
    
    private void installCheckboxSound(final JCheckBox checkbox) {
        checkbox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playLauncherButtonSound();
            }
        });
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

JMenuItem openJarItem = new JMenuItem("Open .jar");
openJarItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openJarDirectly();
    }
});

JMenuItem openRecentItem = new JMenuItem("Open Recent");
openRecentItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openRecentWindow();
    }
});

JMenuItem viewMinecraftItem = new JMenuItem("View .minecraft");
viewMinecraftItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openSelectedMinecraftFolder();
    }
});

JMenuItem exitItem = new JMenuItem("Exit");

exitItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        saveOptions();
        dispose();
        System.exit(0);
    }
});

fileMenu.add(openJarItem);
fileMenu.add(openRecentItem);
fileMenu.add(viewMinecraftItem);
fileMenu.addSeparator();
fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Edit");
        JMenuItem javaItem = new JMenuItem("Java...");
        javaItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                openJavaSettings();
            }
        });
        editMenu.add(javaItem);

JMenuItem jvmArgsItem = new JMenuItem("JVM Arguments...");

jvmArgsItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        new JvmArgsWindow();
    }
});

editMenu.add(jvmArgsItem);

JMenuItem infPaintItem = new JMenuItem("InfPaint");

infPaintItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openInfPaint();
    }
});

editMenu.add(infPaintItem);

JMenuItem customizeLauncherItem = new JMenuItem("Customize Launcher");
customizeLauncherItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openCustomizeLauncherWindow();
    }
});
editMenu.add(customizeLauncherItem);

JMenu optionsMenu = new JMenu("Options");

JMenuItem extendedItem = new JMenuItem("Extended Configuration");

extendedItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openExtendedConfig();
    }
});

optionsMenu.add(extendedItem);

JMenuItem skinsItem = new JMenuItem("Skins...");
skinsItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openSkinsWindow();
    }
});
optionsMenu.add(skinsItem);

JMenuItem modsItem = new JMenuItem("Mods...");
modsItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openSelectedModsDirectory();
    }
});
optionsMenu.add(modsItem);

darkModeItem = new JMenuItem("Enable dark mode [EXP]");
darkModeItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        boolean previousDarkMode = darkMode;
        darkMode = !darkMode;
        saveOptions();
        if (!restartLauncherProcess()) {
            darkMode = previousDarkMode;
            saveOptions();
            updateDarkModeMenuText();
        }
    }
});
optionsMenu.add(darkModeItem);

JMenu zoomMenu = new JMenu("Zoom");
JMenuItem dustGrainZoomItem = new JMenuItem("Dust Grain");
dustGrainZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("DUST_GRAIN"); }
});
JMenuItem pebbleZoomItem = new JMenuItem("Pebble");
pebbleZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("PEBBLE"); }
});
JMenuItem tinyZoomItem = new JMenuItem("Tiny");
tinyZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("TINY"); }
});
JMenuItem smallZoomItem = new JMenuItem("Small");
smallZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("SMALL"); }
});
JMenuItem mediumZoomItem = new JMenuItem("Medium [Default]");
mediumZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("MEDIUM"); }
});
JMenuItem largeZoomItem = new JMenuItem("Large");
largeZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("LARGE"); }
});
JMenuItem hugeZoomItem = new JMenuItem("Huge");
hugeZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("HUGE"); }
});
JMenuItem hugeX2ZoomItem = new JMenuItem("Huge x2");
hugeX2ZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("HUGE_X2"); }
});
JMenuItem enormousZoomItem = new JMenuItem("Enormous");
enormousZoomItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { changeZoomMode("ENORMOUS"); }
});
zoomMenu.add(dustGrainZoomItem);
zoomMenu.add(pebbleZoomItem);
zoomMenu.add(tinyZoomItem);
zoomMenu.add(smallZoomItem);
zoomMenu.add(mediumZoomItem);
zoomMenu.add(largeZoomItem);
zoomMenu.add(hugeZoomItem);
zoomMenu.add(hugeX2ZoomItem);
zoomMenu.add(enormousZoomItem);
optionsMenu.add(zoomMenu);

        JMenu helpMenu = new JMenu("Help");

        JMenuItem tetoItem = new JMenuItem("???");

tetoItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        openTetoWindow();
    }
});

        helpMenu.add(tetoItem);

        JMenuItem readmeItem = new JMenuItem("Open README");
        readmeItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                openReadme();
            }
        });
        helpMenu.add(readmeItem);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(optionsMenu);
        menuBar.add(helpMenu);

        setJMenuBar(menuBar);
    }

private javax.swing.plaf.ComboBoxUI createVersionBoxUI() {
    return new javax.swing.plaf.basic.BasicComboBoxUI() {
        protected JButton createArrowButton() {
            if (darkMode) {
                javax.swing.plaf.basic.BasicArrowButton arrow =
                    new javax.swing.plaf.basic.BasicArrowButton(
                        SwingConstants.SOUTH,
                        new Color(72, 72, 72),
                        new Color(215, 215, 215),
                        new Color(240, 240, 240),
                        new Color(105, 105, 105)
                    );
                arrow.setBackground(new Color(72, 72, 72));
                arrow.setForeground(Color.WHITE);
                arrow.setBorder(BorderFactory.createLineBorder(new Color(105, 105, 105), ZoomSupport.scale(1)));
                arrow.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(18, 18)));
                arrow.setFocusable(false);
                return arrow;
            }
            return super.createArrowButton();
        }
    };
}

private void refreshVersionBoxUI() {
    if (versionBox != null) {
        versionBox.setUI(createVersionBoxUI());
        versionBox.revalidate();
        versionBox.repaint();
    }
}

private void updateDarkModeMenuText() {
    if (darkModeItem != null) {
        darkModeItem.setText(darkMode ? "Disable dark mode [EXP]" : "Enable dark mode [EXP]");
    }
}

private void changeZoomMode(String requestedMode) {
    String previousZoomMode = zoomMode;
    String nextZoomMode = ZoomSupport.normalizeMode(requestedMode);

    if (previousZoomMode.equals(nextZoomMode)) {
        return;
    }

    zoomMode = nextZoomMode;
    saveOptions();

    if (!restartLauncherProcess()) {
        zoomMode = previousZoomMode;
        saveOptions();
    }
}

boolean restartLauncherProcess() {
    try {
        File javaExecutable = new File(System.getProperty("java.home"), "bin/java");
        String executablePath = javaExecutable.isFile() ? javaExecutable.getAbsolutePath() : "java";

        String classPath = System.getProperty("java.class.path");
        if (classPath == null || classPath.trim().length() == 0) {
            throw new IOException("The current Java classpath could not be determined.");
        }

        ArrayList<String> command = new ArrayList<String>();
        command.add(executablePath);

        File launcherLocation = null;
        try {
            launcherLocation = new File(
                NineXCraftLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            );
        } catch (Exception ignored) {}

        if (launcherLocation != null && launcherLocation.isFile() &&
            launcherLocation.getName().toLowerCase().endsWith(".jar")) {
            command.add("-jar");
            command.add(launcherLocation.getAbsolutePath());
        } else {
            command.add("-cp");
            command.add(classPath);
            command.add(NineXCraftLauncher.class.getName());
        }

        for (int i = 0; i < launcherStartupArguments.length; i++) {
            command.add(launcherStartupArguments[i]);
        }

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(getLauncherDirectory());
        builder.start();

        dispose();
        System.exit(0);
        return true;
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Could not restart the launcher. The previous setting has been restored.\n\n" +
            e.getClass().getName() + ": " + e.getMessage(),
            "Launcher Restart Failed",
            JOptionPane.ERROR_MESSAGE);
        return false;
    }
}

private static String readOptionValue(String optionName, String defaultValue) {
    File file = new File(getLauncherDirectory(), "options.txt");
    if (!file.isFile()) {
        return defaultValue;
    }

    BufferedReader reader = null;
    try {
        reader = new BufferedReader(new FileReader(file));
        String prefix = optionName + "=";
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.startsWith(prefix)) {
                return line.substring(prefix.length()).trim();
            }
        }
    } catch (Exception ignored) {
    } finally {
        if (reader != null) {
            try { reader.close(); } catch (Exception ignored) {}
        }
    }
    return defaultValue;
}

private void showFolderWarning(String versionName) {

    folderWarningLabel.setText(
        "Folder for " + versionName + " does not exist yet."
    );
    folderWarningLabel.setVisible(true);
    folderWarningLabel.getParent().validate();
    folderWarningLabel.getParent().repaint();

    if (folderWarningTimer != null && folderWarningTimer.isRunning()) {
        folderWarningTimer.stop();
    }

    folderWarningTimer = new Timer(5000, new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            folderWarningLabel.setText("");
            folderWarningLabel.setVisible(false);
            folderWarningLabel.getParent().validate();
            folderWarningLabel.getParent().repaint();
        }
    });

    folderWarningTimer.setRepeats(false);
    folderWarningTimer.start();
}

String getBestJavaExecutable() {

    if (customJavaPath != null && customJavaPath.length() > 0) {
        return customJavaPath;
    }

    DefaultListModel model = new DefaultListModel();
    detectJavaInstallations(model);

    if (model.size() > 0) {
        return model.getElementAt(0).toString();
    }
        return "java";
}

private void openInfPaint() {
    try {
        File jar = new File(getLauncherDirectory(), "InfPaint.jar");

        if (!jar.exists()) {
            JOptionPane.showMessageDialog(this,
                "InfPaint.jar not found in launcher folder.");
            return;
        }

String javaExecut = getBestJavaExecutable();

        ProcessBuilder pb = new ProcessBuilder(
                javaExecut,
                "-jar",
                jar.getAbsolutePath()
        );

        pb.start();

    } catch (Exception e) {
        e.printStackTrace();
    }
}

private void openTetoWindow() {

    final JFrame frame = new JFrame("???");
    frame.setSize(ZoomSupport.scaleDimension(new Dimension(400, 346)));
    frame.setResizable(false);
    frame.setLocationRelativeTo(this);

    final TetoPanel panel = new TetoPanel();
    panel.setBackground(Color.BLACK);

    frame.setLayout(new BorderLayout());
    frame.add(panel, BorderLayout.CENTER);

    JPanel pointlessPanel = new JPanel(new GridBagLayout()) {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Image lightStone = LauncherResources.getImage("/0.png");
            Image darkStone = LauncherResources.getImage("/2.png");
            Image stone = DarkMode.isEnabled() && darkStone != null ? darkStone : lightStone;
            int tile = ZoomSupport.scale(64);
            if (stone != null) {
                for (int x = 0; x < getWidth(); x += tile) {
                    for (int y = 0; y < getHeight(); y += tile) {
                        g.drawImage(stone, x, y, tile, tile, this);
                    }
                }
            }
        }
    };
    pointlessPanel.setOpaque(false);
    pointlessPanel.setPreferredSize(new Dimension(getWidth(), ZoomSupport.scale(45)));
    final ImageIcon pointlessNormal = LauncherResources.getScaledIcon("/pointless.png");
    final ImageIcon pointlessPressed = LauncherResources.getScaledIcon("/pointlessdown.png");
    final JButton pointlessButton = new JButton(pointlessNormal);
    pointlessButton.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(212, 39)));
    pointlessButton.setContentAreaFilled(false);
    pointlessButton.setBorderPainted(false);
    pointlessButton.setFocusPainted(false);
    pointlessButton.setOpaque(false);
    pointlessButton.addMouseListener(new MouseAdapter() {
        public void mousePressed(MouseEvent e) {
            if (pointlessPressed != null) {
                pointlessButton.setIcon(pointlessPressed);
            }
        }

        public void mouseReleased(MouseEvent e) {
            pointlessButton.setIcon(pointlessNormal);
        }
    });
    pointlessButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            playPointlessButtonSound();
        }
    });
    pointlessPanel.add(pointlessButton);
    frame.add(pointlessPanel, BorderLayout.SOUTH);

    final Sequencer[] sequencerHolder = new Sequencer[1];

    Thread midiThread = new Thread(new Runnable() {
        public void run() {
            try {
                Sequencer sequencer = MidiSystem.getSequencer();
                sequencer.open();
                sequencerHolder[0] = sequencer;

                Sequence sequence = LauncherResources.getMidi("/s.mid");
                if (sequence != null) {
                    sequencer.setSequence(sequence);
                    sequencer.start();
                } else {
                    System.err.println("Could not find s.mid in assets.pak!");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    });
    midiThread.start();

    frame.addWindowListener(new java.awt.event.WindowAdapter() {
        public void windowClosing(java.awt.event.WindowEvent e) {
            try {
                Sequencer sequencer = sequencerHolder[0];
                if (sequencer != null) {
                    if (sequencer.isRunning()) sequencer.stop();
                    sequencer.close();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                frame.dispose();
            }
        }
    });

    frame.setVisible(true);


    new Thread(new Runnable() {
        public void run() {
            try {
                String imageURL = fetchRandomTetoImage();
                if (imageURL != null) {
                    ImageIcon icon = new ImageIcon(new URL(imageURL));
                    panel.setImage(icon.getImage());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }).start();
}

private void playLauncherButtonSound() {
    Thread soundThread = new Thread(new Runnable() {
        public void run() {
            InputStream raw = LauncherResources.getAssetStream("/button2.wav");
            if (raw == null) return;
            AudioInputStream audio = null;
            Clip openedClip = null;
            try {
                audio = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
                openedClip = AudioSystem.getClip();
                final Clip playbackClip = openedClip;
                playbackClip.addLineListener(new LineListener() {
                    public void update(LineEvent event) {
                        if (event.getType() == LineEvent.Type.STOP) playbackClip.close();
                    }
                });
                playbackClip.open(audio);
                audio.close();
                audio = null;
                playbackClip.start();
            } catch (Exception ignored) {
                if (openedClip != null) try { openedClip.close(); } catch (Exception ignoredAgain) {}
                try { raw.close(); } catch (Exception ignoredAgain) {}
                if (audio != null) try { audio.close(); } catch (Exception ignoredAgain) {}
            }
        }
    }, "9xCraft Button Sound");
    soundThread.setDaemon(true);
    soundThread.start();
}

private void playPointlessButtonSound() {
    Thread soundThread = new Thread(new Runnable() {
        public void run() {
            InputStream raw = LauncherResources.getAssetStream("/Button.wav");
            if (raw == null) return;
            AudioInputStream audio = null;
            try {
                audio = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));
                final Clip clip = AudioSystem.getClip();
                clip.addLineListener(new LineListener() {
                    public void update(LineEvent event) {
                        if (event.getType() == LineEvent.Type.STOP) {
                            clip.close();
                        }
                    }
                });
                clip.open(audio);
                audio.close();
                clip.start();
            } catch (Exception ignored) {
                try { raw.close(); } catch (Exception ignoredAgain) {}
                if (audio != null) try { audio.close(); } catch (Exception ignoredAgain) {}
            }
        }
    }, "9xCraft Pointless Button Sound");
    soundThread.setDaemon(true);
    soundThread.start();
}

class TetoPanel extends JPanel {

    private Image image;

    public void setImage(Image img) {
        this.image = img;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (image == null)
            return;

        int panelW = getWidth();
        int panelH = getHeight();

        int imgW = image.getWidth(null);
        int imgH = image.getHeight(null);

        if (imgW <= 0 || imgH <= 0)
            return;

        double scale = Math.min(
                (double)panelW / imgW,
                (double)panelH / imgH
        );

        int newW = (int)(imgW * scale);
        int newH = (int)(imgH * scale);

        int x = (panelW - newW) / 2;
        int y = (panelH - newH) / 2;

        g.drawImage(image, x, y, newW, newH, null);
    }
}

private String fetchRandomTetoImage() {
    return "http://9xcraft.org/teto-relay.php";
}

private void openSelectedMinecraftFolder() {
    try {
        String version = (String) versionBox.getSelectedItem();
        if (version == null || version.equals("No Versions Found"))
            return;

        if (version.toLowerCase().endsWith(".jar")) {
            version = version.substring(0, version.length() - 4);
        }

        File base = new File(System.getProperty("user.home"), ".9xcraft");
        File versionDir = new File(base, version);

        if (!versionDir.exists()) {
            showFolderWarning(version);
            return;
        }

        File dotMinecraft = new File(versionDir, ".minecraft");
        if (dotMinecraft.exists() && dotMinecraft.isDirectory()) {
            versionDir = dotMinecraft;
        }

        Runtime.getRuntime().exec(new String[] { "open", versionDir.getAbsolutePath() });
    } catch (Exception ignored) {}
}

    private void openInstanceConfigurationWindow() {
        Object selected = versionBox.getSelectedItem();
        if (selected == null || "No Versions Found".equals(selected.toString())) {
            JOptionPane.showMessageDialog(this, "Select a Minecraft version first.", "Instance Configuration", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        final String versionName = selected.toString();
        InstanceConfig stored = instanceConfigs.get(versionName);
        final InstanceConfig config = stored == null ? createInstanceConfigFromGlobal() : stored.copy();
        final boolean[] hadStoredConfig = new boolean[] { stored != null };

        final JDialog dialog = new JDialog(this, "Configure instance: " + versionName, true);
        dialog.setResizable(false);
        dialog.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                String texturePath = darkMode ? "/3.png" : "/1.png";
                LauncherResources.paintTexture(g, LauncherResources.getImage(texturePath), texturePath, this);
                Image shadow = LauncherResources.getImage("/17.png");
                if (shadow != null) {
                    int shadowHeight = Math.min(getHeight() / 2,
                        ZoomSupport.scale(Math.max(1, shadow.getHeight(null))));
                    if (shadowHeight > 0) {
                        g.drawImage(shadow, 0, 0, getWidth(), shadowHeight,
                            0, shadow.getHeight(null), shadow.getWidth(null), 0, this);
                    }
                }
            }
        };
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(ZoomSupport.scale(410), ZoomSupport.scale(60)));
        JLabel title = new JLabel("Configure instance..", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 20)));
        header.add(title, BorderLayout.CENTER);

        JPanel stonePanel = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                String texturePath = darkMode ? "/2.png" : "/0.png";
                LauncherResources.paintTexture(g, LauncherResources.getStoneImage(darkMode), texturePath, this);
            }
        };
        stonePanel.setOpaque(false);

        final JTextField instanceMinMemField = new StoneField(config.minMem);
        final JTextField instanceMaxMemField = new StoneField(config.maxMem);
        final JCheckBox instanceBetacraftProxy = new JCheckBox("Use Betacraft Proxy", config.useBetacraftProxy);
        final JCheckBox instanceStandalone = new JCheckBox("Standalone Mode", config.standaloneMode);
        final JCheckBox instanceKeepLevelDat = new JCheckBox("Keep level.dat file (RubyDung)", config.keepLevelDat);
        final JTextArea instanceJvmArgs = new JTextArea(config.jvmArgs == null ? "" : config.jvmArgs, 4, 28);
        instanceJvmArgs.setLineWrap(true);
        instanceJvmArgs.setWrapStyleWord(true);
        instanceJvmArgs.setFont(ZoomSupport.scaleFont(new Font("Monospaced", Font.PLAIN, 11)));
        instanceJvmArgs.setForeground(Color.WHITE);
        instanceJvmArgs.setCaretColor(Color.WHITE);
        instanceJvmArgs.setBackground(darkMode ? new Color(38, 38, 38) : new Color(80, 80, 80));
        instanceJvmArgs.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(4), ZoomSupport.scale(5), ZoomSupport.scale(4), ZoomSupport.scale(5)));

        JCheckBox[] instanceChecks = new JCheckBox[] {
            instanceBetacraftProxy, instanceStandalone, instanceKeepLevelDat
        };
        for (int i = 0; i < instanceChecks.length; i++) {
            instanceChecks[i].setForeground(Color.WHITE);
            instanceChecks[i].setOpaque(false);
            instanceChecks[i].setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        final JPanel editableOptions = new JPanel();
        editableOptions.setOpaque(false);
        editableOptions.setLayout(new BoxLayout(editableOptions, BoxLayout.Y_AXIS));
        editableOptions.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(9), ZoomSupport.scale(12), ZoomSupport.scale(8), ZoomSupport.scale(12)));

        JPanel memoryPanel = new JPanel(new GridLayout(2, 2, ZoomSupport.scale(8), ZoomSupport.scale(4)));
        memoryPanel.setOpaque(false);
        JLabel minLabel = new JLabel("Min Memory (MB):");
        JLabel maxLabel = new JLabel("Max Memory (MB):");
        minLabel.setForeground(Color.WHITE);
        maxLabel.setForeground(Color.WHITE);
        memoryPanel.add(minLabel);
        memoryPanel.add(instanceMinMemField);
        memoryPanel.add(maxLabel);
        memoryPanel.add(instanceMaxMemField);
        memoryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        memoryPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, ZoomSupport.scale(58)));
        editableOptions.add(memoryPanel);
        editableOptions.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(7))));

        for (int i = 0; i < instanceChecks.length; i++) {
            editableOptions.add(instanceChecks[i]);
        }

        final JButton javaButton = new JButton("Select Java version");
        final JButton modsButton = new JButton("Mods");
        javaButton.setFocusable(false);
        modsButton.setFocusable(false);
        JPanel instanceToolsRow = new JPanel(new GridLayout(1, 2, ZoomSupport.scale(8), 0));
        instanceToolsRow.setOpaque(false);
        instanceToolsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        instanceToolsRow.add(javaButton);
        instanceToolsRow.add(modsButton);
        editableOptions.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(7))));
        editableOptions.add(instanceToolsRow);

        JLabel argsLabel = new JLabel("JVM Arguments:");
        argsLabel.setForeground(Color.WHITE);
        argsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        editableOptions.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(6))));
        editableOptions.add(argsLabel);

        JScrollPane argsScroll = new JScrollPane(instanceJvmArgs);
        argsScroll.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(360, 92)));
        argsScroll.setMinimumSize(ZoomSupport.scaleDimension(new Dimension(360, 72)));
        argsScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, ZoomSupport.scale(92)));
        argsScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        argsScroll.getViewport().setBackground(darkMode ? new Color(38, 38, 38) : new Color(80, 80, 80));
        editableOptions.add(argsScroll);

        final JCheckBox useSpecific = new JCheckBox(
            "<html><div style='width:" + ZoomSupport.scale(340) + "px'>Use configuration specific to this instance</div></html>", config.enabled);
        useSpecific.setForeground(Color.WHITE);
        useSpecific.setOpaque(false);
        useSpecific.setAlignmentX(Component.LEFT_ALIGNMENT);
        useSpecific.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(3), ZoomSupport.scale(5), 0, 0));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, ZoomSupport.scale(5), 0));
        actionButtons.setOpaque(false);
        actionButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton clearButton = new JButton("Clear saved config");
        JButton saveButton = new JButton("Save");
        actionButtons.add(clearButton);
        actionButtons.add(saveButton);

        final Runnable updateControls = new Runnable() {
            public void run() {
                boolean enabled = useSpecific.isSelected();
                setComponentTreeEnabled(editableOptions, enabled);
            }
        };
        final Runnable readControls = new Runnable() {
            public void run() {
                config.minMem = instanceMinMemField.getText().trim();
                config.maxMem = instanceMaxMemField.getText().trim();
                config.keepLevelDat = instanceKeepLevelDat.isSelected();
                config.standaloneMode = instanceStandalone.isSelected();
                config.useBetacraftProxy = instanceBetacraftProxy.isSelected();
                config.jvmArgs = instanceJvmArgs.getText().replace('\r', ' ').replace('\n', ' ').trim();
            }
        };
        final Runnable persistConfig = new Runnable() {
            public void run() {
                if (useSpecific.isSelected()) {
                    readControls.run();
                    config.enabled = true;
                    instanceConfigs.put(versionName, config);
                } else if (instanceConfigs.containsKey(versionName) || hadStoredConfig[0]) {
                    config.enabled = false;
                    instanceConfigs.put(versionName, config);
                }
                saveOptions();
            }
        };

        useSpecific.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (useSpecific.isSelected()) {
                    if (!instanceConfigs.containsKey(versionName) && !hadStoredConfig[0]) {
                        config.minMem = minMemField.getText();
                        config.maxMem = maxMemField.getText();
                        config.keepLevelDat = keepLevelDat.isSelected();
                        config.standaloneMode = standaloneMode.isSelected();
                        config.useBetacraftProxy = useBetacraftProxy.isSelected();
                        config.javaPath = customJavaPath;
                        config.jvmArgs = customJvmArgs == null ? "" : customJvmArgs;
                    }
                    readControls.run();
                    config.enabled = true;
                    instanceConfigs.put(versionName, config);
                    hadStoredConfig[0] = true;
                    saveOptions();
                } else {
                    readControls.run();
                    config.enabled = false;
                    if (instanceConfigs.containsKey(versionName) || hadStoredConfig[0]) instanceConfigs.put(versionName, config);
                    saveOptions();
                }
                updateControls.run();
            }
        });

        javaButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!useSpecific.isSelected()) return;
                readControls.run();
                config.enabled = true;
                instanceConfigs.put(versionName, config);
                saveOptions();
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle("Select Java executable for " + versionName);
                chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                    config.javaPath = chooser.getSelectedFile().getAbsolutePath();
                    instanceConfigs.put(versionName, config);
                    saveOptions();
                }
            }
        });
        modsButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!useSpecific.isSelected()) return;
                playLauncherButtonSound();
                openSelectedModsDirectory();
            }
        });

        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                persistConfig.run();
                dialog.dispose();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                instanceConfigs.remove(versionName);
                hadStoredConfig[0] = false;
                InstanceConfig defaults = createInstanceConfigFromGlobal();
                config.minMem = defaults.minMem;
                config.maxMem = defaults.maxMem;
                config.keepLevelDat = defaults.keepLevelDat;
                config.standaloneMode = defaults.standaloneMode;
                config.useBetacraftProxy = defaults.useBetacraftProxy;
                config.javaPath = defaults.javaPath;
                config.jvmArgs = defaults.jvmArgs;
                config.enabled = false;
                instanceMinMemField.setText(config.minMem);
                instanceMaxMemField.setText(config.maxMem);
                instanceKeepLevelDat.setSelected(config.keepLevelDat);
                instanceStandalone.setSelected(config.standaloneMode);
                instanceBetacraftProxy.setSelected(config.useBetacraftProxy);
                instanceJvmArgs.setText(config.jvmArgs);
                useSpecific.setSelected(false);
                updateControls.run();
                saveOptions();
            }
        });

        dialog.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                persistConfig.run();
            }
        });

        final JPanel options = new JPanel();
        options.setOpaque(false);
        options.setLayout(new BoxLayout(options, BoxLayout.Y_AXIS));
        options.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        editableOptions.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension editableOptionsSize = editableOptions.getPreferredSize();
        editableOptions.setMaximumSize(new Dimension(Integer.MAX_VALUE, editableOptionsSize.height));
        options.add(editableOptions);
        options.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(4))));
        Dimension useSpecificSize = useSpecific.getPreferredSize();
        useSpecific.setMaximumSize(new Dimension(Integer.MAX_VALUE, useSpecificSize.height));
        options.add(useSpecific);
        options.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(2))));
        Dimension actionButtonsSize = actionButtons.getPreferredSize();
        actionButtons.setMaximumSize(new Dimension(Integer.MAX_VALUE, actionButtonsSize.height));
        options.add(actionButtons);
        stonePanel.add(options, BorderLayout.CENTER);
        dialog.add(header, BorderLayout.NORTH);
        dialog.add(stonePanel, BorderLayout.CENTER);
        updateControls.run();
        dialog.pack();
        dialog.setSize(ZoomSupport.scale(410), dialog.getHeight());
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private InstanceConfig createInstanceConfigFromGlobal() {
        InstanceConfig config = new InstanceConfig();
        config.minMem = minMemField.getText();
        config.maxMem = maxMemField.getText();
        config.keepLevelDat = keepLevelDat.isSelected();
        config.standaloneMode = standaloneMode.isSelected();
        config.useBetacraftProxy = useBetacraftProxy.isSelected();
        config.javaPath = customJavaPath;
        config.jvmArgs = customJvmArgs == null ? "" : customJvmArgs;
        return config;
    }

    private void setComponentTreeEnabled(Component component, boolean enabled) {
        component.setEnabled(enabled);
        if (component instanceof Container) {
            Component[] children = ((Container)component).getComponents();
            for (int i = 0; i < children.length; i++) setComponentTreeEnabled(children[i], enabled);
        }
    }

    private String encodeInstanceVersion(String version) {
        try { return URLEncoder.encode(version, "UTF-8"); }
        catch (Exception e) { return version.replace(' ', '_'); }
    }

    private void loadInstanceOptionLine(String line) {
        int equals = line.indexOf('=');
        if (equals < 0) return;
        String key = line.substring(0, equals);
        String value = line.substring(equals + 1);
        String[] properties = new String[] {
            "enabled", "minMem", "maxMem", "keepLevelDat",
            "standaloneMode", "useBetacraftProxy", "javaPath", "jvmArgs"
        };
        for (int i = 0; i < properties.length; i++) {
            String suffix = "." + properties[i];
            if (key.startsWith("instance.") && key.endsWith(suffix)) {
                String encodedVersion = key.substring("instance.".length(), key.length() - suffix.length());
                try {
                    String version = URLDecoder.decode(encodedVersion, "UTF-8");
                    InstanceConfig config = instanceConfigs.get(version);
                    if (config == null) config = new InstanceConfig();
                    if ("enabled".equals(properties[i])) config.enabled = Boolean.valueOf(value).booleanValue();
                    else if ("minMem".equals(properties[i])) config.minMem = value;
                    else if ("maxMem".equals(properties[i])) config.maxMem = value;
                    else if ("keepLevelDat".equals(properties[i])) config.keepLevelDat = Boolean.valueOf(value).booleanValue();
                    else if ("standaloneMode".equals(properties[i])) config.standaloneMode = Boolean.valueOf(value).booleanValue();
                    else if ("useBetacraftProxy".equals(properties[i])) config.useBetacraftProxy = Boolean.valueOf(value).booleanValue();
                    else if ("javaPath".equals(properties[i])) config.javaPath = value.length() == 0 ? null : value;
                    else if ("jvmArgs".equals(properties[i])) config.jvmArgs = value;
                    instanceConfigs.put(version, config);
                } catch (Exception ignored) {}
                return;
            }
        }
    }

    private InstanceConfig getEnabledInstanceConfig(File jarFile) {
        if (jarFile == null) return null;
        String version = jarFile.getName();
        InstanceConfig config = instanceConfigs.get(version);
        if (config == null && version.toLowerCase(Locale.ENGLISH).endsWith(".jar")) {
            config = instanceConfigs.get(version.substring(0, version.length() - 4));
        }
        return config != null && config.enabled ? config : null;
    }

    private String getBestJavaExecutableForInstance(InstanceConfig config) {
        if (config != null && config.javaPath != null && config.javaPath.trim().length() > 0) return config.javaPath;
        return getBestJavaExecutable();
    }

private void openExtendedConfig() {
    final JDialog dialog = new JDialog(this, "Extended Configuration", true);
    dialog.setSize(ZoomSupport.scaleDimension(new Dimension(330, 110)));
    dialog.setResizable(false);
    JPanel panel = new JPanel() {
        Image stone = LauncherResources.getStoneImage(darkMode);
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            String stonePath = darkMode ? "/2.png" : "/0.png";
            LauncherResources.paintTexture(g, stone, stonePath, this);
        }
    };
    panel.setLayout(new GridLayout(3, 1, 0, 0));
    panel.setOpaque(false);
    JCheckBox[] checks = new JCheckBox[] { keepLevelDat, showDownloadableVersions, showPreReleases };
    for (int i = 0; i < checks.length; i++) {
        checks[i].setForeground(Color.WHITE);
        checks[i].setOpaque(false);
        panel.add(checks[i]);
    }
    dialog.setContentPane(panel);
    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
}

private void openJarDirectly() {

    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
        public boolean accept(File f) {
            if (f.isDirectory()) return true;
            return f.getName().toLowerCase().endsWith(".jar");
        }
        public String getDescription() {
            return "JAR Files (*.jar)";
        }
    });

    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        File jarFile = chooser.getSelectedFile();
        String path = jarFile.getAbsolutePath();
        addRecentJar(path);
        launchJarDirect(path);
    }
}

private void addRecentJar(String path) {
    recentJars.remove(path);
    recentJars.add(0, path);
    while (recentJars.size() > MAX_RECENT) {
        recentJars.remove(recentJars.size() - 1);
    }
    saveOptions();
}

private void openRecentWindow() {

    final JDialog dialog = new JDialog(this, "Recent JARs", true);
    dialog.setSize(ZoomSupport.scaleDimension(new Dimension(350, 150)));
    dialog.setResizable(false);
    dialog.setLocationRelativeTo(this);

    JPanel panel = new JPanel() {
        Image lightDirt = LauncherResources.getImage("/1.png");
        Image darkDirt = LauncherResources.getImage("/3.png");

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Image dirt = darkMode && darkDirt != null ? darkDirt : lightDirt;
            int tileSize = ZoomSupport.scale(64);
            if (dirt != null) {
                for (int x = 0; x < getWidth(); x += tileSize) {
                    for (int y = 0; y < getHeight(); y += tileSize) {
                        g.drawImage(dirt, x, y, tileSize, tileSize, this);
                    }
                }
            }
        }
    };

    panel.setOpaque(false);

    DefaultListModel model = new DefaultListModel();
    for (String s : recentJars)
        model.addElement(s);

    final JList list = new JList(model) {
        Image lightStone = LauncherResources.getImage("/0.png");
        Image darkStone = LauncherResources.getImage("/2.png");

        protected void paintComponent(Graphics g) {
            Image stone = DarkMode.isEnabled() && darkStone != null ? darkStone : lightStone;
            if (stone != null) {
                int tileSize = ZoomSupport.scale(64);
                for (int x = 0; x < getWidth(); x += tileSize) {
                    for (int y = 0; y < getHeight(); y += tileSize) {
                        g.drawImage(stone, x, y, tileSize, tileSize, this);
                    }
                }
            }
            super.paintComponent(g);
        }
    };
    list.setOpaque(false);

    list.setCellRenderer(new ListCellRenderer() {
        public Component getListCellRendererComponent(
                JList list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {

            OutlineLabel label = new OutlineLabel(
                    value.toString(),
                    Color.LIGHT_GRAY,
                    Color.BLACK
            );

            label.setFont(list.getFont());
            label.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(2), ZoomSupport.scale(4), ZoomSupport.scale(2), ZoomSupport.scale(4)));

            if (isSelected) {
                label.setBackground(new Color(80,80,80,120));
                label.setOpaque(true);
            } else {
                label.setOpaque(false);
            }
            return label;
        }
    });

    list.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            if (e.getClickCount() == 1) {
                String path = list.getSelectedValue().toString();
                File f = new File(path);

                if (!f.exists()) {
                    String name = f.getName();
                    folderWarningLabel.setText(
                        "File not found; " + name + " has been deleted or moved."
                    );
                    folderWarningLabel.setVisible(true);
                    folderWarningLabel.getParent().validate();
                    folderWarningLabel.getParent().repaint();

                    if (folderWarningTimer != null && folderWarningTimer.isRunning())
                        folderWarningTimer.stop();

                    folderWarningTimer = new Timer(5000,new ActionListener(){
                        public void actionPerformed(ActionEvent e){
                            folderWarningLabel.setText("");
                            folderWarningLabel.setVisible(false);
                            folderWarningLabel.getParent().validate();
                            folderWarningLabel.getParent().repaint();
                        }
                    });

                    folderWarningTimer.setRepeats(false);
                    folderWarningTimer.start();

                    recentJars.remove(path);
                    saveOptions();
                    return;
                }

                dialog.dispose();
                launchJarDirect(path);
            }
        }
    });

    dialog.setContentPane(panel);
    JScrollPane scroll = new JScrollPane(list);
    scroll.setOpaque(false);
    scroll.getViewport().setOpaque(false);
    scroll.setBorder(null);
    dialog.add(scroll);
    dialog.setVisible(true);
}

private void launchJarDirect(String jarPath) {
    launchInternalInBackground(jarPath);
}

private void launchInternalInBackground(final String jarPath) {
    if (terminalMode) {
        launchInternal(jarPath);
        return;
    }

    Thread launchThread = new Thread(new Runnable() {
        public void run() {
            synchronized (LAUNCH_PREPARATION_LOCK) {
                launchInternal(jarPath);
            }
        }
    }, "9xCraft PowerPC Launch Preparation");
    launchThread.setDaemon(true);
    launchThread.setPriority(Thread.NORM_PRIORITY);
    launchThread.start();
}

private void openJavaSettings() {

    final JDialog dialog = new JDialog(this, "Java Settings", true);
    dialog.setSize(ZoomSupport.scaleDimension(new Dimension(500, 300)));
    dialog.setResizable(false);
    dialog.setLayout(new BorderLayout());

    final DefaultListModel model = new DefaultListModel();
    final JList javaList = new JList(model);
    detectJavaInstallations(model);

    if (customJavaPath != null && customJavaPath.length() > 0) {
        if (!model.contains(customJavaPath))
            model.addElement(customJavaPath);
    }

    final JTextField pathField = new JTextField();
    if (customJavaPath != null)
        pathField.setText(customJavaPath);

    JButton browse = new JButton("Browse");
    browse.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File f = chooser.getSelectedFile();
                if (f.getName().toLowerCase().contains("java")) {
                    pathField.setText(f.getAbsolutePath());
                    if (!model.contains(f.getAbsolutePath()))
                        model.addElement(f.getAbsolutePath());
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Selected file is not a valid java executable.");
                }
            }
        }
    });

    JPanel top = new JPanel(new BorderLayout());
    top.add(pathField, BorderLayout.CENTER);
    top.add(browse, BorderLayout.EAST);

    JButton useSelected = new JButton("Use Selected");
    JButton systemDefault = new JButton("Use System Default");

    useSelected.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            if (!javaList.isSelectionEmpty()) {
                customJavaPath = javaList.getSelectedValue().toString();
                saveJavaConfig();
                dialog.dispose();
            }
        }
    });

    systemDefault.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            customJavaPath = null;
            saveJavaConfig();
            dialog.dispose();
        }
    });

    JPanel buttons = new JPanel();
    buttons.add(useSelected);
    buttons.add(systemDefault);

    dialog.add(top, BorderLayout.NORTH);
    dialog.add(new JScrollPane(javaList), BorderLayout.CENTER);
    dialog.add(buttons, BorderLayout.SOUTH);

    dialog.setLocationRelativeTo(this);
    dialog.setVisible(true);
}

public class JvmArgsWindow extends JFrame {

    private JTextArea textArea;

    public JvmArgsWindow() {
        setTitle("JVM Arguments");
        setSize(ZoomSupport.scaleDimension(new Dimension(340, 230)));
        setResizable(false);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        textArea = new JTextArea(NineXCraftLauncher.customJvmArgs);
        textArea.setLineWrap(true);

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(300, 150)));
        add(scroll, BorderLayout.CENTER);

        JButton apply = new JButton("Apply");
        apply.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                NineXCraftLauncher.customJvmArgs = textArea.getText().trim();
                saveOptions();
                dispose();
            }
        });

        JPanel bottom = new JPanel();
        bottom.add(apply);
        add(bottom, BorderLayout.SOUTH);

        setVisible(true);
    }
}

private static boolean isSameJvmCategory(String a, String b) {
    if (a.startsWith("-Xms") && b.startsWith("-Xms")) return true;
    if (a.startsWith("-Xmx") && b.startsWith("-Xmx")) return true;

    if (a.startsWith("-D") && b.startsWith("-D")) {
        int idxA = a.indexOf('=');
        int idxB = b.indexOf('=');
        if (idxA > 2 && idxB > 2) {
            String keyA = a.substring(0, idxA);
            String keyB = b.substring(0, idxB);
            return keyA.equals(keyB);
        }
    }

    if (a.startsWith("-XX:") && b.startsWith("-XX:")) {
        return a.equals(b);
    }

    return false;
}

private void detectJavaInstallations(DefaultListModel model) {
    if (customJavaPath != null && customJavaPath.length() > 0 && !model.contains(customJavaPath)) {
        model.addElement(customJavaPath);
    }

    detectMacJavaInstallations(new File("/Library/Java/JavaVirtualMachines"), model);
    detectMacJavaInstallations(new File("/System/Library/Java/JavaVirtualMachines"), model);

    File frameworkVersions = new File("/System/Library/Frameworks/JavaVM.framework/Versions");
    File[] versions = frameworkVersions.listFiles();
    if (versions != null) {
        for (int i = 0; i < versions.length; i++) {
            File javaExec = new File(versions[i], "Home/bin/java");
            if (javaExec.isFile() && !model.contains(javaExec.getAbsolutePath())) {
                model.addElement(javaExec.getAbsolutePath());
            }
        }
    }
}

private void detectMacJavaInstallations(File base, DefaultListModel model) {
    if (!base.exists()) return;
    File[] directories = base.listFiles();
    if (directories == null) return;

    for (int i = 0; i < directories.length; i++) {
        File directory = directories[i];
        if (!directory.isDirectory()) continue;

        File javaExec = new File(directory, "Contents/Home/bin/java");
        if (javaExec.isFile() && !model.contains(javaExec.getAbsolutePath())) {
            model.addElement(javaExec.getAbsolutePath());
        }
    }
}

    private void openReadme() {
        try {
            File readme = new File(getLauncherDirectory(), "README.txt");
            if (readme.exists()) {
                Runtime.getRuntime().exec(new String[] { "open", readme.getAbsolutePath() });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveJavaConfig() {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(javaConfigFile));
            if (customJavaPath != null)
                pw.println(customJavaPath);
            pw.close();
        } catch (Exception e){}
    }

    private void loadJavaConfig() {
        if (!javaConfigFile.exists()) return;
        try {
            BufferedReader br = new BufferedReader(new FileReader(javaConfigFile));
            customJavaPath = br.readLine();
            br.close();
        } catch (Exception e){}
    }

    private String[] loadVersions() {
        return buildVersionList();
    }

    private String[] buildVersionList() {
        Map<String, String> localNamesByKey = scanInstalledVersionNames();
        Set<String> localNames = new HashSet<String>(localNamesByKey.keySet());

        ArrayList<String> ordered = new ArrayList<String>();
        Set<String> added = new HashSet<String>();
        for (DownloadableVersion entry : downloadableVersions.values()) {
            if (!showPreReleases.isSelected() && entry.preRelease) continue;
            boolean installed = localNames.contains(entry.name.toLowerCase(Locale.ENGLISH));
            if (showDownloadableVersions.isSelected() || installed) {
                ordered.add(entry.name);
                added.add(entry.name.toLowerCase(Locale.ENGLISH));
            }
        }

        ArrayList<String> extraLocal = new ArrayList<String>();
        for (String name : localNamesByKey.values()) {
            if (added.contains(name.toLowerCase(Locale.ENGLISH))) continue;
            DownloadableVersion known = downloadableVersions.get(name);
            boolean preRelease = known == null ? isLikelyPreReleaseName(name) : known.preRelease;
            if (!showPreReleases.isSelected() && preRelease) continue;
            extraLocal.add(name);
        }
        Collections.sort(extraLocal, new Comparator<String>() {
            public int compare(String first, String second) {
                int firstGroup = getVersionGroupOrder(first);
                int secondGroup = getVersionGroupOrder(second);
                if (firstGroup != secondGroup) return firstGroup - secondGroup;
                return first.compareToIgnoreCase(second);
            }
        });
        ordered.addAll(extraLocal);

        if (ordered.size() == 0) return new String[] { "No Versions Found" };
        String[] result = new String[ordered.size()];
        ordered.toArray(result);
        return result;
    }

    private Map<String, String> scanInstalledVersionNames() {
        File versionsDirectory = new File(getLauncherDirectory(), "Versions");
        LinkedHashMap<String, String> namesByKey = new LinkedHashMap<String, String>();
        String[] entryNames = versionsDirectory.list();
        if (entryNames == null) {
            installedVersionNames = new HashSet<String>();
            return namesByKey;
        }

        for (int i = 0; i < entryNames.length; i++) {
            String fileName = entryNames[i];
            if (fileName == null || !fileName.toLowerCase(Locale.ENGLISH).endsWith(".jar")) continue;
            String baseName = fileName.substring(0, fileName.length() - 4);
            if (baseName.length() == 0) continue;

            File candidate = new File(versionsDirectory, fileName);
            JarFile jarFile = null;
            try {
                jarFile = new JarFile(candidate);
                
                jarFile.size();
                namesByKey.put(baseName.toLowerCase(Locale.ENGLISH), baseName);
            } catch (Exception ignored) {
                
            } finally {
                if (jarFile != null) {
                    try { jarFile.close(); } catch (Exception ignored) {}
                }
            }
        }

        installedVersionNames = new HashSet<String>(namesByKey.keySet());
        return namesByKey;
    }

    private void refreshInstalledVersionCache() {
        scanInstalledVersionNames();
    }

    private boolean isVersionInstalledCached(String versionName) {
        if (versionName == null) return false;
        String normalized = versionName.trim();
        if (normalized.toLowerCase(Locale.ENGLISH).endsWith(".jar")) {
            normalized = normalized.substring(0, normalized.length() - 4);
        }
        if (normalized.length() == 0) return false;
        return installedVersionNames.contains(normalized.toLowerCase(Locale.ENGLISH));
    }

    private int getVersionGroupOrder(String name) {
        String lower = name == null ? "" : name.toLowerCase(Locale.ENGLISH);
        if (lower.startsWith("pre_classic") || lower.startsWith("pre-classic") || lower.startsWith("rubydung")) return 0;
        if (lower.startsWith("4k")) return 1;
        if (lower.startsWith("classic")) return 2;
        if (lower.startsWith("indev")) return 3;
        if (lower.startsWith("infdev")) return 4;
        if (lower.startsWith("alpha")) return 5;
        if (lower.startsWith("beta")) return 6;
        if (lower.startsWith("april fools")) return 7;
        if (lower.startsWith("release")) return 8;
        return 9;
    }

    private boolean isLikelyPreReleaseName(String name) {
        String lower = name == null ? "" : name.toLowerCase(Locale.ENGLISH);
        return lower.indexOf("_pre") >= 0 || lower.indexOf(" pre") >= 0 ||
            lower.indexOf("-pre") >= 0 || lower.indexOf("-rc") >= 0 ||
            lower.indexOf("_rc") >= 0 || lower.indexOf(" rc") >= 0 ||
            lower.indexOf("preview") >= 0 || lower.indexOf("_tb") >= 0 ||
            lower.endsWith("tb3");
    }

    private void finishVersionCatalogPopup() {
        versionCatalogPopupVisible = false;
        if (versionCatalogRefreshPending) {
            versionCatalogRefreshPending = false;
            refreshVersionBoxList(null);
        }
    }

    private void refreshVersionBoxList(String preferredSelection) {
        if (versionBox == null) return;
        String selected = preferredSelection;
        if (selected == null) selected = committedSelectedVersion;
        String[] names = buildVersionList();
        updatingVersionBox = true;
        try {
            versionBox.setModel(new DefaultComboBoxModel(names));
            if (selected != null && containsVersionName(names, selected)) {
                versionBox.setSelectedItem(selected);
            } else if (selected != null && isVersionInstalledCached(selected)) {
                versionBox.getModel().setSelectedItem(selected);
            } else {
                versionBox.setSelectedIndex(-1);
            }
        } finally {
            updatingVersionBox = false;
        }
        committedSelectedVersion = versionBox.getSelectedItem() == null
            ? null : versionBox.getSelectedItem().toString();
        versionBox.revalidate();
        versionBox.repaint();
    }

    private boolean containsVersionName(String[] names, String selected) {
        if (names == null || selected == null) return false;
        for (int i = 0; i < names.length; i++) if (selected.equals(names[i])) return true;
        return false;
    }

    private static boolean addDownloadableVersionCatalogLine(String rawLine,
            Map<String, DownloadableVersion> destination) {
        if (rawLine == null || destination == null) return false;
        String line = rawLine;
        if (line.length() > 0 && line.charAt(0) == '\uFEFF') {
            line = line.substring(1);
        }
        if (line.length() == 0 || line.charAt(0) == '#') return false;

        int firstTab = line.indexOf('\t');
        if (firstTab <= 0) return false;
        int secondTab = line.indexOf('\t', firstTab + 1);
        if (secondTab <= firstTab + 1) return false;
        int thirdTab = line.indexOf('\t', secondTab + 1);
        if (thirdTab <= secondTab + 1) return false;
        int fourthTab = line.indexOf('\t', thirdTab + 1);

        String id = line.substring(0, firstTab).trim();
        String name = line.substring(firstTab + 1, secondTab).trim();
        String era = line.substring(secondTab + 1, thirdTab).trim();
        String preValue = (fourthTab < 0
            ? line.substring(thirdTab + 1)
            : line.substring(thirdTab + 1, fourthTab)).trim();

        if (id.length() == 0 || name.length() == 0 || era.length() == 0) return false;
        boolean preRelease = "1".equals(preValue) || "true".equalsIgnoreCase(preValue)
            || "yes".equalsIgnoreCase(preValue);
        destination.put(name, new DownloadableVersion(id, name, era, preRelease));
        return true;
    }

    private void loadDownloadableVersionCatalog() {
        synchronized (this) {
            if (versionCatalogLoaded || versionCatalogLoading) return;
            versionCatalogLoading = true;
        }
        Thread worker = new Thread(new Runnable() {
            public void run() {
                final LinkedHashMap<String, DownloadableVersion> loaded = new LinkedHashMap<String, DownloadableVersion>();
                String failure = null;
                HttpURLConnection connection = null;
                BufferedReader reader = null;
                int totalLines = 0;
                int ignoredLines = 0;
                String firstUnexpectedLine = null;
                String contentType = "unknown";
                String contentEncoding = "identity";
                try {
                    
                    
                    
                    
                    URL catalogUrl = new URL(VERSION_RELAY_URL + "?id=catalog");
                    connection = (HttpURLConnection)catalogUrl.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(20000);
                    connection.setReadTimeout(35000);
                    connection.setUseCaches(false);
                    connection.setInstanceFollowRedirects(true);
                    
                    
                    
                    
                    
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 9xCraftLauncher");
                    connection.setRequestProperty("Accept", "text/plain,*/*");
                    connection.setRequestProperty("Accept-Encoding", "identity");

                    int status = connection.getResponseCode();
                    contentType = connection.getContentType();
                    if (contentType == null) contentType = "unknown";
                    String reportedEncoding = connection.getContentEncoding();
                    if (reportedEncoding != null && reportedEncoding.trim().length() > 0) {
                        contentEncoding = reportedEncoding.trim();
                    }
                    if (status != HttpURLConnection.HTTP_OK) {
                        String relayMode = connection.getHeaderField("X-9xCraft-Relay-Mode");
                        String message = "Version relay returned HTTP " + status
                            + " (Content-Type: " + contentType + ").";
                        if (contentType.toLowerCase(Locale.ENGLISH).indexOf("text/html") >= 0
                                && (relayMode == null || !"catalog".equalsIgnoreCase(relayMode))) {
                            message += " The response is an HTML error page, not the Worker's catalog.";
                        }
                        String finalUrl = connection.getURL() == null ? null : connection.getURL().toExternalForm();
                        String serverHeader = connection.getHeaderField("Server");
                        String rayHeader = connection.getHeaderField("CF-Ray");
                        String locationHeader = connection.getHeaderField("Location");
                        
                        
                        if (finalUrl != null) message += "\nFinal URL: " + finalUrl;
                        if (serverHeader != null) message += "\nServer: " + serverHeader;
                        if (rayHeader != null) message += "\nCF-Ray: " + rayHeader;
                        if (locationHeader != null) message += "\nLocation: " + locationHeader;
                        if (relayMode == null) message += "\nNo 9xCraft Worker response marker was received.";
                        throw new IOException(message);
                    }
                    if (contentType.toLowerCase(Locale.ENGLISH).indexOf("text/html") >= 0) {
                        throw new IOException("The version relay returned an HTML page instead of "
                            + "the plain-text catalog. The request did not reach the catalog handler.");
                    }

                    InputStream responseStream = connection.getInputStream();
                    if ("gzip".equalsIgnoreCase(contentEncoding)) {
                        responseStream = new GZIPInputStream(responseStream);
                    } else if (!"identity".equalsIgnoreCase(contentEncoding)) {
                        throw new IOException("The version relay used unsupported content encoding '"
                            + contentEncoding + "'.");
                    }
                    reader = new BufferedReader(new InputStreamReader(responseStream, "UTF-8"));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        totalLines++;
                        if (addDownloadableVersionCatalogLine(line, loaded)) continue;
                        String trimmed = line.trim();
                        if (trimmed.length() > 0 && trimmed.charAt(0) != '#') {
                            ignoredLines++;
                            if (firstUnexpectedLine == null) {
                                firstUnexpectedLine = trimmed;
                                if (firstUnexpectedLine.length() > 120) {
                                    firstUnexpectedLine = firstUnexpectedLine.substring(0, 120);
                                }
                            }
                        }
                    }
                    if (loaded.size() == 0) {
                        String sample = firstUnexpectedLine == null ? "none" : firstUnexpectedLine;
                        throw new IOException("The version relay returned no usable catalog entries"
                            + " (Content-Type: " + contentType
                            + ", Content-Encoding: " + contentEncoding
                            + ", lines: " + totalLines
                            + ", ignored rows: " + ignoredLines
                            + ", first data line: '" + sample + "').");
                    }
                } catch (Exception ex) {
                    failure = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                } finally {
                    if (reader != null) try { reader.close(); } catch (Exception ignored) {}
                    if (connection != null) connection.disconnect();
                }
                final String error = failure;
                final int parsedCount = loaded.size();
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        synchronized (NineXCraftLauncher.this) {
                            versionCatalogLoading = false;
                            if (error == null) {
                                downloadableVersions = loaded;
                                versionCatalogLoaded = true;
                                versionCatalogFailurePromptShown = false;
                            } else {
                            }
                        }
                        if (error == null) {
                            versionBox.setToolTipText("Online catalog loaded: " + parsedCount + " versions");
                            if (versionCatalogPopupVisible) {
                                
                                
                                
                                versionCatalogRefreshPending = true;
                            } else {
                                refreshVersionBoxList(null);
                            }
                        } else {
                            versionBox.setToolTipText("Online versions unavailable: " + error
                                + " (close and reopen the menu to retry)");
                            System.err.println("9xCraft: downloadable version catalog unavailable: " + error);
                            
                            
                            
                            if (!versionCatalogFailurePromptShown && !versionCatalogPopupVisible) {
                                versionCatalogFailurePromptShown = true;
                                JOptionPane.showMessageDialog(NineXCraftLauncher.this,
                                    "9xCraft could not load the online version catalog.\n\n"
                                        + error + "\n\nYour installed versions are still available. "
                                        + "Open the version menu again to retry.",
                                    "Online Versions Unavailable",
                                    JOptionPane.WARNING_MESSAGE);
                            }
                        }
                    }
                });
            }
        }, "9xCraft Version Catalog");
        worker.setDaemon(true);
        worker.start();
    }

    private void requestVersionDownload(final String versionName, final DownloadableVersion remote) {
        if (versionDownloadPending) {
            restoreCommittedVersionSelection();
            return;
        }
        versionDownloadPending = true;
        restoreCommittedVersionSelection();
        Thread worker = new Thread(new Runnable() {
            public void run() {
                long fileSize = -1L;
                HttpURLConnection connection = null;
                try {
                    URL url = new URL(VERSION_RELAY_URL + "?id=" + remote.id);
                    connection = (HttpURLConnection)url.openConnection();
                    connection.setRequestMethod("HEAD");
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(25000);
                    connection.setUseCaches(false);
                    connection.setInstanceFollowRedirects(true);
                    
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 9xCraftLauncher");
                    int status = connection.getResponseCode();
                    if (status == HttpURLConnection.HTTP_OK) fileSize = (long)connection.getContentLength();
                } catch (Exception ignored) {
                    fileSize = -1L;
                } finally {
                    if (connection != null) connection.disconnect();
                }
                final long announcedSize = fileSize;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        String sizeText = announcedSize > 0L ? formatVersionSize(announcedSize) : "unknown size";
                        int choice = JOptionPane.showConfirmDialog(
                            NineXCraftLauncher.this,
                            "Download " + versionName + "?\n\nFile size: " + sizeText,
                            "Download Minecraft Version",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE);
                        if (choice == JOptionPane.YES_OPTION) {
                            showVersionDownloadProgress(versionName, remote, announcedSize);
                        } else {
                            versionDownloadPending = false;
                        }
                    }
                });
            }
        }, "9xCraft Version Size Check");
        worker.setDaemon(true);
        worker.start();
    }

    private void restoreCommittedVersionSelection() {
        updatingVersionBox = true;
        try {
            if (committedSelectedVersion == null) versionBox.setSelectedIndex(-1);
            else versionBox.getModel().setSelectedItem(committedSelectedVersion);
        } finally {
            updatingVersionBox = false;
        }
    }

    private void showVersionDownloadProgress(final String versionName,
            final DownloadableVersion remote, final long announcedSize) {
        final JDialog progressDialog = new JDialog(this, "Downloading " + versionName, true);
        final JLabel statusLabel = new JLabel("Starting download...");
        final JProgressBar progressBar = new JProgressBar(0, 1000);
        progressBar.setStringPainted(true);
        progressBar.setString(" ");
        if (announcedSize <= 0L) progressBar.setIndeterminate(true);
        JPanel content = new JPanel(new BorderLayout(0, ZoomSupport.scale(8)));
        content.setBorder(BorderFactory.createEmptyBorder(
            ZoomSupport.scale(12), ZoomSupport.scale(12),
            ZoomSupport.scale(12), ZoomSupport.scale(12)));
        content.add(statusLabel, BorderLayout.NORTH);
        content.add(progressBar, BorderLayout.CENTER);
        progressDialog.setContentPane(content);
        progressDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        progressDialog.setResizable(false);
        progressDialog.setSize(ZoomSupport.scaleDimension(new Dimension(380, 112)));
        progressDialog.setLocationRelativeTo(this);

        Thread worker = new Thread(new Runnable() {
            public void run() {
                File versionsDirectory = new File(getLauncherDirectory(), "Versions");
                File target = new File(versionsDirectory, versionName + ".jar");
                File temporary = new File(versionsDirectory, versionName + ".jar.download");
                HttpURLConnection connection = null;
                InputStream input = null;
                OutputStream output = null;
                long downloaded = 0L;
                String failure = null;
                try {
                    if (!versionsDirectory.exists() && !versionsDirectory.mkdirs()) {
                        throw new IOException("Could not create the Versions folder.");
                    }
                    refreshInstalledVersionCache();
                    if (isVersionInstalledCached(versionName)) {
                        throw new IOException("This version is already downloaded.");
                    }
                    if (temporary.exists() && !temporary.delete()) {
                        throw new IOException("Could not remove an unfinished previous download.");
                    }
                    URL url = new URL(VERSION_RELAY_URL + "?id=" + remote.id);
                    connection = (HttpURLConnection)url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(20000);
                    connection.setReadTimeout(60000);
                    connection.setUseCaches(false);
                    connection.setInstanceFollowRedirects(true);
                    
                    
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 9xCraftLauncher");
                    connection.setRequestProperty("Accept", "application/java-archive, application/octet-stream");
                    connection.setRequestProperty("Accept-Encoding", "identity");
                    int responseCode = connection.getResponseCode();
                    if (responseCode != HttpURLConnection.HTTP_OK) {
                        throw new IOException("The version relay returned HTTP " + responseCode + ".");
                    }
                    long expectedBytes = (long)connection.getContentLength();
                    if (expectedBytes <= 0L) expectedBytes = announcedSize;
                    if (expectedBytes > 256L * 1024L * 1024L) {
                        throw new IOException("The archive is larger than the launcher's 256 MB download limit.");
                    }
                    input = new BufferedInputStream(connection.getInputStream());
                    output = new BufferedOutputStream(new FileOutputStream(temporary));
                    byte[] buffer = new byte[8192];
                    int count;
                    long lastPublished = 0L;
                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                        downloaded += count;
                        if (downloaded > 256L * 1024L * 1024L) {
                            throw new IOException("The archive exceeded the launcher's 256 MB download limit.");
                        }
                        if (downloaded - lastPublished >= 131072L || (expectedBytes > 0L && downloaded == expectedBytes)) {
                            final long currentBytes = downloaded;
                            final long totalBytes = expectedBytes;
                            SwingUtilities.invokeLater(new Runnable() {
                                public void run() {
                                    if (totalBytes > 0L) {
                                        progressBar.setIndeterminate(false);
                                        progressBar.setValue((int)Math.min(1000L, (currentBytes * 1000L) / totalBytes));
                                        progressBar.setString((int)Math.min(100L, (currentBytes * 100L) / totalBytes) + "%");
                                        statusLabel.setText(formatVersionSize(currentBytes) + " / " + formatVersionSize(totalBytes));
                                    } else {
                                        progressBar.setIndeterminate(true);
                                        statusLabel.setText("Downloaded " + formatVersionSize(currentBytes));
                                    }
                                }
                            });
                            lastPublished = downloaded;
                        }
                    }
                    output.flush();
                    output.close();
                    output = null;
                    input.close();
                    input = null;
                    if (expectedBytes > 0L && downloaded != expectedBytes) {
                        throw new IOException("The download was incomplete (received " + downloaded + " of " + expectedBytes + " bytes).");
                    }
                    JarFile validation = new JarFile(temporary);
                    validation.close();
                    if (target.exists() && !target.delete()) throw new IOException("Could not replace the existing version file.");
                    if (!temporary.renameTo(target)) throw new IOException("Could not move the downloaded JAR into the Versions folder.");
                } catch (Exception ex) {
                    failure = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                } finally {
                    if (input != null) try { input.close(); } catch (Exception ignored) {}
                    if (output != null) try { output.close(); } catch (Exception ignored) {}
                    if (connection != null) connection.disconnect();
                    if (failure != null && temporary.exists()) temporary.delete();
                }
                final String error = failure;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        progressDialog.dispose();
                        versionDownloadPending = false;
                        if (error == null) {
                            refreshVersionBoxList(versionName);
                            committedSelectedVersion = versionName;
                        } else {
                            JOptionPane.showMessageDialog(
                                NineXCraftLauncher.this,
                                "Could not download " + versionName + ":\n\n" + error,
                                "Version Download Failed",
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });
            }
        }, "9xCraft Version Download");
        worker.setDaemon(true);
        worker.start();
        progressDialog.setVisible(true);
    }

    private String formatVersionSize(long bytes) {
        double megabytes = bytes / (1024.0 * 1024.0);
        return String.format(Locale.US, "%.2f MB", Double.valueOf(megabytes));
    }

private void sortVector(Vector v) {
    java.util.Collections.sort(v);
}

private String extractKey(String arg) {
    int equalsIndex = arg.indexOf("=");
    if (equalsIndex != -1) {
        return arg.substring(0, equalsIndex);
    }
    if (arg.startsWith("-Xmx"))
        return "-Xmx";
    if (arg.startsWith("-Xms"))
        return "-Xms";
    return arg;
}


private int getLocalResourceProxyPort(String versionName) {
    String name = versionName.toLowerCase();

    if (name.startsWith("classic") || name.startsWith("pre_classic") || name.startsWith("pre-classic"))
        return 11701;
    if (name.startsWith("indev") || name.startsWith("infdev"))
        return 11702;
    if (name.contains("pcgamer") || name.contains("b1.3-demo"))
        return 11704;
    if (name.startsWith("alpha 1.0.8"))
        return 11703;
    if (name.contains("beta 1.9 pre") || name.contains("b1.9-pre"))
        return 11706;
    if (name.startsWith("release "))
        return 11707;
    if (name.startsWith("alpha 1.2") || name.startsWith("alpha 1.3") ||
        name.startsWith("alpha 1.4") || name.startsWith("alpha 1.5") ||
        name.startsWith("alpha 1.6") || name.startsWith("alpha 1.7"))
        return 11705;
    if (name.startsWith("alpha "))
        return 11702;
    if (name.startsWith("beta") || name.startsWith("babric-b1."))
        return 11705;
    return 0;
}

private void reportLaunchFailure(String jarPath, Throwable failure) {
    String detail = failure.getClass().getName();
    if (failure.getMessage() != null && failure.getMessage().length() > 0) detail += ": " + failure.getMessage();
    try {
        PrintWriter writer = new PrintWriter(new FileWriter("launch-error.txt"));
        writer.println("9xCraft Launcher failed to launch:");
        writer.println("JAR: " + new File(jarPath).getAbsolutePath());
        writer.println("Error: " + detail);
        writer.println();
        failure.printStackTrace(writer);
        writer.close();
    } catch (Throwable ignored) {}
    if (terminalMode) {
        System.err.println("Could not launch Minecraft: " + detail);
        failure.printStackTrace(System.err);
    } else {
        final String dialogMessage = "Could not launch Minecraft.\n\n" + detail + "\n\nFull details were written to launch-error.txt.";
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                JOptionPane.showMessageDialog(NineXCraftLauncher.this,
                    dialogMessage,
                    "9xCraft Launch Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}

private static File getLauncherSkinsDirectory() {
    return new File(getLauncherDirectory(), "Skins");
}

static File getLauncherDirectory() {
    try {
        java.security.CodeSource source = NineXCraftLauncher.class.getProtectionDomain().getCodeSource();
        if (source != null && source.getLocation() != null) {
            File location = new File(source.getLocation().toURI());
            File directory = location.isFile() ? location.getParentFile() : location;
            if (directory != null) return directory;
        }
    } catch (Exception ignored) {}
    return new File(System.getProperty("user.dir"));
}

private void openCustomizeLauncherWindow() {
    LauncherTextureWindow window = new LauncherTextureWindow(this);
    window.setVisible(true);
}

private void openLauncherWebsite() {
    try {
        Runtime.getRuntime().exec(new String[] { "open", "http://9xcraft.org" });
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Could not open http://9xcraft.org.\n\n" + e.getMessage(), "Website Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void openSelectedModsDirectory() {
    try {
        String version = (String)versionBox.getSelectedItem();
        if (version == null || version.equals("No Versions Found")) {
            JOptionPane.showMessageDialog(this, "Select a Minecraft version first.");
            return;
        }
        if (version.toLowerCase().endsWith(".jar")) {
            version = version.substring(0, version.length() - 4);
        }
        File base = new File(System.getProperty("user.home"), ".9xcraft");
        final File versionDirectory = new File(base, version);
        ModSupport.prepareDirectories(versionDirectory);
        File modsDirectory = ModSupport.getModsDirectory(versionDirectory);

        if (!dontShowModsReminder) {
            JPanel reminderPanel = new JPanel(new BorderLayout(0, 8));
            JTextArea reminderText = new JTextArea(
                "Quick reminder that mods specifically have to be compiled for the exact version of Minecraft they're listed for. Also, mods tend to follow different file structures, both internally and externally, depending on whether you're playing a beta version or release."
            );
            reminderText.setEditable(false);
            reminderText.setLineWrap(true);
            reminderText.setWrapStyleWord(true);
            reminderText.setOpaque(false);
            reminderText.setFocusable(false);
            reminderText.setRows(4);
            reminderText.setColumns(48);
            reminderText.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

            final JCheckBox dontShowAgain = new JCheckBox("Don't show this again");
            dontShowAgain.setOpaque(false);
            final JComboBox loaderInfo = new JComboBox(new String[] {
                "(BETA ONLY) View more info for Babric, etc.."
            });
            loaderInfo.setSelectedIndex(-1);
            loaderInfo.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    if (loaderInfo.getSelectedIndex() == 0) {
                        File launcherRoot = new File(System.getProperty("user.home"), ".9xcraft");
                        File templatePath = new File(new File(launcherRoot, "<VERSION>"), ".minecraft");
                        File actualPath = new File(versionDirectory, ".minecraft");
                        File modsPath = new File(actualPath, "mods");
                        String info = "Babric and similar Beta 1.7.3 loaders use a Fabric-style profile. " +
                            "Their mods are normally placed in the instance's mods folder and must be built " +
                            "for the exact loader and Minecraft version.\n\n" +
                            "Path pattern:\n" + templatePath.getAbsolutePath() + "\n\n" +
                            "Selected instance:\n" + actualPath.getAbsolutePath() + "\n\n" +
                            "Mods folder:\n" + modsPath.getAbsolutePath() + "\n\n" +
                            "Important: installing Babric into the instance does not make the vanilla Beta 1.7.3 " +
                            "JAR load Babric automatically. The launcher must start the Babric-installed version/profile, " +
                            "and the mods must target Babric/StationAPI (or the specific loader they were made for).";
                        JOptionPane.showMessageDialog(NineXCraftLauncher.this, info, "Babric / Legacy Loader Information", JOptionPane.INFORMATION_MESSAGE);
                        loaderInfo.setSelectedIndex(-1);
                    }
                }
            });

            JPanel reminderFooter = new JPanel(new BorderLayout(8, 0));
            reminderFooter.setOpaque(false);
            reminderFooter.add(dontShowAgain, BorderLayout.WEST);
            reminderFooter.add(loaderInfo, BorderLayout.EAST);
            reminderPanel.add(reminderText, BorderLayout.CENTER);
            reminderPanel.add(reminderFooter, BorderLayout.SOUTH);
            JOptionPane.showMessageDialog(this, reminderPanel, "Mods", JOptionPane.INFORMATION_MESSAGE);
            if (dontShowAgain.isSelected()) {
                dontShowModsReminder = true;
                saveOptions();
            }
        }
        Runtime.getRuntime().exec(new String[] { "open", modsDirectory.getAbsolutePath() });
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Could not open the mod directory: " + e.getMessage(), "Mods Folder Error", JOptionPane.ERROR_MESSAGE);
    }
}

private void openSkinsWindow() {
    SkinWindow window = new SkinWindow(this, skinsDirectory, userField.getText(), selectedSkin, new SkinWindow.SelectionListener() {
        public void skinSelected(String selection) {
            selectedSkin = selection;
            saveOptions();
        }
    });
    window.setVisible(true);
}

private byte[] getSelectedSkinBytes() throws IOException {
    byte[] skinData;

    if (selectedSkin == null || selectedSkin.trim().length() == 0 || selectedSkin.equals("DEFAULT")) {
        skinData = LauncherResources.getAssetBytes("/steve.png");
        if (skinData == null) {
            throw new IOException("steve.png is missing from assets.pak. Rebuild the asset pack with steve.png in the asset folder.");
        }
    } else {
        File root = skinsDirectory.getCanonicalFile();
        File skinFile = new File(skinsDirectory, selectedSkin).getCanonicalFile();
        String rootPath = root.getCanonicalPath() + File.separator;

        if (!skinFile.getPath().startsWith(rootPath) || !skinFile.isFile() || !skinFile.getName().toLowerCase().endsWith(".png")) {
            selectedSkin = "DEFAULT";
            saveOptions();
            skinData = LauncherResources.getAssetBytes("/steve.png");
            if (skinData == null) {
                throw new IOException("The selected skin is missing and steve.png is not present in assets.pak.");
            }
        } else {
            java.awt.image.BufferedImage image = ImageIO.read(skinFile);
            if (image == null || image.getWidth() != 64 || (image.getHeight() != 64 && image.getHeight() != 32)) {
                throw new IOException("The selected skin must be a PNG measuring exactly 64x64 or 64x32 pixels: " + skinFile.getName());
            }
            skinData = readSkinBytes(new FileInputStream(skinFile));
        }
    }

    java.awt.image.BufferedImage checkedImage = ImageIO.read(new ByteArrayInputStream(skinData));
    if (checkedImage == null || checkedImage.getWidth() != 64 || (checkedImage.getHeight() != 64 && checkedImage.getHeight() != 32)) {
        throw new IOException("The active skin must be a PNG measuring exactly 64x64 or 64x32 pixels.");
    }

    return skinData;
}

private byte[] readSkinBytes(InputStream input) throws IOException {
    ByteArrayOutputStream output = new ByteArrayOutputStream();
    try {
        byte[] buffer = new byte[8192];
        int count;
        while ((count = input.read(buffer)) != -1) {
            output.write(buffer, 0, count);
        }
    } finally {
        input.close();
    }
    return output.toByteArray();
}

private void launchInternal(final String jarPath) {
    LocalResourceServer resourceServer = null;
    File modsDirectoryForCleanup = null;
    try {
        File selectedJar = new File(jarPath);
        if (!selectedJar.isFile()) throw new IOException("Selected Minecraft JAR was not found: " + selectedJar.getAbsolutePath());

        InstanceConfig instanceConfig = getEnabledInstanceConfig(selectedJar);
        String javaExec = getBestJavaExecutableForInstance(instanceConfig);
        String effectiveMinMem = instanceConfig == null ? minMemField.getText() : instanceConfig.minMem;
        String effectiveMaxMem = instanceConfig == null ? maxMemField.getText() : instanceConfig.maxMem;
        boolean effectiveStandaloneMode = instanceConfig == null ? standaloneMode.isSelected() : instanceConfig.standaloneMode;
        final boolean effectiveBetacraftProxy = instanceConfig == null ? useBetacraftProxy.isSelected() : instanceConfig.useBetacraftProxy;
        boolean effectiveKeepLevelDat = instanceConfig == null ? keepLevelDat.isSelected() : instanceConfig.keepLevelDat;
        Vector cmd = new Vector();
        cmd.add(javaExec);

        String jarFileName = selectedJar.getName();
        String jarNameWithoutExtension = jarFileName.substring(0, jarFileName.length() - 4);
        File base = new File(System.getProperty("user.home"), ".9xcraft");
        base.mkdirs();
        File versionDir = new File(base, jarNameWithoutExtension);
        versionDir.mkdirs();

        ModSupport.prepareDirectories(versionDir);
        final File modsDirectory = ModSupport.getModsDirectory(versionDir);
        modsDirectoryForCleanup = modsDirectory;
        final File clientJar = ModSupport.prepareClientJar(selectedJar, versionDir, jarNameWithoutExtension);
        final boolean externalModsSupported = ModSupport.usesExternalModLoaderMods(jarNameWithoutExtension);
        final File[] externalMods = externalModsSupported ? ModSupport.listExternalMods(modsDirectory) : new File[0];

        File resourcesDir = new File(new File(versionDir, ".minecraft"), "resources");
        File directResourcesDir = new File(versionDir, "resources");
        File macResourcesDir = new File(versionDir, "Library/Application Support/minecraft/resources");
        String operatingSystem = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH);
        boolean macOS = operatingSystem.indexOf("mac") >= 0 || operatingSystem.indexOf("darwin") >= 0;
        File[] resourceDirectories = macOS
            ? new File[] { macResourcesDir, resourcesDir, directResourcesDir }
            : new File[] { resourcesDir, directResourcesDir };

        byte[] activeSkinBytes = getSelectedSkinBytes();
        resourceServer = new LocalResourceServer(
            resourceDirectories,
            getLocalResourceProxyPort(jarNameWithoutExtension),
            userField.getText(),
            activeSkinBytes,
            effectiveBetacraftProxy ? "betacraft.uk" : null,
            effectiveBetacraftProxy ? 80 : 0
        );
        final LocalResourceServer activeResourceServer = resourceServer;

        cmd.add("-Duser.home=" + versionDir.getAbsolutePath());
        cmd.add("-Dminecraft.gameDir=" + versionDir.getAbsolutePath());
        cmd.add("-D9xcraft.darkMode=" + String.valueOf(darkMode));
        cmd.add("-D9xcraft.zoom=" + zoomMode);

        ArrayList baseJvmArgs = new ArrayList();
        baseJvmArgs.add("-Xms" + effectiveMinMem + "M");
        baseJvmArgs.add("-Xmx" + effectiveMaxMem + "M");
        baseJvmArgs.add("-Djava.library.path=" + new File("natives").getAbsolutePath());
        baseJvmArgs.add("-Dorg.lwjgl.librarypath=" + new File("natives").getAbsolutePath());
        baseJvmArgs.add("-Dorg.lwjgl.util.NoChecks=true");
        baseJvmArgs.add("-Dsun.awt.disablegrab=true");
        baseJvmArgs.add("-Djava.awt.headless=false");
        baseJvmArgs.add("-XstartOnFirstThread");
        baseJvmArgs.add("-Dapple.awt.UIElement=true");
        baseJvmArgs.add("-Djava.util.Arrays.useLegacyMergeSort=true");
        baseJvmArgs.add("-Dhttp.proxyHost=127.0.0.1");
        baseJvmArgs.add("-Dhttp.proxyPort=" + activeResourceServer.getPort());
        baseJvmArgs.add("-Dnet.java.games.input.useDefaultPlugin=false");
        if (ModSupport.usesForgeLibraryMirror(jarNameWithoutExtension)) {
            baseJvmArgs.add("-Dfml.core.libraries.mirror=https://files.prismlauncher.org/fmllibs/%s");
        }

        for (int i = 0; i < baseJvmArgs.size(); i++) cmd.add(baseJvmArgs.get(i));

        Set seenKeys = new HashSet();
        Set duplicateKeys = new HashSet();
        for (int i = 0; i < cmd.size(); i++) {
            String arg = (String)cmd.get(i);
            if (arg.startsWith("-")) {
                String key = extractKey(arg);
                if (seenKeys.contains(key)) duplicateKeys.add(key);
                else seenKeys.add(key);
            }
        }

        String customArgs = instanceConfig == null ? NineXCraftLauncher.customJvmArgs : instanceConfig.jvmArgs;
        if (customArgs != null && customArgs.trim().length() > 0) {
            String[] parts = customArgs.trim().split("\\s+");
            for (int i = 0; i < parts.length; i++) {
                String arg = parts[i];
                String lowerArg = arg.toLowerCase(Locale.ENGLISH);
                if (lowerArg.startsWith("-dhttp.proxy") || lowerArg.startsWith("-dhttp.nonproxyhosts")) continue;
                if (arg.startsWith("-")) {
                    String key = extractKey(arg);
                    if (seenKeys.contains(key)) duplicateKeys.add(key);
                    else seenKeys.add(key);
                }
                cmd.add(arg);
            }
        }

        String sep = System.getProperty("path.separator");
        if (effectiveStandaloneMode) {
            cmd.add("-cp");
            String classPath = clientJar.getAbsolutePath() + sep + "9xCraftLauncher.jar" + sep + "lwjgl.jar" + sep + "lwjgl_util.jar" + sep + "jinput.jar";
            if (externalModsSupported) classPath = ModSupport.appendModsToClassPath(classPath, modsDirectory, sep);
            cmd.add(classPath);

            String mainClass = null;
            try {
                JarFile jarFile = new JarFile(clientJar);
                Manifest manifest = jarFile.getManifest();
                if (manifest != null) mainClass = manifest.getMainAttributes().getValue("Main-Class");
                jarFile.close();
            } catch (Exception ignored) {}

            if (mainClass == null || mainClass.trim().length() == 0) {
                try {
                    URL[] modUrls = externalModsSupported ? ModSupport.getModUrls(modsDirectory) : new URL[0];
                    URL[] urls = new URL[modUrls.length + 1];
                    urls[0] = clientJar.toURI().toURL();
                    System.arraycopy(modUrls, 0, urls, 1, modUrls.length);
                    URLClassLoader loader = new URLClassLoader(urls);
                    String[] fallbacks = {
                        "net.minecraft.client.Minecraft",
                        "net.minecraft.client.MinecraftApplet",
                        "com.mojang.minecraft.MinecraftApplet",
                        "M"
                    };
                    for (int i = 0; i < fallbacks.length; i++) {
                        try { loader.loadClass(fallbacks[i]); mainClass = fallbacks[i]; break; }
                        catch (ClassNotFoundException ignored) {}
                    }
                } catch (Exception ignored) {}
            }
            if (mainClass == null) mainClass = "net.minecraft.client.Minecraft";
            cmd.add(mainClass);
            cmd.add(userField.getText());
            cmd.add(widthField.getText());
            cmd.add(heightField.getText());
        } else {
            cmd.add("-cp");
            cmd.add("9xCraftLauncher.jar" + sep + "lwjgl.jar" + sep + "lwjgl_util.jar" + sep + "jinput.jar");
            cmd.add("AppletRunner");
            cmd.add(clientJar.getAbsolutePath());
            cmd.add(userField.getText());
            cmd.add(widthField.getText());
            cmd.add(heightField.getText());
            cmd.add(String.valueOf(fullscreenBox.isSelected()));
            cmd.add(modsDirectory.getAbsolutePath());
            cmd.add(String.valueOf(externalModsSupported));
            cmd.add(jarNameWithoutExtension);
        }

        int hiddenJarPatchCount = externalModsSupported ? ModSupport.hideJarPatchArchives(modsDirectory) : 0;
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(getLauncherDirectory());
        Map env = pb.environment();
        env.put("APPDATA", versionDir.getAbsolutePath());
        final Process process = pb.start();
        if (terminalMode) terminalProcess = process;
        final int hiddenPatches = hiddenJarPatchCount;

        final boolean keepLevelDatAfterExit = effectiveKeepLevelDat;
        Thread cleanupThread = new Thread(new Runnable() {
            public void run() {
                try {
                    process.waitFor();
                    if (!terminalMode) {
                        for (int i = 0; i < 5; i++) {
                            Thread.sleep(1000);
                            File level = new File("level.dat");
                            if (level.exists() && !keepLevelDatAfterExit) {
                                level.delete();
                                break;
                            }
                        }
                    } else {
                        File level = new File("level.dat");
                        if (level.exists() && !keepLevelDatAfterExit) level.delete();
                    }
                } catch (Exception ignored) {
                } finally {
                    if (hiddenPatches > 0) ModSupport.restoreHiddenJarPatchArchives(modsDirectory);
                    activeResourceServer.stop();
                }
            }
        }, "9xCraft PowerPC Cleanup");
        if (terminalMode) terminalCleanupThread = cleanupThread;
        cleanupThread.start();

        if (!terminalMode) {
            final Process logProcess = process;
            final File logResourcesDirectory = resourcesDir;
            final File logClientJar = clientJar;
            final File logSelectedJar = selectedJar;
            final int logHiddenPatchCount = hiddenJarPatchCount;
            final boolean logHasForgeMirror = ModSupport.usesForgeLibraryMirror(jarNameWithoutExtension);
            final boolean logKeepOpen = keepLogOpen.isSelected();
            final String preferredPortMessage = !activeResourceServer.isUsingPreferredPort()
                ? "Launcher: Preferred local resource port " + activeResourceServer.getPreferredPort() + " was busy; using " + activeResourceServer.getPort() + " instead."
                : null;
            final Object[] duplicateKeyList = duplicateKeys.toArray();
            final int logExternalModCount = externalMods.length;

            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    keepLogWindowGlobal = logKeepOpen;
                    LogWindow log = new LogWindow(logProcess, NineXCraftLauncher.this);
                    log.appendExternalMessage("Launcher: Serving local resources from " + logResourcesDirectory.getAbsolutePath(), Color.GRAY);
                    log.appendExternalMessage(effectiveBetacraftProxy ? "Launcher: Unhandled HTTP requests are forwarded through Betacraft." : "Launcher: Unhandled HTTP requests use the direct connection.", Color.GRAY);
                    if (!logClientJar.equals(logSelectedJar)) log.appendExternalMessage("Launcher: Using a temporary modded client copy; the original version JAR was left unchanged.", Color.GRAY);
                    if (logExternalModCount > 0) log.appendExternalMessage("Launcher: Found " + logExternalModCount + " external mod archive(s).", Color.GRAY);
                    if (logHiddenPatchCount > 0) log.appendExternalMessage("Launcher: Temporarily excluded " + logHiddenPatchCount + " JAR patch archive(s) from the external mods scan.", Color.GRAY);
                    if (logHasForgeMirror) log.appendExternalMessage("Launcher: Legacy Forge 1.5.x library downloads use the Prism Launcher mirror.", Color.GRAY);
                    if (preferredPortMessage != null) log.appendExternalMessage(preferredPortMessage, Color.ORANGE);
                    if (duplicateKeyList.length > 0) {
                        log.appendExternalMessage("One or more JVM arguments are being called multiple times at once:", Color.ORANGE);
                        for (int i = 0; i < duplicateKeyList.length; i++) log.appendExternalMessage(" - " + duplicateKeyList[i], Color.ORANGE);
                    }
                }
            });
        } else {
            System.out.println("Launcher: Serving local resources from " + resourcesDir.getAbsolutePath());
            if (!clientJar.equals(selectedJar)) System.out.println("Launcher: Using a temporary modded client copy; original JAR unchanged.");
            System.out.println("Launcher: Betacraft proxy " + (effectiveBetacraftProxy ? "enabled." : "disabled."));
            if (externalModsSupported && externalMods.length > 0) System.out.println("Launcher: Found " + externalMods.length + " external mod archive(s).");
        }
    } catch (Throwable e) {
        if (modsDirectoryForCleanup != null) ModSupport.restoreHiddenJarPatchArchives(modsDirectoryForCleanup);
        if (resourceServer != null) resourceServer.stop();
        reportLaunchFailure(jarPath, e);
    }
}

   private void launchGame() {
    String version = (String)versionBox.getSelectedItem();
    if (version == null || "No Versions Found".equals(version)) return;
    refreshInstalledVersionCache();
    if (!isVersionInstalledCached(version)) {
        DownloadableVersion remote = downloadableVersions.get(version);
        if (remote != null) requestVersionDownload(version, remote);
        else JOptionPane.showMessageDialog(this, "The selected version is not installed in the Versions folder.", "Version Not Downloaded", JOptionPane.INFORMATION_MESSAGE);
        return;
    }
    if (!version.toLowerCase(Locale.ENGLISH).endsWith(".jar")) version += ".jar";
    launchInternalInBackground(new File(getLauncherDirectory(), "Versions/" + version).getAbsolutePath());
}

    public void saveOptions() {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(optionsFile));
            Object selectedVersion = versionBox == null ? null : versionBox.getSelectedItem();
            pw.println("version=" + (selectedVersion == null ? "" : selectedVersion.toString()));
            pw.println("username=" + userField.getText());
            pw.println("width=" + widthField.getText());
            pw.println("height=" + heightField.getText());
            pw.println("minMem=" + minMemField.getText());
            pw.println("maxMem=" + maxMemField.getText());
            pw.println("keepLogOpen=" + keepLogOpen.isSelected());
            pw.println("fullscreen=" + fullscreenBox.isSelected());
            pw.println("keepLevelDat=" + keepLevelDat.isSelected());
            pw.println("standaloneMode=" + standaloneMode.isSelected());
            pw.println("useBetacraftProxy=" + useBetacraftProxy.isSelected());
            pw.println("showDownloadableVersions=" + showDownloadableVersions.isSelected());
            pw.println("showPreReleases=" + showPreReleases.isSelected());
            pw.println("customJvmArgs=" + (customJvmArgs == null ? "" : customJvmArgs.replace('\r', ' ').replace('\n', ' ')));
            pw.println("skin=" + selectedSkin);
            pw.println("darkMode=" + darkMode);
            pw.println("zoom=" + zoomMode);
            pw.println("zoomScaleVersion=2");
            pw.println("dontShowModsReminder=" + dontShowModsReminder);
            for (int i = 0; i < recentJars.size(); i++) pw.println("recentJar=" + recentJars.get(i));
            for (Map.Entry<String, InstanceConfig> entry : instanceConfigs.entrySet()) {
                String encoded = encodeInstanceVersion(entry.getKey());
                InstanceConfig config = entry.getValue();
                pw.println("instance." + encoded + ".enabled=" + config.enabled);
                pw.println("instance." + encoded + ".minMem=" + config.minMem);
                pw.println("instance." + encoded + ".maxMem=" + config.maxMem);
                pw.println("instance." + encoded + ".keepLevelDat=" + config.keepLevelDat);
                pw.println("instance." + encoded + ".standaloneMode=" + config.standaloneMode);
                pw.println("instance." + encoded + ".useBetacraftProxy=" + config.useBetacraftProxy);
                pw.println("instance." + encoded + ".javaPath=" + (config.javaPath == null ? "" : config.javaPath));
                pw.println("instance." + encoded + ".jvmArgs=" + (config.jvmArgs == null ? "" : config.jvmArgs.replace('\r', ' ').replace('\n', ' ')));
            }
            String[] textureNames = LauncherResources.getCustomTextureNames();
            for (int i = 0; i < textureNames.length; i++)
                pw.println("textureMode." + textureNames[i] + "=" + LauncherResources.getTextureDisplayMode(textureNames[i]));
            pw.close();
        } catch (Exception ignored) {}
    }

    private void loadTerminalOptions() {
        if (!optionsFile.isFile()) return;
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(optionsFile));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("username=")) userField.setText(line.substring(9));
                else if (line.startsWith("offlineUsername=")) userField.setText(line.substring(16));
                else if (line.startsWith("width=")) widthField.setText(line.substring(6));
                else if (line.startsWith("height=")) heightField.setText(line.substring(7));
                else if (line.startsWith("minMem=")) minMemField.setText(line.substring(7));
                else if (line.startsWith("maxMem=")) maxMemField.setText(line.substring(7));
                else if (line.startsWith("keepLogOpen=")) keepLogOpen.setSelected(Boolean.valueOf(line.substring(12)).booleanValue());
                else if (line.startsWith("fullscreen=")) fullscreenBox.setSelected(Boolean.valueOf(line.substring(11)).booleanValue());
                else if (line.startsWith("keepLevelDat=")) keepLevelDat.setSelected(Boolean.valueOf(line.substring(13)).booleanValue());
                else if (line.startsWith("standaloneMode=")) standaloneMode.setSelected(Boolean.valueOf(line.substring(15)).booleanValue());
                else if (line.startsWith("useBetacraftProxy=")) useBetacraftProxy.setSelected(Boolean.valueOf(line.substring(18)).booleanValue());
                else if (line.startsWith("customJvmArgs=")) customJvmArgs = line.substring(14);
                else if (line.startsWith("skin=")) selectedSkin = line.substring(5);
            }
        } catch (Exception ignored) {
        } finally { if (reader != null) try { reader.close(); } catch (Exception ignored) {} }
    }

    private void loadOptions() {
        if (!optionsFile.exists()) return;
        String savedUsername = null;
        String legacyOfflineUsername = null;
        try {
            BufferedReader br = new BufferedReader(new FileReader(optionsFile));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("version=")) {
                    String savedVersion = line.substring(8).trim();
                    if (savedVersion.length() > 0) versionBox.getModel().setSelectedItem(savedVersion);
                }
                if (line.startsWith("username=")) savedUsername = line.substring(9);
                if (line.startsWith("offlineUsername=")) legacyOfflineUsername = line.substring(16);
                if (line.startsWith("width=")) widthField.setText(line.substring(6));
                if (line.startsWith("height=")) heightField.setText(line.substring(7));
                if (line.startsWith("minMem=")) minMemField.setText(line.substring(7));
                if (line.startsWith("maxMem=")) maxMemField.setText(line.substring(7));
                if (line.startsWith("keepLogOpen=")) keepLogOpen.setSelected(Boolean.valueOf(line.substring(12)).booleanValue());
                if (line.startsWith("fullscreen=")) fullscreenBox.setSelected(Boolean.valueOf(line.substring(11)).booleanValue());
                if (line.startsWith("keepLevelDat=")) keepLevelDat.setSelected(Boolean.valueOf(line.substring(13)).booleanValue());
                if (line.startsWith("standaloneMode=")) standaloneMode.setSelected(Boolean.valueOf(line.substring(15)).booleanValue());
                if (line.startsWith("useBetacraftProxy=")) useBetacraftProxy.setSelected(Boolean.valueOf(line.substring(18)).booleanValue());
                if (line.startsWith("showDownloadableVersions=")) showDownloadableVersions.setSelected(Boolean.valueOf(line.substring("showDownloadableVersions=".length())).booleanValue());
                if (line.startsWith("showPreReleases=")) showPreReleases.setSelected(Boolean.valueOf(line.substring("showPreReleases=".length())).booleanValue());
                if (line.startsWith("customJvmArgs=")) customJvmArgs = line.substring(14);
                if (line.startsWith("skin=")) selectedSkin = line.substring(5);
                if (line.startsWith("darkMode=")) darkMode = Boolean.valueOf(line.substring(9)).booleanValue();
                if (line.startsWith("zoom=")) zoomMode = ZoomSupport.normalizeMode(line.substring(5));
                if (line.startsWith("dontShowModsReminder=")) dontShowModsReminder = Boolean.valueOf(line.substring(21)).booleanValue();
                if (line.startsWith("recentJar=")) recentJars.add(line.substring(10));
                if (line.startsWith("instance.")) loadInstanceOptionLine(line);
                if (line.startsWith("textureMode.")) {
                    int equals = line.indexOf('=');
                    if (equals > 12) LauncherResources.setTextureDisplayMode(line.substring(12, equals), line.substring(equals + 1));
                }
            }
            br.close();
        } catch (Exception ignored) {}
        if (savedUsername != null) userField.setText(savedUsername);
        else if (legacyOfflineUsername != null) userField.setText(legacyOfflineUsername);
    }

private static class TerminalLaunchOptions {
    String version;
    String minRam = "128";
    String maxRam = "256";
    String username = "Player";
    String width = "854";
    String height = "480";
    boolean fullscreen;
    boolean minRamProvided;
    boolean maxRamProvided;
    boolean standalone;
    boolean betacraftProxy;
}

private static void printTerminalUsage() {
    System.out.println("9xCraft PowerPC terminal launch");
    System.out.println("Usage: java -jar 9xCraftLauncher.jar \"Minecraft Version\" [options]");
    System.out.println("Options:");
    System.out.println("  -MinRam=XX       Minimum memory in MB (default: 128)");
    System.out.println("  -MaxRam=XX       Maximum memory in MB (default: 256)");
    System.out.println("  -Fullscreen      Launch fullscreen");
    System.out.println("  -Standalone      Use the existing legacy standalone launch path");
    System.out.println("  -BetacraftProxy  Route legacy HTTP requests through Betacraft");
    System.out.println("  -Username=NAME   Set the player name");
    System.out.println("  -Width=PIXELS    Set window width (default: 854)");
    System.out.println("  -Height=PIXELS   Set window height (default: 480)");
    System.out.println("The version is resolved from the launcher's Versions directory.");
}

private static int runTerminalLaunch(String[] args) {
    if (args == null || args.length == 0 || "--help".equalsIgnoreCase(args[0]) || "-h".equalsIgnoreCase(args[0])) {
        printTerminalUsage();
        return 0;
    }
    TerminalLaunchOptions options = new TerminalLaunchOptions();
    options.version = args[0];
    try {
        for (int i = 1; i < args.length; i++) {
            String argument = args[i];
            String lower = argument.toLowerCase(Locale.ENGLISH);
            if (lower.equals("-fullscreen")) options.fullscreen = true;
            else if (lower.equals("-standalone")) options.standalone = true;
            else if (lower.equals("-betacraftproxy")) options.betacraftProxy = true;
            else if (lower.startsWith("-minram=")) {
                options.minRam = parseTerminalMemory(argument.substring(argument.indexOf('=') + 1), "-MinRam");
                options.minRamProvided = true;
            } else if (lower.startsWith("-maxram=")) {
                options.maxRam = parseTerminalMemory(argument.substring(argument.indexOf('=') + 1), "-MaxRam");
                options.maxRamProvided = true;
            } else if (lower.startsWith("-username=")) options.username = argument.substring(argument.indexOf('=') + 1);
            else if (lower.startsWith("-width=")) options.width = parseTerminalPositiveNumber(argument.substring(argument.indexOf('=') + 1), "-Width");
            else if (lower.startsWith("-height=")) options.height = parseTerminalPositiveNumber(argument.substring(argument.indexOf('=') + 1), "-Height");
            else throw new IOException("Unknown terminal option: " + argument);
        }
        if (!options.minRamProvided) System.out.println("Launcher: -MinRam not specified; defaulting to 128 MB.");
        if (!options.maxRamProvided) System.out.println("Launcher: -MaxRam not specified; defaulting to 256 MB.");

        File launcherDirectory = getLauncherDirectory();
        File versionsDirectory = new File(launcherDirectory, "Versions");
        File selectedJar = resolveTerminalVersion(versionsDirectory, options.version);
        if (selectedJar == null) {
            throw new IOException("Minecraft version '" + options.version + "' was not found in " + versionsDirectory.getAbsolutePath());
        }

        System.out.println("Launcher: Selected version " + selectedJar.getName());
        System.out.println("Launcher: Launcher directory " + launcherDirectory.getAbsolutePath());
        NineXCraftLauncher launcher = new NineXCraftLauncher(true);
        launcher.minMemField.setText(options.minRam);
        launcher.maxMemField.setText(options.maxRam);
        launcher.userField.setText(options.username);
        launcher.widthField.setText(options.width);
        launcher.heightField.setText(options.height);
        launcher.fullscreenBox.setSelected(options.fullscreen);
        if (options.standalone) launcher.standaloneMode.setSelected(true);
        if (options.betacraftProxy) launcher.useBetacraftProxy.setSelected(true);
        launcher.launchInternal(selectedJar.getAbsolutePath());
        Process process = launcher.terminalProcess;
        if (process == null) return 1;
        Thread stdout = copyTerminalStream(process.getInputStream(), System.out, "9xCraft Terminal Stdout");
        Thread stderr = copyTerminalStream(process.getErrorStream(), System.err, "9xCraft Terminal Stderr");
        int exitCode = process.waitFor();
        stdout.join(2000L);
        stderr.join(2000L);
        if (launcher.terminalCleanupThread != null) launcher.terminalCleanupThread.join(5000L);
        System.out.println("Launcher: Minecraft exited with code " + exitCode + ".");
        return exitCode;
    } catch (Throwable e) {
        System.err.println("9xCraft terminal launch failed: " + e.getMessage());
        e.printStackTrace(System.err);
        return 1;
    }
}

private static String parseTerminalMemory(String value, String optionName) throws IOException {
    String normalized = value == null ? "" : value.trim();
    if (normalized.toUpperCase(Locale.ENGLISH).endsWith("M")) normalized = normalized.substring(0, normalized.length() - 1);
    return parseTerminalPositiveNumber(normalized, optionName);
}

private static String parseTerminalPositiveNumber(String value, String optionName) throws IOException {
    try {
        int parsed = Integer.parseInt(value.trim());
        if (parsed < 1) throw new NumberFormatException();
        return String.valueOf(parsed);
    } catch (Exception e) {
        throw new IOException(optionName + " requires a positive whole number.");
    }
}

private static File resolveTerminalVersion(File versionsDirectory, String requestedVersion) {
    if (requestedVersion == null || requestedVersion.trim().length() == 0) return null;
    File direct = new File(requestedVersion);
    if (direct.isFile()) {
        try { return direct.getCanonicalFile(); } catch (IOException ignored) { return direct.getAbsoluteFile(); }
    }
    String requestedName = requestedVersion.trim();
    if (!requestedName.toLowerCase(Locale.ENGLISH).endsWith(".jar")) requestedName += ".jar";
    File candidate = new File(versionsDirectory, requestedName);
    if (candidate.isFile()) {
        try { return candidate.getCanonicalFile(); } catch (IOException ignored) { return candidate.getAbsoluteFile(); }
    }
    File[] files = versionsDirectory.listFiles();
    if (files == null) return null;
    for (int i = 0; i < files.length; i++) {
        if (files[i].isFile() && files[i].getName().equalsIgnoreCase(requestedName)) {
            try { return files[i].getCanonicalFile(); } catch (IOException ignored) { return files[i].getAbsoluteFile(); }
        }
    }
    return null;
}

private static Thread copyTerminalStream(final InputStream input, final PrintStream output, String name) {
    Thread thread = new Thread(new Runnable() {
        public void run() {
            BufferedReader reader = null;
            try {
                reader = new BufferedReader(new InputStreamReader(input));
                String line;
                while ((line = reader.readLine()) != null) output.println(line);
            } catch (IOException ignored) {
            } finally {
                if (reader != null) try { reader.close(); } catch (IOException ignored) {}
            }
        }
    }, name);
    thread.setDaemon(true);
    thread.start();
    return thread;
}

class OutlineLabel extends JLabel {

    private Color textColor;
    private Color outlineColor;

    public OutlineLabel(String text) {
        this(text, Color.WHITE, Color.BLACK);
    }

    public OutlineLabel(String text, Color textColor, Color outlineColor) {
        super(text);
        this.textColor = textColor;
        this.outlineColor = outlineColor;
        setOpaque(false);
    }

    protected void paintComponent(Graphics g) {
        String text = getText();
        Graphics2D g2 = (Graphics2D) g;
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int x = 0;
        int y = fm.getAscent();
        g2.setColor(outlineColor);
        g2.drawString(text, x - 1, y);
        g2.drawString(text, x + 1, y);
        g2.drawString(text, x, y - 1);
        g2.drawString(text, x, y + 1);
        g2.setColor(textColor);
        g2.drawString(text, x, y);
    }
}

private class StoneField extends JTextField {

    private Image stone;

    public StoneField(String text) {
        super(text);
        stone = LauncherResources.getImage("/stone_box.jpg");
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(5), ZoomSupport.scale(5), ZoomSupport.scale(5), ZoomSupport.scale(5)));
        setForeground(Color.WHITE);
        setCaretColor(Color.WHITE);
        setSelectionColor(new Color(100, 100, 100, 120));
        setSelectedTextColor(Color.WHITE);
    }

    protected void paintComponent(Graphics g) {
        if (stone != null)
            g.drawImage(stone, 0, 0, getWidth(), getHeight(), this);
        super.paintComponent(g);
    }
}

class ShadowPanel extends JPanel {

    private Image shadow;
    private boolean flip;

    public ShadowPanel(String shadowPath, boolean flipVertical) {
        this.shadow = LauncherResources.getImage(shadowPath);
        this.flip = flipVertical;
        setOpaque(false);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int height = getHeight();
        if (shadow == null) return;
        int shadowHeight = ZoomSupport.scale(shadow.getHeight(null));
        Graphics2D g2 = (Graphics2D) g;
        if (!flip) {
            g2.drawImage(shadow, 0, height - shadowHeight, width, shadowHeight, null);
        } else {
            g2.drawImage(shadow,
                    0, 0, width, shadowHeight,
                    0, shadow.getHeight(null), 1, 0,
                    null);
        }
    }
}

    public static void main(String[] args) {
        launcherStartupArguments = args == null ? new String[0] : (String[]) args.clone();
        if (args != null && args.length > 0) {
            int exitCode = runTerminalLaunch(args);
            System.exit(exitCode);
            return;
        }
        try {
            LauncherResources.initialize();
        } catch (IOException e) {
            System.err.println("9xCraft assets: " + e.getMessage());
        }
        LauncherResources.preloadStartupImages();
        new NineXCraftLauncher();
    }
}


class DarkMode {
    private static boolean enabled;

    private DarkMode() {}

    public static boolean isEnabled() {
        return enabled;
    }

    public static void apply(boolean useDarkMode) {
        enabled = useDarkMode;
        if (!useDarkMode) return;

        Color background = new Color(32, 32, 32);
        Color panel = new Color(38, 38, 38);
        Color button = new Color(57, 57, 57);
        Color input = new Color(48, 48, 48);
        Color foreground = new Color(235, 235, 235);
        Color muted = new Color(165, 165, 165);
        Color selection = new Color(75, 91, 112);
        Color border = new Color(75, 75, 75);

        UIManager.put("control", button);
        UIManager.put("info", new Color(45, 45, 45));
        UIManager.put("nimbusBase", new Color(55, 55, 55));
        UIManager.put("nimbusBlueGrey", new Color(65, 65, 65));
        UIManager.put("nimbusLightBackground", input);
        UIManager.put("Panel.background", panel);
        UIManager.put("Panel.foreground", foreground);
        UIManager.put("Label.foreground", foreground);
        UIManager.put("Button.background", button);
        UIManager.put("Button.foreground", foreground);
        UIManager.put("ToggleButton.background", button);
        UIManager.put("ToggleButton.foreground", foreground);
        UIManager.put("CheckBox.background", panel);
        UIManager.put("CheckBox.foreground", foreground);
        UIManager.put("RadioButton.background", panel);
        UIManager.put("RadioButton.foreground", foreground);
        UIManager.put("TextField.background", input);
        UIManager.put("TextField.foreground", foreground);
        UIManager.put("TextField.caretForeground", foreground);
        UIManager.put("TextField.selectionBackground", selection);
        UIManager.put("TextField.selectionForeground", Color.WHITE);
        UIManager.put("TextArea.background", input);
        UIManager.put("TextArea.foreground", foreground);
        UIManager.put("TextPane.background", input);
        UIManager.put("TextPane.foreground", foreground);
        UIManager.put("ComboBox.background", input);
        UIManager.put("ComboBox.foreground", foreground);
        UIManager.put("ComboBox.selectionBackground", selection);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background", input);
        UIManager.put("List.foreground", foreground);
        UIManager.put("List.selectionBackground", selection);
        UIManager.put("List.selectionForeground", Color.WHITE);
        UIManager.put("ScrollPane.background", panel);
        UIManager.put("Viewport.background", panel);
        UIManager.put("MenuBar.background", panel);
        UIManager.put("MenuBar.foreground", foreground);
        UIManager.put("Menu.background", panel);
        UIManager.put("Menu.foreground", foreground);
        UIManager.put("MenuItem.background", panel);
        UIManager.put("MenuItem.foreground", foreground);
        UIManager.put("PopupMenu.background", panel);
        UIManager.put("OptionPane.background", panel);
        UIManager.put("OptionPane.messageForeground", foreground);
        UIManager.put("ToolTip.background", button);
        UIManager.put("ToolTip.foreground", foreground);
        UIManager.put("TitledBorder.titleColor", foreground);
        UIManager.put("Separator.foreground", border);
    }
}

final class ZoomSupport {
    private static float factor = 1.0f;
    private static String mode = "MEDIUM";
    private static boolean configured = false;

    private ZoomSupport() {}

    public static synchronized void configure(String requestedMode) {
        if (configured) {
            return;
        }

        String normalized = normalizeMode(requestedMode);
        mode = normalized;

        if ("DUST_GRAIN".equals(normalized)) {
            factor = 0.25f;
        } else if ("PEBBLE".equals(normalized)) {
            factor = 0.475f;
        } else if ("TINY".equals(normalized)) {
            factor = 0.70f;
        } else if ("SMALL".equals(normalized)) {
            factor = 0.85f;
        } else if ("LARGE".equals(normalized)) {
            factor = 1.125f;
        } else if ("HUGE".equals(normalized)) {
            factor = 1.25f;
        } else if ("HUGE_X2".equals(normalized)) {
            factor = 1.625f;
        } else if ("ENORMOUS".equals(normalized)) {
            factor = 2.0f;
        } else {
            factor = 1.0f;
        }

        System.setProperty("9xcraft.zoom", mode);

        if (factor != 1.0f) {
            scaleSwingDefaults();
        }

        configured = true;
    }

    public static void configureFromSystemProperty() {
        configure(System.getProperty("9xcraft.zoom", "MEDIUM"));
    }

    public static String normalizeMode(String value) {
        if (value == null) {
            return "MEDIUM";
        }
        String normalized = value.trim().toUpperCase();
        if (normalized.equals("DUST_GRAIN") || normalized.equals("PEBBLE") ||
            normalized.equals("TINY") || normalized.equals("SMALL") ||
            normalized.equals("LARGE") || normalized.equals("HUGE") ||
            normalized.equals("HUGE_X2") || normalized.equals("ENORMOUS")) {
            return normalized;
        }
        return "MEDIUM";
    }

    public static String getMode() {
        return mode;
    }

    public static float getFactor() {
        return factor;
    }

    public static int scale(int value) {
        int scaled = Math.round(value * factor);
        if (value > 0 && scaled < 1) {
            return 1;
        }
        return scaled;
    }

    public static float scale(float value) {
        return value * factor;
    }

    public static Dimension scaleDimension(Dimension value) {
        if (value == null) {
            return null;
        }
        return new Dimension(scale(value.width), scale(value.height));
    }

    public static Insets scaleInsets(Insets value) {
        if (value == null) {
            return null;
        }
        return new Insets(
            scale(value.top),
            scale(value.left),
            scale(value.bottom),
            scale(value.right)
        );
    }

    public static Font scaleFont(Font font) {
        if (font == null || factor == 1.0f) {
            return font;
        }
        return font.deriveFont(Math.max(1.0f, font.getSize2D() * factor));
    }

    public static ImageIcon scaleImageIcon(ImageIcon icon) {
        if (icon == null || factor == 1.0f) {
            return icon;
        }
        int width = icon.getIconWidth();
        int height = icon.getIconHeight();
        if (width <= 0 || height <= 0) {
            return icon;
        }
        int scaledWidth = scale(width);
        int scaledHeight = scale(height);
        return new ImageIcon(icon.getImage().getScaledInstance(
            scaledWidth,
            scaledHeight,
            java.awt.Image.SCALE_SMOOTH
        ));
    }

    public static void scaleAwtWindow(Window window) {
        if (window == null || factor == 1.0f) {
            return;
        }

        scaleAwtComponentTree(window);
        window.setSize(scaleDimension(window.getSize()));
        window.validate();
    }

    public static void scaleAwtComponentTree(Component root) {
        if (root == null || factor == 1.0f) {
            return;
        }

        Map<Component, Font> originalFonts = new IdentityHashMap<Component, Font>();
        collectAwtFonts(root, originalFonts);

        for (Map.Entry<Component, Font> entry : originalFonts.entrySet()) {
            if (entry.getValue() != null) {
                entry.getKey().setFont(scaleFont(entry.getValue()));
            }
        }
    }

    private static void collectAwtFonts(Component component, Map<Component, Font> fonts) {
        if (component == null) {
            return;
        }
        fonts.put(component, component.getFont());
        if (component instanceof java.awt.Container) {
            Component[] children = ((java.awt.Container)component).getComponents();
            for (int i = 0; i < children.length; i++) {
                collectAwtFonts(children[i], fonts);
            }
        }
    }

    private static void scaleSwingDefaults() {
        UIDefaults defaults = UIManager.getLookAndFeelDefaults();
        Vector keys = new Vector();
        Vector values = new Vector();
        Iterator entries = defaults.entrySet().iterator();

        while (entries.hasNext()) {
            Map.Entry entry = (Map.Entry)entries.next();
            Object value = entry.getValue();
            Object scaled = value;

            if (value instanceof UIDefaults.LazyValue) {
                scaled = new ScaledLazyValue((UIDefaults.LazyValue)value);
            } else if (value instanceof UIDefaults.ActiveValue) {
                scaled = new ScaledActiveValue((UIDefaults.ActiveValue)value);
            } else {
                scaled = scaleDefaultValue(value);
            }

            if (scaled != value) {
                keys.addElement(entry.getKey());
                values.addElement(scaled);
            }
        }

        for (int i = 0; i < keys.size(); i++) {
            defaults.put(keys.elementAt(i), values.elementAt(i));
        }
    }

    private static Object scaleDefaultValue(Object value) {
        if (value instanceof Font) {
            return scaleFont((Font)value);
        }
        if (value instanceof Insets) {
            return scaleInsets((Insets)value);
        }
        if (value instanceof Dimension) {
            return scaleDimension((Dimension)value);
        }
        if (value instanceof ImageIcon) {
            return scaleImageIcon((ImageIcon)value);
        }
        return value;
    }

    private static class ScaledLazyValue implements UIDefaults.LazyValue {
        private final UIDefaults.LazyValue original;

        private ScaledLazyValue(UIDefaults.LazyValue value) {
            original = value;
        }

        public Object createValue(UIDefaults table) {
            return scaleDefaultValue(original.createValue(table));
        }
    }

    private static class ScaledActiveValue implements UIDefaults.ActiveValue {
        private final UIDefaults.ActiveValue original;

        private ScaledActiveValue(UIDefaults.ActiveValue value) {
            original = value;
        }

        public Object createValue(UIDefaults table) {
            return scaleDefaultValue(original.createValue(table));
        }
    }
}

class SkinWindow extends JDialog {

    public interface SelectionListener {
        void skinSelected(String selection);
    }

    private static final String DEFAULT_SKIN = "DEFAULT";
    private static final int MAX_SKIN_BYTES = 2097152;

    private final File skinsDirectory;
    private final String playerName;
    private final SelectionListener listener;
    private final JPanel skinGrid;
    private final JLabel statusLabel;
    private final JButton fetchButton;
    private String selectedSkin;

    public SkinWindow(JFrame parent, File directory, String username, String currentSelection, SelectionListener selectionListener) {
        super(parent, "Skins", true);
        skinsDirectory = directory;
        playerName = username == null ? "" : username.trim();
        listener = selectionListener;
        selectedSkin = currentSelection == null || currentSelection.trim().length() == 0 ? DEFAULT_SKIN : currentSelection;

        setSize(ZoomSupport.scaleDimension(new Dimension(560, 360)));
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(ZoomSupport.scale(8), ZoomSupport.scale(8)));

        if (!skinsDirectory.exists()) {
            skinsDirectory.mkdirs();
        }

        JLabel heading = new JLabel("Select a skin");
        heading.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(10), ZoomSupport.scale(10), 0, ZoomSupport.scale(10)));
        heading.setFont(ZoomSupport.scaleFont(heading.getFont().deriveFont(Font.BOLD, 14.0f)));
        add(heading, BorderLayout.NORTH);

        skinGrid = new JPanel(new GridLayout(2, 0, ZoomSupport.scale(8), ZoomSupport.scale(8)));
        skinGrid.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(8), ZoomSupport.scale(8), ZoomSupport.scale(8), ZoomSupport.scale(8)));
        skinGrid.setBackground(themePanelColor());

        JScrollPane scroll = new JScrollPane(skinGrid);
        scroll.setBorder(BorderFactory.createEtchedBorder());
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        add(scroll, BorderLayout.CENTER);

        statusLabel = new JLabel("Only PNG skins sized 64x64 or 64x32 are shown.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(4), ZoomSupport.scale(8), ZoomSupport.scale(4), ZoomSupport.scale(4)));

        fetchButton = new JButton("Fetch skin from minecraft.net");
        fetchButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                fetchSkin();
            }
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, ZoomSupport.scale(8), ZoomSupport.scale(4)));
        buttonPanel.add(fetchButton);
        bottom.add(buttonPanel, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        refreshSkins();
        setLocationRelativeTo(parent);
    }

    public void applyTheme() {
        skinGrid.setBackground(themePanelColor());
        refreshSkins();
    }

    private Color themePanelColor() {
        Color color = UIManager.getColor("Panel.background");
        return color == null ? Color.WHITE : color;
    }

    private void refreshSkins() {
        skinGrid.removeAll();

        BufferedImage steve = readBundledSteve();
        File[] files = skinsDirectory.listFiles();
        List<File> skinFiles = new ArrayList<File>();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                File file = files[i];
                if (!file.isFile() || !file.getName().toLowerCase().endsWith(".png") || file.getName().equalsIgnoreCase("steve.png")) {
                    continue;
                }
                BufferedImage image = readValidSkin(file);
                if (image != null) {
                    skinFiles.add(file);
                }
            }
        }

        Collections.sort(skinFiles, new Comparator<File>() {
            public int compare(File first, File second) {
                return first.getName().compareToIgnoreCase(second.getName());
            }
        });

        boolean selectionFound = DEFAULT_SKIN.equals(selectedSkin);
        for (int i = 0; i < skinFiles.size(); i++) {
            if (skinFiles.get(i).getName().equals(selectedSkin)) {
                selectionFound = true;
                break;
            }
        }
        if (!selectionFound) {
            selectedSkin = DEFAULT_SKIN;
            if (listener != null) {
                listener.skinSelected(selectedSkin);
            }
        }

        addSkinTile("Steve (Default)", DEFAULT_SKIN, steve, null);

        for (int i = 0; i < skinFiles.size(); i++) {
            File file = skinFiles.get(i);
            BufferedImage image = readValidSkin(file);
            if (image != null) {
                addSkinTile(file.getName(), file.getName(), image, file);
            }
        }

        while (skinGrid.getComponentCount() < 8) {
            JPanel emptyTile = new JPanel();
            emptyTile.setOpaque(false);
            emptyTile.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(116, 116)));
            skinGrid.add(emptyTile);
        }

        skinGrid.revalidate();
        skinGrid.repaint();
    }

    private BufferedImage readBundledSteve() {
        InputStream input = LauncherResources.getAssetStream("/steve.png");
        if (input == null) {
            return null;
        }
        try {
            BufferedImage image = ImageIO.read(input);
            if (!isValidDimensions(image)) {
                return null;
            }
            return image;
        } catch (Exception e) {
            return null;
        } finally {
            try { input.close(); } catch (Exception ignored) {}
        }
    }

    private BufferedImage readValidSkin(File file) {
        try {
            BufferedImage image = ImageIO.read(file);
            return isValidDimensions(image) ? image : null;
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isValidDimensions(BufferedImage image) {
        return image != null && image.getWidth() == 64 && (image.getHeight() == 64 || image.getHeight() == 32);
    }

    private void addSkinTile(String label, final String selection, BufferedImage image, final File skinFile) {
        final boolean isSelected = selection.equals(selectedSkin);
        final JPanel tile = new JPanel(new BorderLayout(0, ZoomSupport.scale(2)));
        tile.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(116, 116)));
        tile.setMinimumSize(ZoomSupport.scaleDimension(new Dimension(116, 116)));
        boolean dark = DarkMode.isEnabled();
        Color panelColor = themePanelColor();
        tile.setBackground(isSelected
            ? (dark ? new Color(48, 65, 85) : new Color(215, 232, 255))
            : panelColor);
        Color normalBorder = UIManager.getColor("controlShadow");
        if (normalBorder == null) {
            normalBorder = dark ? new Color(85, 85, 85) : Color.LIGHT_GRAY;
        }
        tile.setBorder(BorderFactory.createLineBorder(
            isSelected ? (dark ? new Color(105, 160, 225) : new Color(45, 105, 185)) : normalBorder,
            ZoomSupport.scale(isSelected ? 3 : 1)
        ));

        JButton selectButton = new JButton(wrapSkinLabel(label));
        selectButton.setVerticalTextPosition(SwingConstants.BOTTOM);
        selectButton.setHorizontalTextPosition(SwingConstants.CENTER);
        selectButton.setHorizontalAlignment(SwingConstants.CENTER);
        selectButton.setVerticalAlignment(SwingConstants.CENTER);
        selectButton.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(112, 90)));
        selectButton.setFocusPainted(false);
        selectButton.setBorderPainted(false);
        selectButton.setContentAreaFilled(false);
        selectButton.setOpaque(false);
        selectButton.setMargin(ZoomSupport.scaleInsets(new Insets(2, 2, 2, 2)));
        selectButton.setIconTextGap(ZoomSupport.scale(2));

        if (image != null) {
            int maxWidth = ZoomSupport.scale(44);
            int maxHeight = ZoomSupport.scale(44);
            double scale = Math.min((double)maxWidth / image.getWidth(), (double)maxHeight / image.getHeight());
            int width = Math.max(1, (int)(image.getWidth() * scale));
            int height = Math.max(1, (int)(image.getHeight() * scale));
            Image preview = image.getScaledInstance(width, height, Image.SCALE_FAST);
            selectButton.setIcon(new ImageIcon(preview));
        } else {
            selectButton.setText(wrapSkinLabel(label + " (missing steve.png)"));
            selectButton.setEnabled(false);
        }

        selectButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                selectedSkin = selection;
                if (listener != null) {
                    listener.skinSelected(selectedSkin);
                }
                statusLabel.setText("Selected: " + (DEFAULT_SKIN.equals(selection) ? "Steve (Default)" : selection));
                refreshSkins();
            }
        });

        tile.add(selectButton, BorderLayout.CENTER);

        if (skinFile != null) {
            JButton deleteButton = new JButton("DELETE");
            deleteButton.setFont(ZoomSupport.scaleFont(deleteButton.getFont().deriveFont(Font.BOLD, 9.0f)));
            deleteButton.setMargin(ZoomSupport.scaleInsets(new Insets(1, 2, 1, 2)));
            deleteButton.setFocusPainted(false);
            deleteButton.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(112, 22)));
            deleteButton.setToolTipText("Delete " + label);
            deleteButton.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    deleteSkin(skinFile, selection);
                }
            });
            tile.add(deleteButton, BorderLayout.SOUTH);
        } else {
            JPanel spacer = new JPanel();
            spacer.setOpaque(false);
            spacer.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(112, 22)));
            tile.add(spacer, BorderLayout.SOUTH);
        }

        skinGrid.add(tile);
    }

    private String wrapSkinLabel(String label) {
        StringBuilder html = new StringBuilder("<html><div style='text-align:center;width:" + ZoomSupport.scale(96) + "px'>");
        int lineLength = 0;
        for (int i = 0; i < label.length(); i++) {
            char c = label.charAt(i);
            if (lineLength >= 13) {
                html.append("<br>");
                lineLength = 0;
            }
            if (c == '&') {
                html.append("&amp;");
            } else if (c == '<') {
                html.append("&lt;");
            } else if (c == '>') {
                html.append("&gt;");
            } else if (c == '"') {
                html.append("&quot;");
            } else {
                html.append(c);
            }
            lineLength++;
        }
        html.append("</div></html>");
        return html.toString();
    }

    private void deleteSkin(File skinFile, String selection) {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete '" + skinFile.getName() + "'? This cannot be undone.",
            "Delete Skin",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            File root = skinsDirectory.getCanonicalFile();
            File target = skinFile.getCanonicalFile();
            String rootPath = root.getPath() + File.separator;

            if (!target.getPath().startsWith(rootPath) || !target.isFile()) {
                throw new IOException("The selected skin file is no longer available in the Skins folder.");
            }

            if (!target.delete()) {
                throw new IOException("The skin file could not be deleted. It may have already been removed or may be locked by another program.");
            }

            if (selection.equals(selectedSkin)) {
                selectedSkin = DEFAULT_SKIN;
                if (listener != null) {
                    listener.skinSelected(selectedSkin);
                }
            }

            statusLabel.setText("Deleted: " + skinFile.getName());
            refreshSkins();
        } catch (Exception e) {
            String message = e.getMessage() == null ? e.toString() : e.getMessage();
            JOptionPane.showMessageDialog(
                this,
                "Could not delete the skin.\n\n" + message,
                "Skin Delete Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void fetchSkin() {
        if (playerName.length() == 0) {
            JOptionPane.showMessageDialog(this, "Enter a Minecraft username in the launcher first.", "Skin Fetch Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!playerName.matches("[A-Za-z0-9_]{1,16}")) {
            JOptionPane.showMessageDialog(this, "The launcher username is not a valid Minecraft username.", "Skin Fetch Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        fetchButton.setEnabled(false);
        statusLabel.setText("Fetching skin for " + playerName + "...");

        Thread worker = new Thread(new Runnable() {
            public void run() {
                String savedName = null;
                String error = null;
                try {
                    savedName = downloadPlayerSkin(playerName);
                } catch (Exception e) {
                    error = e.getMessage() == null ? e.toString() : e.getMessage();
                }

                final String resultName = savedName;
                final String resultError = error;
                javax.swing.SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        fetchButton.setEnabled(true);
                        if (resultName != null) {
                            selectedSkin = resultName;
                            if (listener != null) {
                                listener.skinSelected(selectedSkin);
                            }
                            statusLabel.setText("Fetched and selected " + resultName);
                            refreshSkins();
                        } else {
                            statusLabel.setText("Skin fetch failed.");
                            JOptionPane.showMessageDialog(SkinWindow.this,
                                resultError == null ? "The skin could not be downloaded." : resultError,
                                "Skin Fetch Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });
            }
        }, "9xCraft Skin Fetch");
        worker.setDaemon(true);
        worker.start();
    }

    private String downloadPlayerSkin(String username) throws Exception {
        String encodedName = URLEncoder.encode(username, "UTF-8");
        URL skinUrl = new URL("http://9xcraft.org/version-relay.php?action=skin&username=" + encodedName);
        HttpURLConnection connection = (HttpURLConnection)skinUrl.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(25000);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 9xCraftLauncher");
        connection.setRequestProperty("Accept", "image/png,*/*");
        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) throw new IOException("9xCraft skin relay returned HTTP " + status + ".");
            String relayMode = connection.getHeaderField("X-9xCraft-Relay-Mode");
            if (relayMode != null && !"skin".equalsIgnoreCase(relayMode)) throw new IOException("The response was not a skin relay result.");
            String contentType = connection.getContentType();
            if (contentType != null && contentType.toLowerCase(Locale.ENGLISH).indexOf("image/png") < 0)
                throw new IOException("The 9xCraft skin relay did not return a PNG image.");
            String actualName = connection.getHeaderField("X-9xCraft-Player-Name");
            if (actualName == null || actualName.trim().length() == 0) actualName = username;
            ByteArrayOutputStream data = new ByteArrayOutputStream();
            InputStream input = connection.getInputStream();
            try {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (data.size() + count > 4 * 1024 * 1024) throw new IOException("The skin image exceeded the 4 MB limit.");
                    data.write(buffer, 0, count);
                }
            } finally { input.close(); }
            byte[] png = data.toByteArray();
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(png));
            if (image == null || image.getWidth() != 64 || (image.getHeight() != 64 && image.getHeight() != 32))
                throw new IOException("The 9xCraft skin relay returned an unsupported skin image.");
            return saveDownloadedSkin(actualName, png);
        } finally { connection.disconnect(); }
    }

    private String saveDownloadedSkin(String actualName, byte[] pngData) throws IOException {
        if (!skinsDirectory.exists() && !skinsDirectory.mkdirs()) throw new IOException("Could not create the Skins folder.");
        String fileName = actualName == null ? "skin.png" : actualName.trim().replaceAll("[^A-Za-z0-9._-]", "_") + ".png";
        if (fileName.length() == 0 || ".png".equalsIgnoreCase(fileName)) fileName = "skin.png";
        File destination = new File(skinsDirectory, fileName);
        File temporary = new File(skinsDirectory, fileName + ".download.tmp");
        FileOutputStream output = new FileOutputStream(temporary);
        try { output.write(pngData); output.flush(); } finally { output.close(); }
        if (destination.exists() && !destination.delete()) { temporary.delete(); throw new IOException("Could not replace the existing skin file " + fileName + "."); }
        if (!temporary.renameTo(destination)) { temporary.delete(); throw new IOException("Could not finish saving " + fileName + " in the Skins folder."); }
        return fileName;
    }

    private byte[] readBytes(InputStream input, int limit) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > limit) {
                    throw new IOException("The downloaded skin image is larger than the allowed size.");
                }
                output.write(buffer, 0, count);
            }
        } finally {
            input.close();
        }
        return output.toByteArray();
    }
}

class ModSupport {

    private static class EntrySource {
        ZipFile archive;
        ZipEntry entry;

        EntrySource(ZipFile archive, ZipEntry entry) {
            this.archive = archive;
            this.entry = entry;
        }
    }

    public static File getMinecraftDirectory(File versionDirectory) {
        return new File(versionDirectory, ".minecraft");
    }

    public static File getModsDirectory(File versionDirectory) {
        return new File(getMinecraftDirectory(versionDirectory), "mods");
    }

    private static File getLegacyJarModsDirectory(File versionDirectory) {
        return new File(getMinecraftDirectory(versionDirectory), "jar-mods");
    }

    private static File getLegacyJarModsMarker(File modsDirectory) {
        File minecraftDirectory = modsDirectory.getParentFile();
        File cacheDirectory = new File(minecraftDirectory, "mod-cache");
        return new File(cacheDirectory, "legacy-jar-mods.list");
    }

    public static void prepareDirectories(File versionDirectory) throws IOException {
        File minecraftDirectory = getMinecraftDirectory(versionDirectory);
        File modsDirectory = getModsDirectory(versionDirectory);

        if (!minecraftDirectory.exists() && !minecraftDirectory.mkdirs()) {
            throw new IOException("Could not create Minecraft directory: " + minecraftDirectory.getAbsolutePath());
        }
        if (!modsDirectory.exists() && !modsDirectory.mkdirs()) {
            throw new IOException("Could not create mods directory: " + modsDirectory.getAbsolutePath());
        }

        restoreHiddenJarPatchArchives(modsDirectory);
        migrateLegacyJarMods(versionDirectory, modsDirectory);
    }

    private static void migrateLegacyJarMods(File versionDirectory, File modsDirectory) throws IOException {
        File legacyDirectory = getLegacyJarModsDirectory(versionDirectory);
        if (!legacyDirectory.isDirectory()) {
            return;
        }

        File[] oldArchives = listModArchives(legacyDirectory);
        for (int i = 0; i < oldArchives.length; i++) {
            File source = oldArchives[i];
            File target = chooseMigrationTarget(modsDirectory, source.getName());

            copyFile(source, target);
            appendLegacyJarModMarker(modsDirectory, target.getName());

            if (!source.delete()) {
                throw new IOException("Could not finish moving legacy JAR mod: " + source.getAbsolutePath());
            }
        }

        File[] remaining = legacyDirectory.listFiles();
        if (remaining != null && remaining.length == 0) {
            legacyDirectory.delete();
        }
    }

    private static File chooseMigrationTarget(File modsDirectory, String originalName) {
        File target = new File(modsDirectory, originalName);
        if (!target.exists()) {
            return target;
        }

        int dot = originalName.lastIndexOf('.');
        String base = dot > 0 ? originalName.substring(0, dot) : originalName;
        String extension = dot > 0 ? originalName.substring(dot) : "";
        int number = 1;

        do {
            target = new File(modsDirectory, base + "-from-jar-mods" + (number == 1 ? "" : "-" + number) + extension);
            number++;
        } while (target.exists());

        return target;
    }

    private static void copyFile(File source, File destination) throws IOException {
        InputStream input = new BufferedInputStream(new FileInputStream(source));
        OutputStream output = new BufferedOutputStream(new FileOutputStream(destination));
        try {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
        } finally {
            try { input.close(); } catch (IOException ignored) {}
            output.close();
        }
        destination.setLastModified(source.lastModified());
    }

    private static void appendLegacyJarModMarker(File modsDirectory, String fileName) throws IOException {
        File marker = getLegacyJarModsMarker(modsDirectory);
        File parent = marker.getParentFile();
        if (!parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create mod cache directory: " + parent.getAbsolutePath());
        }

        BufferedWriter writer = new BufferedWriter(new FileWriter(marker, true));
        try {
            writer.write(fileName);
            writer.newLine();
        } finally {
            writer.close();
        }
    }

    private static boolean isMarkedJarMod(File file, File modsDirectory) {
        File marker = getLegacyJarModsMarker(modsDirectory);
        if (!marker.isFile()) {
            return false;
        }

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(marker));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().equals(file.getName())) {
                    return true;
                }
            }
        } catch (IOException ignored) {
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (IOException ignored) {}
            }
        }
        return false;
    }

    public static boolean usesExternalModLoaderMods(String versionName) {
        String value = versionName == null ? "" : versionName.toLowerCase();

        if (value.indexOf("1.5.1") >= 0 || value.indexOf("1.5.2") >= 0 || value.indexOf("b1.5_01") >= 0 || value.indexOf("beta 1.5_01") >= 0) {
            return true;
        }

        return false;
    }

    public static boolean usesForgeLibraryMirror(String versionName) {
        String value = versionName == null ? "" : versionName.toLowerCase();
        if (value.indexOf("release") < 0) {
            return false;
        }
        return value.indexOf("1.5.0") >= 0 || value.indexOf("1.5.1") >= 0 || value.indexOf("1.5.2") >= 0 || value.indexOf("release 1.5") >= 0;
    }

    private static File[] listModArchives(File modsDirectory) {
        File[] files = modsDirectory.listFiles(new FileFilter() {
            public boolean accept(File file) {
                if (!file.isFile()) {
                    return false;
                }
                String name = file.getName().toLowerCase();
                return name.endsWith(".jar") || name.endsWith(".zip");
            }
        });

        if (files == null) {
            return new File[0];
        }

        java.util.Arrays.sort(files, new java.util.Comparator() {
            public int compare(Object first, Object second) {
                return ((File)first).getName().compareToIgnoreCase(((File)second).getName());
            }
        });

        return files;
    }

    private static boolean isJarPatchArchive(File archive, File modsDirectory) {
        if (isMarkedJarMod(archive, modsDirectory)) {
            return true;
        }

        ZipFile zip = null;
        try {
            zip = new ZipFile(archive);
            Enumeration entries = zip.entries();
            boolean hasFml = false;
            boolean hasForgePackage = false;
            boolean hasMinecraftCoreClass = false;

            while (entries.hasMoreElements()) {
                ZipEntry entry = (ZipEntry)entries.nextElement();
                String name = entry.getName().replace('\\', '/').toLowerCase();

                if (name.startsWith("cpw/mods/fml/")) {
                    hasFml = true;
                }
                if (name.startsWith("net/minecraftforge/")) {
                    hasForgePackage = true;
                }
                if (name.equals("net/minecraft/client/minecraft.class") ||
                    name.equals("net/minecraft/client/minecraftapplet.class") ||
                    name.equals("net/minecraft/server/minecraftserver.class")) {
                    hasMinecraftCoreClass = true;
                }
            }

            return hasFml || (hasForgePackage && hasMinecraftCoreClass);
        } catch (IOException ignored) {
            return false;
        } finally {
            if (zip != null) {
                try { zip.close(); } catch (IOException ignored) {}
            }
        }
    }

    private static final String HIDDEN_PATCH_SUFFIX = ".9xcraft-hidden";

    public static int hideJarPatchArchives(File modsDirectory) throws IOException {
        File[] archives = listModArchives(modsDirectory);
        int hiddenCount = 0;

        try {
            for (int i = 0; i < archives.length; i++) {
                File archive = archives[i];
                if (!isJarPatchArchive(archive, modsDirectory)) {
                    continue;
                }

                File hiddenFile = new File(modsDirectory, archive.getName() + HIDDEN_PATCH_SUFFIX);
                if (hiddenFile.exists() || !archive.renameTo(hiddenFile)) {
                    throw new IOException("Could not temporarily hide JAR patch archive from the external mods scan: " + archive.getName());
                }
                hiddenCount++;
            }
        } catch (IOException e) {
            restoreHiddenJarPatchArchives(modsDirectory);
            throw e;
        }

        return hiddenCount;
    }

    public static void restoreHiddenJarPatchArchives(File modsDirectory) {
        if (modsDirectory == null || !modsDirectory.isDirectory()) {
            return;
        }

        File[] files = modsDirectory.listFiles();
        if (files == null) {
            return;
        }

        for (int i = 0; i < files.length; i++) {
            File hiddenFile = files[i];
            String name = hiddenFile.getName();
            if (!hiddenFile.isFile() || !name.endsWith(HIDDEN_PATCH_SUFFIX)) {
                continue;
            }

            String originalName = name.substring(0, name.length() - HIDDEN_PATCH_SUFFIX.length());
            File originalFile = new File(modsDirectory, originalName);
            if (originalFile.exists()) {
                originalFile = chooseMigrationTarget(modsDirectory, originalName);
            }

            hiddenFile.renameTo(originalFile);
        }
    }

    public static File[] listExternalMods(File modsDirectory) {
        File[] archives = listModArchives(modsDirectory);
        List external = new ArrayList();

        for (int i = 0; i < archives.length; i++) {
            if (!isJarPatchArchive(archives[i], modsDirectory)) {
                external.add(archives[i]);
            }
        }

        return (File[])external.toArray(new File[external.size()]);
    }

    public static File prepareClientJar(File originalJar, File versionDirectory, String versionName) throws IOException {
        prepareDirectories(versionDirectory);

        File modsDirectory = getModsDirectory(versionDirectory);
        File[] archives = listModArchives(modsDirectory);
        boolean externalModsSupported = usesExternalModLoaderMods(versionName);
        List mergeArchives = new ArrayList();

        for (int i = 0; i < archives.length; i++) {
            if (!externalModsSupported || isJarPatchArchive(archives[i], modsDirectory)) {
                mergeArchives.add(archives[i]);
            }
        }

        if (mergeArchives.size() == 0) {
            return originalJar;
        }

        Collections.sort(mergeArchives, new java.util.Comparator() {
            public int compare(Object first, Object second) {
                return ((File)first).getName().compareToIgnoreCase(((File)second).getName());
            }
        });

        File cacheDirectory = new File(getMinecraftDirectory(versionDirectory), "mod-cache");
        if (!cacheDirectory.exists() && !cacheDirectory.mkdirs()) {
            throw new IOException("Could not create mod cache directory: " + cacheDirectory.getAbsolutePath());
        }

        File outputJar = new File(cacheDirectory, "client-modded.jar");
        File stampFile = new File(cacheDirectory, "client-modded.stamp");
        String stamp = makeStamp(originalJar, mergeArchives);

        if (outputJar.isFile() && stampFile.isFile() && readTextFile(stampFile).equals(stamp)) {
            return outputJar;
        }

        File temporaryJar = new File(cacheDirectory, "client-modded.tmp");
        mergeArchives(originalJar, mergeArchives, temporaryJar);

        if (outputJar.exists() && !outputJar.delete()) {
            temporaryJar.delete();
            throw new IOException("Could not replace the cached modded client JAR.");
        }
        if (!temporaryJar.renameTo(outputJar)) {
            temporaryJar.delete();
            throw new IOException("Could not finish creating the modded client JAR.");
        }

        writeTextFile(stampFile, stamp);
        return outputJar;
    }

    public static URL[] getModUrls(File modsDirectory) throws IOException {
        File[] mods = listExternalMods(modsDirectory);
        URL[] urls = new URL[mods.length];
        for (int i = 0; i < mods.length; i++) {
            urls[i] = mods[i].toURI().toURL();
        }
        return urls;
    }

    public static String appendModsToClassPath(String classPath, File modsDirectory, String separator) {
        File[] mods = listExternalMods(modsDirectory);
        StringBuffer result = new StringBuffer(classPath == null ? "" : classPath);
        for (int i = 0; i < mods.length; i++) {
            if (result.length() > 0) {
                result.append(separator);
            }
            result.append(mods[i].getAbsolutePath());
        }
        return result.toString();
    }

    private static String makeStamp(File originalJar, List archives) {
        StringBuffer stamp = new StringBuffer();
        stamp.append(originalJar.getAbsolutePath()).append('|');
        stamp.append(originalJar.length()).append('|').append(originalJar.lastModified()).append('\n');

        for (int i = 0; i < archives.size(); i++) {
            File file = (File)archives.get(i);
            stamp.append(file.getName()).append('|');
            stamp.append(file.length()).append('|').append(file.lastModified()).append('\n');
        }

        return stamp.toString();
    }

    private static void mergeArchives(File originalJar, List mods, File outputFile) throws IOException {
        List openedArchives = new ArrayList();
        TreeMap entries = new TreeMap();
        ZipOutputStream output = null;

        try {
            ZipFile base = new ZipFile(originalJar);
            openedArchives.add(base);
            addArchiveEntries(entries, base, false);

            for (int i = 0; i < mods.size(); i++) {
                File modFile = (File)mods.get(i);
                ZipFile modArchive;
                try {
                    modArchive = new ZipFile(modFile);
                } catch (IOException e) {
                    throw new IOException("Could not read mod archive " + modFile.getName() + ": " + e.getMessage());
                }
                openedArchives.add(modArchive);
                addArchiveEntries(entries, modArchive, true);
            }

            output = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outputFile)));
            byte[] buffer = new byte[8192];

            for (Object keyObject : entries.keySet()) {
                String name = (String)keyObject;
                EntrySource source = (EntrySource)entries.get(name);
                ZipEntry destination = new ZipEntry(name);

                if (source.entry.getTime() >= 0) {
                    destination.setTime(source.entry.getTime());
                }

                output.putNextEntry(destination);

                if (!source.entry.isDirectory()) {
                    InputStream input = new BufferedInputStream(source.archive.getInputStream(source.entry));
                    try {
                        int count;
                        while ((count = input.read(buffer)) != -1) {
                            output.write(buffer, 0, count);
                        }
                    } finally {
                        input.close();
                    }
                }

                output.closeEntry();
            }

            output.finish();
        } finally {
            if (output != null) {
                try { output.close(); } catch (IOException ignored) {}
            }
            for (int i = openedArchives.size() - 1; i >= 0; i--) {
                try { ((ZipFile)openedArchives.get(i)).close(); } catch (IOException ignored) {}
            }
        }
    }

    private static void addArchiveEntries(Map entries, ZipFile archive, boolean modArchive) throws IOException {
        Enumeration enumeration = archive.entries();
        while (enumeration.hasMoreElements()) {
            ZipEntry entry = (ZipEntry)enumeration.nextElement();
            String name = entry.getName();

            if (name == null || name.length() == 0 || name.startsWith("/")) {
                continue;
            }
            if (name.indexOf("../") >= 0 || name.equals("..")) {
                continue;
            }
            if (isSignatureFile(name)) {
                continue;
            }
            if (modArchive && name.equalsIgnoreCase("META-INF/MANIFEST.MF")) {
                continue;
            }

            entries.put(name, new EntrySource(archive, entry));
        }
    }

    private static boolean isSignatureFile(String name) {
        String upper = name.toUpperCase();
        if (!upper.startsWith("META-INF/")) {
            return false;
        }

        String leaf = upper.substring("META-INF/".length());
        if (leaf.indexOf('/') >= 0) {
            return false;
        }

        return leaf.endsWith(".SF") || leaf.endsWith(".RSA") || leaf.endsWith(".DSA") ||
               leaf.endsWith(".EC") || leaf.startsWith("SIG-");
    }

    private static String readTextFile(File file) throws IOException {
        FileInputStream input = new FileInputStream(file);
        try {
            ByteArrayOutputStreamCompat output = new ByteArrayOutputStreamCompat();
            byte[] buffer = new byte[1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), "UTF-8");
        } finally {
            input.close();
        }
    }

    private static void writeTextFile(File file, String text) throws IOException {
        FileOutputStream output = new FileOutputStream(file);
        try {
            output.write(text.getBytes("UTF-8"));
        } finally {
            output.close();
        }
    }

    private static class ByteArrayOutputStreamCompat extends java.io.ByteArrayOutputStream {
    }
}

final class LauncherResources {
    private static final Map<String, Image> images = new HashMap<String, Image>();
    private static final Map<String, ImageIcon> icons = new HashMap<String, ImageIcon>();
    private static final Map<String, ImageIcon> scaledIcons = new HashMap<String, ImageIcon>();
    private static boolean preloadStarted;
    private static AssetLoader assetLoader;
    private static boolean assetLoadAttempted;
    private static String assetLoadError;
    private static final Map<String, String> textureModes = new HashMap<String, String>();
    private static final String[] CUSTOM_TEXTURE_NAMES = { "1.png", "3.png", "0.png", "2.png" };

    private static final String[] STARTUP_IMAGES = {
        "/1.png",
        "/3.png",
        "/0.png",
        "/2.png",
        "/17.png",
        "/header.png",
        "/stone_box.jpg",
        "/launch_button.jpg",
        "/launch_button_hover.jpg",
        "/launch_button_pressed.jpg",
        "/pointless.png",
        "/pointlessdown.png",
        "/linkbutton.png",
        "/linkbuttondown.png",
        "/Yumiko.png",
        "/websiteinfo.png",
        "/config.png",
        "/download.png",
        "/steve.png",
        "/gamemodetext.png",
        "/single.jpg",
        "/single_hover.jpg",
        "/single_pressed.jpg",
        "/multi.jpg",
        "/multi_hover.jpg",
        "/multi_pressed.jpg"
    };

    private LauncherResources() {}

    public static synchronized void initialize() throws IOException {
        if (assetLoader != null) return;
        if (assetLoadError != null) throw new IOException(assetLoadError);
        assetLoadAttempted = true;

        File pakFile = findAssetPackFile();
        if (pakFile == null) {
            assetLoadError = "assets.pak was not found beside the launcher or inside the launcher JAR.";
            throw new IOException(assetLoadError);
        }

        AssetLoader loader = new AssetLoader();
        try {
            loader.load(pakFile);
            if (loader.getEntryCount() <= 0) {
                throw new IOException("assets.pak contains no assets.");
            }
            assetLoader = loader;
            System.out.println("9xCraft assets: loaded " + loader.getEntryCount() +
                " entries from " + loader.getSourceFile().getAbsolutePath());
        } catch (IOException e) {
            assetLoadError = e.getMessage() == null ? e.toString() : e.getMessage();
            throw e;
        }
    }

    private static File findAssetPackFile() throws IOException {
        File launcherDirectory = NineXCraftLauncher.getLauncherDirectory();
        File besideLauncher = new File(launcherDirectory, "assets.pak");
        if (besideLauncher.isFile()) return besideLauncher;

        File workingDirectory = new File(System.getProperty("user.dir", "."), "assets.pak");
        if (workingDirectory.isFile()) return workingDirectory;

        InputStream embedded = NineXCraftLauncher.class.getResourceAsStream("/assets.pak");
        if (embedded == null) return null;

        File temporaryPak = File.createTempFile("9xcraft-assets-", ".pak");
        temporaryPak.deleteOnExit();
        FileOutputStream output = null;
        try {
            output = new FileOutputStream(temporaryPak);
            byte[] buffer = new byte[8192];
            int count;
            while ((count = embedded.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            output.flush();
        } finally {
            try { embedded.close(); } catch (IOException ignored) {}
            if (output != null) try { output.close(); } catch (IOException ignored) {}
        }
        return temporaryPak;
    }

    private static synchronized AssetLoader getAssetLoader() {
        if (assetLoader != null) return assetLoader;
        if (assetLoadAttempted) return null;
        try {
            initialize();
        } catch (IOException e) {
            if (assetLoadError == null) {
                assetLoadError = e.getMessage() == null ? e.toString() : e.getMessage();
            }
            System.err.println("9xCraft assets: " + assetLoadError);
        }
        return assetLoader;
    }

    public static synchronized InputStream getAssetStream(String path) {
        byte[] bytes = getAssetBytes(path);
        return bytes == null ? null : new ByteArrayInputStream(bytes);
    }

    public static synchronized byte[] getAssetBytes(String path) {
        AssetLoader loader = getAssetLoader();
        return loader == null ? null : loader.getBytes(path);
    }

    public static synchronized Sequence getMidi(String path) {
        AssetLoader loader = getAssetLoader();
        return loader == null ? null : loader.getMidi(path);
    }

    private static String normalizePath(String path) {
        if (path == null || path.length() == 0) {
            return "/";
        }
        return path.charAt(0) == '/' ? path : "/" + path;
    }

    public static synchronized Image getImage(String path) {
        String key = normalizePath(path);
        if (images.containsKey(key)) {
            return images.get(key);
        }

        File override = getTextureOverrideFile(key);
        if (override != null && override.isFile()) {
            try {
                BufferedImage custom = ImageIO.read(override);
                if (custom != null) {
                    images.put(key, custom);
                    return custom;
                }
            } catch (Exception ignored) {}
        }

        AssetLoader loader = getAssetLoader();
        BufferedImage packed = loader == null ? null : loader.getImage(key);
        if (packed != null) {
            images.put(key, packed);
            return packed;
        }

        URL resource = LauncherResources.class.getResource(key);
        if (resource == null) {
            images.put(key, null);
            return null;
        }

        Image image = Toolkit.getDefaultToolkit().getImage(resource);
        images.put(key, image);
        return image;
    }

    private static File getTextureOverrideFile(String key) {
        String name = key.substring(key.lastIndexOf('/') + 1);
        if (!("0.png".equals(name) || "1.png".equals(name) || "2.png".equals(name) || "3.png".equals(name))) return null;
        String base = name.substring(0, name.lastIndexOf('.'));
        File directory = new File(NineXCraftLauncher.getLauncherDirectory(), "Tex");
        File png = new File(directory, base + ".png");
        if (png.isFile()) return png;
        File jpg = new File(directory, base + ".jpg");
        if (jpg.isFile()) return jpg;
        File jpeg = new File(directory, base + ".jpeg");
        if (jpeg.isFile()) return jpeg;
        return null;
    }

    public static String[] getCustomTextureNames() {
        return (String[])CUSTOM_TEXTURE_NAMES.clone();
    }

    public static synchronized String getTextureDisplayMode(String fileName) {
        String name = fileName == null ? "" : fileName.substring(fileName.lastIndexOf('/') + 1);
        String mode = textureModes.get(name);
        return mode == null ? "tile" : mode;
    }

    public static synchronized void setTextureDisplayMode(String fileName, String mode) {
        String name = fileName == null ? "" : fileName.substring(fileName.lastIndexOf('/') + 1);
        String value = mode == null ? "tile" : mode.trim().toLowerCase(Locale.ENGLISH);
        if (!("stretch".equals(value) || "fit".equals(value) || "crop".equals(value) ||
              "slice".equals(value) || "tile".equals(value))) value = "tile";
        textureModes.put(name, value);
    }

    public static boolean isTileable(Image image) {
        if (image == null) return false;
        int width = image.getWidth(null);
        int height = image.getHeight(null);
        return width > 0 && width == height && width % 8 == 0;
    }

    public static void paintTexture(Graphics graphics, Image image, String resourcePath, Component observer) {
        if (graphics == null || image == null || observer == null) return;
        int width = observer.getWidth();
        int height = observer.getHeight();
        int sourceWidth = image.getWidth(observer);
        int sourceHeight = image.getHeight(observer);
        if (sourceWidth <= 0 || sourceHeight <= 0) {
            ImageIcon loaded = new ImageIcon(image);
            sourceWidth = loaded.getIconWidth();
            sourceHeight = loaded.getIconHeight();
        }
        if (width <= 0 || height <= 0 || sourceWidth <= 0 || sourceHeight <= 0) return;
        String mode = getTextureDisplayMode(resourcePath);
        if ("tile".equals(mode)) {
            if (sourceWidth != sourceHeight || sourceWidth % 8 != 0) mode = "fit";
            else {
                int tileWidth = Math.max(1, ZoomSupport.scale(sourceWidth));
                int tileHeight = Math.max(1, ZoomSupport.scale(sourceHeight));
                for (int x = 0; x < width; x += tileWidth)
                    for (int y = 0; y < height; y += tileHeight)
                        graphics.drawImage(image, x, y, tileWidth, tileHeight, observer);
                return;
            }
        }
        if ("stretch".equals(mode)) {
            graphics.drawImage(image, 0, 0, width, height, observer);
            return;
        }
        if ("crop".equals(mode)) {
            double scale = Math.max(width / (double)sourceWidth, height / (double)sourceHeight);
            int drawWidth = Math.max(width, (int)Math.ceil(sourceWidth * scale));
            int drawHeight = Math.max(height, (int)Math.ceil(sourceHeight * scale));
            graphics.drawImage(image, (width - drawWidth) / 2, (height - drawHeight) / 2, drawWidth, drawHeight, observer);
            return;
        }
        if ("slice".equals(mode)) {
            paintNineSlice(graphics, image, sourceWidth, sourceHeight, width, height, observer);
            return;
        }
        double scale = Math.min(width / (double)sourceWidth, height / (double)sourceHeight);
        int drawWidth = Math.max(1, (int)Math.round(sourceWidth * scale));
        int drawHeight = Math.max(1, (int)Math.round(sourceHeight * scale));
        graphics.drawImage(image, (width - drawWidth) / 2, (height - drawHeight) / 2, drawWidth, drawHeight, observer);
    }

    private static void paintNineSlice(Graphics graphics, Image image, int sourceWidth, int sourceHeight,
                                       int targetWidth, int targetHeight, Component observer) {
        int sourceBorderX = Math.max(1, sourceWidth / 3);
        int sourceBorderY = Math.max(1, sourceHeight / 3);
        int sourceRight = sourceWidth - sourceBorderX;
        int sourceBottom = sourceHeight - sourceBorderY;
        int targetBorderX = Math.min(targetWidth / 2, Math.max(1, ZoomSupport.scale(sourceBorderX)));
        int targetBorderY = Math.min(targetHeight / 2, Math.max(1, ZoomSupport.scale(sourceBorderY)));
        int[] dx = { 0, targetBorderX, targetWidth - targetBorderX, targetWidth };
        int[] dy = { 0, targetBorderY, targetHeight - targetBorderY, targetHeight };
        int[] sx = { 0, sourceBorderX, sourceRight, sourceWidth };
        int[] sy = { 0, sourceBorderY, sourceBottom, sourceHeight };
        for (int row = 0; row < 3; row++) for (int column = 0; column < 3; column++) {
            if (dx[column + 1] > dx[column] && dy[row + 1] > dy[row] &&
                sx[column + 1] > sx[column] && sy[row + 1] > sy[row]) {
                graphics.drawImage(image, dx[column], dy[row], dx[column + 1], dy[row + 1],
                    sx[column], sy[row], sx[column + 1], sy[row + 1], observer);
            }
        }
    }

    public static Image getStoneImage(boolean darkMode) {
        if (darkMode) {
            Image darkStone = getImage("/2.png");
            if (darkStone != null) return darkStone;
        }
        return getImage("/0.png");
    }

    public static Image getIconImage(String path) {
        ImageIcon icon = getIcon(path);
        return icon == null ? null : icon.getImage();
    }

    public static ImageIcon getIcon(String path) {
        String key = normalizePath(path);
        synchronized (LauncherResources.class) {
            if (icons.containsKey(key)) {
                return icons.get(key);
            }
        }

        Image image = getImage(key);
        if (image == null) {
            synchronized (LauncherResources.class) {
                if (!icons.containsKey(key)) {
                    icons.put(key, null);
                }
                return icons.get(key);
            }
        }

        ImageIcon icon = new ImageIcon(image);
        synchronized (LauncherResources.class) {
            if (!icons.containsKey(key)) {
                icons.put(key, icon);
            }
            return icons.get(key);
        }
    }

    public static ImageIcon getScaledIcon(String path) {
        String key = normalizePath(path) + "|" + ZoomSupport.getMode();
        synchronized (LauncherResources.class) {
            if (scaledIcons.containsKey(key)) {
                return scaledIcons.get(key);
            }
        }

        ImageIcon icon = getIcon(path);
        ImageIcon scaled = icon == null ? null : ZoomSupport.scaleImageIcon(icon);
        synchronized (LauncherResources.class) {
            if (!scaledIcons.containsKey(key)) {
                scaledIcons.put(key, scaled);
            }
            return scaledIcons.get(key);
        }
    }

    public static synchronized void preloadStartupImages() {
        if (preloadStarted) {
            return;
        }
        preloadStarted = true;

        Thread loader = new Thread(new Runnable() {
            public void run() {
                Toolkit toolkit = Toolkit.getDefaultToolkit();
                for (int i = 0; i < STARTUP_IMAGES.length; i++) {
                    Image image = getImage(STARTUP_IMAGES[i]);
                    if (image != null) {
                        toolkit.prepareImage(image, -1, -1, null);
                    }
                }
            }
        }, "9xCraft Image Preloader");
        loader.setDaemon(true);
        loader.setPriority(Thread.MIN_PRIORITY);
        loader.start();
    }
}

class LauncherTextureWindow extends JDialog {
    private final NineXCraftLauncher launcher;
    private final File textureDirectory;
    private JPanel textureFooter;
    private final ButtonGroup textureSelectionGroup = new ButtonGroup();
    private final ButtonGroup displayModeGroup = new ButtonGroup();
    private final Map<String, JRadioButton> displayModeButtons = new LinkedHashMap<String, JRadioButton>();
    private JRadioButton tileModeButton;
    private String selectedTextureFile = "1.png";
    private JPanel textureRow;

    LauncherTextureWindow(NineXCraftLauncher parent) {
        super(parent, " ", true);
        launcher = parent;
        textureDirectory = new File(NineXCraftLauncher.getLauncherDirectory(), "Tex");
        setSize(ZoomSupport.scaleDimension(new Dimension(690, 350)));
        setResizable(false);
        setLocationRelativeTo(parent);

        JPanel background = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                String stonePath = DarkMode.isEnabled() ? "/2.png" : "/0.png";
                LauncherResources.paintTexture(g, LauncherResources.getStoneImage(DarkMode.isEnabled()), stonePath, this);
                Image shadow = LauncherResources.getImage("/17.png");
                if (shadow != null) {
                    int shadowHeight = Math.min(getHeight() / 4, ZoomSupport.scale(Math.max(1, shadow.getHeight(null))));
                    g.drawImage(shadow, 0, 0, getWidth(), shadowHeight,
                        0, shadow.getHeight(null), shadow.getWidth(null), 0, this);
                }
            }

            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                Image shadow = LauncherResources.getImage("/17.png");
                if (shadow != null && textureFooter != null) {
                    int shadowHeight = Math.min(getHeight() / 4,
                        ZoomSupport.scale(Math.max(1, shadow.getHeight(null))));
                    int stoneBottom = textureFooter.getY();
                    if (shadowHeight > 0) {
                        int shadowTop = Math.max(0, stoneBottom - shadowHeight);
                        g.drawImage(shadow, 0, shadowTop, getWidth(), stoneBottom,
                            0, 0, shadow.getWidth(null), shadow.getHeight(null), this);
                    }
                }
            }
        };
        background.setOpaque(false);

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, ZoomSupport.scale(7), ZoomSupport.scale(5)));
        modePanel.setOpaque(false);
        JLabel modeLabel = new JLabel("Display mode:");
        modeLabel.setForeground(Color.WHITE);
        modePanel.add(modeLabel);
        addDisplayModeButton(modePanel, "Stretch", "stretch");
        addDisplayModeButton(modePanel, "Fit", "fit");
        addDisplayModeButton(modePanel, "Crop", "crop");
        addDisplayModeButton(modePanel, "Slice", "slice");
        tileModeButton = addDisplayModeButton(modePanel, "Tile", "tile");

        textureRow = new JPanel(new GridLayout(1, 4, ZoomSupport.scale(6), 0));
        textureRow.setOpaque(false);
        textureRow.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(8), ZoomSupport.scale(8), ZoomSupport.scale(8), ZoomSupport.scale(8)));
        textureRow.add(createTextureColumn("1.png", "/1.png"));
        textureRow.add(createTextureColumn("3.png", "/3.png"));
        textureRow.add(createTextureColumn("0.png", "/0.png"));
        textureRow.add(createTextureColumn("2.png", "/2.png"));

        textureFooter = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                String grassPath = DarkMode.isEnabled() ? "/3.png" : "/1.png";
                LauncherResources.paintTexture(g, LauncherResources.getImage(grassPath), grassPath, this);
            }
        };
        textureFooter.setOpaque(false);
        JLabel note = new JLabel("You can only use .png or .jpg images. In order to tile them, they must be dividable by 8.", SwingConstants.CENTER);
        note.setForeground(Color.WHITE);
        note.setFont(note.getFont().deriveFont(Font.BOLD));
        FontMetrics noteMetrics = note.getFontMetrics(note.getFont());
        note.setPreferredSize(new Dimension(note.getPreferredSize().width,
            noteMetrics.getHeight() + ZoomSupport.scale(4)));
        textureFooter.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(3), ZoomSupport.scale(4), ZoomSupport.scale(3), ZoomSupport.scale(4)));
        textureFooter.add(note, BorderLayout.CENTER);

        background.add(modePanel, BorderLayout.NORTH);
        background.add(textureRow, BorderLayout.CENTER);
        background.add(textureFooter, BorderLayout.SOUTH);
        setContentPane(background);
        updateDisplayModeControls();
    }

    private JRadioButton addDisplayModeButton(JPanel panel, String label, final String mode) {
        final JRadioButton button = new JRadioButton(label);
        button.setForeground(Color.WHITE);
        button.setOpaque(false);
        button.setFocusable(false);
        displayModeGroup.add(button);
        displayModeButtons.put(mode, button);
        panel.add(button);
        button.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!button.isSelected()) return;
                if ("tile".equals(mode) && !LauncherResources.isTileable(
                    LauncherResources.getImage("/" + selectedTextureFile))) return;
                LauncherResources.setTextureDisplayMode(selectedTextureFile, mode);
                launcher.saveOptions();
                launcher.getContentPane().repaint();
                launcher.repaint();
                textureRow.repaint();
            }
        });
        return button;
    }

    private JPanel createTextureColumn(final String fileName, final String resourcePath) {
        JPanel column = new JPanel(new BorderLayout(0, ZoomSupport.scale(5)));
        column.setOpaque(false);
        final JRadioButton textureSelector = new JRadioButton(fileName);
        textureSelector.setForeground(Color.WHITE);
        textureSelector.setOpaque(false);
        textureSelector.setHorizontalAlignment(SwingConstants.CENTER);
        textureSelector.setFocusable(false);
        textureSelectionGroup.add(textureSelector);
        if ("1.png".equals(fileName)) textureSelector.setSelected(true);
        textureSelector.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (textureSelector.isSelected()) {
                    selectedTextureFile = fileName;
                    updateDisplayModeControls();
                }
            }
        });
        column.add(textureSelector, BorderLayout.NORTH);

        JLabel preview = new JLabel();
        preview.setHorizontalAlignment(SwingConstants.CENTER);
        preview.setVerticalAlignment(SwingConstants.CENTER);
        Image image = LauncherResources.getImage(resourcePath);
        if (image != null) {
            int sourceWidth = image.getWidth(null);
            int sourceHeight = image.getHeight(null);
            int previewSize = ZoomSupport.scale(84);
            double ratio = Math.min(previewSize / (double)Math.max(1, sourceWidth),
                previewSize / (double)Math.max(1, sourceHeight));
            int previewWidth = Math.max(1, (int)Math.round(sourceWidth * ratio));
            int previewHeight = Math.max(1, (int)Math.round(sourceHeight * ratio));
            Image scaled = image.getScaledInstance(previewWidth, previewHeight, Image.SCALE_FAST);
            preview.setIcon(new ImageIcon(scaled));
        }
        column.add(preview, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, ZoomSupport.scale(3)));
        buttons.setOpaque(false);
        JButton customize = new JButton("Customize..");
        customize.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { chooseTexture(fileName); }
        });
        JButton reset = new JButton("RESET");
        reset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { resetTexture(fileName); }
        });
        buttons.add(customize);
        buttons.add(reset);
        column.add(buttons, BorderLayout.SOUTH);
        return column;
    }

    private void updateDisplayModeControls() {
        Image image = LauncherResources.getImage("/" + selectedTextureFile);
        boolean tileable = LauncherResources.isTileable(image);
        tileModeButton.setEnabled(tileable);
        String mode = LauncherResources.getTextureDisplayMode(selectedTextureFile);
        if ("tile".equals(mode) && !tileable) {
            mode = "fit";
            LauncherResources.setTextureDisplayMode(selectedTextureFile, mode);
            launcher.saveOptions();
        }
        JRadioButton selectedButton = displayModeButtons.get(mode);
        if (selectedButton == null) selectedButton = displayModeButtons.get("tile");
        if (selectedButton != null) selectedButton.setSelected(true);
    }

    private void chooseTexture(String fileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a PNG or JPG texture");
        chooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File file) {
                if (file.isDirectory()) return true;
                String name = file.getName().toLowerCase(Locale.ENGLISH);
                return name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg");
            }
            public String getDescription() { return "PNG and JPG images (*.png, *.jpg)"; }
        });
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File selected = chooser.getSelectedFile();
        try {
            BufferedImage image = ImageIO.read(selected);
            if (image == null) throw new IOException("The selected file is not a supported PNG or JPG image.");
            if (!textureDirectory.isDirectory() && !textureDirectory.mkdirs()) {
                throw new IOException("Could not create the Tex directory: " + textureDirectory.getAbsolutePath());
            }
            String lowerName = selected.getName().toLowerCase(Locale.ENGLISH);
            String extension = lowerName.endsWith(".png") ? ".png" : ".jpg";
            String base = fileName.substring(0, fileName.lastIndexOf('.'));
            File destination = new File(textureDirectory, base + extension);
            File temporary = new File(textureDirectory, base + extension + ".tmp");
            copyTextureFile(selected, temporary);
            File oldPng = new File(textureDirectory, base + ".png");
            File oldJpg = new File(textureDirectory, base + ".jpg");
            File oldJpeg = new File(textureDirectory, base + ".jpeg");
            if (oldPng.exists() && !oldPng.equals(destination) && !oldPng.delete()) throw new IOException("Could not replace the previous PNG texture.");
            if (oldJpg.exists() && !oldJpg.equals(destination) && !oldJpg.delete()) throw new IOException("Could not replace the previous JPG texture.");
            if (oldJpeg.exists() && !oldJpeg.equals(destination) && !oldJpeg.delete()) throw new IOException("Could not replace the previous JPG texture.");
            if (destination.exists() && !destination.delete()) throw new IOException("Could not replace the existing texture.");
            if (!temporary.renameTo(destination)) {
                temporary.delete();
                throw new IOException("Could not save the selected texture.");
            }
            if ("tile".equals(LauncherResources.getTextureDisplayMode(fileName)) && !LauncherResources.isTileable(image)) {
                LauncherResources.setTextureDisplayMode(fileName, "fit");
            }
            restartAfterTextureChange();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not use that texture.\n\n" + e.getMessage(), "Texture Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copyTextureFile(File source, File destination) throws IOException {
        InputStream input = new BufferedInputStream(new FileInputStream(source));
        OutputStream output = new BufferedOutputStream(new FileOutputStream(destination));
        try {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        } finally {
            try { input.close(); } finally { output.close(); }
        }
    }

    private void resetTexture(String fileName) {
        String base = fileName.substring(0, fileName.lastIndexOf('.'));
        File png = new File(textureDirectory, base + ".png");
        File jpg = new File(textureDirectory, base + ".jpg");
        File jpeg = new File(textureDirectory, base + ".jpeg");
        if ((png.exists() && !png.delete()) || (jpg.exists() && !jpg.delete()) || (jpeg.exists() && !jpeg.delete())) {
            JOptionPane.showMessageDialog(this, "Could not remove the custom texture for " + fileName + ".", "Texture Reset Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LauncherResources.setTextureDisplayMode(fileName, "tile");
        restartAfterTextureChange();
    }

    private void restartAfterTextureChange() {
        launcher.saveOptions();
        dispose();
        if (!launcher.restartLauncherProcess()) {
            JOptionPane.showMessageDialog(launcher, "The texture was saved, but the launcher could not restart. Close and reopen 9xCraft to apply it.", "Launcher Restart", JOptionPane.WARNING_MESSAGE);
        }
    }
}

class ClassiCubeAuth {
    public static boolean isJava6SslFailure(Throwable error) {
        String version = System.getProperty("java.specification.version", "");
        boolean javaSix = "1.6".equals(version) || "6".equals(version);
        if (!javaSix) return false;
        Throwable current = error;
        while (current != null) {
            if (current instanceof javax.net.ssl.SSLException) return true;
            current = current.getCause();
        }
        return false;
    }

    public static String getJava6SslWarning(Throwable error) {
        if (!isJava6SslFailure(error)) return "";
        return "\n\nClassiCube's secure connection failed with this Java 6 runtime. If you are using Windows 98, consider switching to Java 5 and then try loading the list or signing in again.";
    }

    private static final String API_ROOT = "https://www.classicube.net";

    static class LoginResult {
        boolean authenticated;
        boolean verified;
        boolean requiresMfa;
        String username;
        String sessionCookie;
        String message;
    }

    static class SessionStatus {
        boolean authenticated;
        String username;
    }

    static class ServerInfo {
        String hash;
        String name;
        String ip;
        String mppass;
        String software;
        String country;
        int players;
        int maxPlayers;
        int port;
        long uptime;
        boolean featured;
    }

    static LoginResult login(String username, char[] password, String mfaCode) throws IOException {
        if (username == null || username.trim().length() == 0) {
            throw new IOException("Enter your ClassiCube username.");
        }
        if (password == null || password.length == 0) {
            throw new IOException("Enter your ClassiCube password.");
        }

        HttpURLConnection initial = null;
        String initialCookie;
        String csrfToken;
        try {
            initial = open(new URL(API_ROOT + "/api/login/"), "GET");
            int status = initial.getResponseCode();
            String body = readResponse(initial, status);
            if (status < 200 || status >= 300) {
                throw new IOException("ClassiCube sign-in request returned HTTP " + status + ".");
            }
            Map response = ClassiCubeJson.asMap(ClassiCubeJson.parse(body));
            csrfToken = ClassiCubeJson.string(response.get("token"));
            initialCookie = getSessionCookie(initial);
        } finally {
            if (initial != null) initial.disconnect();
        }

        if (csrfToken == null || csrfToken.length() == 0) {
            throw new IOException("ClassiCube did not provide a sign-in token. Please try again.");
        }
        if (initialCookie == null || initialCookie.length() == 0) {
            throw new IOException("ClassiCube did not provide the required session cookie. Please try again.");
        }

        String passwordValue = new String(password);
        String form = "username=" + encode(username.trim()) +
            "&password=" + encode(passwordValue) +
            "&token=" + encode(csrfToken) +
            "&login_code=" + encode(mfaCode == null ? "" : mfaCode.trim());
        byte[] bodyBytes = form.getBytes("UTF-8");

        HttpURLConnection submit = null;
        int submitStatus;
        String submitBody;
        String updatedCookie;
        try {
            submit = open(new URL(API_ROOT + "/api/login/"), "POST");
            submit.setDoOutput(true);
            submit.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            submit.setRequestProperty("Cookie", "session=" + initialCookie);
            submit.setFixedLengthStreamingMode(bodyBytes.length);
            OutputStream output = submit.getOutputStream();
            try {
                output.write(bodyBytes);
                output.flush();
            } finally {
                output.close();
            }
            submitStatus = submit.getResponseCode();
            submitBody = readResponse(submit, submitStatus);
            updatedCookie = getSessionCookie(submit);
        } finally {
            if (submit != null) submit.disconnect();
        }

        Map response = ClassiCubeJson.asMap(ClassiCubeJson.parse(submitBody));
        java.util.List errors = ClassiCubeJson.asList(response.get("errors"));
        boolean loginCodeRequired = false;
        boolean verificationRequired = false;
        String firstError = null;
        for (int i = 0; i < errors.size(); i++) {
            String error = String.valueOf(errors.get(i));
            if (firstError == null) firstError = error;
            if ("login_code".equalsIgnoreCase(error)) loginCodeRequired = true;
            if ("verification".equalsIgnoreCase(error)) verificationRequired = true;
        }

        LoginResult result = new LoginResult();
        result.authenticated = Boolean.TRUE.equals(response.get("authenticated"));
        result.verified = !verificationRequired;
        result.requiresMfa = loginCodeRequired;
        result.username = ClassiCubeJson.string(response.get("username"));

        if (result.requiresMfa) {
            result.message = "ClassiCube requires an email login code for this sign-in.";
            return result;
        }

        if (result.authenticated) {
            result.sessionCookie = updatedCookie == null || updatedCookie.length() == 0
                ? initialCookie : updatedCookie;
            if (verificationRequired) {
                result.message = "Signed in as " + (result.username == null ? username : result.username) +
                    ", but ClassiCube says this account is not verified for multiplayer authentication passes.";
            } else {
                result.message = "Authorized as " + (result.username == null ? username : result.username) + ".";
            }
            return result;
        }

        if ("username".equalsIgnoreCase(firstError)) {
            result.message = "That ClassiCube username was not found.";
        } else if ("password".equalsIgnoreCase(firstError)) {
            result.message = "The ClassiCube password was incorrect.";
        } else if ("token".equalsIgnoreCase(firstError)) {
            result.message = "ClassiCube rejected the sign-in token. Please try again.";
        } else if ("verification".equalsIgnoreCase(firstError)) {
            result.message = "ClassiCube requires account verification before multiplayer authorization is available.";
        } else if (firstError != null) {
            result.message = "ClassiCube sign-in failed: " + firstError + ".";
        } else if (submitStatus < 200 || submitStatus >= 300) {
            result.message = "ClassiCube sign-in returned HTTP " + submitStatus + ".";
        } else {
            result.message = "ClassiCube did not accept the sign-in request.";
        }
        return result;
    }

    static SessionStatus getSessionStatus(String sessionCookie) throws IOException {
        if (sessionCookie == null || sessionCookie.length() == 0) {
            throw new IOException("No saved ClassiCube session is available.");
        }
        HttpURLConnection connection = null;
        try {
            connection = open(new URL(API_ROOT + "/api/login/"), "GET");
            connection.setRequestProperty("Cookie", "session=" + sessionCookie);
            int status = connection.getResponseCode();
            String body = readResponse(connection, status);
            if (status < 200 || status >= 300) {
                throw new IOException("ClassiCube session check returned HTTP " + status + ".");
            }
            Map response = ClassiCubeJson.asMap(ClassiCubeJson.parse(body));
            SessionStatus result = new SessionStatus();
            result.authenticated = Boolean.TRUE.equals(response.get("authenticated"));
            result.username = ClassiCubeJson.string(response.get("username"));
            return result;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static java.util.List<ServerInfo> fetchPublicServers() throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = open(new URL(API_ROOT + "/api/servers/"), "GET");
            int status = connection.getResponseCode();
            String body = readResponse(connection, status);
            if (status < 200 || status >= 300) {
                throw new IOException("ClassiCube public server list request returned HTTP " + status + ".");
            }
            Map response = ClassiCubeJson.asMap(ClassiCubeJson.parse(body));
            java.util.List entries = ClassiCubeJson.asList(response.get("servers"));
            java.util.List<ServerInfo> servers = new java.util.ArrayList<ServerInfo>();
            for (int i = 0; i < entries.size(); i++) {
                servers.add(parseServer(ClassiCubeJson.asMap(entries.get(i))));
            }
            return servers;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static java.util.List<ServerInfo> fetchServers(String sessionCookie) throws IOException {
        if (sessionCookie == null || sessionCookie.length() == 0) {
            throw new IOException("Log in to ClassiCube before requesting authenticated server details.");
        }
        HttpURLConnection connection = null;
        try {
            connection = open(new URL(API_ROOT + "/api/servers/"), "GET");
            connection.setRequestProperty("Cookie", "session=" + sessionCookie);
            int status = connection.getResponseCode();
            String body = readResponse(connection, status);
            if (status < 200 || status >= 300) {
                throw new IOException("ClassiCube server list request returned HTTP " + status + ".");
            }
            Map response = ClassiCubeJson.asMap(ClassiCubeJson.parse(body));
            java.util.List entries = ClassiCubeJson.asList(response.get("servers"));
            java.util.List<ServerInfo> servers = new java.util.ArrayList<ServerInfo>();
            for (int i = 0; i < entries.size(); i++) {
                servers.add(parseServer(ClassiCubeJson.asMap(entries.get(i))));
            }
            return servers;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static ServerInfo fetchServer(String sessionCookie, String serverHash) throws IOException {
        if (sessionCookie == null || sessionCookie.length() == 0) {
            throw new IOException("Log in to ClassiCube before requesting server authentication details.");
        }
        if (serverHash == null || !serverHash.matches("[A-Fa-f0-9]{32}")) {
            throw new IOException("The selected ClassiCube server hash is invalid.");
        }
        HttpURLConnection connection = null;
        try {
            connection = open(new URL(API_ROOT + "/api/server/" + serverHash + "/"), "GET");
            connection.setRequestProperty("Cookie", "session=" + sessionCookie);
            int status = connection.getResponseCode();
            String body = readResponse(connection, status);
            if (status < 200 || status >= 300) {
                throw new IOException("ClassiCube server details request returned HTTP " + status + ".");
            }
            Map response = ClassiCubeJson.asMap(ClassiCubeJson.parse(body));
            java.util.List entries = ClassiCubeJson.asList(response.get("servers"));
            for (int i = 0; i < entries.size(); i++) {
                Map entry = ClassiCubeJson.asMap(entries.get(i));
                if (serverHash.equalsIgnoreCase(ClassiCubeJson.string(entry.get("hash")))) {
                    return parseServer(entry);
                }
            }
            throw new IOException("ClassiCube did not return details for the selected server.");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private static ServerInfo parseServer(Map entry) {
        ServerInfo server = new ServerInfo();
        server.hash = ClassiCubeJson.string(entry.get("hash"));
        server.name = ClassiCubeJson.string(entry.get("name"));
        server.ip = ClassiCubeJson.string(entry.get("ip"));
        server.mppass = ClassiCubeJson.string(entry.get("mppass"));
        server.software = ClassiCubeJson.string(entry.get("software"));
        server.country = ClassiCubeJson.string(entry.get("country_abbr"));
        server.players = (int)ClassiCubeJson.longValue(entry.get("players"), 0L);
        server.maxPlayers = (int)ClassiCubeJson.longValue(entry.get("maxplayers"), 0L);
        server.port = (int)ClassiCubeJson.longValue(entry.get("port"), 0L);
        server.uptime = ClassiCubeJson.longValue(entry.get("uptime"), 0L);
        server.featured = Boolean.TRUE.equals(entry.get("featured"));
        return server;
    }

    private static HttpURLConnection open(URL url, String method) throws IOException {
        HttpURLConnection connection = (HttpURLConnection)url.openConnection();
        connection.setRequestMethod(method);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(20000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "9xCraftLauncher/1.0");
        connection.setRequestProperty("Accept", "application/json");
        return connection;
    }

    private static String getSessionCookie(HttpURLConnection connection) {
        Map<String, java.util.List<String>> headers = connection.getHeaderFields();
        for (Map.Entry<String, java.util.List<String>> entry : headers.entrySet()) {
            String key = entry.getKey();
            if (key == null || !"set-cookie".equalsIgnoreCase(key)) continue;
            java.util.List<String> values = entry.getValue();
            if (values == null) continue;
            for (int i = 0; i < values.size(); i++) {
                String cookie = values.get(i);
                if (cookie == null) continue;
                int semicolon = cookie.indexOf(';');
                String pair = semicolon >= 0 ? cookie.substring(0, semicolon).trim() : cookie.trim();
                int equals = pair.indexOf('=');
                if (equals > 0 && "session".equalsIgnoreCase(pair.substring(0, equals).trim())) {
                    return pair.substring(equals + 1).trim();
                }
            }
        }
        return null;
    }

    private static String readResponse(HttpURLConnection connection, int status) throws IOException {
        InputStream input = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
        if (input == null) return "";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > 2097152) {
                    throw new IOException("ClassiCube returned an unexpectedly large API response.");
                }
                output.write(buffer, 0, count);
            }
        } finally {
            input.close();
        }
        return new String(output.toByteArray(), "UTF-8");
    }

    private static String encode(String value) throws IOException {
        return URLEncoder.encode(value == null ? "" : value, "UTF-8");
    }
}

class ClassiCubeJson {

    public static Object parse(String text) throws IOException {
        if (text == null) throw new IOException("No JSON content was received.");
        Parser parser = new Parser(text);
        Object value = parser.readValue();
        parser.skipWhitespace();
        if (!parser.atEnd()) throw new IOException("Unexpected trailing characters in JSON.");
        return value;
    }

    public static Map asMap(Object value) {
        if (value instanceof Map) return (Map)value;
        return new java.util.LinkedHashMap();
    }

    public static java.util.List asList(Object value) {
        if (value instanceof java.util.List) return (java.util.List)value;
        return new java.util.ArrayList();
    }

    public static String string(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    public static long longValue(Object value, long fallback) {
        if (value instanceof Number) return ((Number)value).longValue();
        try { return Long.parseLong(String.valueOf(value)); }
        catch (Exception e) { return fallback; }
    }

    
    
    private static class Parser {
        private final String text;
        private int index;
        Parser(String text) { this.text = text; }
        boolean atEnd() { return index >= text.length(); }
        void skipWhitespace() {
            while (!atEnd() && Character.isWhitespace(text.charAt(index))) index++;
        }
        Object readValue() throws IOException {
            skipWhitespace();
            if (atEnd()) throw new IOException("Unexpected end of JSON.");
            char c = text.charAt(index);
            if (c == '{') return readObject();
            if (c == '[') return readArray();
            if (c == '"') return readString();
            if (c == 't') { readLiteral("true"); return Boolean.TRUE; }
            if (c == 'f') { readLiteral("false"); return Boolean.FALSE; }
            if (c == 'n') { readLiteral("null"); return null; }
            return readNumber();
        }
        Map readObject() throws IOException {
            Map result = new java.util.LinkedHashMap();
            index++;
            skipWhitespace();
            if (!atEnd() && text.charAt(index) == '}') { index++; return result; }
            while (true) {
                skipWhitespace();
                if (atEnd() || text.charAt(index) != '"') throw new IOException("Expected a JSON object key.");
                String key = readString();
                skipWhitespace();
                if (atEnd() || text.charAt(index) != ':') throw new IOException("Expected ':' after JSON object key.");
                index++;
                result.put(key, readValue());
                skipWhitespace();
                if (atEnd()) throw new IOException("Unterminated JSON object.");
                char c = text.charAt(index++);
                if (c == '}') return result;
                if (c != ',') throw new IOException("Expected ',' or '}' in JSON object.");
            }
        }
        java.util.List readArray() throws IOException {
            java.util.List result = new java.util.ArrayList();
            index++;
            skipWhitespace();
            if (!atEnd() && text.charAt(index) == ']') { index++; return result; }
            while (true) {
                result.add(readValue());
                skipWhitespace();
                if (atEnd()) throw new IOException("Unterminated JSON array.");
                char c = text.charAt(index++);
                if (c == ']') return result;
                if (c != ',') throw new IOException("Expected ',' or ']' in JSON array.");
            }
        }
        String readString() throws IOException {
            if (text.charAt(index++) != '"') throw new IOException("Expected JSON string.");
            StringBuffer result = new StringBuffer();
            while (!atEnd()) {
                char c = text.charAt(index++);
                if (c == '"') return result.toString();
                if (c == '\\') {
                    if (atEnd()) throw new IOException("Invalid JSON escape.");
                    char e = text.charAt(index++);
                    if (e == '"' || e == '\\' || e == '/') result.append(e);
                    else if (e == 'b') result.append('\b');
                    else if (e == 'f') result.append('\f');
                    else if (e == 'n') result.append('\n');
                    else if (e == 'r') result.append('\r');
                    else if (e == 't') result.append('\t');
                    else if (e == 'u') {
                        if (index + 4 > text.length()) throw new IOException("Invalid unicode JSON escape.");
                        try { result.append((char)Integer.parseInt(text.substring(index, index + 4), 16)); }
                        catch (NumberFormatException ex) { throw new IOException("Invalid unicode JSON escape."); }
                        index += 4;
                    } else throw new IOException("Unknown JSON escape: " + e);
                } else result.append(c);
            }
            throw new IOException("Unterminated JSON string.");
        }
        Object readNumber() throws IOException {
            int start = index;
            while (!atEnd()) {
                char c = text.charAt(index);
                if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') index++;
                else break;
            }
            if (start == index) throw new IOException("Invalid JSON value at character " + index);
            String value = text.substring(start, index);
            try {
                if (value.indexOf('.') >= 0 || value.indexOf('e') >= 0 || value.indexOf('E') >= 0) return Double.valueOf(value);
                return Long.valueOf(value);
            } catch (NumberFormatException e) { throw new IOException("Invalid JSON number: " + value); }
        }
        void readLiteral(String literal) throws IOException {
            if (!text.regionMatches(index, literal, 0, literal.length())) throw new IOException("Invalid JSON literal.");
            index += literal.length();
        }
    }
}



class LocalResourceServer {

    private static final int MAX_LEVEL_SIZE = 134217728;
    private static final int MAX_REQUEST_BODY = MAX_LEVEL_SIZE + 262144;

    private final File resourcesDirectory;
    private final List<File> resourceDirectories;
    private final File savesDirectory;
    private final String skinUsername;
    private final byte[] skinBytes;
    private final String upstreamHost;
    private final int upstreamPort;
    private final ServerSocket serverSocket;
    private final int port;
    private final int preferredPort;
    private volatile boolean running;
    private Thread acceptThread;

    public LocalResourceServer(File directory, int preferredPort) throws IOException {
        this(new File[] { directory }, preferredPort, null, null, null, 0);
    }

    public LocalResourceServer(File directory, int preferredPort, String skinUsername, byte[] skinBytes) throws IOException {
        this(new File[] { directory }, preferredPort, skinUsername, skinBytes, null, 0);
    }

    public LocalResourceServer(File directory, int preferredPort, String skinUsername, byte[] skinBytes,
                               String upstreamHost, int upstreamPort) throws IOException {
        this(new File[] { directory }, preferredPort, skinUsername, skinBytes, upstreamHost, upstreamPort);
    }

    
    public LocalResourceServer(File[] directories, int preferredPort, String skinUsername, byte[] skinBytes,
                               String upstreamHost, int upstreamPort) throws IOException {
        if (directories == null || directories.length == 0 || directories[0] == null) {
            throw new IOException("No resource directory was supplied.");
        }

        ArrayList<File> roots = new ArrayList<File>();
        for (int i = 0; i < directories.length; i++) {
            File candidate = directories[i];
            if (candidate == null) continue;
            if (!candidate.exists()) {
                if (i == 0 || directories.length > 1) {
                    if (!candidate.mkdirs() && !candidate.isDirectory()) {
                        if (i == 0) throw new IOException("Could not create resource directory: " + candidate.getAbsolutePath());
                        continue;
                    }
                } else {
                    continue;
                }
            }
            if (!candidate.isDirectory()) {
                if (i == 0) throw new IOException("Resource path is not a directory: " + candidate.getAbsolutePath());
                continue;
            }
            File canonical = candidate.getCanonicalFile();
            if (!roots.contains(canonical)) roots.add(canonical);
        }
        if (roots.size() == 0) throw new IOException("No usable resource directory was supplied.");

        resourcesDirectory = roots.get(0);
        resourceDirectories = Collections.unmodifiableList(roots);
        this.skinUsername = skinUsername == null ? "" : skinUsername.trim();
        this.skinBytes = skinBytes == null ? null : (byte[])skinBytes.clone();
        this.upstreamHost = upstreamHost == null || upstreamHost.trim().length() == 0 ? null : upstreamHost.trim();
        this.upstreamPort = upstreamPort;
        File minecraftDirectory = resourcesDirectory.getParentFile();
        if (minecraftDirectory == null) {
            throw new IOException("Could not determine the local Minecraft directory.");
        }
        savesDirectory = new File(minecraftDirectory, "indev-worlds").getCanonicalFile();
        this.preferredPort = preferredPort;

        ServerSocket socket = new ServerSocket();
        socket.setReuseAddress(true);

        if (preferredPort > 0) {
            try {
                socket.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), preferredPort), 50);
            } catch (IOException e) {
                try {
                    socket.close();
                } catch (IOException ignored) {}
                socket = new ServerSocket();
                socket.setReuseAddress(true);
                socket.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 50);
            }
        } else {
            socket.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), 0), 50);
        }

        serverSocket = socket;
        port = serverSocket.getLocalPort();
        running = true;

        acceptThread = new Thread(new Runnable() {
            public void run() {
                acceptConnections();
            }
        }, "9xCraft Local Resource Server");
        acceptThread.setDaemon(true);
        acceptThread.start();
    }

    public int getPort() {
        return port;
    }

    public int getPreferredPort() {
        return preferredPort;
    }

    public boolean isUsingPreferredPort() {
        return preferredPort <= 0 || port == preferredPort;
    }

    public void stop() {
        running = false;
        try {
            serverSocket.close();
        } catch (IOException ignored) {}
    }

    private void acceptConnections() {
        while (running) {
            try {
                final Socket client = serverSocket.accept();
                Thread worker = new Thread(new Runnable() {
                    public void run() {
                        handleConnection(client);
                    }
                }, "9xCraft Resource Request");
                worker.setDaemon(true);
                worker.start();
            } catch (IOException e) {
                if (running) {
                    running = false;
                }
            }
        }
    }

    private void handleConnection(Socket socket) {
        try {
            socket.setSoTimeout(10000);
            BufferedInputStream input = new BufferedInputStream(socket.getInputStream());
            String requestLine = readHttpLine(input);

            if (requestLine == null) {
                return;
            }

            String[] requestParts = requestLine.split("\\s+");
            if (requestParts.length < 2) {
                writeError(socket, 400, "Bad Request");
                return;
            }

            String method = requestParts[0].toUpperCase(Locale.ENGLISH);
            String target = requestParts[1];
            String hostHeader = null;
            List<String> headers = new ArrayList<String>();
            String headerLine;
            while ((headerLine = readHttpLine(input)) != null && headerLine.length() > 0) {
                headers.add(headerLine);
                int colon = headerLine.indexOf(':');
                if (colon > 0 && headerLine.substring(0, colon).trim().equalsIgnoreCase("Host")) {
                    hostHeader = headerLine.substring(colon + 1).trim();
                }
            }

            URL requestUrl;
            try {
                if (target.startsWith("http://") || target.startsWith("https://")) {
                    requestUrl = new URL(target);
                } else {
                    if (hostHeader == null || hostHeader.length() == 0) {
                        writeError(socket, 400, "Bad Request");
                        return;
                    }
                    requestUrl = new URL("http://" + hostHeader + target);
                }
            } catch (Exception e) {
                writeError(socket, 400, "Bad Request");
                return;
            }

            String host = requestUrl.getHost().toLowerCase(Locale.ENGLISH);
            String path;
            try {
                path = URLDecoder.decode(requestUrl.getPath().replace("+", "%2B"), "UTF-8");
            } catch (Exception e) {
                writeError(socket, 400, "Bad Request");
                return;
            }

            boolean minecraftHost = host.equals("minecraft.net") || host.endsWith(".minecraft.net");
            boolean amazonHost = host.equals("s3.amazonaws.com");
            boolean headOnly = method.equals("HEAD");
            boolean readOnlyMethod = method.equals("GET") || headOnly;
            String lowerPath = path.toLowerCase(Locale.ENGLISH);

            String requestedSkinUsername = getRequestedSkinUsername(host, lowerPath);
            if (requestedSkinUsername != null && requestedSkinUsername.equalsIgnoreCase(skinUsername) && skinBytes != null) {
                if (!readOnlyMethod) {
                    writeError(socket, 405, "Method Not Allowed");
                    return;
                }
                writeBinaryResponse(socket, 200, "OK", "image/png", skinBytes, headOnly);
                return;
            }

            if (minecraftHost && isIndevGameCheckPath(lowerPath)) {
                writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", "0", headOnly);
                return;
            }

            if (minecraftHost && lowerPath.endsWith("/listmaps.jsp")) {
                writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", listLocalWorlds(getQueryParameter(requestUrl.getQuery(), "user")), headOnly);
                return;
            }

            if (minecraftHost && lowerPath.endsWith("/level/save.html")) {
                if (!method.equals("POST")) {
                    writeError(socket, 405, "Method Not Allowed");
                    return;
                }
                handleLocalWorldSave(socket, input, headers, requestUrl);
                return;
            }

            if (minecraftHost && lowerPath.endsWith("/level/load.html")) {
                if (!readOnlyMethod) {
                    writeError(socket, 405, "Method Not Allowed");
                    return;
                }
                handleLocalWorldLoad(socket, requestUrl, headOnly);
                return;
            }

            if (minecraftHost && (path.equals("/resources") || path.startsWith("/resources/"))) {
                if (!readOnlyMethod) {
                    writeError(socket, 405, "Method Not Allowed");
                    return;
                }
                String relative = path.equals("/resources") ? "" : path.substring("/resources/".length());
                if (relative.length() == 0) {
                    writeTextIndex(socket, headOnly);
                } else {
                    serveResourceFile(socket, relative, headOnly, headers);
                }
                return;
            }

            if (amazonHost && (path.equalsIgnoreCase("/MinecraftResources") || path.toLowerCase(Locale.ENGLISH).startsWith("/minecraftresources/"))) {
                if (!readOnlyMethod) {
                    writeError(socket, 405, "Method Not Allowed");
                    return;
                }
                String relative = path.equalsIgnoreCase("/MinecraftResources") ? "" : path.substring("/MinecraftResources/".length());
                if (relative.length() == 0) {
                    writeXmlIndex(socket, headOnly);
                } else {
                    serveResourceFile(socket, relative, headOnly, headers);
                }
                return;
            }

            forwardRequest(socket, input, method, requestUrl, headers);
        } catch (Exception ignored) {
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    private String getRequestedSkinUsername(String host, String lowerPath) {
        String relative = null;

        if ((host.equals("minecraft.net") || host.endsWith(".minecraft.net")) && lowerPath.startsWith("/skin/")) {
            relative = lowerPath.substring("/skin/".length());
        } else if (host.equals("s3.amazonaws.com") && lowerPath.startsWith("/minecraftskins/")) {
            relative = lowerPath.substring("/minecraftskins/".length());
        } else if (host.equals("skins.minecraft.net") && lowerPath.startsWith("/minecraftskins/")) {
            relative = lowerPath.substring("/minecraftskins/".length());
        }

        if (relative == null || relative.indexOf('/') >= 0 || !relative.endsWith(".png")) {
            return null;
        }

        return relative.substring(0, relative.length() - 4);
    }

    private boolean isIndevGameCheckPath(String path) {
        return path.equals("/game") || path.equals("/game/") || path.endsWith("/game/") || path.endsWith("/game");
    }

    private void handleLocalWorldSave(Socket socket, InputStream input, List<String> headers, URL requestUrl) throws IOException {
        try {
            byte[] body = readRequestBody(input, headers);
            DataInputStream data = new DataInputStream(new ByteArrayInputStream(body));

            String username = data.readUTF();
            data.readUTF();
            String levelName = data.readUTF();
            int slot = data.readUnsignedByte();
            int length = data.readInt();

            if (slot < 0 || slot > 4 || length < 0 || length > MAX_LEVEL_SIZE) {
                writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", "fail\n", false);
                return;
            }

            byte[] levelData = new byte[length];
            data.readFully(levelData);

            if (username == null || username.trim().length() == 0) {
                username = getQueryParameter(requestUrl.getQuery(), "user");
            }

            File userDirectory = getUserSaveDirectory(username);
            if (!userDirectory.exists() && !userDirectory.mkdirs()) {
                writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", "fail\n", false);
                return;
            }

            File levelFile = new File(userDirectory, "slot" + slot + ".dat");
            File nameFile = new File(userDirectory, "slot" + slot + ".name");
            File levelTemp = new File(userDirectory, "slot" + slot + ".dat.tmp");
            File nameTemp = new File(userDirectory, "slot" + slot + ".name.tmp");

            FileOutputStream levelOutput = new FileOutputStream(levelTemp);
            try {
                levelOutput.write(levelData);
            } finally {
                levelOutput.close();
            }

            String safeLevelName = cleanLevelName(levelName);
            FileOutputStream nameOutput = new FileOutputStream(nameTemp);
            try {
                nameOutput.write(safeLevelName.getBytes("UTF-8"));
            } finally {
                nameOutput.close();
            }

            replaceFile(levelTemp, levelFile);
            replaceFile(nameTemp, nameFile);
            writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", "ok\n", false);
        } catch (Exception e) {
            writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", "fail\n", false);
        }
    }

    private void handleLocalWorldLoad(Socket socket, URL requestUrl, boolean headOnly) throws IOException {
        String username = getQueryParameter(requestUrl.getQuery(), "user");
        int slot = parseSlot(getQueryParameter(requestUrl.getQuery(), "id"));

        if (slot < 0 || slot > 4) {
            writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", "fail\n", headOnly);
            return;
        }

        File levelFile = new File(getUserSaveDirectory(username), "slot" + slot + ".dat");
        if (!levelFile.isFile() || levelFile.length() > MAX_LEVEL_SIZE) {
            writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", "fail\n", headOnly);
            return;
        }

        byte[] levelData = new byte[(int)levelFile.length()];
        FileInputStream levelInput = new FileInputStream(levelFile);
        try {
            int offset = 0;
            while (offset < levelData.length) {
                int count = levelInput.read(levelData, offset, levelData.length - offset);
                if (count < 0) {
                    throw new IOException("Unexpected end of local world file.");
                }
                offset += count;
            }
        } finally {
            levelInput.close();
        }

        byte[] prefix = "ok\n".getBytes("UTF-8");
        byte[] response = new byte[prefix.length + levelData.length];
        System.arraycopy(prefix, 0, response, 0, prefix.length);
        System.arraycopy(levelData, 0, response, prefix.length, levelData.length);
        writeBinaryResponse(socket, 200, "OK", "application/octet-stream", response, headOnly);
    }

    private String listLocalWorlds(String username) {
        StringBuffer result = new StringBuffer();
        File userDirectory = getUserSaveDirectory(username);

        for (int slot = 0; slot < 5; slot++) {
            File levelFile = new File(userDirectory, "slot" + slot + ".dat");
            File nameFile = new File(userDirectory, "slot" + slot + ".name");
            String name = "-";

            if (levelFile.isFile() && nameFile.isFile()) {
                try {
                    FileInputStream input = new FileInputStream(nameFile);
                    ByteArrayOutputStream output = new ByteArrayOutputStream();
                    try {
                        byte[] buffer = new byte[1024];
                        int count;
                        while ((count = input.read(buffer)) != -1) {
                            output.write(buffer, 0, count);
                        }
                    } finally {
                        input.close();
                    }
                    String storedName = new String(output.toByteArray(), "UTF-8");
                    if (storedName.trim().length() > 0) {
                        name = cleanLevelName(storedName);
                    }
                } catch (Exception ignored) {}
            }

            result.append(name);
            result.append(';');
        }

        return result.toString();
    }

    private File getUserSaveDirectory(String username) {
        String safeName = cleanUserName(username);
        File directory = new File(savesDirectory, safeName);
        try {
            File canonical = directory.getCanonicalFile();
            String root = savesDirectory.getCanonicalPath();
            if (!canonical.getPath().startsWith(root + File.separator)) {
                return new File(savesDirectory, "Player");
            }
            return canonical;
        } catch (IOException e) {
            return new File(savesDirectory, "Player");
        }
    }

    private String cleanUserName(String value) {
        if (value == null || value.trim().length() == 0) {
            return "Player";
        }

        StringBuffer result = new StringBuffer();
        String input = value.trim();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                result.append(c);
            }
        }
        if (result.length() == 0) {
            return "Player";
        }
        return result.toString();
    }

    private String cleanLevelName(String value) {
        if (value == null || value.length() == 0) {
            return "World";
        }
        StringBuffer result = new StringBuffer();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == ';' || c == '\r' || c == '\n') {
                result.append('_');
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    private int parseSlot(String value) {
        if (value == null) {
            return -1;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private String getQueryParameter(String query, String name) {
        if (query == null || name == null) {
            return null;
        }
        String[] parameters = query.split("&");
        for (int i = 0; i < parameters.length; i++) {
            int equals = parameters[i].indexOf('=');
            String key = equals >= 0 ? parameters[i].substring(0, equals) : parameters[i];
            String value = equals >= 0 ? parameters[i].substring(equals + 1) : "";
            try {
                key = URLDecoder.decode(key, "UTF-8");
                value = URLDecoder.decode(value, "UTF-8");
            } catch (Exception ignored) {}
            if (key.equalsIgnoreCase(name)) {
                return value;
            }
        }
        return null;
    }

    private String getHeader(List<String> headers, String name) {
        for (int i = 0; i < headers.size(); i++) {
            String header = headers.get(i);
            int colon = header.indexOf(':');
            if (colon > 0 && header.substring(0, colon).trim().equalsIgnoreCase(name)) {
                return header.substring(colon + 1).trim();
            }
        }
        return null;
    }

    private byte[] readRequestBody(InputStream input, List<String> headers) throws IOException {
        String transferEncoding = getHeader(headers, "Transfer-Encoding");
        if (transferEncoding != null && transferEncoding.toLowerCase(Locale.ENGLISH).indexOf("chunked") >= 0) {
            return readChunkedBody(input);
        }

        String contentLengthText = getHeader(headers, "Content-Length");
        if (contentLengthText == null) {
            throw new IOException("Missing Content-Length header.");
        }

        int contentLength;
        try {
            contentLength = Integer.parseInt(contentLengthText);
        } catch (NumberFormatException e) {
            throw new IOException("Invalid Content-Length header.");
        }

        if (contentLength < 0 || contentLength > MAX_REQUEST_BODY) {
            throw new IOException("World save request is too large.");
        }

        byte[] body = new byte[contentLength];
        int offset = 0;
        while (offset < contentLength) {
            int count = input.read(body, offset, contentLength - offset);
            if (count < 0) {
                throw new IOException("Unexpected end of world save request.");
            }
            offset += count;
        }
        return body;
    }

    private byte[] readChunkedBody(InputStream input) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        while (true) {
            String chunkLine = readHttpLine(input);
            if (chunkLine == null) {
                throw new IOException("Unexpected end of chunked request body.");
            }

            String sizeText = chunkLine;
            int extension = sizeText.indexOf(';');
            if (extension >= 0) {
                sizeText = sizeText.substring(0, extension);
            }

            int chunkSize;
            try {
                chunkSize = Integer.parseInt(sizeText.trim(), 16);
            } catch (NumberFormatException e) {
                throw new IOException("Invalid chunk size.");
            }

            if (chunkSize == 0) {
                while (true) {
                    String trailer = readHttpLine(input);
                    if (trailer == null || trailer.length() == 0) {
                        break;
                    }
                }
                return body.toByteArray();
            }

            if (chunkSize < 0 || body.size() + chunkSize > MAX_REQUEST_BODY) {
                throw new IOException("Chunked world save request is too large.");
            }

            byte[] buffer = new byte[Math.min(8192, chunkSize)];
            int remaining = chunkSize;
            while (remaining > 0) {
                int count = input.read(buffer, 0, Math.min(buffer.length, remaining));
                if (count < 0) {
                    throw new IOException("Unexpected end of chunked request body.");
                }
                body.write(buffer, 0, count);
                remaining -= count;
            }

            int first = input.read();
            int second = input.read();
            if (first != '\r' || second != '\n') {
                throw new IOException("Invalid chunk terminator.");
            }
        }
    }

    private void replaceFile(File temporary, File destination) throws IOException {
        if (destination.exists() && !destination.delete()) {
            throw new IOException("Could not replace local world file.");
        }
        if (!temporary.renameTo(destination)) {
            throw new IOException("Could not finish writing local world file.");
        }
    }

    private void writeBinaryResponse(Socket socket, int status, String reason, String contentType, byte[] data, boolean headOnly) throws IOException {
        OutputStream out = socket.getOutputStream();
        writeHeaders(out, status, reason, contentType, data.length);
        if (!headOnly) {
            out.write(data);
        }
        out.flush();
    }

    private String readHttpLine(InputStream input) throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        int value;
        while ((value = input.read()) != -1) {
            if (value == '\n') {
                break;
            }
            if (value != '\r') {
                line.write(value);
            }
        }
        if (value == -1 && line.size() == 0) {
            return null;
        }
        return new String(line.toByteArray(), "ISO-8859-1");
    }

    private void forwardRequest(Socket client, InputStream clientInput, String method, URL requestUrl, List<String> headers) throws IOException {
        if (!requestUrl.getProtocol().equalsIgnoreCase("http")) {
            writeError(client, 502, "Bad Gateway");
            return;
        }

        boolean useUpstreamProxy = upstreamHost != null && upstreamPort > 0;
        String remoteHost = useUpstreamProxy ? upstreamHost : requestUrl.getHost();
        int remotePort = useUpstreamProxy ? upstreamPort : (requestUrl.getPort() > 0 ? requestUrl.getPort() : 80);
        Socket remote = new Socket();
        try {
            remote.connect(new InetSocketAddress(remoteHost, remotePort), 10000);
            remote.setSoTimeout(15000);

            OutputStream remoteOutput = remote.getOutputStream();
            String requestTarget;
            if (useUpstreamProxy) {
                requestTarget = requestUrl.toExternalForm();
            } else {
                requestTarget = requestUrl.getFile();
                if (requestTarget == null || requestTarget.length() == 0) requestTarget = "/";
            }

            remoteOutput.write((method + " " + requestTarget + " HTTP/1.0\r\n").getBytes("ISO-8859-1"));

            boolean hasHost = false;
            int contentLength = 0;
            boolean hasChunkedBody = false;

            for (int i = 0; i < headers.size(); i++) {
                String header = headers.get(i);
                int colon = header.indexOf(':');
                String key = colon > 0 ? header.substring(0, colon).trim() : "";
                String value = colon > 0 ? header.substring(colon + 1).trim() : "";

                if (key.equalsIgnoreCase("Host")) {
                    hasHost = true;
                }
                if (key.equalsIgnoreCase("Content-Length")) {
                    try {
                        contentLength = Integer.parseInt(value);
                    } catch (NumberFormatException ignored) {}
                }
                if (key.equalsIgnoreCase("Transfer-Encoding") && value.toLowerCase(Locale.ENGLISH).indexOf("chunked") >= 0) {
                    hasChunkedBody = true;
                }

                if (key.equalsIgnoreCase("Connection") || key.equalsIgnoreCase("Proxy-Connection") || key.equalsIgnoreCase("Proxy-Authorization")) {
                    continue;
                }

                remoteOutput.write((header + "\r\n").getBytes("ISO-8859-1"));
            }

            if (!hasHost) {
                remoteOutput.write(("Host: " + requestUrl.getHost() + "\r\n").getBytes("ISO-8859-1"));
            }
            remoteOutput.write("Connection: close\r\n\r\n".getBytes("ISO-8859-1"));

            if (hasChunkedBody) {
                copyChunked(clientInput, remoteOutput);
            } else if (contentLength > 0) {
                copyExactly(clientInput, remoteOutput, contentLength);
            }
            remoteOutput.flush();

            InputStream remoteInput = remote.getInputStream();
            OutputStream clientOutput = client.getOutputStream();
            copyUntilEnd(remoteInput, clientOutput);
            clientOutput.flush();
        } catch (IOException e) {
            try {
                writeError(client, 502, "Bad Gateway");
            } catch (IOException ignored) {}
        } finally {
            try {
                remote.close();
            } catch (IOException ignored) {}
        }
    }

    private void copyExactly(InputStream input, OutputStream output, int length) throws IOException {
        byte[] buffer = new byte[8192];
        int remaining = length;
        while (remaining > 0) {
            int count = input.read(buffer, 0, Math.min(buffer.length, remaining));
            if (count == -1) {
                throw new IOException("Unexpected end of HTTP request body.");
            }
            output.write(buffer, 0, count);
            remaining -= count;
        }
    }

    private void copyChunked(InputStream input, OutputStream output) throws IOException {
        while (true) {
            String chunkLine = readHttpLine(input);
            if (chunkLine == null) {
                throw new IOException("Unexpected end of chunked HTTP request body.");
            }
            output.write((chunkLine + "\r\n").getBytes("ISO-8859-1"));

            String sizeText = chunkLine;
            int extension = sizeText.indexOf(';');
            if (extension >= 0) {
                sizeText = sizeText.substring(0, extension);
            }

            int chunkSize;
            try {
                chunkSize = Integer.parseInt(sizeText.trim(), 16);
            } catch (NumberFormatException e) {
                throw new IOException("Invalid chunk size.");
            }

            if (chunkSize == 0) {
                String trailer;
                while ((trailer = readHttpLine(input)) != null) {
                    output.write((trailer + "\r\n").getBytes("ISO-8859-1"));
                    if (trailer.length() == 0) {
                        break;
                    }
                }
                return;
            }

            copyExactly(input, output, chunkSize);
            int first = input.read();
            int second = input.read();
            if (first != '\r' || second != '\n') {
                throw new IOException("Invalid chunk terminator.");
            }
            output.write("\r\n".getBytes("ISO-8859-1"));
        }
    }

    private void copyUntilEnd(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[8192];
        int count;
        while ((count = input.read(buffer)) != -1) {
            output.write(buffer, 0, count);
        }
    }

    private void writeTextIndex(Socket socket, boolean headOnly) throws IOException {
        List<ResourceEntry> files = collectEntriesWithSoundAliases();
        StringBuffer body = new StringBuffer();

        for (int i = 0; i < files.size(); i++) {
            ResourceEntry entry = files.get(i);
            if (!isSafeLegacyFileEntry(entry)) {
                continue;
            }
            body.append(entry.key);
            body.append(',');
            body.append(entry.file.length());
            body.append(',');
            body.append(entry.file.lastModified());
            body.append('\n');
        }

        writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", body.toString(), headOnly);
    }

    private void writeXmlIndex(Socket socket, boolean headOnly) throws IOException {
        List<ResourceEntry> entries = collectEntriesWithSoundAliases();
        int objectCount = 0;
        for (int i = 0; i < entries.size(); i++) {
            ResourceEntry entry = entries.get(i);
            if (isSafeXmlIndexEntry(entry)) objectCount++;
        }

        StringBuffer body = new StringBuffer();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));

        body.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        body.append("<ListBucketResult xmlns=\"http://s3.amazonaws.com/doc/2006-03-01/\">");
        body.append("<Name>MinecraftResources</Name>");
        body.append("<Prefix></Prefix>");
        body.append("<Marker></Marker>");
        body.append("<Delimiter></Delimiter>");
        body.append("<MaxKeys>").append(Math.max(1000, objectCount)).append("</MaxKeys>");
        body.append("<IsTruncated>false</IsTruncated>");

        for (int i = 0; i < entries.size(); i++) {
            ResourceEntry entry = entries.get(i);
            if (!isSafeXmlIndexEntry(entry)) continue;

            long modified = entry.lastModified > 0L ? entry.lastModified : System.currentTimeMillis();
            long size = entry.directory ? 0L : entry.file.length();
            body.append("<Contents>");
            body.append("<Key>").append(xmlEscape(entry.key)).append("</Key>");
            body.append("<LastModified>");
            body.append(dateFormat.format(new java.util.Date(modified)));
            body.append("</LastModified>");
            if (entry.directory) {
                body.append("<ETag>&quot;d41d8cd98f00b204e9800998ecf8427e&quot;</ETag>");
            } else {
                body.append("<ETag>&quot;").append(md5File(entry.file)).append("&quot;</ETag>");
            }
            body.append("<Size>").append(size).append("</Size>");
            body.append("<StorageClass>STANDARD</StorageClass>");
            body.append("</Contents>");
        }

        body.append("</ListBucketResult>");
        writeTextResponse(socket, 200, "OK", "application/xml; charset=UTF-8", body.toString(), headOnly);
    }

    private List<ResourceEntry> collectEntries() {
        TreeMap<String, ResourceEntry> entries = new TreeMap<String, ResourceEntry>();
        for (int i = 0; i < resourceDirectories.size(); i++) {
            File root = resourceDirectories.get(i);
            collectDirectory(root, root, "", entries);
        }
        return new ArrayList<ResourceEntry>(entries.values());
    }

    
    private List<ResourceEntry> collectEntriesWithSoundAliases() {
        TreeMap<String, ResourceEntry> entries = new TreeMap<String, ResourceEntry>();
        List<ResourceEntry> original = collectEntries();

        for (int i = 0; i < original.size(); i++) {
            ResourceEntry entry = original.get(i);
            entries.put(entry.key, entry);
        }

        for (int i = 0; i < original.size(); i++) {
            ResourceEntry entry = original.get(i);
            int slash = entry.key.indexOf('/');
            if (slash <= 0) continue;

            String prefix = entry.key.substring(0, slash);
            String[] aliases = getLegacyAudioDirectories(prefix);
            if (aliases == null) continue;

            String suffix = entry.key.substring(slash);
            if (entry.directory) {
                for (int j = 0; j < aliases.length; j++) {
                    String aliasDirectory = aliases[j] + suffix;
                    addSoundDirectoryAlias(entries, aliasDirectory, entry.lastModified);
                    addSoundDirectoryAlias(entries, aliasDirectory.replace(' ', '_'), entry.lastModified);
                    addSoundDirectoryAlias(entries, aliasDirectory.replace('_', ' '), entry.lastModified);
                }
            } else if (entry.file != null) {
                for (int j = 0; j < aliases.length; j++) {
                    String alias = aliases[j] + suffix;
                    addSoundFilenameAlias(entries, alias, entry.file);
                    addSoundFilenameAlias(entries, alias.replace(' ', '_'), entry.file);
                    addSoundFilenameAlias(entries, alias.replace('_', ' '), entry.file);
                }
            }
        }

        return new ArrayList<ResourceEntry>(entries.values());
    }

    
    private String[] getLegacyAudioDirectories(String prefix) {
        if (prefix == null) return null;
        if (prefix.equalsIgnoreCase("sound") || prefix.equalsIgnoreCase("newsound")) {
            return new String[] { "sound", "newsound" };
        }
        if (prefix.equalsIgnoreCase("music") || prefix.equalsIgnoreCase("newmusic")) {
            return new String[] { "music", "newmusic" };
        }
        return null;
    }

    
    private boolean isSafeLegacyIndexKey(String key) {
        if (key == null || key.length() == 0 || key.endsWith("/")) return false;
        int slash = key.indexOf('/');
        if (slash <= 0 || slash == key.length() - 1) return false;
        if (hasHiddenOrInvalidPathSegment(key)) return false;

        int leafStart = key.lastIndexOf('/') + 1;
        if (leafStart >= key.length()) return false;
        int dot = key.indexOf('.', leafStart);
        if (dot <= leafStart || dot == key.length() - 1) return false;

        String prefix = key.substring(0, slash);
        if (isLegacyAudioIndexPrefix(prefix)) {
            int parserDot = key.indexOf('.', slash + 1);
            if (parserDot <= slash + 1) return false;
            int stemEnd = parserDot;
            while (stemEnd > slash + 1 && Character.isDigit(key.charAt(stemEnd - 1))) stemEnd--;
            if (stemEnd == slash + 1) return false;
        }
        return true;
    }

    private boolean isLegacyAudioIndexPrefix(String prefix) {
        if (prefix == null) return false;
        return prefix.equalsIgnoreCase("sound") || prefix.equalsIgnoreCase("newsound") ||
               prefix.equalsIgnoreCase("music") || prefix.equalsIgnoreCase("newmusic") ||
               prefix.equalsIgnoreCase("streaming");
    }

    private boolean isSafeLegacyFileEntry(ResourceEntry entry) {
        return entry != null && !entry.directory && entry.key != null &&
               entry.file != null && entry.file.isFile() && entry.file.length() > 0L &&
               isSafeLegacyIndexKey(entry.key);
    }

    private boolean isSafeXmlIndexEntry(ResourceEntry entry) {
        if (entry == null || entry.key == null) return false;
        if (entry.directory) return isSafeLegacyDirectoryKey(entry.key);
        return isSafeLegacyFileEntry(entry);
    }

    private boolean isSafeLegacyDirectoryKey(String key) {
        if (key == null || key.length() < 2 || !key.endsWith("/")) return false;
        return !hasHiddenOrInvalidPathSegment(key.substring(0, key.length() - 1));
    }

    private boolean hasHiddenOrInvalidPathSegment(String key) {
        if (key == null || key.length() == 0 || key.startsWith("/") || key.indexOf('\\') >= 0) return true;
        String[] parts = key.split("/", -1);
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (part.length() == 0 || part.equals(".") || part.equals("..") || part.startsWith(".")) return true;
        }
        return false;
    }

    private void addSoundFilenameAlias(Map<String, ResourceEntry> entries, String key, File file) {
        if (key == null || key.indexOf('/') < 0 || file == null || !file.isFile()) return;
        if (!entries.containsKey(key)) entries.put(key, new ResourceEntry(key, file));
    }

    private void addSoundDirectoryAlias(Map<String, ResourceEntry> entries, String key, long lastModified) {
        if (key == null || key.indexOf('/') < 0 || !key.endsWith("/")) return;
        if (!entries.containsKey(key)) entries.put(key, new ResourceEntry(key, null, true, lastModified));
    }

    private void collectDirectory(File root, File directory, String prefix, Map<String, ResourceEntry> entries) {
        File[] children = directory.listFiles();
        if (children == null) return;

        Arrays.sort(children, new Comparator<File>() {
            public int compare(File first, File second) {
                return first.getName().compareToIgnoreCase(second.getName());
            }
        });

        try {
            String rootPath = root.getCanonicalPath();
            for (int i = 0; i < children.length; i++) {
                File child = children[i];
                try {
                    String canonical = child.getCanonicalPath();
                    if (!canonical.equals(rootPath) && !canonical.startsWith(rootPath + File.separator)) continue;

                    String key = prefix + child.getName();
                    if (child.isDirectory()) {
                        String directoryKey = key + "/";
                        if (!entries.containsKey(directoryKey)) {
                            entries.put(directoryKey, new ResourceEntry(directoryKey, child, true, child.lastModified()));
                        }
                        collectDirectory(root, child, directoryKey, entries);
                    } else if (prefix.length() > 0 && child.isFile()) {
                        ResourceEntry existing = entries.get(key);
                        if (existing == null || (existing.file != null && existing.file.isFile() &&
                            existing.file.length() == 0L && child.length() > 0L)) {
                            entries.put(key, new ResourceEntry(key, child));
                        }
                    }
                } catch (IOException ignored) {}
            }
        } catch (IOException ignored) {}
    }

    private String md5File(File file) throws IOException {
        java.security.MessageDigest digest;
        try { digest = java.security.MessageDigest.getInstance("MD5"); }
        catch (Exception e) { throw new IOException("MD5 is unavailable: " + e.getMessage()); }
        InputStream input = new BufferedInputStream(new FileInputStream(file));
        try {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        } finally {
            input.close();
        }
        byte[] hash = digest.digest();
        StringBuffer value = new StringBuffer();
        for (int i = 0; i < hash.length; i++) {
            int part = hash[i] & 255;
            if (part < 16) value.append('0');
            value.append(Integer.toHexString(part));
        }
        return value.toString();
    }

    private void serveResourceFile(Socket socket, String relativePath, boolean headOnly, List<String> headers) throws IOException {
        if (relativePath == null || relativePath.length() == 0) {
            writeError(socket, 404, "Not Found");
            return;
        }

        File file = resolveResourceFile(relativePath);
        if (file == null) {
            writeError(socket, 404, "Not Found");
            return;
        }

        long totalLength = file.length();
        long start = 0L;
        long end = totalLength - 1L;
        int status = 200;
        String reason = "OK";
        String range = getHeader(headers, "Range");
        if (range != null && range.toLowerCase(Locale.ENGLISH).startsWith("bytes=") && totalLength > 0L) {
            String spec = range.substring(6).trim();
            int comma = spec.indexOf(',');
            if (comma >= 0) spec = spec.substring(0, comma).trim();
            int dash = spec.indexOf('-');
            boolean valid = dash >= 0;
            if (valid) {
                String left = spec.substring(0, dash).trim();
                String right = spec.substring(dash + 1).trim();
                try {
                    if (left.length() == 0) {
                        long suffix = Long.parseLong(right);
                        if (suffix <= 0L) valid = false;
                        else start = Math.max(0L, totalLength - suffix);
                    } else {
                        start = Long.parseLong(left);
                        if (right.length() > 0) end = Long.parseLong(right);
                    }
                } catch (NumberFormatException e) {
                    valid = false;
                }
            }
            if (valid && (start < 0L || start >= totalLength || end < start)) valid = false;
            if (valid) {
                if (end >= totalLength) end = totalLength - 1L;
                status = 206;
                reason = "Partial Content";
            } else {
                OutputStream errorOut = socket.getOutputStream();
                String response = "HTTP/1.0 416 Range Not Satisfiable\r\n" +
                    "Content-Range: bytes */" + totalLength + "\r\n" +
                    "Accept-Ranges: bytes\r\n" +
                    "Content-Length: 0\r\n" +
                    "Connection: close\r\n\r\n";
                errorOut.write(response.getBytes("ISO-8859-1"));
                errorOut.flush();
                return;
            }
        }

        long contentLength = totalLength == 0L ? 0L : end - start + 1L;
        String etag = md5File(file);
        OutputStream out = socket.getOutputStream();
        StringBuffer responseHeaders = new StringBuffer();
        responseHeaders.append("HTTP/1.0 ").append(status).append(' ').append(reason).append("\r\n");
        responseHeaders.append("Content-Type: application/octet-stream\r\n");
        responseHeaders.append("Content-Length: ").append(contentLength).append("\r\n");
        responseHeaders.append("Accept-Ranges: bytes\r\n");
        responseHeaders.append("ETag: \"").append(etag).append("\"\r\n");
        SimpleDateFormat httpDateFormat = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        httpDateFormat.setTimeZone(TimeZone.getTimeZone("GMT"));
        responseHeaders.append("Last-Modified: ").append(httpDateFormat.format(new java.util.Date(file.lastModified()))).append("\r\n");
        if (status == 206) responseHeaders.append("Content-Range: bytes ").append(start).append('-').append(end).append('/').append(totalLength).append("\r\n");
        responseHeaders.append("Connection: close\r\n\r\n");
        out.write(responseHeaders.toString().getBytes("ISO-8859-1"));

        if (!headOnly && contentLength > 0L) {
            RandomAccessFile fileInput = new RandomAccessFile(file, "r");
            try {
                fileInput.seek(start);
                byte[] buffer = new byte[8192];
                long remaining = contentLength;
                while (remaining > 0L) {
                    int count = fileInput.read(buffer, 0, (int)Math.min((long)buffer.length, remaining));
                    if (count < 0) break;
                    out.write(buffer, 0, count);
                    remaining -= count;
                }
            } finally {
                fileInput.close();
            }
        }
        out.flush();
    }

    private File resolveResourceFile(String relativePath) {
        File direct = getSafeResourceFile(relativePath);
        if (direct != null) {
            return direct;
        }

        String underscored = relativePath.replace(' ', '_');
        if (!underscored.equals(relativePath)) {
            File found = getSafeResourceFile(underscored);
            if (found != null) {
                return found;
            }
        }

        String spaced = relativePath.replace('_', ' ');
        if (!spaced.equals(relativePath)) {
            File found = getSafeResourceFile(spaced);
            if (found != null) {
                return found;
            }
        }

        int slash = relativePath.indexOf('/');
        if (slash > 0) {
            String prefix = relativePath.substring(0, slash);
            String[] aliases = getLegacyAudioDirectories(prefix);
            if (aliases != null) {
                String suffix = relativePath.substring(slash);
                for (int i = 0; i < aliases.length; i++) {
                    String candidate = aliases[i] + suffix;
                    File found = getSafeResourceFile(candidate);
                    if (found != null) return found;

                    found = getSafeResourceFile(candidate.replace(' ', '_'));
                    if (found != null) return found;

                    found = getSafeResourceFile(candidate.replace('_', ' '));
                    if (found != null) return found;
                }
            }
        }

        return null;
    }

    private File getSafeResourceFile(String relativePath) {
        if (relativePath == null || relativePath.length() == 0 || relativePath.startsWith("/") ||
            relativePath.indexOf('\\') >= 0) return null;
        File emptyFallback = null;
        for (int i = 0; i < resourceDirectories.size(); i++) {
            try {
                File root = resourceDirectories.get(i);
                File file = new File(root, relativePath.replace('/', File.separatorChar)).getCanonicalFile();
                String rootPath = root.getCanonicalPath();
                if (!file.getPath().startsWith(rootPath + File.separator) || !file.isFile()) continue;
                if (file.length() > 0L) return file;
                if (emptyFallback == null) emptyFallback = file;
            } catch (IOException ignored) {}
        }
        return emptyFallback;
    }

    private void writeTextResponse(Socket socket, int status, String reason, String contentType, String body, boolean headOnly) throws IOException {
        byte[] data = body.getBytes("UTF-8");
        writeBinaryResponse(socket, status, reason, contentType, data, headOnly);
    }

    private void writeError(Socket socket, int status, String reason) throws IOException {
        writeTextResponse(socket, status, reason, "text/plain; charset=UTF-8", reason + "\n", false);
    }

    private void writeHeaders(OutputStream out, int status, String reason, String contentType, long contentLength) throws IOException {
        String headers = "HTTP/1.0 " + status + " " + reason + "\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + contentLength + "\r\n" +
                "Connection: close\r\n\r\n";
        out.write(headers.getBytes("ISO-8859-1"));
    }

    private String xmlEscape(String value) {
        String escaped = value.replace("&", "&amp;");
        escaped = escaped.replace("<", "&lt;");
        escaped = escaped.replace(">", "&gt;");
        escaped = escaped.replace("\"", "&quot;");
        escaped = escaped.replace("'", "&apos;");
        return escaped;
    }

    private static class ResourceEntry {
        private final String key;
        private final File file;
        private final boolean directory;
        private final long lastModified;

        private ResourceEntry(String key, File file) {
            this(key, file, file != null && file.isDirectory(), file == null ? 0L : file.lastModified());
        }

        private ResourceEntry(String key, File file, boolean directory, long lastModified) {
            this.key = key;
            this.file = file;
            this.directory = directory;
            this.lastModified = lastModified;
        }
    }
}
