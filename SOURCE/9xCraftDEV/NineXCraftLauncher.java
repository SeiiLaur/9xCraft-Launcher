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
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import javax.sound.midi.*;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.imageio.ImageIO;
import java.io.File;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Image;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import javax.swing.AbstractButton;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JTable;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.UIDefaults;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;

public class NineXCraftLauncher extends JFrame {

private static String getOS() {
    String os = System.getProperty("os.name").toLowerCase();

    if (os.indexOf("win") >= 0) return "windows";
    if (os.indexOf("linux") >= 0) return "linux";
    if (os.indexOf("unix") >= 0) return "linux";
    if (os.indexOf("mac") >= 0) return "mac";

    return "unknown";
}

public static boolean keepLogWindowGlobal = false;

private JLabel folderWarningLabel;
private Timer folderWarningTimer;

    private JComboBox versionBox;
private JTextField userField = new StoneField("Player");
private String offlineUsername = "Player";
private String microsoftProfileName = "";
private boolean accountModeOnline = false;
private boolean microsoftAccountAvailable = false;
private boolean updatingUsernameField = false;
private boolean microsoftModeOptionConfigured = false;
private long lastMicrosoftAuthSuccess = 0L;
private AccountModeSwitch accountModeSwitch;
private JTextField widthField = new StoneField("854");
private JTextField heightField = new StoneField("480");
private JTextField minMemField = new StoneField("128");
private JTextField maxMemField = new StoneField("256");

    private JCheckBox keepLevelDat = new JCheckBox("Keep level.dat file (RubyDung)");
    private JCheckBox keepLogOpen = new JCheckBox("Keep log window open");
    private JCheckBox softwareGL = new JCheckBox("Use Software Rendering");
    private JCheckBox noDDraw = new JCheckBox("Disable DirectDraw");
    private JCheckBox fullscreenBox = new JCheckBox("Fullscreen");
    private JCheckBox standaloneMode = new JCheckBox("Use Standalone Mode");
    private JCheckBox discordRichPresence = new JCheckBox("Discord Rich Presence");
    private JCheckBox useBetacraftProxy = new JCheckBox("Use Betacraft proxy (resource fix)");

    private File optionsFile = new File(getLauncherDirectory(), "options.txt");
    private File javaConfigFile = new File(getLauncherDirectory(), "java.txt");

    private String customJavaPath = null;
    public static String customJvmArgs = "";
private String selectedSkin = "DEFAULT";
private File skinsDirectory = getLauncherSkinsDirectory();
private boolean darkMode = false;
private boolean dontShowModsReminder = false;
private JMenuItem darkModeItem;
private JMenuItem microsoftAccountMenuItem;
private String zoomMode = "MEDIUM";
private static String[] launcherStartupArguments = new String[0];
private boolean terminalMode = false;
private Process terminalProcess;

private java.util.List<String> recentJars = new ArrayList<String>();
private static final int MAX_RECENT = 5;

static {
    String savedZoom = readOptionValue("zoom", "MEDIUM");
    String zoomVersion = readOptionValue("zoomScaleVersion", "1");
    if (!"2".equals(zoomVersion)) {
        if ("SMALL".equalsIgnoreCase(savedZoom)) savedZoom = "TINY";
        else if ("LARGE".equalsIgnoreCase(savedZoom)) savedZoom = "HUGE";
    }
    ZoomSupport.configure(savedZoom);
}

    public NineXCraftLauncher() {
        this(false);
    }

    private NineXCraftLauncher(boolean terminalMode) {
        super("9xCraft Launcher");
        this.terminalMode = terminalMode;

        darkMode = Boolean.valueOf(readOptionValue("darkMode", "false")).booleanValue();
        String savedZoom = readOptionValue("zoom", "MEDIUM");
        String zoomVersion = readOptionValue("zoomScaleVersion", "1");
        if (!"2".equals(zoomVersion)) {
            if ("SMALL".equalsIgnoreCase(savedZoom)) savedZoom = "TINY";
            else if ("LARGE".equalsIgnoreCase(savedZoom)) savedZoom = "HUGE";
        }
        zoomMode = ZoomSupport.normalizeMode(savedZoom);
        ZoomSupport.configure(zoomMode);

        setSize(ZoomSupport.scaleDimension(new Dimension(460, 420)));
setResizable(false);
setLocationRelativeTo(null);
setExtendedState(JFrame.NORMAL);
setContentPane(new JPanel() {

    Image lightDirt = LauncherResources.getImage("/1.png");
    java.net.URL darkDirtURL = getClass().getResource("/3.png");
    Image darkDirt = darkDirtURL == null ? null : LauncherResources.getImage("/3.png");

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

    Image stone = LauncherResources.getStoneImage(darkMode);

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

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

java.net.URL headerURL = getClass().getResource("/header.png");
if (headerURL != null) {

    JPanel headerPanel = new JPanel() {

        private Image shadow = LauncherResources.getIcon("/17.png").getImage();

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            int width = getWidth();
            int height = getHeight();
            int shadowHeight = ZoomSupport.scale(shadow.getHeight(null));

            g.drawImage(shadow,
                    0,
                    height - shadowHeight,
                    width,
                    shadowHeight,
                    null);
        }
    };

    headerPanel.setLayout(new BorderLayout());
    headerPanel.setOpaque(false);

    JLabel header = new JLabel(LauncherResources.getScaledIcon("/header.png"));
    header.setHorizontalAlignment(SwingConstants.CENTER);

    headerPanel.add(header, BorderLayout.CENTER);

    add(headerPanel, BorderLayout.NORTH);
}

versionBox = new JComboBox(loadVersions());
versionBox.setMaximumRowCount(4);

versionBox.setBorder(BorderFactory.createEmptyBorder());
versionBox.setUI(createVersionBoxUI());
versionBox.setFocusable(false);

versionBox.setRenderer(new DefaultListCellRenderer() {

    private Image stone = LauncherResources.getImage("/stone_box.jpg");

    public Component getListCellRendererComponent(
            JList list, Object value, int index,
            boolean isSelected, boolean cellHasFocus) {

        JLabel label;

        if (index == -1) {
            label = new JLabel(value.toString()) {
                protected void paintComponent(Graphics g) {
                    if (stone != null) {
                        g.drawImage(stone, 0, 0, getWidth(), getHeight(), this);
                    }
                    super.paintComponent(g);
                }
            };

            label.setOpaque(false);
            label.setForeground(Color.BLACK);
            label.setFont(list.getFont());
            label.setBorder(BorderFactory.createEmptyBorder(0, ZoomSupport.scale(6), 0, 0));

        } else {
            label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);

            label.setForeground(darkMode ? Color.WHITE : Color.BLACK);
        }

        return label;
    }
});

center.add(new OutlineLabel("Minecraft Version:"));
center.add(versionBox);

center.add(new OutlineLabel("Username:"));
JPanel usernamePanel = new JPanel(new BorderLayout(0, 0));
usernamePanel.setOpaque(false);
usernamePanel.add(userField, BorderLayout.CENTER);
accountModeSwitch = new AccountModeSwitch();
accountModeSwitch.setPreferredSize(new Dimension(ZoomSupport.scale(24), ZoomSupport.scale(24)));
accountModeSwitch.setMinimumSize(accountModeSwitch.getPreferredSize());
accountModeSwitch.setMaximumSize(accountModeSwitch.getPreferredSize());
accountModeSwitch.setToolTipText("Not authorized");
accountModeSwitch.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        if (accountModeSwitch.isEnabled()) {
            playLauncherButtonSound();
            toggleAccountMode();
        }
    }
});
usernamePanel.add(accountModeSwitch, BorderLayout.EAST);
center.add(usernamePanel);

center.add(new OutlineLabel("Width:"));
center.add(widthField);

center.add(new OutlineLabel("Height:"));
center.add(heightField);

center.add(new OutlineLabel("Min Memory (MB):"));
center.add(minMemField);

center.add(new OutlineLabel("Max Memory (MB):"));
center.add(maxMemField);

center.add(softwareGL);
center.add(noDDraw);

fullscreenBox.setForeground(Color.WHITE);
fullscreenBox.setOpaque(false);
center.add(fullscreenBox);

softwareGL.setForeground(Color.WHITE);
noDDraw.setForeground(Color.WHITE);
keepLogOpen.setForeground(Color.WHITE);
keepLogOpen.setOpaque(false);
softwareGL.setOpaque(false);
noDDraw.setOpaque(false);
center.add(keepLogOpen);

add(center, BorderLayout.CENTER);

final ImageIcon normalIcon = LauncherResources.getScaledIcon("/launch_button.jpg");

final ImageIcon hoverIcon = LauncherResources.getScaledIcon("/launch_button_hover.jpg");

final ImageIcon pressIcon = LauncherResources.getScaledIcon("/launch_button_pressed.jpg");

final JButton launchButton = new JButton(normalIcon);

launchButton.setPreferredSize(new Dimension(
        normalIcon.getIconWidth(),
        normalIcon.getIconHeight()
));

launchButton.setContentAreaFilled(false);
launchButton.setBorderPainted(false);
launchButton.setFocusPainted(false);
launchButton.setOpaque(false);

launchButton.addMouseListener(new MouseAdapter() {

    public void mouseEntered(MouseEvent e) {
        launchButton.setIcon(hoverIcon);
    }

    public void mouseExited(MouseEvent e) {
        launchButton.setIcon(normalIcon);
    }

    public void mousePressed(MouseEvent e) {
        launchButton.setIcon(pressIcon);
    }

    public void mouseReleased(MouseEvent e) {
        launchButton.setIcon(normalIcon);
    }
});

final int footerCharacterHeight = ZoomSupport.scale(60);
final int footerCharacterWidth = Math.round(footerCharacterHeight * 130.0f / 112.0f);
final Image footerCharacter = LauncherResources.getImage("/Yumiko.png");
final JPanel footerCharacterSlot = new JPanel();
footerCharacterSlot.setOpaque(false);
footerCharacterSlot.setPreferredSize(new Dimension(footerCharacterWidth, ZoomSupport.scale(1)));
footerCharacterSlot.setMinimumSize(footerCharacterSlot.getPreferredSize());
footerCharacterSlot.setMaximumSize(footerCharacterSlot.getPreferredSize());

final Font websiteFont = ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 8));
final JPanel websiteText = new JPanel();
websiteText.setOpaque(false);
websiteText.setPreferredSize(new Dimension(ZoomSupport.scale(88), ZoomSupport.scale(44)));
websiteText.setMinimumSize(new Dimension(ZoomSupport.scale(64), ZoomSupport.scale(44)));
websiteText.setMaximumSize(new Dimension(ZoomSupport.scale(150), ZoomSupport.scale(44)));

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
    public void actionPerformed(ActionEvent e) {
        playLauncherButtonSound();
        openLauncherWebsite();
    }
});

final int footerTextWidth = ZoomSupport.scale(260);
final int footerAlignmentOffset = ZoomSupport.scale(-10);
final int launchButtonNudge = ZoomSupport.scale(20);
final Dimension launchButtonSize = launchButton.getPreferredSize();
launchButton.setMinimumSize(launchButtonSize);
launchButton.setMaximumSize(launchButtonSize);

final JPanel launchActionRow = new JPanel();
launchActionRow.setOpaque(false);
launchActionRow.setLayout(new BoxLayout(launchActionRow, BoxLayout.X_AXIS));
launchActionRow.setAlignmentX(Component.LEFT_ALIGNMENT);

final int launchButtonSlotWidth = footerTextWidth + footerAlignmentOffset;
final int availableSpace = Math.max(0, launchButtonSlotWidth - launchButtonSize.width);
final int leftGap = Math.max(0, availableSpace - launchButtonNudge);
final int rightGap = availableSpace - leftGap;

final JPanel launchButtonSlot = new JPanel();
launchButtonSlot.setOpaque(false);
launchButtonSlot.setLayout(new BoxLayout(launchButtonSlot, BoxLayout.X_AXIS));
launchButtonSlot.add(Box.createHorizontalStrut(leftGap));
launchButtonSlot.add(launchButton);
launchButtonSlot.add(Box.createHorizontalStrut(rightGap));

Dimension slotSize = new Dimension(launchButtonSlotWidth, launchButtonSize.height);
launchButtonSlot.setPreferredSize(slotSize);
launchButtonSlot.setMinimumSize(slotSize);
launchButtonSlot.setMaximumSize(slotSize);

launchActionRow.add(launchButtonSlot);
launchActionRow.add(footerCharacterSlot);
launchActionRow.add(Box.createHorizontalStrut(ZoomSupport.scale(2)));
launchActionRow.add(websiteText);
launchActionRow.add(Box.createHorizontalStrut(ZoomSupport.scale(2)));
launchActionRow.add(linkButton);
launchActionRow.setPreferredSize(new Dimension(ZoomSupport.scale(460), ZoomSupport.scale(44)));
launchActionRow.setMinimumSize(launchActionRow.getPreferredSize());
launchActionRow.setMaximumSize(launchActionRow.getPreferredSize());

folderWarningLabel = new JLabel("", SwingConstants.CENTER);
folderWarningLabel.setForeground(Color.RED);
folderWarningLabel.setVisible(false);
folderWarningLabel.setText("");

final JPanel launchPanel = new JPanel();
launchPanel.setOpaque(false);
launchPanel.setLayout(new BoxLayout(launchPanel, BoxLayout.Y_AXIS));
folderWarningLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

launchPanel.add(folderWarningLabel);
launchPanel.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(5))));
launchPanel.add(launchActionRow);
launchPanel.add(Box.createRigidArea(new Dimension(0, ZoomSupport.scale(5))));

final Font footerFont = ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 9));
final FontMetrics footerMetrics = getFontMetrics(footerFont);
final int footerHeight = footerMetrics.getHeight() + ZoomSupport.scale(4);
JLabel footer = new OutlineLabel(
    "VER_113R120126; Distributed by Yumiko; December 2026",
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
    private Image shadow = LauncherResources.getIcon("/17.png").getImage();

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int shadowHeight = ZoomSupport.scale(shadow.getHeight(null));
        g.drawImage(shadow,
                0, 0, width, shadowHeight,
                0, shadow.getHeight(null), 1, 0,
                null);
    }

    protected void paintChildren(Graphics g) {
        super.paintChildren(g);

        if (footerCharacter != null) {
            Point characterPoint = SwingUtilities.convertPoint(footerCharacterSlot, 0, 0, this);
            g.drawImage(footerCharacter, characterPoint.x, getHeight() - footerCharacterHeight,
                    footerCharacterWidth, footerCharacterHeight, this);
        }

        if (websiteText.getWidth() > 0) {
            Point textPoint = SwingUtilities.convertPoint(websiteText, 0, 0, this);
            Point linkPoint = SwingUtilities.convertPoint(linkButton, 0, 0, this);
            int availableHeight = getHeight() - linkPoint.y;

            if (availableHeight > 0) {
                Font drawFont = websiteFont;
                FontMetrics metrics = g.getFontMetrics(drawFont);
                ArrayList lines = null;
                int lineHeight = metrics.getHeight();

                while (true) {
                    lines = new ArrayList();
                    String[] words = "9xCraft has its own website! You can check it out at http://9xcraft.org!".split(" ");
                    String currentLine = "";

                    for (int i = 0; i < words.length; i++) {
                        String word = words[i];
                        String candidate = currentLine.length() == 0 ? word : currentLine + " " + word;

                        if (currentLine.length() > 0 && metrics.stringWidth(candidate) > websiteText.getWidth()) {
                            lines.add(currentLine);
                            currentLine = "";
                        }

                        while (word.length() > 0 && metrics.stringWidth(word) > websiteText.getWidth()) {
                            int splitAt = word.length();
                            while (splitAt > 1 && metrics.stringWidth(word.substring(0, splitAt)) > websiteText.getWidth()) {
                                splitAt--;
                            }
                            lines.add(word.substring(0, splitAt));
                            word = word.substring(splitAt);
                        }

                        if (word.length() > 0) {
                            if (currentLine.length() == 0) {
                                currentLine = word;
                            } else {
                                currentLine = currentLine + " " + word;
                            }
                        }
                    }

                    if (currentLine.length() > 0) {
                        lines.add(currentLine);
                    }

                    lineHeight = metrics.getHeight();
                    if (lines.size() * lineHeight <= availableHeight || drawFont.getSize2D() <= 1.0f) {
                        break;
                    }

                    drawFont = drawFont.deriveFont(Math.max(1.0f, drawFont.getSize2D() - 0.5f));
                    metrics = g.getFontMetrics(drawFont);
                }

                Graphics textGraphics = g.create();
                textGraphics.setFont(drawFont);
                textGraphics.setColor(Color.WHITE);
                textGraphics.clipRect(textPoint.x, linkPoint.y, websiteText.getWidth(), availableHeight);
                int y = linkPoint.y + metrics.getAscent();

                for (int i = 0; i < lines.size(); i++) {
                    textGraphics.drawString((String) lines.get(i), textPoint.x, y + i * lineHeight);
                }

                textGraphics.dispose();
            }
        }
    }
};

bottomPanel.setLayout(new BorderLayout());
bottomPanel.setOpaque(false);
bottomPanel.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(4), 0, 0, 0));
bottomPanel.add(launchPanel, BorderLayout.CENTER);
bottomPanel.add(footerPanel, BorderLayout.SOUTH);

add(bottomPanel, BorderLayout.SOUTH);

        launchButton.addActionListener(new ActionListener(){
            public void actionPerformed(ActionEvent e){
                playLauncherButtonSound();
                saveOptions();
                launchGame();
            }
        });

        loadOptions();
        installUsernameTracking();
        refreshMicrosoftAccountModeState(!microsoftModeOptionConfigured);
        microsoftModeOptionConfigured = true;
        versionBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playLauncherButtonSound();
            }
        });
        installCheckboxSound(softwareGL);
        installCheckboxSound(noDDraw);
        installCheckboxSound(fullscreenBox);
        installCheckboxSound(keepLogOpen);
        installCheckboxSound(keepLevelDat);
        installCheckboxSound(standaloneMode);
        installCheckboxSound(useBetacraftProxy);
        useBetacraftProxy.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveOptions();
            }
        });
        addWindowFocusListener(new WindowAdapter() {
            public void windowGainedFocus(WindowEvent e) {
                refreshMicrosoftAccountModeState(false);
                updateMicrosoftAccountMenuItem();
            }
        });
        discordRichPresence.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                playLauncherButtonSound();
                saveOptions();
            }
        });
        loadJavaConfig();
        if (darkMode) {
            DarkMode.apply(true);
        }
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

    private void updateMicrosoftAccountMenuItem() {
        if (microsoftAccountMenuItem == null) return;
        microsoftAccountMenuItem.setText(MicrosoftAuth.hasSavedAccount(MicrosoftAuth.getAccountFile()) ? "Log Out" : "Log In");
    }

    private void installUsernameTracking() {
        userField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { captureOfflineUsername(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { captureOfflineUsername(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { captureOfflineUsername(); }
        });
    }

    private void captureOfflineUsername() {
        if (!updatingUsernameField && !accountModeOnline) {
            offlineUsername = userField.getText();
        }
    }

    private void setDisplayedUsername(String username) {
        updatingUsernameField = true;
        userField.setText(username == null ? "" : username);
        updatingUsernameField = false;
    }

    private void updateAccountModeSwitchAppearance() {
        if (accountModeSwitch == null) return;
        accountModeSwitch.setOnlineState(accountModeOnline);
        accountModeSwitch.setEnabled(microsoftAccountAvailable);
        accountModeSwitch.setCursor(Cursor.getPredefinedCursor(microsoftAccountAvailable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        userField.setEditable(!accountModeOnline);
        if (!microsoftAccountAvailable) {
            accountModeSwitch.setToolTipText("Not authorized");
        } else if (accountModeOnline) {
            accountModeSwitch.setToolTipText("Online mode");
        } else {
            accountModeSwitch.setToolTipText("Offline mode");
        }
        accountModeSwitch.repaint();
    }

    private void refreshMicrosoftAccountModeState(boolean activateOnNewAuthentication) {
        File accountFile = MicrosoftAuth.getAccountFile();
        boolean hasAccount = MicrosoftAuth.hasSavedAccount(accountFile);
        String savedProfileName = hasAccount ? MicrosoftAuth.getSavedProfileName(accountFile) : "";
        long authSuccess = hasAccount ? MicrosoftAuth.getSavedAuthTimestamp(accountFile) : 0L;
        boolean newlyAuthenticated = authSuccess > lastMicrosoftAuthSuccess;
        if (hasAccount && savedProfileName != null && savedProfileName.length() > 0) {
            microsoftAccountAvailable = true;
            microsoftProfileName = savedProfileName;
            if (activateOnNewAuthentication && (newlyAuthenticated || !microsoftModeOptionConfigured)) {
                accountModeOnline = true;
            }
            if (accountModeOnline) {
                setDisplayedUsername(microsoftProfileName);
            } else {
                setDisplayedUsername(offlineUsername);
            }
        } else {
            microsoftAccountAvailable = false;
            microsoftProfileName = "";
            accountModeOnline = false;
            setDisplayedUsername(offlineUsername);
        }
        if (authSuccess > lastMicrosoftAuthSuccess) lastMicrosoftAuthSuccess = authSuccess;
        updateAccountModeSwitchAppearance();
    }

    private void applyMicrosoftAccount(String profileName) {
        if (profileName == null || profileName.trim().length() == 0) return;
        microsoftProfileName = profileName;
        microsoftAccountAvailable = true;
        accountModeOnline = true;
        lastMicrosoftAuthSuccess = MicrosoftAuth.getSavedAuthTimestamp(MicrosoftAuth.getAccountFile());
        setDisplayedUsername(microsoftProfileName);
        updateAccountModeSwitchAppearance();
    }

    private void toggleAccountMode() {
        File accountFile = MicrosoftAuth.getAccountFile();
        if (!MicrosoftAuth.hasSavedAccount(accountFile)) {
            microsoftAccountAvailable = false;
            accountModeOnline = false;
            setDisplayedUsername(offlineUsername);
            updateAccountModeSwitchAppearance();
            return;
        }
        String profileName = MicrosoftAuth.getSavedProfileName(accountFile);
        if (profileName == null || profileName.trim().length() == 0) {
            refreshMicrosoftAccountModeState(false);
            return;
        }
        microsoftProfileName = profileName;
        microsoftAccountAvailable = true;
        accountModeOnline = !accountModeOnline;
        if (accountModeOnline) {
            setDisplayedUsername(microsoftProfileName);
        } else {
            setDisplayedUsername(offlineUsername);
        }
        updateAccountModeSwitchAppearance();
        saveOptions();
    }

    private void handleMicrosoftAccountMenuAction() {
        File accountFile = MicrosoftAuth.getAccountFile();
        if (MicrosoftAuth.hasSavedAccount(accountFile)) {
            try {
                MicrosoftAuth.removeSavedAccount(accountFile);
                microsoftAccountAvailable = false;
                microsoftProfileName = "";
                accountModeOnline = false;
                lastMicrosoftAuthSuccess = 0L;
                setDisplayedUsername(offlineUsername);
                updateAccountModeSwitchAppearance();
                updateMicrosoftAccountMenuItem();
                saveOptions();
                JOptionPane pane = new JOptionPane("Logout successful.", JOptionPane.INFORMATION_MESSAGE);
                JDialog dialog = pane.createDialog(this, "Microsoft Account");
                dialog.setResizable(false);
                dialog.setVisible(true);
                dialog.dispose();
            } catch (Exception e) {
                updateMicrosoftAccountMenuItem();
                JOptionPane.showMessageDialog(this,
                    "Could not log out of the Microsoft account.\n\n" + e.getMessage(),
                    "Microsoft Account",
                    JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        if (!accountModeOnline) {
            offlineUsername = userField.getText();
        }
        try {
            MicrosoftAuth.Account account = MicrosoftAuth.authenticate(
                this,
                MicrosoftAuth.readClientId(getLauncherDirectory()),
                accountFile);
            if (account != null && account.name != null && account.name.length() > 0) {
                applyMicrosoftAccount(account.name);
                saveOptions();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Microsoft sign-in failed.\n\n" + e.getMessage(),
                "Microsoft Account",
                JOptionPane.ERROR_MESSAGE);
        }
        refreshMicrosoftAccountModeState(false);
        if (microsoftAccountAvailable && microsoftProfileName.length() > 0 && accountModeOnline) {
            setDisplayedUsername(microsoftProfileName);
        }
        updateMicrosoftAccountMenuItem();
    }

    private void openLauncherWebsite() {
        try {
            String os = getOS();
            if (os.equals("windows")) {
                Runtime.getRuntime().exec(new String[] { "rundll32", "url.dll,FileProtocolHandler", "http://9xcraft.org" });
            } else if (os.equals("mac")) {
                Runtime.getRuntime().exec(new String[] { "open", "http://9xcraft.org" });
            } else {
                Runtime.getRuntime().exec(new String[] { "xdg-open", "http://9xcraft.org" });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not open the 9xCraft website.\n\n" + e.getMessage(), "Website", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");

microsoftAccountMenuItem = new JMenuItem();
microsoftAccountMenuItem.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) {
        playLauncherButtonSound();
        handleMicrosoftAccountMenuAction();
    }
});
updateMicrosoftAccountMenuItem();
fileMenu.add(microsoftAccountMenuItem);
fileMenu.addSeparator();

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
fileMenu.addMenuListener(new javax.swing.event.MenuListener() {
    public void menuSelected(javax.swing.event.MenuEvent e) {
        refreshMicrosoftAccountModeState(false);
        updateMicrosoftAccountMenuItem();
    }
    public void menuDeselected(javax.swing.event.MenuEvent e) {}
    public void menuCanceled(javax.swing.event.MenuEvent e) {}
});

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
zoomMenu.add(tinyZoomItem);
zoomMenu.add(smallZoomItem);
zoomMenu.add(mediumZoomItem);
zoomMenu.add(largeZoomItem);
zoomMenu.add(hugeZoomItem);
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
            JButton arrow;
            if (darkMode) {
                javax.swing.plaf.basic.BasicArrowButton darkArrow =
                    new javax.swing.plaf.basic.BasicArrowButton(
                        SwingConstants.SOUTH,
                        new Color(72, 72, 72),
                        new Color(215, 215, 215),
                        new Color(240, 240, 240),
                        new Color(105, 105, 105)
                    );
                darkArrow.setBackground(new Color(72, 72, 72));
                darkArrow.setForeground(Color.WHITE);
                darkArrow.setBorder(BorderFactory.createLineBorder(new Color(105, 105, 105), ZoomSupport.scale(1)));
                darkArrow.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(18, 18)));
                darkArrow.setFocusable(false);
                arrow = darkArrow;
            } else {
                arrow = super.createArrowButton();
            }
            arrow.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    playLauncherButtonSound();
                }
            });
            return arrow;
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
        File javaBinDirectory = new File(System.getProperty("java.home"), "bin");
        String[] executableNames;

        if (getOS().equals("windows")) {
            executableNames = new String[] { "javaw.exe", "java.exe" };
        } else {
            executableNames = new String[] { "java" };
        }

        File javaExecutable = null;
        for (int i = 0; i < executableNames.length; i++) {
            File candidate = new File(javaBinDirectory, executableNames[i]);
            if (candidate.isFile()) {
                javaExecutable = candidate;
                break;
            }
        }

        String executablePath = javaExecutable == null ? "java" : javaExecutable.getAbsolutePath();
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
        builder.directory(new File(System.getProperty("user.dir")));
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
        File jar = new File("InfPaint.jar");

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
            Image stone = LauncherResources.getStoneImage(darkMode);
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

                InputStream midiStream = getClass().getResourceAsStream("/s.mid");
                if (midiStream != null) {
                    Sequence sequence = MidiSystem.getSequence(midiStream);
                    sequencer.setSequence(sequence);
                    sequencer.start();
                } else {
                    System.err.println("Could not find s.mid in JAR!");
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
            InputStream raw = NineXCraftLauncher.class.getResourceAsStream("/button2.wav");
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
            InputStream raw = getClass().getResourceAsStream("/Button.wav");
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

    try {
        String api =
        "https://safebooru.org/index.php?page=dapi&s=post&q=index&tags=kasane_teto&limit=100";

        URL url = new URL(api);
        java.net.HttpURLConnection conn =
        (java.net.HttpURLConnection) url.openConnection();
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        BufferedReader br =
        new BufferedReader(new InputStreamReader(conn.getInputStream()));

        java.util.ArrayList links = new java.util.ArrayList();
        String line;

        while ((line = br.readLine()) != null) {
            int index = line.indexOf("file_url=\"");
            while (index != -1) {
                int start = index + 10;
                int end = line.indexOf("\"", start);
                if (end > start) {
                    String link = line.substring(start, end);
                    if (!link.startsWith("http")) {
                        link = "https:" + link;
                    }
                    links.add(link);
                }
                index = line.indexOf("file_url=\"", end);
            }
        }

        br.close();

        if (links.size() == 0)
            return null;

        int r = (int)(Math.random() * links.size());
        String selected = (String)links.get(r);
        System.out.println("Teto URL: " + selected);
        return selected;

    } catch (Exception e) {
        e.printStackTrace();
    }

    return null;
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

        String os = getOS();
        if (os.equals("windows")) {
            Runtime.getRuntime().exec("explorer \"" + versionDir.getAbsolutePath() + "\"");
        } else {
            Runtime.getRuntime().exec(new String[]{"xdg-open", versionDir.getAbsolutePath()});
        }

    } catch (Exception ignored) {}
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
            final JDialog reminderDialog = new JDialog(this, "Mods", true);
            reminderDialog.setResizable(false);

            JPanel reminderPanel = new JPanel(new BorderLayout(0, ZoomSupport.scale(9)));
            reminderPanel.setBorder(BorderFactory.createEmptyBorder(
                ZoomSupport.scale(10), ZoomSupport.scale(12),
                ZoomSupport.scale(10), ZoomSupport.scale(12)));
            Color panelBackground = darkMode ? new Color(32, 32, 32) : new Color(238, 238, 238);
            Color panelForeground = darkMode ? new Color(235, 235, 235) : Color.BLACK;
            reminderPanel.setBackground(panelBackground);

            JTextArea reminderText = new JTextArea(
                "Quick reminder that mods specifically have to be compiled for the exact version of Minecraft they're listed for. Also, mods tend to follow different file structures, both internally and externally, depending on whether you're playing a beta version or release.\n\n" +
                "For modern Fabric releases, placing JARs in this folder is not enough by itself: a matching Fabric Loader profile must also be installed for this 9xCraft instance. 9xCraft will detect a Fabric profile that inherits from the selected Minecraft version and use that profile when launching."
            );
            reminderText.setEditable(false);
            reminderText.setLineWrap(true);
            reminderText.setWrapStyleWord(true);
            reminderText.setOpaque(false);
            reminderText.setFocusable(false);
            reminderText.setRows(5);
            reminderText.setColumns(48);
            reminderText.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
            reminderText.setForeground(panelForeground);
            reminderText.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

            JScrollPane reminderScroll = new JScrollPane(reminderText);
            reminderScroll.setBorder(BorderFactory.createEmptyBorder());
            reminderScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            reminderScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            reminderScroll.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(490, 132)));
            reminderScroll.getViewport().setBackground(panelBackground);
            reminderScroll.setBackground(panelBackground);

            final JTextArea loaderDetails = new JTextArea(
                "Babric and similar Beta 1.7.3 loaders use a Fabric-style profile. Their mods are normally placed in the instance's mods folder and must be built for the exact loader and Minecraft version.\n\n" +
                "Path pattern:\n" + new File(new File(base, "<VERSION>"), ".minecraft").getAbsolutePath() + "\n\n" +
                "Selected instance:\n" + new File(versionDirectory, ".minecraft").getAbsolutePath() + "\n\n" +
                "Mods folder:\n" + modsDirectory.getAbsolutePath() + "\n\n" +
                "Important: installing Babric into the instance does not make the vanilla Beta 1.7.3 JAR load Babric automatically. The launcher must start the Babric-installed version/profile, and the mods must target Babric/StationAPI (or the specific loader they were made for)."
            );
            loaderDetails.setEditable(false);
            loaderDetails.setLineWrap(true);
            loaderDetails.setWrapStyleWord(true);
            loaderDetails.setOpaque(false);
            loaderDetails.setFocusable(false);
            loaderDetails.setRows(7);
            loaderDetails.setColumns(48);
            loaderDetails.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
            loaderDetails.setForeground(panelForeground);
            loaderDetails.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));

            final JScrollPane loaderDetailsScroll = new JScrollPane(loaderDetails);
            loaderDetailsScroll.setBorder(BorderFactory.createEmptyBorder());
            loaderDetailsScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            loaderDetailsScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            loaderDetailsScroll.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(490, 166)));
            loaderDetailsScroll.getViewport().setBackground(panelBackground);
            loaderDetailsScroll.setBackground(panelBackground);
            loaderDetailsScroll.setVisible(false);

            JPanel messagePanel = new JPanel(new BorderLayout(0, ZoomSupport.scale(8)));
            messagePanel.setOpaque(false);
            messagePanel.add(reminderScroll, BorderLayout.CENTER);
            messagePanel.add(loaderDetailsScroll, BorderLayout.SOUTH);
            reminderPanel.add(messagePanel, BorderLayout.CENTER);

            final JButton loaderArrow = new JButton("\u25BC");
            loaderArrow.setFocusable(false);
            loaderArrow.setMargin(new Insets(0, 0, 0, 0));
            loaderArrow.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(20, 20)));
            loaderArrow.setBorder(BorderFactory.createEmptyBorder());
            loaderArrow.setContentAreaFilled(false);
            loaderArrow.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.BOLD, 12)));
            loaderArrow.setForeground(panelForeground);

            JLabel loaderLabel = new JLabel("(BETA ONLY) View more info for Babric, etc..");
            loaderLabel.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
            loaderLabel.setForeground(panelForeground);

            JPanel loaderTogglePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, ZoomSupport.scale(4), 0));
            loaderTogglePanel.setOpaque(false);
            loaderTogglePanel.add(loaderArrow);
            loaderTogglePanel.add(loaderLabel);

            final JCheckBox dontShowAgain = new JCheckBox("Don't show this again");
            dontShowAgain.setOpaque(false);
            dontShowAgain.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
            dontShowAgain.setForeground(panelForeground);

            JButton okButton = new JButton("OK");
            okButton.setFont(ZoomSupport.scaleFont(new Font("Dialog", Font.PLAIN, 12)));
            okButton.setPreferredSize(ZoomSupport.scaleDimension(new Dimension(72, 24)));
            okButton.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    if (dontShowAgain.isSelected()) {
                        dontShowModsReminder = true;
                        saveOptions();
                    }
                    reminderDialog.dispose();
                }
            });

            JPanel footerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, ZoomSupport.scale(7), 0));
            footerRight.setOpaque(false);
            footerRight.add(dontShowAgain);
            footerRight.add(okButton);

            JPanel reminderFooter = new JPanel(new BorderLayout(ZoomSupport.scale(5), 0));
            reminderFooter.setOpaque(false);
            reminderFooter.add(loaderTogglePanel, BorderLayout.WEST);
            reminderFooter.add(footerRight, BorderLayout.EAST);
            reminderPanel.add(reminderFooter, BorderLayout.SOUTH);

            loaderArrow.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    boolean expanded = !loaderDetailsScroll.isVisible();
                    loaderDetailsScroll.setVisible(expanded);
                    loaderArrow.setText(expanded ? "\u25B2" : "\u25BC");
                    reminderDialog.setSize(ZoomSupport.scaleDimension(
                        expanded ? new Dimension(520, 430) : new Dimension(520, 270)));
                    reminderDialog.setLocationRelativeTo(NineXCraftLauncher.this);
                    reminderDialog.validate();
                }
            });

            reminderDialog.setContentPane(reminderPanel);
            reminderDialog.getRootPane().setDefaultButton(okButton);
            reminderDialog.setSize(ZoomSupport.scaleDimension(new Dimension(520, 270)));
            reminderDialog.setLocationRelativeTo(this);
            reminderDialog.setVisible(true);
        }

        String os = getOS();
        if (os.equals("windows")) {
            Runtime.getRuntime().exec(new String[] { "explorer", modsDirectory.getAbsolutePath() });
        } else if (os.equals("mac")) {
            Runtime.getRuntime().exec(new String[] { "open", modsDirectory.getAbsolutePath() });
        } else {
            Runtime.getRuntime().exec(new String[] { "xdg-open", modsDirectory.getAbsolutePath() });
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Could not open the mod directory: " + e.getMessage(),
            "Mods", JOptionPane.ERROR_MESSAGE);
    }
}

private void openExtendedConfig() {

    final JDialog dialog = new JDialog(this, "Extended Configuration", true);
    dialog.setSize(ZoomSupport.scaleDimension(new Dimension(390, 150)));
    dialog.setResizable(false);

    JPanel panel = new JPanel() {
        Image stone = LauncherResources.getStoneImage(darkMode);

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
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

    panel.setLayout(new GridLayout(4, 1, 0, 0));
    panel.setOpaque(false);

    keepLevelDat.setForeground(Color.WHITE);
    keepLevelDat.setOpaque(false);
    standaloneMode.setForeground(Color.WHITE);
    standaloneMode.setOpaque(false);
    discordRichPresence.setForeground(Color.WHITE);
    discordRichPresence.setOpaque(false);
    useBetacraftProxy.setForeground(Color.WHITE);
    useBetacraftProxy.setOpaque(false);

    panel.add(keepLevelDat);
    panel.add(standaloneMode);
    panel.add(discordRichPresence);
    panel.add(useBetacraftProxy);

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
        java.net.URL darkDirtURL = getClass().getResource("/3.png");
    Image darkDirt = darkDirtURL == null ? null : LauncherResources.getImage("/3.png");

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
        Image stone = LauncherResources.getStoneImage(darkMode);

        protected void paintComponent(Graphics g) {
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

                    if (folderWarningTimer != null && folderWarningTimer.isRunning())
                        folderWarningTimer.stop();

                    folderWarningTimer = new Timer(5000,new ActionListener(){
                        public void actionPerformed(ActionEvent e){
                            folderWarningLabel.setText(" ");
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
    launchInternal(jarPath);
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

    if (customJavaPath != null && customJavaPath.length() > 0) {
        if (!model.contains(customJavaPath)) {
            model.addElement(customJavaPath);
        }
    }

    String os = getOS();

    if (os.equals("windows")) {
        detectRegistryBothViews(model, "HKLM\\SOFTWARE\\JavaSoft\\Java Runtime Environment");
        detectRegistryBothViews(model, "HKLM\\SOFTWARE\\JavaSoft\\Java Development Kit");
        detectRegistryBothViews(model, "HKLM\\SOFTWARE\\JavaSoft\\JDK");
        detectJavaInstallations(new File("C:\\Program Files\\Java"), model);
        detectJavaInstallations(new File("C:\\Program Files (x86)\\Java"), model);
    }
    else if (os.equals("linux")) {
        detectJavaInstallations(new File("/usr/lib/jvm"), model);
        detectJavaInstallations(new File("/usr/java"), model);
        detectJavaInstallations(new File("/opt/java"), model);
    }
    else if (os.equals("mac")) {
        detectJavaInstallations(new File("/Library/Java/JavaVirtualMachines"), model);
        detectJavaInstallations(new File("/System/Library/Java/JavaVirtualMachines"), model);
    }
}

private void detectJavaInstallations(File base, DefaultListModel model) {

    if (!base.exists()) return;
    File[] files = base.listFiles();
    if (files == null) return;

    for (int i = 0; i < files.length; i++) {
        File dir = files[i];
        if (!dir.isDirectory()) continue;

        File javaExe;
        if (getOS().equals("windows")) {
            javaExe = new File(dir, "bin\\javaw.exe");
        } else {
            javaExe = new File(dir, "bin/java");
        }

        if (javaExe.exists()) {
            String path = javaExe.getAbsolutePath();
            if (!model.contains(path)) {
                model.addElement(path);
            }
        }
    }
}

private void scanLinuxJava(DefaultListModel model) {
    try {
        Process p = Runtime.getRuntime().exec(new String[]{"which", "java"});
        BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
        String line;
        while ((line = br.readLine()) != null) {
            File f = new File(line);
            if (f.exists() && !model.contains(f.getAbsolutePath())) {
                model.addElement(f.getAbsolutePath());
            }
        }
        br.close();
    } catch (Exception ignored) {}

    detectJavaInstallations(new File("/usr/lib/jvm"), model);
    detectJavaInstallations(new File("/usr/java"), model);
    detectJavaInstallations(new File("/opt/java"), model);
}

private void scanMacJava(DefaultListModel model) {
    try {
        Process p = Runtime.getRuntime().exec("/usr/libexec/java_home -V");
        BufferedReader br = new BufferedReader(new InputStreamReader(p.getErrorStream()));
        String line;
        while ((line = br.readLine()) != null) {
            int idx = line.indexOf("/Library/Java/JavaVirtualMachines");
            if (idx != -1) {
                String path = line.substring(idx).trim();
                File javaExec = new File(path + "/Contents/Home/bin/java");
                if (javaExec.exists() && !model.contains(javaExec.getAbsolutePath())) {
                    model.addElement(javaExec.getAbsolutePath());
                }
            }
        }
        br.close();
    } catch (Exception ignored) {}
}

private void detectRegistryBothViews(DefaultListModel model, String key) {
    detectFromRegistry(model, key, "32");
    detectFromRegistry(model, key, "64");
}

private void detectFromRegistry(DefaultListModel model, String baseKey, String regView) {
    try {
        Process p = Runtime.getRuntime().exec(
            new String[] { "reg", "query", baseKey, "/reg:" + regView });

        BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.startsWith("HKEY_LOCAL_MACHINE")) {
                Process p2 = Runtime.getRuntime().exec(
                    new String[] { "reg", "query", line, "/v", "JavaHome", "/reg:" + regView });

                BufferedReader br2 = new BufferedReader(new InputStreamReader(p2.getInputStream()));
                String line2;
                while ((line2 = br2.readLine()) != null) {
                    if (line2.contains("JavaHome")) {
                        int idx = line2.indexOf("REG_SZ");
                        if (idx != -1) {
                            String javaHome = line2.substring(idx + 6).trim();
                            File javaExe = new File(javaHome + "\\bin\\javaw.exe");
                            if (javaExe.exists()) {
                                String path = javaExe.getAbsolutePath();
                                if (!model.contains(path)) {
                                    model.addElement(path);
                                }
                            }
                        }
                    }
                }
                br2.close();
            }
        }
        br.close();
    } catch (Exception ignored) {}
}

    private void openReadme() {
        try {
            File readme = new File("README.txt");
            if (readme.exists()) {
                String os = getOS();
                if (os.equals("windows")) {
                    Runtime.getRuntime().exec("notepad \"" + readme.getAbsolutePath() + "\"");
                } else {
                    Runtime.getRuntime().exec(new String[]{"xdg-open", readme.getAbsolutePath()});
                }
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

    File dir = new File(getLauncherDirectory(), "Versions");
    File[] files = dir.listFiles();
    if (files == null) return new String[] {"No Versions Found"};

    Vector pre = new Vector();
    Vector fourk = new Vector();
    Vector classic = new Vector();
    Vector indev = new Vector();
    Vector infdev = new Vector();
    Vector alpha = new Vector();
    Vector beta = new Vector();
    Vector release = new Vector();
    Vector other = new Vector();

    for (int i = 0; i < files.length; i++) {
        String name = files[i].getName();
        if (!name.toLowerCase().endsWith(".jar"))
            continue;
        if (name.startsWith("Pre_Classic"))
            pre.add(name);
        else if (name.startsWith("4k"))
            fourk.add(name);
        else if (name.startsWith("Classic"))
            classic.add(name);
        else if (name.startsWith("Indev"))
            indev.add(name);
        else if (name.startsWith("Infdev"))
            infdev.add(name);
        else if (name.startsWith("Alpha"))
            alpha.add(name);
        else if (name.startsWith("Beta"))
            beta.add(name);
        else if (name.startsWith("Release"))
            release.add(name);
        else
            other.add(name);
    }

    sortVector(pre);
    sortVector(fourk);
    sortVector(classic);
    sortVector(indev);
    sortVector(infdev);
    sortVector(alpha);
    sortVector(beta);
    sortVector(release);
    sortVector(other);

    Vector all = new Vector();
    all.addAll(pre);
    all.addAll(fourk);
    all.addAll(classic);
    all.addAll(indev);
    all.addAll(infdev);
    all.addAll(alpha);
    all.addAll(beta);
    all.addAll(release);
    all.addAll(other);

    if (all.size() == 0)
        all.add("No Versions Found");

    String[] arr = new String[all.size()];
    all.copyInto(arr);
    return arr;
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
    if (name.contains("pcgamer") || name.contains("b1.3-demo") ||
        (name.startsWith("beta 1.3") && name.contains("demo")))
        return 11704;
    if (name.startsWith("alpha 1.0.8"))
        return 11703;
    if (name.contains("beta 1.9 pre") || name.contains("beta 1.9-pre") || name.contains("b1.9-pre"))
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
    if (failure.getMessage() != null && failure.getMessage().length() > 0) {
        detail += ": " + failure.getMessage();
    }

    String advice = "";
    if (failure instanceof NoClassDefFoundError && failure.getMessage() != null && failure.getMessage().indexOf("LocalResourceServer") >= 0) {
        advice = "\n\nLocalResourceServer.class is missing from the packaged launcher. Recompile NineXCraftLauncher.java and include all generated helper class files in 9xCraftLauncher.jar.";
    } else if (failure instanceof NoClassDefFoundError && failure.getMessage() != null && failure.getMessage().indexOf("ModSupport") >= 0) {
        advice = "\n\nModSupport.class is missing from the packaged launcher. Recompile NineXCraftLauncher.java and include all generated helper class files in 9xCraftLauncher.jar.";
    }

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
        System.err.println("Could not launch Minecraft: " + detail + advice);
        failure.printStackTrace(System.err);
    } else {
        JOptionPane.showMessageDialog(this,
            "Could not launch Minecraft.\n\n" + detail + advice + "\n\nFull details were written to launch-error.txt.",
            "9xCraft Launch Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

static File getLauncherDirectory() {
    try {
        java.security.CodeSource codeSource = NineXCraftLauncher.class.getProtectionDomain().getCodeSource();
        if (codeSource != null && codeSource.getLocation() != null) {
            File codeLocation = new File(codeSource.getLocation().toURI());
            File launcherDirectory = codeLocation.isFile() ? codeLocation.getParentFile() : codeLocation;
            if (launcherDirectory != null) return launcherDirectory;
        }
    } catch (Exception ignored) {}
    return new File(System.getProperty("user.dir"));
}

private static File getLauncherSkinsDirectory() {
    try {
        java.security.CodeSource codeSource = NineXCraftLauncher.class.getProtectionDomain().getCodeSource();
        if (codeSource != null && codeSource.getLocation() != null) {
            File codeLocation = new File(codeSource.getLocation().toURI());
            File launcherDirectory = codeLocation.isFile() ? codeLocation.getParentFile() : codeLocation;
            if (launcherDirectory != null) {
                return new File(launcherDirectory, "Skins");
            }
        }
    } catch (Exception ignored) {}
    return new File("Skins");
}

private void openCustomizeLauncherWindow() {
    LauncherTextureWindow window = new LauncherTextureWindow(this);
    window.setVisible(true);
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
        InputStream input = getClass().getResourceAsStream("/steve.png");
        if (input == null) {
            throw new IOException("steve.png is missing from the launcher JAR. Add it to the JAR root alongside the other launcher resources.");
        }
        skinData = readSkinBytes(input);
    } else {
        File root = skinsDirectory.getCanonicalFile();
        File skinFile = new File(skinsDirectory, selectedSkin).getCanonicalFile();
        String rootPath = root.getCanonicalPath() + File.separator;

        if (!skinFile.getPath().startsWith(rootPath) || !skinFile.isFile() || !skinFile.getName().toLowerCase().endsWith(".png")) {
            selectedSkin = "DEFAULT";
            saveOptions();
            InputStream input = getClass().getResourceAsStream("/steve.png");
            if (input == null) {
                throw new IOException("The selected skin is missing and steve.png is not packaged in the launcher JAR.");
            }
            skinData = readSkinBytes(input);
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

private void monitorRichPresenceProcess(final Process monitoredProcess) {
    if (monitoredProcess == null || terminalMode) return;
    Thread monitor = new Thread(new Runnable() {
        public void run() {
            try {
                monitoredProcess.waitFor();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            if (terminalProcess == monitoredProcess) {
                terminalProcess = null;
                DiscordRichPresence.endSession();
            }
        }
    }, "9xCraft Game Process Presence Monitor");
    monitor.setDaemon(true);
    monitor.setPriority(Thread.MIN_PRIORITY);
    monitor.start();
}

private void launchModernClient(File selectedJar) {
    File presenceAgentJar = null;
    File presenceStateFile = null;
    boolean helperStarted = false;
    try {
        String versionName = selectedJar.getName();
        if (versionName.toLowerCase().endsWith(".jar")) {
            versionName = versionName.substring(0, versionName.length() - 4);
        }

        File baseDirectory = new File(System.getProperty("user.home"), ".9xcraft");
        File versionDirectory = new File(baseDirectory, versionName);
        if (!versionDirectory.isDirectory() && !versionDirectory.mkdirs()) {
            throw new IOException("Could not create Minecraft version directory: " + versionDirectory.getAbsolutePath());
        }
        File gameDirectory = new File(versionDirectory, ".minecraft");
        if (!gameDirectory.isDirectory() && !gameDirectory.mkdirs()) {
            throw new IOException("Could not create modern game directory: " + gameDirectory.getAbsolutePath());
        }

        String javaExecutable = getBestJavaExecutable();
        if (javaExecutable == null || javaExecutable.length() == 0) {
            javaExecutable = getOS().equals("windows") ? "javaw" : "java";
        }

        String launcherClassPath = System.getProperty("java.class.path", "9xCraftLauncher.jar");
        Vector command = new Vector();
        command.add(javaExecutable);
        command.add("-Xms32M");
        command.add("-Xmx256M");
        command.add("-D9xcraft.zoom=" + zoomMode);
        command.add("-D9xcraft.darkMode=" + String.valueOf(darkMode));
        command.add("-cp");
        command.add(launcherClassPath);
        command.add("ModernLaunchHelper");
        command.add(selectedJar.getAbsolutePath());
        command.add(versionName);
        command.add(gameDirectory.getAbsolutePath());
        command.add(getLauncherDirectory().getAbsolutePath());
        command.add(javaExecutable);
        command.add(userField.getText());
        command.add(widthField.getText());
        command.add(heightField.getText());
        command.add(minMemField.getText());
        command.add(maxMemField.getText());
        command.add(customJvmArgs == null ? "" : customJvmArgs);
        command.add(String.valueOf(fullscreenBox.isSelected()));
        command.add(String.valueOf(softwareGL.isSelected()));
        command.add(String.valueOf(noDDraw.isSelected()));

        if (discordRichPresence.isSelected()) {
            try {
                presenceAgentJar = createDiscordStateAgentJar();
                presenceStateFile = File.createTempFile("9xcraft-discord-state-", ".txt");
                presenceStateFile.deleteOnExit();
                command.add(presenceStateFile.getAbsolutePath());
                command.add(presenceAgentJar.getAbsolutePath());
            } catch (Exception agentError) {
                if (presenceStateFile != null) presenceStateFile.delete();
                if (presenceAgentJar != null) presenceAgentJar.delete();
                presenceStateFile = null;
                presenceAgentJar = null;
                System.err.println("Launcher: Could not start the modern Discord state monitor; keeping the basic Rich Presence: " + agentError);
            }
        }

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(getLauncherDirectory());
        final Process process = builder.start();
        helperStarted = true;
        terminalProcess = process;
        DiscordRichPresence.beginSession(versionName, discordRichPresence.isSelected());
        if (discordRichPresence.isSelected() && presenceStateFile != null && presenceAgentJar != null) {
            DiscordRichPresence.watchStateFile(presenceStateFile, presenceAgentJar, process);
        }
        monitorRichPresenceProcess(process);

        if (!terminalMode) {
            keepLogWindowGlobal = keepLogOpen.isSelected();
            LogWindow log = new LogWindow(process, this);
            log.appendExternalMessage("Launcher: Starting the modern metadata launch engine using the selected game Java runtime.", Color.GRAY);
            log.appendExternalMessage("Launcher: Minecraft client: " + selectedJar.getAbsolutePath(), Color.GRAY);
            log.appendExternalMessage("Launcher: Game directory: " + gameDirectory.getAbsolutePath(), Color.GRAY);
            log.appendExternalMessage("Launcher: Network preparation and Microsoft sign-in will run under the selected game Java runtime.", Color.GRAY);
        } else {
            System.out.println("Launcher: Starting modern Minecraft " + versionName + " using " + javaExecutable + ".");
        }
    } catch (Throwable e) {
        if (!helperStarted) {
            if (presenceStateFile != null) presenceStateFile.delete();
            if (presenceAgentJar != null) presenceAgentJar.delete();
        }
        try {
            PrintWriter writer = new PrintWriter(new FileWriter("launch-error.txt"));
            writer.println("9xCraft modern Minecraft launch failed:");
            writer.println("JAR: " + selectedJar.getAbsolutePath());
            writer.println("Error: " + e.getMessage());
            e.printStackTrace(writer);
            writer.close();
        } catch (Exception ignored) {}
        if (terminalMode) {
            System.err.println("Could not start the modern Minecraft launch helper: " + e.getMessage());
            e.printStackTrace(System.err);
        } else {
            JOptionPane.showMessageDialog(this,
                "Could not start the modern Minecraft launch helper.\n\n" + e.getMessage() + "\n\nFull details were written to launch-error.txt.",
                "Modern Minecraft Launch Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
}


private static boolean hasDiscordJarEntry(File clientJar, String entryName) {
    if (clientJar == null || !clientJar.isFile()) return false;
    JarFile jar = null;
    try {
        jar = new JarFile(clientJar);
        return jar.getEntry(entryName) != null;
    } catch (Exception ignored) {
        return false;
    } finally {
        if (jar != null) try { jar.close(); } catch (IOException ignored) {}
    }
}

private static boolean isRubyDungClientJar(File clientJar) {
    return hasDiscordJarEntry(clientJar, "com/mojang/rubydung/RubyDung.class") ||
           hasDiscordJarEntry(clientJar, "com/mojang/minecraft/RubyDung.class");
}

private static boolean hasAppletClientArchitecture(File clientJar) {
    return hasDiscordJarEntry(clientJar, "com/mojang/minecraft/MinecraftApplet.class") ||
           hasDiscordJarEntry(clientJar, "net/minecraft/client/MinecraftApplet.class");
}

private static boolean isEarlySingleplayerOnlyBuildName(String version) {
    String lower = version == null ? "" : version.toLowerCase(Locale.ENGLISH);
    return lower.indexOf("rubydung") >= 0 || lower.indexOf("cavegame") >= 0 ||
           lower.indexOf("1207") >= 0 || lower.indexOf("1223") >= 0 ||
           lower.indexOf("1231") >= 0 || lower.matches(".*2010010[4-9].*") ||
           lower.indexOf("20100110") >= 0;
}

private static boolean needsLegacyDiscordStateAgent(File clientJar, String version) {
    if (isRubyDungClientJar(clientJar) || isEarlySingleplayerOnlyBuildName(version)) return false;
    if (needsLegacyDiscordStateAgent(version)) return true;
    return hasAppletClientArchitecture(clientJar) ||
           hasDiscordJarEntry(clientJar, "net/minecraft/client/Minecraft.class");
}

private static boolean needsLegacyDiscordStateAgent(String version) {
    String lower = version == null ? "" : version.toLowerCase(Locale.ENGLISH);

    if (isEarlySingleplayerOnlyBuildName(version)) {
        return false;
    }

    Matcher legacyDate = Pattern.compile("2010(\\d{4})").matcher(lower);
    if (legacyDate.find()) {
        try {
            int date = Integer.parseInt("2010" + legacyDate.group(1));
            if (date >= 20100111 && date <= 20100630) return true;
        } catch (NumberFormatException ignored) {}
    }

    if (lower.indexOf("indev") >= 0 || lower.indexOf("infdev") >= 0 ||
        lower.indexOf("alpha") >= 0 || lower.matches(".*\\ba[0-9].*") ||
        lower.indexOf("beta") >= 0 || lower.matches(".*\\bb[0-9].*")) {
        return true;
    }

    Matcher release = Pattern.compile("(?:^|[^0-9])1\\.(\\d+)(?:\\.\\d+)?(?:[^0-9]|$)").matcher(lower);
    if (release.find()) {
        try {
            return Integer.parseInt(release.group(1)) <= 2;
        } catch (NumberFormatException ignored) {}
    }
    return false;
}

private static File createDiscordStateAgentJar() throws IOException {
    InputStream agentClass = NineXCraftLauncher.class.getResourceAsStream(
        "/NineXCraftLauncher$DiscordGameStateAgent.class");
    InputStream agentRunnerClass = NineXCraftLauncher.class.getResourceAsStream(
        "/NineXCraftLauncher$DiscordGameStateAgent$1.class");
    if (agentClass == null || agentRunnerClass == null) {
        if (agentClass != null) try { agentClass.close(); } catch (IOException ignored) {}
        if (agentRunnerClass != null) try { agentRunnerClass.close(); } catch (IOException ignored) {}
        throw new IOException("The embedded Discord game-state monitor classes were not found.");
    }

    File agentJar = File.createTempFile("9xcraft-discord-agent-", ".jar");
    Manifest manifest = new Manifest();
    manifest.getMainAttributes().putValue("Manifest-Version", "1.0");
    manifest.getMainAttributes().putValue("Premain-Class", "NineXCraftLauncher$DiscordGameStateAgent");
    manifest.getMainAttributes().putValue("Can-Redefine-Classes", "false");

    JarOutputStream output = null;
    try {
        output = new JarOutputStream(new FileOutputStream(agentJar), manifest);
        output.putNextEntry(new java.util.jar.JarEntry("NineXCraftLauncher$DiscordGameStateAgent.class"));
        copyAgentBytes(agentClass, output);
        output.closeEntry();
        output.putNextEntry(new java.util.jar.JarEntry("NineXCraftLauncher$DiscordGameStateAgent$1.class"));
        copyAgentBytes(agentRunnerClass, output);
        output.closeEntry();
        output.close();
        output = null;
    } catch (IOException e) {
        agentJar.delete();
        throw e;
    } finally {
        try { agentClass.close(); } catch (IOException ignored) {}
        try { agentRunnerClass.close(); } catch (IOException ignored) {}
        if (output != null) try { output.close(); } catch (IOException ignored) {}
    }
    agentJar.deleteOnExit();
    return agentJar;
}

private static void copyAgentBytes(InputStream input, OutputStream output) throws IOException {
    byte[] buffer = new byte[4096];
    int count;
    while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
}

static File createUnsignedDiscordClientJar(File sourceJar, File workingDirectory) throws IOException {
    if (sourceJar == null || !sourceJar.isFile()) {
        throw new IOException("The Minecraft client JAR for Discord compatibility could not be found.");
    }

    ZipFile scan = new ZipFile(sourceJar);
    boolean hasSignatures = false;
    try {
        Enumeration entries = scan.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = (ZipEntry)entries.nextElement();
            if (isJarSignatureEntry(entry.getName())) {
                hasSignatures = true;
                break;
            }
        }
    } finally {
        scan.close();
    }
    if (!hasSignatures) return sourceJar;

    if (workingDirectory == null) workingDirectory = sourceJar.getParentFile();
    if (workingDirectory == null) workingDirectory = new File(System.getProperty("java.io.tmpdir"));
    if (!workingDirectory.isDirectory() && !workingDirectory.mkdirs()) {
        throw new IOException("Could not create the temporary Discord compatibility directory: " + workingDirectory.getAbsolutePath());
    }

    File temporaryDirectory = File.createTempFile("9xcraft-discord-unsigned-", "", workingDirectory);
    if (!temporaryDirectory.delete() || !temporaryDirectory.mkdir()) {
        throw new IOException("Could not create a temporary directory for the unsigned Minecraft client copy.");
    }

    File outputJar = new File(temporaryDirectory, sourceJar.getName());
    ZipFile inputJar = null;
    ZipOutputStream output = null;
    try {
        inputJar = new ZipFile(sourceJar);
        output = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(outputJar)));
        Enumeration entries = inputJar.entries();
        byte[] buffer = new byte[8192];
        while (entries.hasMoreElements()) {
            ZipEntry entry = (ZipEntry)entries.nextElement();
            if (isJarSignatureEntry(entry.getName())) continue;
            ZipEntry copy = new ZipEntry(entry);
            output.putNextEntry(copy);
            if (!entry.isDirectory()) {
                InputStream input = inputJar.getInputStream(entry);
                try {
                    int count;
                    while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                } finally {
                    input.close();
                }
            }
            output.closeEntry();
        }
        output.close();
        output = null;
    } catch (IOException e) {
        outputJar.delete();
        temporaryDirectory.delete();
        throw e;
    } finally {
        if (inputJar != null) try { inputJar.close(); } catch (IOException ignored) {}
        if (output != null) try { output.close(); } catch (IOException ignored) {}
    }

    String sourceName = sourceJar.getName();
    int extension = sourceName.toLowerCase(Locale.ENGLISH).lastIndexOf(".jar");
    String baseName = extension >= 0 ? sourceName.substring(0, extension) : sourceName;
    File sourceSidecar = new File(sourceJar.getParentFile(), baseName + ".json");
    if (sourceSidecar.isFile()) {
        File outputSidecar = new File(temporaryDirectory, baseName + ".json");
        copyDiscordCompatibilityFile(sourceSidecar, outputSidecar);
    }

    return outputJar;
}

static void deleteUnsignedDiscordClientJar(File unsignedJar) {
    if (unsignedJar == null || unsignedJar.getParentFile() == null) return;
    File directory = unsignedJar.getParentFile();
    if (!directory.getName().startsWith("9xcraft-discord-unsigned-")) return;
    String name = unsignedJar.getName();
    int extension = name.toLowerCase(Locale.ENGLISH).lastIndexOf(".jar");
    String baseName = extension >= 0 ? name.substring(0, extension) : name;
    File sidecar = new File(directory, baseName + ".json");
    if (sidecar.isFile()) sidecar.delete();
    unsignedJar.delete();
    directory.delete();
}

private static boolean isJarSignatureEntry(String entryName) {
    if (entryName == null) return false;
    String upper = entryName.toUpperCase(Locale.ENGLISH);
    if (!upper.startsWith("META-INF/")) return false;
    String name = upper.substring("META-INF/".length());
    if (name.length() == 0 || name.indexOf('/') >= 0) return false;
    return name.endsWith(".SF") || name.endsWith(".RSA") ||
           name.endsWith(".DSA") || name.endsWith(".EC") ||
           name.startsWith("SIG-");
}

private static void copyDiscordCompatibilityFile(File source, File destination) throws IOException {
    InputStream input = new BufferedInputStream(new FileInputStream(source));
    OutputStream output = new BufferedOutputStream(new FileOutputStream(destination));
    try {
        byte[] buffer = new byte[4096];
        int count;
        while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
    } finally {
        try { input.close(); } finally { output.close(); }
    }
}

private void launchInternal(final String jarPath) {

    LocalResourceServer resourceServer = null;
    File modsDirectoryForCleanup = null;
    File presenceAgentJar = null;
    File presenceStateFile = null;
    File unsignedDiscordClientJar = null;

    try {

        File selectedJar = new File(jarPath);
        if (!selectedJar.isFile()) {
            throw new IOException("Selected Minecraft JAR was not found: " + selectedJar.getAbsolutePath());
        }

        if (ModernLaunchEngine.isModernClient(selectedJar)) {
            String presenceVersion = selectedJar.getName();
            if (presenceVersion.toLowerCase(Locale.ENGLISH).endsWith(".jar")) {
                presenceVersion = presenceVersion.substring(0, presenceVersion.length() - 4);
            }
            launchModernClient(selectedJar);
            return;
        }

        MicrosoftAuth.Account legacyMicrosoftAccount = null;
        String legacySessionId = "-";
        if (accountModeOnline) {
            File accountFile = MicrosoftAuth.getAccountFile();
            if (!MicrosoftAuth.hasSavedAccount(accountFile)) {
                JOptionPane.showMessageDialog(this,
                    "The Microsoft account is no longer available. Sign in again before launching in Online mode.",
                    "Microsoft Account",
                    JOptionPane.WARNING_MESSAGE);
                refreshMicrosoftAccountModeState(false);
                return;
            }
            legacyMicrosoftAccount = MicrosoftAuth.authenticate(
                this,
                MicrosoftAuth.readClientId(getLauncherDirectory()),
                accountFile);
            if (legacyMicrosoftAccount == null) return;
            if (legacyMicrosoftAccount.name == null || legacyMicrosoftAccount.name.length() == 0 ||
                legacyMicrosoftAccount.uuid == null || legacyMicrosoftAccount.uuid.length() == 0 ||
                legacyMicrosoftAccount.minecraftAccessToken == null || legacyMicrosoftAccount.minecraftAccessToken.length() == 0) {
                throw new IOException("Microsoft authentication did not return a complete Minecraft profile for this legacy launch.");
            }
            applyMicrosoftAccount(legacyMicrosoftAccount.name);
            legacySessionId = "token:" + legacyMicrosoftAccount.minecraftAccessToken + ":" + legacyMicrosoftAccount.uuid.replace("-", "");
            saveOptions();
        }

        String os = getOS();

        File nativesDir;
        if (os.equals("linux")) {
            nativesDir = new File(getLauncherDirectory(), "natives/linux");
        } else if (os.equals("mac")) {
            nativesDir = new File(getLauncherDirectory(), "natives/macosx");
        } else {
            nativesDir = new File(getLauncherDirectory(), "natives/windows");
        }

        String absNatives = nativesDir.getAbsolutePath();

        String javaExec = (customJavaPath != null && customJavaPath.length() > 0)
                ? customJavaPath
                : (getOS().equals("windows") ? "javaw" : "java");

        Vector cmd = new Vector();

        cmd.add(javaExec);

        String jarFileName = new File(jarPath).getName();
        String jarNameWithoutExtension =
                jarFileName.substring(0, jarFileName.length() - 4);

        if (discordRichPresence.isSelected() && needsLegacyDiscordStateAgent(selectedJar, jarNameWithoutExtension)) {
            try {
                presenceAgentJar = createDiscordStateAgentJar();
                presenceStateFile = File.createTempFile("9xcraft-discord-state-", ".txt");
                presenceStateFile.deleteOnExit();
                String agentConfiguration = presenceStateFile.getAbsolutePath() + "\n" + jarNameWithoutExtension;
                cmd.add("-javaagent:" + presenceAgentJar.getAbsolutePath() + "=" +
                    URLEncoder.encode(agentConfiguration, "UTF-8"));
            } catch (Exception agentError) {
                if (presenceStateFile != null) presenceStateFile.delete();
                if (presenceAgentJar != null) presenceAgentJar.delete();
                presenceStateFile = null;
                presenceAgentJar = null;
                System.err.println("Launcher: Could not start the legacy Discord state monitor; keeping the existing Rich Presence detection: " + agentError);
            }
        }

        File base = new File(System.getProperty("user.home"), ".9xcraft");
        base.mkdirs();

        File versionDir = new File(base, jarNameWithoutExtension);
        versionDir.mkdirs();

        ModSupport.prepareDirectories(versionDir);
        File modsDirectory = ModSupport.getModsDirectory(versionDir);
        modsDirectoryForCleanup = modsDirectory;
        File clientJar = ModSupport.prepareClientJar(selectedJar, versionDir, jarNameWithoutExtension);
        boolean temporaryModdedClientCopy = !clientJar.equals(selectedJar);
        boolean unsignedDiscordClientCopy = false;
        if (presenceAgentJar != null) {
            File unsignedClientJar = createUnsignedDiscordClientJar(clientJar, versionDir);
            if (!unsignedClientJar.equals(clientJar)) {
                clientJar = unsignedClientJar;
                unsignedDiscordClientJar = unsignedClientJar;
                unsignedDiscordClientCopy = true;
            }
        }
        boolean externalModsSupported = ModSupport.usesExternalModLoaderMods(jarNameWithoutExtension);
        File[] externalMods = externalModsSupported ? ModSupport.listExternalMods(modsDirectory) : new File[0];

        File dotMinecraftResourcesDir = new File(new File(versionDir, ".minecraft"), "resources");
        File directResourcesDir = new File(versionDir, "resources");
        File macMinecraftResourcesDir = new File(versionDir, "Library/Application Support/minecraft/resources");
        File resourcesDir;
        File[] resourceDirectories;
        if (os.equals("mac")) {
            resourcesDir = macMinecraftResourcesDir;
            resourceDirectories = new File[] { macMinecraftResourcesDir, dotMinecraftResourcesDir, directResourcesDir };
        } else {
            resourcesDir = dotMinecraftResourcesDir;
            resourceDirectories = new File[] { dotMinecraftResourcesDir, directResourcesDir };
        }

        byte[] activeSkinBytes = getSelectedSkinBytes();
        resourceServer = new LocalResourceServer(
            resourceDirectories,
            getLocalResourceProxyPort(jarNameWithoutExtension),
            userField.getText(),
            activeSkinBytes,
            legacyMicrosoftAccount == null ? null : legacyMicrosoftAccount.minecraftAccessToken,
            legacyMicrosoftAccount == null ? null : legacyMicrosoftAccount.uuid,
            legacyMicrosoftAccount == null ? null : legacyMicrosoftAccount.name);
        final LocalResourceServer activeResourceServer = resourceServer;

        cmd.add("-Duser.home=" + versionDir.getAbsolutePath());
        cmd.add("-Dminecraft.gameDir=" + versionDir.getAbsolutePath());
        cmd.add("-D9xcraft.darkMode=" + String.valueOf(darkMode));
        cmd.add("-D9xcraft.zoom=" + zoomMode);

        if (os.equals("linux")) {
            cmd.add("-Djava.awt.headless=false");
        }

        ArrayList baseJvmArgs = new ArrayList();

        baseJvmArgs.add("-Xms" + minMemField.getText() + "M");
        baseJvmArgs.add("-Xmx" + maxMemField.getText() + "M");

        baseJvmArgs.add("-Djava.library.path=" + absNatives);
        baseJvmArgs.add("-Dorg.lwjgl.librarypath=" + absNatives);
        baseJvmArgs.add("-Dorg.lwjgl.util.NoChecks=true");
        baseJvmArgs.add("-Dsun.awt.disablegrab=true");
        baseJvmArgs.add("-Djava.util.Arrays.useLegacyMergeSort=true");
        if (ModSupport.usesForgeLibraryMirror(jarNameWithoutExtension)) {
            baseJvmArgs.add("-Dfml.core.libraries.mirror=https://files.prismlauncher.org/fmllibs/%s");
        }
        baseJvmArgs.add("-Dhttp.proxyHost=" + (useBetacraftProxy.isSelected() ? "betacraft.uk" : "127.0.0.1"));
        if (useBetacraftProxy.isSelected() && activeResourceServer.getPreferredPort() > 0) {
            baseJvmArgs.add("-Dhttp.proxyPort=" + activeResourceServer.getPreferredPort());
        } else if (!useBetacraftProxy.isSelected()) {
            baseJvmArgs.add("-Dhttp.proxyPort=" + activeResourceServer.getPort());
        }
        baseJvmArgs.add("-Dnet.java.games.input.useDefaultPlugin=false");

        for (int i = 0; i < baseJvmArgs.size(); i++) {
            cmd.add(baseJvmArgs.get(i));
        }

        if (softwareGL.isSelected())
            cmd.add("-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL=true");

        if (noDDraw.isSelected())
            cmd.add("-Dsun.java2d.noddraw=true");

        Set<String> seenKeys = new HashSet<String>();
        Set<String> duplicateKeys = new HashSet<String>();

        for (int i = 0; i < cmd.size(); i++) {
            String arg = (String) cmd.get(i);
            if (arg.startsWith("-")) {
                String key = extractKey(arg);
                if (seenKeys.contains(key)) {
                    duplicateKeys.add(key);
                } else {
                    seenKeys.add(key);
                }
            }
        }

        String customArgs = NineXCraftLauncher.customJvmArgs;
        if (customArgs != null && customArgs.trim().length() > 0) {
            String[] parts = customArgs.trim().split("\\s+");
            for (int i = 0; i < parts.length; i++) {
                String arg = parts[i];
                String lowerArg = arg.toLowerCase();
                if (lowerArg.startsWith("-dhttp.proxy") || lowerArg.startsWith("-dhttp.nonproxyhosts")) {
                    continue;
                }
                if (arg.startsWith("-")) {
                    String key = extractKey(arg);
                    if (seenKeys.contains(key)) {
                        duplicateKeys.add(key);
                    } else {
                        seenKeys.add(key);
                    }
                }
                cmd.add(arg);
            }
        }

        String sep = System.getProperty("path.separator");

        if (standaloneMode.isSelected()) {

            cmd.add("-cp");
            String standaloneClassPath = clientJar.getAbsolutePath() + sep +
                    "9xCraftLauncher.jar" + sep +
                    "lwjgl.jar" + sep +
                    "lwjgl_util.jar" + sep +
                    "jinput.jar";
            if (externalModsSupported) {
                standaloneClassPath = ModSupport.appendModsToClassPath(standaloneClassPath, modsDirectory, sep);
            }
            cmd.add(standaloneClassPath);

            String mainClass = null;

            try {
                JarFile jarFile = new JarFile(clientJar);
                Manifest manifest = jarFile.getManifest();
                if (manifest != null) {
                    mainClass = manifest.getMainAttributes().getValue("Main-Class");
                }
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
                        try {
                            loader.loadClass(fallbacks[i]);
                            mainClass = fallbacks[i];
                            break;
                        } catch (ClassNotFoundException ignored) {}
                    }
                } catch (Exception ignored) {}
            }

            if (mainClass == null) {
                mainClass = "net.minecraft.client.Minecraft";
            }

            cmd.add(mainClass);
            cmd.add(userField.getText());
            cmd.add(legacySessionId);
        } else {
            cmd.add("-cp");
            cmd.add("9xCraftLauncher.jar" + sep +
                    "lwjgl.jar" + sep +
                    "lwjgl_util.jar" + sep +
                    "jinput.jar");
            cmd.add("AppletRunner");
            cmd.add(clientJar.getAbsolutePath());
            cmd.add(userField.getText());
            cmd.add(widthField.getText());
            cmd.add(heightField.getText());
            cmd.add(String.valueOf(fullscreenBox.isSelected()));
            cmd.add(modsDirectory.getAbsolutePath());
            cmd.add(String.valueOf(externalModsSupported));
            cmd.add(jarNameWithoutExtension);
            cmd.add(legacySessionId);
        }

        int hiddenJarPatchCount = 0;
        if (externalModsSupported) {
            hiddenJarPatchCount = ModSupport.hideJarPatchArchives(modsDirectory);
        }

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(getLauncherDirectory());
        Map<String, String> env = pb.environment();
        env.put("APPDATA", versionDir.getAbsolutePath());

        final Process process = pb.start();
        terminalProcess = process;
        DiscordRichPresence.beginSession(
            jarNameWithoutExtension,
            discordRichPresence.isSelected(),
            isRubyDungClientJar(selectedJar));
        if (discordRichPresence.isSelected() && presenceStateFile != null && presenceAgentJar != null) {
            DiscordRichPresence.watchStateFile(presenceStateFile, presenceAgentJar, process);
        }
        final File activeModsDirectory = modsDirectory;
        final int activeHiddenJarPatchCount = hiddenJarPatchCount;
        final File activeUnsignedDiscordClientJar = unsignedDiscordClientJar;

        new Thread(new Runnable() {
            public void run() {
                try {
                    process.waitFor();
                    if (terminalProcess == process) {
                        terminalProcess = null;
                        if (!terminalMode) DiscordRichPresence.endSession();
                    }
                    for (int i = 0; i < 5; i++) {
                        Thread.sleep(1000);
                        File level = new File("level.dat");
                        if (level.exists() && !keepLevelDat.isSelected()) {
                            level.delete();
                            break;
                        }
                    }
                } catch (Exception ignored) {
                } finally {
                    ModSupport.restoreHiddenJarPatchArchives(activeModsDirectory);
                    activeResourceServer.stop();
                    if (activeUnsignedDiscordClientJar != null) {
                        deleteUnsignedDiscordClientJar(activeUnsignedDiscordClientJar);
                    }
                }
            }
        }).start();

        if (!terminalMode) {
            keepLogWindowGlobal = keepLogOpen.isSelected();
            LogWindow log = new LogWindow(process, this);
            log.appendExternalMessage("Launcher: Serving local resources from " + resourcesDir.getAbsolutePath(), Color.GRAY);
            if (legacyMicrosoftAccount != null) {
                log.appendExternalMessage("Launcher: Microsoft-authenticated session bridge is active for legacy online-mode servers.", Color.GRAY);
            }
            if (unsignedDiscordClientCopy) {
                log.appendExternalMessage("Launcher: Using a temporary client copy with its JAR signing metadata removed for Discord Rich Presence compatibility; the original version JAR was left unchanged.", Color.GRAY);
            } else if (temporaryModdedClientCopy) {
                log.appendExternalMessage("Launcher: Using a temporary modded client copy; the original version JAR was left unchanged.", Color.GRAY);
            }
            if (externalModsSupported && externalMods.length > 0) {
                log.appendExternalMessage("Launcher: Found " + externalMods.length + " external ModLoader archive(s).", Color.GRAY);
            }
            if (activeHiddenJarPatchCount > 0) {
                log.appendExternalMessage("Launcher: Temporarily excluded " + activeHiddenJarPatchCount + " JAR patch archive(s) from the external mods scan.", Color.GRAY);
            }
            if (ModSupport.usesForgeLibraryMirror(jarNameWithoutExtension)) {
                log.appendExternalMessage("Launcher: Legacy Forge 1.5.x library downloads use the Prism Launcher mirror.", Color.GRAY);
            }
            if (!activeResourceServer.isUsingPreferredPort()) {
                log.appendExternalMessage("Launcher: Preferred local resource port " + activeResourceServer.getPreferredPort() + " was busy; using " + activeResourceServer.getPort() + " instead.", Color.ORANGE);
            }
            if (!duplicateKeys.isEmpty()) {
                log.appendExternalMessage("One or more JVM arguments are being called multiple times at once:", Color.ORANGE);
                for (String key : duplicateKeys) {
                    log.appendExternalMessage(" - " + key, Color.ORANGE);
                }
            }
        } else {
            System.out.println("Launcher: Serving local resources from " + resourcesDir.getAbsolutePath());
            if (unsignedDiscordClientCopy) System.out.println("Launcher: Using a temporary client copy with JAR signing metadata removed for Discord Rich Presence compatibility; original JAR unchanged.");
            else if (temporaryModdedClientCopy) System.out.println("Launcher: Using a temporary modded client copy.");
            if (externalModsSupported && externalMods.length > 0) System.out.println("Launcher: Found " + externalMods.length + " external mod archive(s).");
            if (activeHiddenJarPatchCount > 0) System.out.println("Launcher: Temporarily excluded " + activeHiddenJarPatchCount + " JAR patch archive(s) from external mod scanning.");
        }

    } catch (Throwable e) {
        if (presenceStateFile != null) presenceStateFile.delete();
        if (presenceAgentJar != null) presenceAgentJar.delete();
        if (unsignedDiscordClientJar != null) deleteUnsignedDiscordClientJar(unsignedDiscordClientJar);
        if (modsDirectoryForCleanup != null) {
            ModSupport.restoreHiddenJarPatchArchives(modsDirectoryForCleanup);
        }
        if (resourceServer != null) {
            resourceServer.stop();
        }
        reportLaunchFailure(jarPath, e);
    }
}

   private void launchGame() {
    String version = (String) versionBox.getSelectedItem();
    if (version == null || version.equals("No Versions Found"))
        return;
    File jar = new File(getLauncherDirectory(), "Versions/" + version);
    launchInternal(jar.getAbsolutePath());
}

    private void saveOptions() {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(optionsFile));
            pw.println("version=" + versionBox.getSelectedItem());
            pw.println("username=" + offlineUsername);
            pw.println("offlineUsername=" + offlineUsername);
            pw.println("microsoftMode=" + accountModeOnline);
            pw.println("width=" + widthField.getText());
            pw.println("height=" + heightField.getText());
            pw.println("minMem=" + minMemField.getText());
            pw.println("maxMem=" + maxMemField.getText());
            pw.println("softwareGL=" + softwareGL.isSelected());
            pw.println("noDDraw=" + noDDraw.isSelected());
            pw.println("keepLogOpen=" + keepLogOpen.isSelected());
            pw.println("fullscreen=" + fullscreenBox.isSelected());
            pw.println("keepLevelDat=" + keepLevelDat.isSelected());
            pw.println("standaloneMode=" + standaloneMode.isSelected());
            pw.println("discordRichPresence=" + discordRichPresence.isSelected());
            pw.println("useBetacraftProxy=" + useBetacraftProxy.isSelected());
            pw.println("customJvmArgs=" + customJvmArgs);
            pw.println("skin=" + selectedSkin);
            pw.println("darkMode=" + darkMode);
            pw.println("zoom=" + zoomMode);
            pw.println("zoomScaleVersion=2");
            pw.println("dontShowModsReminder=" + dontShowModsReminder);
            for (int i=0;i<recentJars.size();i++) {
                pw.println("recentJar=" + recentJars.get(i));
            }
            pw.close();
            microsoftModeOptionConfigured = true;
        } catch(Exception e){}
    }

    private void loadOptions() {
        if (!optionsFile.exists()) return;

        String legacyUsername = null;
        String savedOfflineUsername = null;
        try {
            BufferedReader br = new BufferedReader(new FileReader(optionsFile));
            String line;
            while ((line=br.readLine())!=null) {
                if (line.startsWith("version="))
                    versionBox.setSelectedItem(line.substring(8));
                if (line.startsWith("username="))
                    legacyUsername = line.substring(9);
                if (line.startsWith("offlineUsername="))
                    savedOfflineUsername = line.substring(16);
                if (line.startsWith("microsoftMode=")) {
                    accountModeOnline = Boolean.valueOf(line.substring(14)).booleanValue();
                    microsoftModeOptionConfigured = true;
                }
                if (line.startsWith("width="))
                    widthField.setText(line.substring(6));
                if (line.startsWith("height="))
                    heightField.setText(line.substring(7));
                if (line.startsWith("minMem="))
                    minMemField.setText(line.substring(7));
                if (line.startsWith("maxMem="))
                    maxMemField.setText(line.substring(7));
                if (line.startsWith("softwareGL="))
                    softwareGL.setSelected(Boolean.valueOf(line.substring(11)).booleanValue());
                if (line.startsWith("noDDraw="))
                    noDDraw.setSelected(Boolean.valueOf(line.substring(8)).booleanValue());
                if (line.startsWith("keepLogOpen="))
                    keepLogOpen.setSelected(Boolean.valueOf(line.substring(12)).booleanValue());
                if (line.startsWith("fullscreen="))
                    fullscreenBox.setSelected(Boolean.valueOf(line.substring(11)).booleanValue());
                if (line.startsWith("keepLevelDat="))
                    keepLevelDat.setSelected(Boolean.valueOf(line.substring(13)).booleanValue());
                if (line.startsWith("standaloneMode="))
                    standaloneMode.setSelected(Boolean.valueOf(line.substring(15)).booleanValue());
                if (line.startsWith("discordRichPresence="))
                    discordRichPresence.setSelected(Boolean.valueOf(line.substring("discordRichPresence=".length())).booleanValue());
                if (line.startsWith("useBetacraftProxy="))
                    useBetacraftProxy.setSelected(Boolean.valueOf(line.substring("useBetacraftProxy=".length())).booleanValue());
                if (line.startsWith("customJvmArgs="))
                    customJvmArgs = line.substring(14);
                if (line.startsWith("skin="))
                    selectedSkin = line.substring(5);
                if (line.startsWith("darkMode="))
                    darkMode = Boolean.valueOf(line.substring(9)).booleanValue();
                if (line.startsWith("zoom="))
                    zoomMode = ZoomSupport.normalizeMode(line.substring(5));
                if (line.startsWith("dontShowModsReminder="))
                    dontShowModsReminder = Boolean.valueOf(line.substring(21)).booleanValue();
                if (line.startsWith("recentJar="))
                    recentJars.add(line.substring(10));
            }
            br.close();
        } catch(Exception e){}

        if (savedOfflineUsername != null) offlineUsername = savedOfflineUsername;
        else if (legacyUsername != null) offlineUsername = legacyUsername;
        else offlineUsername = userField.getText();
        if (offlineUsername == null) offlineUsername = "Player";
        setDisplayedUsername(offlineUsername);
    }

    private class AccountModeSwitch extends JButton {
        private boolean selected;

        AccountModeSwitch() {
            setFocusable(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
        }

        void setOnlineState(boolean value) {
            selected = value;
            repaint();
        }

        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D)graphics.create();
            try {
                int width = getWidth();
                int height = getHeight();
                boolean enabled = isEnabled();
                boolean pressedState = enabled && selected;
                Color background = darkMode ? new Color(45, 45, 45) : new Color(220, 220, 220);
                Color topLeft = darkMode ? new Color(105, 105, 105) : new Color(250, 250, 250);
                Color bottomRight = darkMode ? new Color(18, 18, 18) : new Color(105, 105, 105);
                if (!enabled) {
                    background = darkMode ? new Color(38, 38, 38) : new Color(202, 202, 202);
                    topLeft = darkMode ? new Color(72, 72, 72) : new Color(218, 218, 218);
                    bottomRight = darkMode ? new Color(34, 34, 34) : new Color(170, 170, 170);
                }
                g.setColor(background);
                g.fillRect(0, 0, width, height);
                if (pressedState) {
                    g.setColor(bottomRight);
                    g.drawRect(0, 0, width - 1, height - 1);
                    g.setColor(darkMode ? new Color(31, 31, 31) : new Color(155, 155, 155));
                    g.drawLine(1, 1, width - 2, 1);
                    g.drawLine(1, 1, 1, height - 2);
                } else {
                    g.setColor(topLeft);
                    g.drawLine(0, 0, width - 1, 0);
                    g.drawLine(0, 0, 0, height - 1);
                    g.setColor(bottomRight);
                    g.drawLine(0, height - 1, width - 1, height - 1);
                    g.drawLine(width - 1, 0, width - 1, height - 1);
                }
                int diameter = Math.max(6, Math.min(10, Math.min(width, height) - 10));
                int x = (width - diameter) / 2;
                int y = (height - diameter) / 2;
                Color indicator;
                if (!enabled) indicator = new Color(135, 135, 135);
                else if (selected) indicator = new Color(49, 184, 82);
                else indicator = new Color(202, 65, 65);
                g.setColor(indicator);
                g.fillOval(x, y, diameter, diameter);
                g.setColor(enabled ? (darkMode ? new Color(15, 15, 15) : new Color(75, 75, 75)) : (darkMode ? new Color(65, 65, 65) : new Color(155, 155, 155)));
                g.drawOval(x, y, diameter, diameter);
            } finally {
                g.dispose();
            }
        }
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
        this.shadow = LauncherResources.getIcon(shadowPath).getImage();
        this.flip = flipVertical;
        setOpaque(false);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int height = getHeight();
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

    private static class TerminalLaunchOptions {
        String version;
        String minRam = "128";
        String maxRam = "256";
        String username = "Player";
        String width = "854";
        String height = "480";
        boolean fullscreen;
        boolean softwareRendering;
        boolean disableDirectDraw;
        boolean minRamProvided;
        boolean maxRamProvided;
        boolean standalone;
    }

    private static void printTerminalUsage() {
        System.out.println("9xCraft terminal launch");
        System.out.println("Usage: java -jar 9xCraftLauncher.jar \"Minecraft Version\" [options]");
        System.out.println("Options:");
        System.out.println("  -MinRam=XX       Minimum memory in MB (default: 128)");
        System.out.println("  -MaxRam=XX       Maximum memory in MB (default: 256)");
        System.out.println("  -Fullscreen      Launch fullscreen");
        System.out.println("  -RendSoftware    Enable software OpenGL rendering");
        System.out.println("  -NoDDraw         Disable DirectDraw");
        System.out.println("  -Standalone      Use standalone mode for legacy clients");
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
                if (lower.equals("-fullscreen")) {
                    options.fullscreen = true;
                } else if (lower.equals("-rendsoftware") || lower.equals("-softwaregl")) {
                    options.softwareRendering = true;
                } else if (lower.equals("-noddraw") || lower.equals("-disabledirectdraw")) {
                    options.disableDirectDraw = true;
                } else if (lower.equals("-standalone")) {
                    options.standalone = true;
                } else if (lower.startsWith("-minram=")) {
                    options.minRam = parseTerminalMemory(argument.substring(argument.indexOf('=') + 1), "-MinRam");
                    options.minRamProvided = true;
                } else if (lower.startsWith("-maxram=")) {
                    options.maxRam = parseTerminalMemory(argument.substring(argument.indexOf('=') + 1), "-MaxRam");
                    options.maxRamProvided = true;
                } else if (lower.startsWith("-username=")) {
                    options.username = argument.substring(argument.indexOf('=') + 1);
                } else if (lower.startsWith("-width=")) {
                    options.width = parseTerminalPositiveNumber(argument.substring(argument.indexOf('=') + 1), "-Width");
                } else if (lower.startsWith("-height=")) {
                    options.height = parseTerminalPositiveNumber(argument.substring(argument.indexOf('=') + 1), "-Height");
                } else {
                    throw new IOException("Unknown terminal option: " + argument);
                }
            }

            if (!options.minRamProvided) System.out.println("Launcher: -MinRam not specified; defaulting to 128 MB.");
            if (!options.maxRamProvided) System.out.println("Launcher: -MaxRam not specified; defaulting to 256 MB.");

            File launcherDirectory = getLauncherDirectory();
            File versionDirectory = new File(launcherDirectory, "Versions");
            File selectedJar = resolveTerminalVersion(versionDirectory, options.version);
            if (selectedJar == null) {
                throw new IOException("Minecraft version '" + options.version + "' was not found in " + versionDirectory.getAbsolutePath());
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
            launcher.softwareGL.setSelected(options.softwareRendering);
            launcher.noDDraw.setSelected(options.disableDirectDraw);
            if (options.standalone) launcher.standaloneMode.setSelected(true);

            launcher.launchInternal(selectedJar.getAbsolutePath());
            Process process = launcher.terminalProcess;
            if (process == null) {
                DiscordRichPresence.endSession();
                return 1;
            }

            Thread stdout = copyTerminalStream(process.getInputStream(), System.out, "9xCraft Terminal Stdout");
            Thread stderr = copyTerminalStream(process.getErrorStream(), System.err, "9xCraft Terminal Stderr");
            int exitCode = process.waitFor();
            stdout.join(2000L);
            stderr.join(2000L);
            DiscordRichPresence.endSession();
            System.out.println("Launcher: Minecraft exited with code " + exitCode + ".");
            return exitCode;
        } catch (Throwable e) {
            DiscordRichPresence.endSession();
            System.err.println("9xCraft terminal launch failed: " + e.getMessage());
            e.printStackTrace(System.err);
            return 1;
        }
    }

    private static String parseTerminalMemory(String value, String optionName) throws IOException {
        String normalized = value == null ? "" : value.trim();
        if (normalized.toUpperCase(Locale.ENGLISH).endsWith("M")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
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
                    while ((line = reader.readLine()) != null) {
                        DiscordRichPresence.onLogLine(line);
                        output.println(line);
                    }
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


    /**
     * A version-independent monitor for the early Minecraft clients. These
     * clients obfuscate field and class names differently from one release to
     * the next, so discovery is based on the client/applet relationship and
     * the shape of the world class rather than a table of obfuscated names.
     */
    public static final class DiscordGameStateAgent {
        private static final int MAX_GRAPH_NODES = 1800;
        private static final int MAX_GRAPH_DEPTH = 6;

        private DiscordGameStateAgent() {}

        public static void premain(final String agentArguments,
                                   final java.lang.instrument.Instrumentation instrumentation) {
            final File stateFile;
            try {
                String decoded = java.net.URLDecoder.decode(agentArguments, "UTF-8");
                int separator = decoded.indexOf('\n');
                if (separator <= 0) return;
                stateFile = new File(decoded.substring(0, separator));
            } catch (Throwable e) {
                System.err.println("9xCraft Discord monitor: invalid agent configuration.");
                return;
            }

            Thread monitor = new Thread(new Runnable() {
                public void run() {
                    monitorClient(instrumentation, stateFile);
                }
            }, "9xCraft Legacy Discord State Monitor");
            monitor.setDaemon(true);
            monitor.setPriority(Thread.MIN_PRIORITY);
            monitor.start();
        }

        private static void monitorClient(java.lang.instrument.Instrumentation instrumentation,
                                          File stateFile) {
            Class lastClientClass = null;
            Field worldField = null;
            long lastDiscoveryAttempt = 0L;
            Object lastScannedWorld = null;
            long lastNetworkScanTime = 0L;
            boolean cachedMultiplayer = false;
            String candidateMode = null;
            String lastWrittenMode = "";
            int stableSamples = 0;
            Object cachedClientInstance = null;

            while (true) {
                try {
                    Object client = cachedClientInstance;
                    if (client == null) {
                        client = findMinecraftInstance(instrumentation);
                        if (client != null) cachedClientInstance = client;
                    }
                    if (client != null) {
                        long now = System.currentTimeMillis();
                        if (client.getClass() != lastClientClass ||
                            (worldField == null && now - lastDiscoveryAttempt >= 5000L)) {
                            lastClientClass = client.getClass();
                            lastDiscoveryAttempt = now;
                            worldField = findWorldField(client.getClass());
                            if (worldField == null) {
                                System.err.println("9xCraft Discord monitor: could not identify the active world field from the client class structure; will retry.");
                            }
                        }

                        if (worldField != null) {
                            Object world = worldField.get(client);
                            String mode;
                            if (world == null) {
                                mode = "menu";
                                lastScannedWorld = null;
                                lastNetworkScanTime = 0L;
                                cachedMultiplayer = false;
                            } else {
                                long scanNow = System.currentTimeMillis();
                                if (world != lastScannedWorld || scanNow - lastNetworkScanTime >= 1000L) {
                                    lastScannedWorld = world;
                                    lastNetworkScanTime = scanNow;
                                    cachedMultiplayer = isMultiplayerWorld(world, client);
                                }
                                mode = cachedMultiplayer ? "multiplayer" : "singleplayer";
                            }

                            if (mode.equals(candidateMode)) {
                                stableSamples++;
                            } else {
                                candidateMode = mode;
                                stableSamples = 1;
                            }

                            if (stableSamples >= 3 && !mode.equals(lastWrittenMode)) {
                                writeState(stateFile, mode);
                                lastWrittenMode = mode;
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }

                try {
                    Thread.sleep(250L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        private static Object findMinecraftInstance(java.lang.instrument.Instrumentation instrumentation) {
            try {
                Frame[] frames = Frame.getFrames();
                for (int i = 0; i < frames.length; i++) {
                    Object client = findClientInComponentTree(frames[i]);
                    if (client != null) return client;
                }
            } catch (Throwable ignored) {}

            Object threadedClient = findMinecraftInstanceFromThreads();
            if (threadedClient != null) return threadedClient;

            try {
                Class[] loaded = instrumentation.getAllLoadedClasses();
                for (int i = 0; i < loaded.length; i++) {
                    Class type = loaded[i];
                    if (!looksLikeClientClass(type)) continue;
                    Class current = type;
                    while (current != null) {
                        Field[] fields = current.getDeclaredFields();
                        for (int f = 0; f < fields.length; f++) {
                            Field field = fields[f];
                            if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                            if (!field.getType().isAssignableFrom(type) &&
                                !type.isAssignableFrom(field.getType())) continue;
                            try {
                                field.setAccessible(true);
                                Object value = field.get(null);
                                if (value != null && type.isInstance(value)) return value;
                            } catch (Throwable ignored) {}
                        }
                        current = current.getSuperclass();
                    }
                }
            } catch (Throwable ignored) {}

            Object singletonClient = findModernSingletonMinecraftInstance(instrumentation);
            if (singletonClient != null) return singletonClient;
            return null;
        }

        private static Object findModernSingletonMinecraftInstance(java.lang.instrument.Instrumentation instrumentation) {
            try {
                Class[] loaded = instrumentation.getAllLoadedClasses();
                Object bestClient = null;
                int bestClientScore = Integer.MIN_VALUE;
                for (int i = 0; i < loaded.length; i++) {
                    Class type = loaded[i];
                    int architectureScore = scoreModernSingletonClientClass(type);
                    if (architectureScore <= bestClientScore) continue;
                    Class current = type;
                    while (current != null) {
                        Field[] fields;
                        try { fields = current.getDeclaredFields(); }
                        catch (Throwable e) { fields = new Field[0]; }
                        for (int f = 0; f < fields.length; f++) {
                            Field field = fields[f];
                            if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                            if (!field.getType().isAssignableFrom(type) &&
                                !type.isAssignableFrom(field.getType())) continue;
                            try {
                                field.setAccessible(true);
                                Object value = field.get(null);
                                if (value != null && type.isInstance(value)) {
                                    bestClient = value;
                                    bestClientScore = architectureScore;
                                }
                            } catch (Throwable ignored) {}
                        }
                        current = current.getSuperclass();
                    }
                }
                return bestClient;
            } catch (Throwable ignored) {}
            return null;
        }

        private static int scoreModernSingletonClientClass(Class type) {
            if (type == null) return Integer.MIN_VALUE;
            Class roleClass = type;
            while (roleClass != null && roleClass != Object.class) {
                String roleName = roleClass.getName();
                if (roleName.startsWith("net.minecraft.server.") ||
                    roleName.endsWith("MinecraftServer")) return Integer.MIN_VALUE;
                roleClass = roleClass.getSuperclass();
            }
            boolean hasSelfReference = false;
            int instanceObjectFieldCount = 0;
            Class current = type;
            while (current != null && current != Object.class) {
                Field[] fields;
                try { fields = current.getDeclaredFields(); }
                catch (Throwable e) { fields = new Field[0]; }
                for (int i = 0; i < fields.length; i++) {
                    Field field = fields[i];
                    Class fieldType = field.getType();
                    boolean isStatic = java.lang.reflect.Modifier.isStatic(field.getModifiers());
                    if (isStatic && !fieldType.isPrimitive() &&
                        (fieldType.isAssignableFrom(type) || type.isAssignableFrom(fieldType))) {
                        hasSelfReference = true;
                    }
                    if (!isStatic && !fieldType.isPrimitive() && !fieldType.isArray() &&
                        !fieldType.isInterface() && !fieldType.getName().startsWith("java.") &&
                        !fieldType.getName().startsWith("javax.")) {
                        instanceObjectFieldCount++;
                    }
                }
                current = current.getSuperclass();
            }
            if (!hasSelfReference || instanceObjectFieldCount < 20) return Integer.MIN_VALUE;

            int bestObjectFieldScore = Integer.MIN_VALUE;
            current = type;
            while (current != null && current != Object.class) {
                Field[] fields;
                try { fields = current.getDeclaredFields(); }
                catch (Throwable e) { fields = new Field[0]; }
                for (int i = 0; i < fields.length; i++) {
                    Field field = fields[i];
                    Class fieldType = field.getType();
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) ||
                        fieldType.isPrimitive() || fieldType.isArray() || fieldType.isInterface() ||
                        fieldType.getName().startsWith("java.") ||
                        fieldType.getName().startsWith("javax.")) continue;
                    int score = scoreWorldClass(fieldType);
                    if (score > bestObjectFieldScore) bestObjectFieldScore = score;
                }
                current = current.getSuperclass();
            }
            if (bestObjectFieldScore < 150) return Integer.MIN_VALUE;
            return bestObjectFieldScore * 100 + instanceObjectFieldCount;
        }

        private static Object findMinecraftInstanceFromThreads() {
            try {
                Set threads = Thread.getAllStackTraces().keySet();
                Field targetField = null;
                try {
                    targetField = Thread.class.getDeclaredField("target");
                    targetField.setAccessible(true);
                } catch (Throwable ignored) {}
                Iterator iterator = threads.iterator();
                Object bestCandidate = null;
                int bestScore = Integer.MIN_VALUE;
                while (iterator.hasNext()) {
                    Thread thread = (Thread)iterator.next();
                    if (looksLikeClientClass(thread.getClass())) return thread;
                    int threadScore = scoreStandaloneClientClass(thread.getClass());
                    if (threadScore >= 65 && threadScore > bestScore) {
                        bestCandidate = thread;
                        bestScore = threadScore;
                    }
                    if (targetField != null) {
                        Object target = null;
                        try { target = targetField.get(thread); }
                        catch (Throwable ignored) {}
                        if (target != null && target instanceof Runnable) {
                            Class type = target.getClass();
                            if (looksLikeClientClass(type)) return target;
                            int score = scoreStandaloneClientClass(type);
                            if (score >= 65 && score > bestScore) {
                                bestCandidate = target;
                                bestScore = score;
                            }
                        }
                    }
                }
                return bestCandidate;
            } catch (Throwable ignored) {}
            return null;
        }

        private static int scoreStandaloneClientClass(Class type) {
            if (type == null || !Runnable.class.isAssignableFrom(type)) return Integer.MIN_VALUE;
            int bestScore = Integer.MIN_VALUE;
            Class current = type;
            while (current != null && current != Object.class) {
                Field[] fields;
                try { fields = current.getDeclaredFields(); }
                catch (Throwable e) { fields = new Field[0]; }
                for (int i = 0; i < fields.length; i++) {
                    Field field = fields[i];
                    Class fieldType = field.getType();
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) ||
                        fieldType.isPrimitive() || fieldType.isArray() || fieldType.isInterface() ||
                        fieldType.getName().startsWith("java.") ||
                        fieldType.getName().startsWith("javax.")) continue;
                    int score = scoreWorldClass(fieldType);
                    if (score > bestScore) bestScore = score;
                }
                current = current.getSuperclass();
            }
            return bestScore;
        }

        private static Object findClientInComponentTree(Component component) {
            if (component == null) return null;

            if (component instanceof java.applet.Applet) {
                Class current = component.getClass();
                while (current != null) {
                    Field[] fields;
                    try { fields = current.getDeclaredFields(); }
                    catch (Throwable e) { fields = new Field[0]; }
                    for (int i = 0; i < fields.length; i++) {
                        Field field = fields[i];
                        if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) ||
                            field.getType().isPrimitive()) continue;
                        try {
                            field.setAccessible(true);
                            Object value = field.get(component);
                            if (value != null && looksLikeClientInstance(value)) return value;
                        } catch (Throwable ignored) {}
                    }
                    current = current.getSuperclass();
                }
            }

            if (component instanceof Container) {
                Component[] children = ((Container)component).getComponents();
                for (int i = 0; i < children.length; i++) {
                    Object client = findClientInComponentTree(children[i]);
                    if (client != null) return client;
                }
            }
            return null;
        }

        private static boolean looksLikeClientInstance(Object value) {
            return value != null && looksLikeClientClass(value.getClass());
        }

        private static boolean looksLikeClientClass(Class type) {
            try {
                if (!Runnable.class.isAssignableFrom(type)) return false;
                boolean hasAwtComponent = false;
                boolean hasAppletReference = false;
                ArrayList objectFieldTypes = new ArrayList();
                Class current = type;
                while (current != null) {
                    Field[] fields = current.getDeclaredFields();
                    for (int i = 0; i < fields.length; i++) {
                        Class fieldType = fields[i].getType();
                        if (java.awt.Component.class.isAssignableFrom(fieldType)) hasAwtComponent = true;
                        if (java.applet.Applet.class.isAssignableFrom(fieldType)) hasAppletReference = true;
                        if (!fieldType.isPrimitive() && !fieldType.isArray() &&
                            !fieldType.isInterface() && !fieldType.getName().startsWith("java.") &&
                            !fieldType.getName().startsWith("javax.")) {
                            objectFieldTypes.add(fieldType);
                        }
                    }
                    current = current.getSuperclass();
                }
                if (!hasAwtComponent) return false;
                if (hasAppletReference) return true;

                int bestObjectFieldScore = Integer.MIN_VALUE;
                for (int i = 0; i < objectFieldTypes.size(); i++) {
                    int fieldScore = scoreWorldClass((Class)objectFieldTypes.get(i));
                    if (fieldScore > bestObjectFieldScore) bestObjectFieldScore = fieldScore;
                }
                return bestObjectFieldScore >= 65;
            } catch (Throwable ignored) {
                return false;
            }
        }

        private static Field findWorldField(Class clientClass) {
            Field bestField = null;
            int bestScore = Integer.MIN_VALUE;
            int secondScore = Integer.MIN_VALUE;

            Class current = clientClass;
            while (current != null) {
                Field[] fields;
                try { fields = current.getDeclaredFields(); }
                catch (Throwable e) { fields = new Field[0]; }

                for (int i = 0; i < fields.length; i++) {
                    Field field = fields[i];
                    if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                    Class fieldType = field.getType();
                    if (fieldType.isPrimitive() || fieldType.isArray() || fieldType.isInterface() ||
                        fieldType.getName().startsWith("java.") ||
                        fieldType.getName().startsWith("javax.")) continue;

                    int score = scoreWorldClass(fieldType);
                    if (score > bestScore) {
                        secondScore = bestScore;
                        bestScore = score;
                        bestField = field;
                    } else if (score > secondScore) {
                        secondScore = score;
                    }
                }
                current = current.getSuperclass();
            }

            if (bestField == null || bestScore < 65) return null;
            try { bestField.setAccessible(true); }
            catch (Throwable ignored) {}
            return bestField;
        }

        private static int scoreWorldClass(Class type) {
            int fieldCount = 0;
            int collectionCount = 0;
            int mapCount = 0;
            int arrayCount = 0;
            int randomCount = 0;
            int methodCount = 0;
            int coordinateMethodCount = 0;

            Class current = type;
            while (current != null && current != Object.class &&
                   !current.getName().startsWith("java.")) {
                try {
                    Field[] fields = current.getDeclaredFields();
                    for (int i = 0; i < fields.length; i++) {
                        Field field = fields[i];
                        if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
                        fieldCount++;
                        Class fieldType = field.getType();
                        if (fieldType.isArray()) arrayCount++;
                        if (java.util.Collection.class.isAssignableFrom(fieldType)) collectionCount++;
                        if (java.util.Map.class.isAssignableFrom(fieldType)) {
                            collectionCount++;
                            mapCount++;
                        }
                        if (java.util.Random.class.isAssignableFrom(fieldType)) randomCount++;
                    }
                } catch (Throwable ignored) {}

                try {
                    Method[] methods = current.getDeclaredMethods();
                    for (int i = 0; i < methods.length; i++) {
                        Method method = methods[i];
                        if (java.lang.reflect.Modifier.isStatic(method.getModifiers())) continue;
                        methodCount++;
                        Class[] parameters = method.getParameterTypes();
                        int intParameters = 0;
                        for (int p = 0; p < parameters.length; p++) {
                            if (parameters[p] == Integer.TYPE) intParameters++;
                        }
                        if (intParameters >= 3) coordinateMethodCount++;
                    }
                } catch (Throwable ignored) {}
                current = current.getSuperclass();
            }

            return fieldCount + collectionCount * 8 + mapCount * 2 +
                   arrayCount * 3 + randomCount * 4 + methodCount / 4 +
                   coordinateMethodCount * 5;
        }

        private static boolean isMultiplayerWorld(Object world, Object client) {
            if (hasLiveSocket(world)) return true;
            return hasLiveSocket(client);
        }

        private static boolean isActiveGameSocket(java.net.Socket socket) {
            if (socket == null || !socket.isConnected() || socket.isClosed()) return false;
            try {
                int proxyPort = Integer.parseInt(System.getProperty("http.proxyPort", "-1"));
                java.net.InetAddress remoteAddress = socket.getInetAddress();
                if (proxyPort > 0 && socket.getPort() == proxyPort &&
                    remoteAddress != null && remoteAddress.isLoopbackAddress()) return false;
            } catch (Exception ignored) {}
            return true;
        }

        private static boolean isActiveGameSocket(java.nio.channels.SocketChannel channel) {
            if (channel == null || !channel.isConnected() || !channel.isOpen()) return false;
            try { return isActiveGameSocket(channel.socket()); }
            catch (Throwable ignored) { return true; }
        }

        private static boolean hasLiveSocket(Object root) {
            if (root == null) return false;
            ArrayList queue = new ArrayList();
            ArrayList depths = new ArrayList();
            IdentityHashMap seen = new IdentityHashMap();
            queue.add(root);
            depths.add(Integer.valueOf(0));
            seen.put(root, Boolean.TRUE);

            int index = 0;
            while (index < queue.size() && index < MAX_GRAPH_NODES) {
                Object value = queue.get(index);
                int depth = ((Integer)depths.get(index)).intValue();
                index++;
                if (value == null) continue;
                if (value instanceof java.net.Socket) {
                    if (isActiveGameSocket((java.net.Socket)value)) return true;
                    continue;
                }
                if (value instanceof java.nio.channels.SocketChannel) {
                    if (isActiveGameSocket((java.nio.channels.SocketChannel)value)) return true;
                    continue;
                }
                if (depth >= MAX_GRAPH_DEPTH || value.getClass().isArray()) continue;

                Class current = value.getClass();
                if (current.getName().startsWith("java.") ||
                    current.getName().startsWith("javax.") ||
                    current.getName().startsWith("sun.") ||
                    current.getName().startsWith("com.sun.")) continue;

                while (current != null && current != Object.class) {
                    Field[] fields;
                    try { fields = current.getDeclaredFields(); }
                    catch (Throwable e) { fields = new Field[0]; }
                    for (int f = 0; f < fields.length && queue.size() < MAX_GRAPH_NODES; f++) {
                        Field field = fields[f];
                        if (java.lang.reflect.Modifier.isStatic(field.getModifiers()) ||
                            field.getType().isPrimitive() || field.getType().isArray()) continue;
                        try {
                            field.setAccessible(true);
                            Object child = field.get(value);
                            if (child == null) continue;
                            if (child instanceof java.net.Socket) {
                                if (isActiveGameSocket((java.net.Socket)child)) return true;
                            } else if (child instanceof java.nio.channels.SocketChannel) {
                                if (isActiveGameSocket((java.nio.channels.SocketChannel)child)) return true;
                            } else if (!seen.containsKey(child) &&
                                       !child.getClass().getName().startsWith("java.") &&
                                       !child.getClass().getName().startsWith("javax.") &&
                                       !child.getClass().getName().startsWith("sun.") &&
                                       !child.getClass().getName().startsWith("com.sun.")) {
                                seen.put(child, Boolean.TRUE);
                                queue.add(child);
                                depths.add(Integer.valueOf(depth + 1));
                            }
                        } catch (Throwable ignored) {}
                    }
                    current = current.getSuperclass();
                }
            }
            return false;
        }

        private static void writeState(File stateFile, String mode) {
            FileOutputStream output = null;
            try {
                output = new FileOutputStream(stateFile, false);
                output.write((mode + "\n").getBytes("UTF-8"));
                output.flush();
            } catch (Throwable ignored) {
            } finally {
                if (output != null) try { output.close(); } catch (IOException ignored) {}
            }
        }
    }

    public static void main(String[] args) {
        if (args != null && args.length > 0) {
            int exitCode = runTerminalLaunch(args);
            System.exit(exitCode);
            return;
        }
        launcherStartupArguments = args == null ? new String[0] : (String[]) args.clone();
        new NineXCraftLauncher();
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                LauncherResources.preloadStartupImages();
            }
        });
    }
}



final class LauncherResources {
    private static final Map<String, Image> images = new HashMap<String, Image>();
    private static final Map<String, ImageIcon> icons = new HashMap<String, ImageIcon>();
    private static final Map<String, ImageIcon> scaledIcons = new HashMap<String, ImageIcon>();
    private static boolean preloadStarted;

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
        "/Yumiko.png"
    };

    private LauncherResources() {}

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
                if (custom != null && custom.getWidth() == 64 && custom.getHeight() == 64) {
                    images.put(key, custom);
                    return custom;
                }
            } catch (Exception ignored) {}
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
        if (!("0.png".equals(name) || "1.png".equals(name) || "2.png".equals(name) || "3.png".equals(name))) {
            return null;
        }
        return new File(new File(NineXCraftLauncher.getLauncherDirectory(), "Tex"), name);
    }

    public static Image getStoneImage(boolean darkMode) {
        if (darkMode) {
            Image darkStone = getImage("/2.png");
            if (darkStone != null) return darkStone;
        }
        return getImage("/0.png");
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




final class DarkMode {
    private static final Map<String, Object> originalValues = new LinkedHashMap<String, Object>();
    private static final Map<Component, ComponentState> componentStates = new IdentityHashMap<Component, ComponentState>();
    private static boolean enabled;

    private static final Color DARK_BACKGROUND = new Color(32, 32, 32);
    private static final Color DARK_PANEL = new Color(38, 38, 38);
    private static final Color DARK_BUTTON = new Color(57, 57, 57);
    private static final Color DARK_INPUT = new Color(48, 48, 48);
    private static final Color LIGHT_TEXT = new Color(235, 235, 235);
    private static final Color DARK_MUTED = new Color(165, 165, 165);
    private static final Color DARK_SELECTION = new Color(75, 91, 112);
    private static final Color DARK_BORDER = new Color(75, 75, 75);

    private DarkMode() {}

    private static class ComponentState {
        private Color foreground;
        private Color background;
        private Color caret;
        private Color selectionBackground;
        private Color selectionForeground;
        private Color grid;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void apply(final boolean useDarkMode) {
        if (!SwingUtilities.isEventDispatchThread()) {
            try {
                SwingUtilities.invokeAndWait(new Runnable() {
                    public void run() {
                        applyOnEventThread(useDarkMode);
                    }
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while changing the launcher theme.", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                throw new IllegalStateException("Could not change the launcher theme.", cause == null ? e : cause);
            }
            return;
        }

        applyOnEventThread(useDarkMode);
    }

    private static void applyOnEventThread(boolean useDarkMode) {
        boolean wasEnabled = enabled;
        if (wasEnabled == useDarkMode) {
            refreshWindows();
            return;
        }

        String[] keys = {
            "control", "info", "nimbusBase", "nimbusBlueGrey", "nimbusLightBackground",
            "Panel.background", "Panel.foreground", "Label.foreground",
            "Button.background", "Button.foreground", "Button.select", "Button.focus",
            "ToggleButton.background", "ToggleButton.foreground",
            "CheckBox.background", "CheckBox.foreground", "RadioButton.background", "RadioButton.foreground",
            "TextField.background", "TextField.foreground", "TextField.caretForeground", "TextField.selectionBackground", "TextField.selectionForeground",
            "PasswordField.background", "PasswordField.foreground", "PasswordField.caretForeground", "PasswordField.selectionBackground", "PasswordField.selectionForeground",
            "FormattedTextField.background", "FormattedTextField.foreground",
            "TextArea.background", "TextArea.foreground", "TextArea.caretForeground", "TextArea.selectionBackground", "TextArea.selectionForeground",
            "TextPane.background", "TextPane.foreground", "EditorPane.background", "EditorPane.foreground",
            "ComboBox.background", "ComboBox.foreground", "ComboBox.selectionBackground", "ComboBox.selectionForeground",
            "List.background", "List.foreground", "List.selectionBackground", "List.selectionForeground",
            "Table.background", "Table.foreground", "Table.selectionBackground", "Table.selectionForeground", "Table.gridColor",
            "Tree.background", "Tree.foreground", "Tree.selectionBackground", "Tree.selectionForeground",
            "ScrollPane.background", "Viewport.background", "Separator.foreground",
            "MenuBar.background", "MenuBar.foreground", "Menu.background", "Menu.foreground",
            "MenuItem.background", "MenuItem.foreground", "MenuItem.selectionBackground", "MenuItem.selectionForeground",
            "CheckBoxMenuItem.background", "CheckBoxMenuItem.foreground", "RadioButtonMenuItem.background", "RadioButtonMenuItem.foreground",
            "PopupMenu.background", "PopupMenu.foreground",
            "OptionPane.background", "OptionPane.messageForeground", "OptionPane.buttonBackground", "OptionPane.buttonForeground",
            "FileChooser.background", "FileChooser.foreground",
            "TabbedPane.background", "TabbedPane.foreground", "TabbedPane.selected", "TabbedPane.contentAreaColor",
            "TitledBorder.titleColor", "ToolTip.background", "ToolTip.foreground",
            "ProgressBar.background", "ProgressBar.foreground", "Slider.background", "Slider.foreground",
            "Spinner.background", "Spinner.foreground", "SplitPane.background", "SplitPaneDivider.background",
            "ColorChooser.background", "ColorChooser.foreground",
            "InternalFrame.background", "InternalFrame.foreground", "Desktop.background",
            "controlText", "text", "textText", "textHighlight", "textHighlightText", "window", "windowText",
            "MenuItem.acceleratorForeground", "MenuItem.acceleratorSelectionForeground",
            "Menu.acceleratorForeground", "Menu.acceleratorSelectionForeground"
        };

        Window[] windows = getAllWindowsCompatible();

        if (useDarkMode) {
            originalValues.clear();
            componentStates.clear();
            for (int i = 0; i < keys.length; i++) {
                originalValues.put(keys[i], UIManager.get(keys[i]));
            }
            for (int i = 0; i < windows.length; i++) {
                captureComponentTree(windows[i]);
            }
            enabled = true;
            applyDarkDefaults();
        } else {
            enabled = false;
            restoreDefaults(keys);
        }

        for (int i = 0; i < windows.length; i++) {
            Window window = windows[i];
            if (window == null) {
                continue;
            }
            SwingUtilities.updateComponentTreeUI(window);
            if (useDarkMode) {
                applyComponentTree(window);
            } else {
                restoreComponentTree(window);
            }
            applySpecialWindowTheme(window);
            window.invalidate();
            window.validate();
            window.repaint();
        }

        if (!useDarkMode) {
            componentStates.clear();
            originalValues.clear();
        }
    }

    private static void applyDarkDefaults() {
        Color background = DARK_BACKGROUND;
        Color panel = DARK_PANEL;
        Color button = DARK_BUTTON;
        Color input = DARK_INPUT;
        Color foreground = LIGHT_TEXT;
        Color muted = DARK_MUTED;
        Color selection = DARK_SELECTION;
        Color border = DARK_BORDER;

        put("control", button);
        put("info", new Color(45, 45, 45));
        put("nimbusBase", new Color(55, 55, 55));
        put("nimbusBlueGrey", new Color(65, 65, 65));
        put("nimbusLightBackground", input);
        put("Panel.background", panel);
        put("Panel.foreground", foreground);
        put("Label.foreground", foreground);
        put("Button.background", button);
        put("Button.foreground", foreground);
        put("Button.select", selection);
        put("Button.focus", border);
        put("ToggleButton.background", button);
        put("ToggleButton.foreground", foreground);
        put("CheckBox.background", panel);
        put("CheckBox.foreground", foreground);
        put("RadioButton.background", panel);
        put("RadioButton.foreground", foreground);
        put("TextField.background", input);
        put("TextField.foreground", foreground);
        put("TextField.caretForeground", foreground);
        put("TextField.selectionBackground", selection);
        put("TextField.selectionForeground", Color.WHITE);
        put("PasswordField.background", input);
        put("PasswordField.foreground", foreground);
        put("PasswordField.caretForeground", foreground);
        put("PasswordField.selectionBackground", selection);
        put("PasswordField.selectionForeground", Color.WHITE);
        put("FormattedTextField.background", input);
        put("FormattedTextField.foreground", foreground);
        put("TextArea.background", input);
        put("TextArea.foreground", foreground);
        put("TextArea.caretForeground", foreground);
        put("TextArea.selectionBackground", selection);
        put("TextArea.selectionForeground", Color.WHITE);
        put("TextPane.background", input);
        put("TextPane.foreground", foreground);
        put("EditorPane.background", input);
        put("EditorPane.foreground", foreground);
        put("ComboBox.background", input);
        put("ComboBox.foreground", foreground);
        put("ComboBox.selectionBackground", selection);
        put("ComboBox.selectionForeground", Color.WHITE);
        put("List.background", input);
        put("List.foreground", foreground);
        put("List.selectionBackground", selection);
        put("List.selectionForeground", Color.WHITE);
        put("Table.background", input);
        put("Table.foreground", foreground);
        put("Table.selectionBackground", selection);
        put("Table.selectionForeground", Color.WHITE);
        put("Table.gridColor", border);
        put("Tree.background", input);
        put("Tree.foreground", foreground);
        put("Tree.selectionBackground", selection);
        put("Tree.selectionForeground", Color.WHITE);
        put("ScrollPane.background", panel);
        put("Viewport.background", panel);
        put("Separator.foreground", border);
        put("MenuBar.background", panel);
        put("MenuBar.foreground", foreground);
        put("Menu.background", panel);
        put("Menu.foreground", foreground);
        put("MenuItem.background", panel);
        put("MenuItem.foreground", foreground);
        put("MenuItem.selectionBackground", selection);
        put("MenuItem.selectionForeground", Color.WHITE);
        put("CheckBoxMenuItem.background", panel);
        put("CheckBoxMenuItem.foreground", foreground);
        put("RadioButtonMenuItem.background", panel);
        put("RadioButtonMenuItem.foreground", foreground);
        put("PopupMenu.background", panel);
        put("PopupMenu.foreground", foreground);
        put("OptionPane.background", panel);
        put("OptionPane.messageForeground", foreground);
        put("OptionPane.buttonBackground", button);
        put("OptionPane.buttonForeground", foreground);
        put("FileChooser.background", panel);
        put("FileChooser.foreground", foreground);
        put("TabbedPane.background", panel);
        put("TabbedPane.foreground", foreground);
        put("TabbedPane.selected", button);
        put("TabbedPane.contentAreaColor", panel);
        put("TitledBorder.titleColor", foreground);
        put("ToolTip.background", new Color(55, 55, 55));
        put("ToolTip.foreground", foreground);
        put("ProgressBar.background", input);
        put("ProgressBar.foreground", selection);
        put("Slider.background", panel);
        put("Slider.foreground", foreground);
        put("Spinner.background", input);
        put("Spinner.foreground", foreground);
        put("SplitPane.background", panel);
        put("SplitPaneDivider.background", border);
        put("ColorChooser.background", panel);
        put("ColorChooser.foreground", foreground);
        put("InternalFrame.background", panel);
        put("InternalFrame.foreground", foreground);
        put("Desktop.background", background);
        put("controlText", foreground);
        put("text", input);
        put("textText", foreground);
        put("textHighlight", selection);
        put("textHighlightText", Color.WHITE);
        put("window", panel);
        put("windowText", foreground);
        put("MenuItem.acceleratorForeground", muted);
        put("MenuItem.acceleratorSelectionForeground", Color.WHITE);
        put("Menu.acceleratorForeground", muted);
        put("Menu.acceleratorSelectionForeground", Color.WHITE);
    }

    private static void restoreDefaults(String[] keys) {
        for (int i = 0; i < keys.length; i++) {
            Object original = originalValues.get(keys[i]);
            if (original != null) {
                UIManager.put(keys[i], original);
            } else {
                UIManager.getDefaults().remove(keys[i]);
            }
        }
    }

    private static void put(String key, Object value) {
        if (originalValues.containsKey(key) && originalValues.get(key) != null) {
            UIManager.put(key, value);
        }
    }

    private static void captureComponentTree(Component component) {
        if (component == null || componentStates.containsKey(component)) {
            return;
        }

        ComponentState state = new ComponentState();
        state.foreground = component.getForeground();
        state.background = component.getBackground();

        if (component instanceof JTextComponent) {
            JTextComponent text = (JTextComponent)component;
            state.caret = text.getCaretColor();
            state.selectionBackground = text.getSelectionColor();
            state.selectionForeground = text.getSelectedTextColor();
        } else if (component instanceof JList) {
            JList list = (JList)component;
            state.selectionBackground = list.getSelectionBackground();
            state.selectionForeground = list.getSelectionForeground();
        } else if (component instanceof JTable) {
            JTable table = (JTable)component;
            state.selectionBackground = table.getSelectionBackground();
            state.selectionForeground = table.getSelectionForeground();
            state.grid = table.getGridColor();
        }

        componentStates.put(component, state);

        if (component instanceof Container) {
            Component[] children = ((Container)component).getComponents();
            for (int i = 0; i < children.length; i++) {
                captureComponentTree(children[i]);
            }
        }
    }

    private static void applyComponentTree(Component component) {
        if (component == null) {
            return;
        }

        ComponentState state = componentStates.get(component);
        if (state != null && component instanceof JComponent) {
            JComponent swing = (JComponent)component;

            if (state.foreground != null && isDefaultForeground(state.foreground)) {
                swing.setForeground(LIGHT_TEXT);
            }

            if (swing.isOpaque() && state.background != null && isDefaultBackground(state.background)) {
                if (component instanceof JTextComponent || component instanceof JList ||
                    component instanceof JTable || component instanceof JTree ||
                    component instanceof javax.swing.JComboBox || component instanceof javax.swing.JSpinner) {
                    swing.setBackground(DARK_INPUT);
                } else if (component instanceof AbstractButton) {
                    swing.setBackground(DARK_BUTTON);
                } else {
                    swing.setBackground(DARK_PANEL);
                }
            }

            if (component instanceof JTextComponent) {
                JTextComponent text = (JTextComponent)component;
                if (state.caret != null && isDefaultForeground(state.caret)) {
                    text.setCaretColor(LIGHT_TEXT);
                }
                if (state.selectionBackground != null && isDefaultSelection(state.selectionBackground)) {
                    text.setSelectionColor(DARK_SELECTION);
                }
                if (state.selectionForeground != null && isDefaultForeground(state.selectionForeground)) {
                    text.setSelectedTextColor(Color.WHITE);
                }
            } else if (component instanceof JList) {
                JList list = (JList)component;
                if (state.selectionBackground != null && isDefaultSelection(state.selectionBackground)) {
                    list.setSelectionBackground(DARK_SELECTION);
                }
                if (state.selectionForeground != null && isDefaultForeground(state.selectionForeground)) {
                    list.setSelectionForeground(Color.WHITE);
                }
            } else if (component instanceof JTable) {
                JTable table = (JTable)component;
                if (state.selectionBackground != null && isDefaultSelection(state.selectionBackground)) {
                    table.setSelectionBackground(DARK_SELECTION);
                }
                if (state.selectionForeground != null && isDefaultForeground(state.selectionForeground)) {
                    table.setSelectionForeground(Color.WHITE);
                }
                if (state.grid != null && isDefaultBackground(state.grid)) {
                    table.setGridColor(DARK_BORDER);
                }
            }
        }

        if (component instanceof Container) {
            Component[] children = ((Container)component).getComponents();
            for (int i = 0; i < children.length; i++) {
                applyComponentTree(children[i]);
            }
        }
    }

    private static void restoreComponentTree(Component component) {
        if (component == null) {
            return;
        }

        ComponentState state = componentStates.get(component);
        if (state != null) {
            component.setForeground(state.foreground);
            component.setBackground(state.background);

            if (component instanceof JTextComponent) {
                JTextComponent text = (JTextComponent)component;
                text.setCaretColor(state.caret);
                text.setSelectionColor(state.selectionBackground);
                text.setSelectedTextColor(state.selectionForeground);
            } else if (component instanceof JList) {
                JList list = (JList)component;
                list.setSelectionBackground(state.selectionBackground);
                list.setSelectionForeground(state.selectionForeground);
            } else if (component instanceof JTable) {
                JTable table = (JTable)component;
                table.setSelectionBackground(state.selectionBackground);
                table.setSelectionForeground(state.selectionForeground);
                table.setGridColor(state.grid);
            }
        }

        if (component instanceof Container) {
            Component[] children = ((Container)component).getComponents();
            for (int i = 0; i < children.length; i++) {
                restoreComponentTree(children[i]);
            }
        }
    }

    private static boolean isDefaultForeground(Color color) {
        if (color == null) {
            return false;
        }
        if (color.equals(Color.BLACK) || color.equals(new Color(51, 51, 51))) {
            return true;
        }
        String[] names = {
            "Panel.foreground", "Label.foreground", "Button.foreground", "ToggleButton.foreground",
            "CheckBox.foreground", "RadioButton.foreground", "TextField.foreground", "PasswordField.foreground",
            "FormattedTextField.foreground", "TextArea.foreground", "TextPane.foreground", "EditorPane.foreground",
            "ComboBox.foreground", "List.foreground", "Table.foreground", "Tree.foreground",
            "MenuBar.foreground", "Menu.foreground", "MenuItem.foreground", "PopupMenu.foreground",
            "OptionPane.messageForeground", "controlText", "textText", "windowText"
        };
        return matchesOriginal(color, names);
    }

    private static boolean isDefaultBackground(Color color) {
        if (color == null) {
            return false;
        }
        if (color.equals(Color.WHITE) || color.equals(new Color(238, 238, 238)) ||
            color.equals(new Color(240, 240, 240))) {
            return true;
        }
        String[] names = {
            "control", "info", "Panel.background", "Button.background", "ToggleButton.background",
            "CheckBox.background", "RadioButton.background", "TextField.background", "PasswordField.background",
            "FormattedTextField.background", "TextArea.background", "TextPane.background", "EditorPane.background",
            "ComboBox.background", "List.background", "Table.background", "Tree.background",
            "ScrollPane.background", "Viewport.background", "MenuBar.background", "Menu.background",
            "MenuItem.background", "PopupMenu.background", "OptionPane.background", "FileChooser.background",
            "TabbedPane.background", "ProgressBar.background", "Slider.background", "Spinner.background",
            "SplitPane.background", "ColorChooser.background", "InternalFrame.background", "Desktop.background",
            "text", "window"
        };
        return matchesOriginal(color, names);
    }

    private static boolean isDefaultSelection(Color color) {
        if (color == null) {
            return false;
        }
        String[] names = {
            "Button.select", "TextField.selectionBackground", "PasswordField.selectionBackground",
            "TextArea.selectionBackground", "ComboBox.selectionBackground", "List.selectionBackground",
            "Table.selectionBackground", "Tree.selectionBackground", "textHighlight"
        };
        return matchesOriginal(color, names);
    }

    private static boolean matchesOriginal(Color color, String[] names) {
        for (int i = 0; i < names.length; i++) {
            Object original = originalValues.get(names[i]);
            if (color.equals(original)) {
                return true;
            }
        }
        return false;
    }

    private static void applySpecialWindowTheme(Window window) {
        if (window instanceof LogWindow) {
            ((LogWindow)window).applyTheme();
        } else if (window instanceof SkinWindow) {
            ((SkinWindow)window).applyTheme();
        }
    }


    private static Window[] getAllWindowsCompatible() {
        Vector windows = new Vector();
        Frame[] frames = Frame.getFrames();

        for (int i = 0; i < frames.length; i++) {
            collectWindowTree(frames[i], windows);
        }

        Window[] result = new Window[windows.size()];
        windows.copyInto(result);
        return result;
    }

    private static void collectWindowTree(Window window, Vector windows) {
        if (window == null) {
            return;
        }

        for (int i = 0; i < windows.size(); i++) {
            if (windows.elementAt(i) == window) {
                return;
            }
        }

        windows.addElement(window);
        Window[] owned = window.getOwnedWindows();
        for (int i = 0; i < owned.length; i++) {
            collectWindowTree(owned[i], windows);
        }
    }

    private static void refreshWindows() {
        Window[] windows = getAllWindowsCompatible();
        for (int i = 0; i < windows.length; i++) {
            Window window = windows[i];
            if (window != null) {
                SwingUtilities.updateComponentTreeUI(window);
                applySpecialWindowTheme(window);
                window.invalidate();
                window.validate();
                window.repaint();
            }
        }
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

        if ("TINY".equals(normalized)) {
            factor = 0.70f;
        } else if ("SMALL".equals(normalized)) {
            factor = 0.85f;
        } else if ("LARGE".equals(normalized)) {
            factor = 1.125f;
        } else if ("HUGE".equals(normalized)) {
            factor = 1.25f;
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
        if (normalized.equals("TINY") || normalized.equals("SMALL") ||
            normalized.equals("LARGE") || normalized.equals("HUGE")) {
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
        InputStream input = getClass().getResourceAsStream("/steve.png");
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
        if (isLegacyWindowsSkinRuntime()) {
            byte[] legacyBytes = downloadLegacyHttpSkin(username);
            if (legacyBytes != null) {
                return saveDownloadedSkin(username, legacyBytes);
            }
            throw new IOException("The HTTP-only legacy skin services did not return a skin for '" + username + "'. This Windows version cannot reliably use Mojang's modern HTTPS skin API. Try again with the exact current Minecraft username, or download a 64x64 PNG skin in a modern browser and place it in the launcher's Skins folder.");
        }

        String actualName = username;
        byte[] pngData = null;
        Exception modernFailure = null;

        try {
            String encodedName = URLEncoder.encode(username, "UTF-8");
            URL lookupUrl = new URL("https://api.mojang.com/users/profiles/minecraft/" + encodedName);
            HttpURLConnection lookup = openConnection(lookupUrl);
            int lookupStatus = lookup.getResponseCode();

            if (lookupStatus == 204 || lookupStatus == 404) {
                lookup.disconnect();
                throw new IOException("No Minecraft profile was found for '" + username + "'. Check the username and try again.");
            }
            if (lookupStatus == 429) {
                lookup.disconnect();
                throw new IOException("Mojang's profile lookup is temporarily rate-limited. Please try again later.");
            }
            if (lookupStatus != 200) {
                lookup.disconnect();
                throw new IOException("Mojang's profile lookup returned HTTP " + lookupStatus + ".");
            }

            String profileJson;
            try {
                profileJson = readText(lookup.getInputStream());
            } finally {
                lookup.disconnect();
            }

            String uuid = findJsonValue(profileJson, "id");
            actualName = findJsonValue(profileJson, "name");
            if (uuid == null || !uuid.matches("[0-9a-fA-F]{32}")) {
                throw new IOException("Mojang returned an invalid profile response for '" + username + "'.");
            }
            if (actualName == null || !actualName.matches("[A-Za-z0-9_]{1,16}")) {
                actualName = username;
            }

            URL sessionUrl = new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid);
            HttpURLConnection session = openConnection(sessionUrl);
            int sessionStatus = session.getResponseCode();
            if (sessionStatus != 200) {
                session.disconnect();
                throw new IOException("Mojang's skin profile request returned HTTP " + sessionStatus + ".");
            }

            String sessionJson;
            try {
                sessionJson = readText(session.getInputStream());
            } finally {
                session.disconnect();
            }

            String encodedTextures = findJsonValue(sessionJson, "value");
            if (encodedTextures == null) {
                throw new IOException("The Minecraft profile did not provide skin information.");
            }

            String textureJson;
            try {
                textureJson = new String(decodeBase64(encodedTextures), "UTF-8");
            } catch (Exception e) {
                throw new IOException("Mojang returned unreadable skin information.");
            }

            Matcher skinMatcher = Pattern.compile("\\\"SKIN\\\"\\s*:\\s*\\{.*?\\\"url\\\"\\s*:\\s*\\\"(https?://[^\\\"]+)\\\"", Pattern.DOTALL).matcher(textureJson);
            if (!skinMatcher.find()) {
                throw new IOException("That Minecraft profile exists, but it does not have a custom Java skin to download.");
            }

            URL textureUrl = new URL(skinMatcher.group(1));
            HttpURLConnection texture = openConnection(textureUrl);
            int textureStatus = texture.getResponseCode();
            if (textureStatus != 200) {
                texture.disconnect();
                throw new IOException("The skin texture server returned HTTP " + textureStatus + ".");
            }
            try {
                pngData = readBytes(texture.getInputStream(), MAX_SKIN_BYTES);
            } finally {
                texture.disconnect();
            }
        } catch (Exception e) {
            modernFailure = e;
            if (!isLegacyWindowsSkinRuntime()) {
                byte[] legacyBytes = downloadLegacyHttpSkin(username);
                if (legacyBytes != null) {
                    return saveDownloadedSkin(username, legacyBytes);
                }
            }
        }

        if (pngData == null) {
            if (isLegacyWindowsSkinRuntime()) {
                String detail = modernFailure == null ? "The modern skin service could not be reached." : modernFailure.getMessage();
                throw new IOException("The Windows 98-compatible HTTP skin sources did not return this player's skin. The modern Mojang API requires HTTPS/TLS support that the old Java runtime may not provide. You can still download a 64x64 PNG skin using a modern browser and place it in the launcher's Skins folder.\n\nDetails: " + detail);
            }
            if (modernFailure instanceof Exception) throw modernFailure;
            throw new IOException("The skin could not be downloaded.");
        }

        BufferedImage image = ImageIO.read(new ByteArrayInputStream(pngData));
        if (!isValidDimensions(image)) {
            throw new IOException("The downloaded skin is not a supported 64x64 or 64x32 PNG.");
        }
        return saveDownloadedSkin(actualName, pngData);
    }

    private boolean isLegacyWindowsSkinRuntime() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH);
        return os.indexOf("windows 95") >= 0 || os.indexOf("windows 98") >= 0 ||
               os.indexOf("windows me") >= 0 || os.indexOf("windows millennium") >= 0;
    }

    private byte[] downloadLegacyHttpSkin(String username) {
        String encoded = username;
        try { encoded = URLEncoder.encode(username, "UTF-8"); } catch (Exception ignored) {}
        String[] addresses = new String[] {
            "http://skins.minecraft.net/MinecraftSkins/" + encoded + ".png",
            "http://s3.amazonaws.com/MinecraftSkins/" + encoded + ".png"
        };
        for (int i = 0; i < addresses.length; i++) {
            try {
                byte[] data = downloadHttpImageWithoutTls(new URL(addresses[i]));
                if (data != null) return data;
            } catch (Exception ignored) {}
        }
        return null;
    }

    private byte[] downloadHttpImageWithoutTls(URL initialUrl) throws IOException {
        URL current = initialUrl;
        for (int redirects = 0; redirects < 6; redirects++) {
            if (!"http".equalsIgnoreCase(current.getProtocol())) return null;
            HttpURLConnection connection = (HttpURLConnection)current.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent", "9xCraftLauncher/1.0 (legacy skin fetch)");
            connection.setRequestProperty("Accept", "image/png,application/octet-stream,*/*");
            int status;
            try {
                status = connection.getResponseCode();
                if (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) {
                    String location = connection.getHeaderField("Location");
                    connection.disconnect();
                    if (location == null || location.trim().length() == 0) return null;
                    current = new URL(current, location);
                    continue;
                }
                if (status != 200) {
                    connection.disconnect();
                    return null;
                }
                byte[] data;
                try {
                    data = readBytes(connection.getInputStream(), MAX_SKIN_BYTES);
                } finally {
                    connection.disconnect();
                }
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(data));
                if (isValidDimensions(image)) return data;
                return null;
            } catch (IOException e) {
                connection.disconnect();
                throw e;
            }
        }
        return null;
    }

    private String saveDownloadedSkin(String actualName, byte[] pngData) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(pngData));
        if (!isValidDimensions(image)) {
            throw new IOException("The downloaded skin is not a supported 64x64 or 64x32 PNG.");
        }
        if (!skinsDirectory.exists() && !skinsDirectory.mkdirs()) {
            throw new IOException("Could not create the Skins folder: " + skinsDirectory.getAbsolutePath());
        }
        String safeName = actualName == null || !actualName.matches("[A-Za-z0-9_]{1,16}") ? playerName : actualName;
        String fileName = safeName + ".png";
        File destination = new File(skinsDirectory, fileName);
        File temporary = new File(skinsDirectory, fileName + ".download.tmp");
        FileOutputStream output = new FileOutputStream(temporary);
        try { output.write(pngData); }
        finally { output.close(); }
        if (destination.exists() && !destination.delete()) {
            temporary.delete();
            throw new IOException("Could not replace the existing skin file " + fileName + ".");
        }
        if (!temporary.renameTo(destination)) {
            temporary.delete();
            throw new IOException("Could not finish saving " + fileName + " in the Skins folder.");
        }
        return fileName;
    }

    private byte[] decodeBase64(String value) throws IOException {
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int buffer = 0;
        int bits = -8;

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '=') {
                break;
            }
            if (c == '\r' || c == '\n' || c == ' ' || c == '\t') {
                continue;
            }
            int digit = alphabet.indexOf(c);
            if (digit < 0) {
                throw new IOException("Mojang returned invalid Base64 skin information.");
            }
            buffer = (buffer << 6) | digit;
            bits += 6;
            if (bits >= 0) {
                output.write((buffer >> bits) & 255);
                bits -= 8;
            }
        }

        return output.toByteArray();
    }

    private HttpURLConnection openConnection(URL url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection)url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(15000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "9xCraftLauncher/1.0");
        connection.setRequestProperty("Accept", "application/json,image/png,*/*");
        return connection;
    }

    private String findJsonValue(String json, String key) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*\\\"([^\\\"]*)\\\"");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private String readText(InputStream input) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, "UTF-8"));
        StringBuffer result = new StringBuffer();
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                result.append(line);
            }
        } finally {
            reader.close();
        }
        return result.toString();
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



class LocalResourceServer {

    private static final int MAX_LEVEL_SIZE = 134217728;
    private static final int MAX_REQUEST_BODY = MAX_LEVEL_SIZE + 262144;

    private final File resourcesDirectory;
    private final List<File> resourceDirectories;
    private final File savesDirectory;
    private final String skinUsername;
    private final byte[] skinBytes;
    private final String microsoftAccessToken;
    private final String microsoftProfileUuid;
    private final String microsoftProfileName;
    private final ServerSocket serverSocket;
    private final int port;
    private final int preferredPort;
    private volatile boolean running;
    private Thread acceptThread;

    public LocalResourceServer(File directory, int preferredPort) throws IOException {
        this(new File[] { directory }, preferredPort, null, null, null, null, null);
    }

    public LocalResourceServer(File directory, int preferredPort, String skinUsername, byte[] skinBytes) throws IOException {
        this(new File[] { directory }, preferredPort, skinUsername, skinBytes, null, null, null);
    }

    public LocalResourceServer(File directory, int preferredPort, String skinUsername, byte[] skinBytes,
                               String microsoftAccessToken, String microsoftProfileUuid, String microsoftProfileName) throws IOException {
        this(new File[] { directory }, preferredPort, skinUsername, skinBytes,
             microsoftAccessToken, microsoftProfileUuid, microsoftProfileName);
    }

    /**
     * Some pre-1.7 clients resolve their working directory through user.home,
     * while others use the platform game directory. In this launcher those
     * can correspond to <instance>/.minecraft/resources and
     * <instance>/resources. Serve a merged view so an empty folder in one
     * location cannot hide the real legacy resources in the other.
     */
    public LocalResourceServer(File[] directories, int preferredPort, String skinUsername, byte[] skinBytes,
                               String microsoftAccessToken, String microsoftProfileUuid, String microsoftProfileName) throws IOException {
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
        this.microsoftAccessToken = microsoftAccessToken == null ? "" : microsoftAccessToken;
        this.microsoftProfileUuid = microsoftProfileUuid == null ? "" : microsoftProfileUuid.replace("-", "");
        this.microsoftProfileName = microsoftProfileName == null ? "" : microsoftProfileName.trim();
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

            if (host.equals("session.minecraft.net") && lowerPath.equals("/game/joinserver.jsp") &&
                microsoftAccessToken.length() > 0 && microsoftProfileUuid.length() > 0) {
                if (!method.equals("GET")) {
                    writeError(socket, 405, "Method Not Allowed");
                    return;
                }
                handleLegacyMicrosoftSessionJoin(socket, requestUrl, false);
                return;
            }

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
                    serveResourceFile(socket, relative, headOnly);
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
                    serveResourceFile(socket, relative, headOnly);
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

    private void handleLegacyMicrosoftSessionJoin(Socket socket, URL requestUrl, boolean headOnly) throws IOException {
        String requestedName = getQueryParameter(requestUrl.getQuery(), "user");
        String requestedSession = getQueryParameter(requestUrl.getQuery(), "sessionId");
        String serverId = getQueryParameter(requestUrl.getQuery(), "serverId");
        boolean validRequest = requestedName != null && requestedName.equalsIgnoreCase(microsoftProfileName) &&
            requestedSession != null && serverId != null && serverId.length() > 0;
        if (validRequest) {
            String expectedSession = "token:" + microsoftAccessToken + ":" + microsoftProfileUuid;
            validRequest = requestedSession.equals(expectedSession);
        }
        boolean authenticated = validRequest && submitMicrosoftSessionJoin(serverId);
        writeTextResponse(socket, 200, "OK", "text/plain; charset=UTF-8", authenticated ? "ok" : "bad login", headOnly);
    }

    private boolean submitMicrosoftSessionJoin(String serverId) {
        HttpURLConnection connection = null;
        try {
            URL endpoint = new URL("https://sessionserver.mojang.com/session/minecraft/join");
            connection = (HttpURLConnection)endpoint.openConnection();
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(15000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("Accept", "application/json");
            String payload = "{\"accessToken\":\"" + escapeSessionJson(microsoftAccessToken) +
                "\",\"selectedProfile\":\"" + escapeSessionJson(microsoftProfileUuid) +
                "\",\"serverId\":\"" + escapeSessionJson(serverId) + "\"}";
            byte[] body = payload.getBytes("UTF-8");
            connection.setFixedLengthStreamingMode(body.length);
            OutputStream output = connection.getOutputStream();
            try {
                output.write(body);
                output.flush();
            } finally {
                output.close();
            }
            return connection.getResponseCode() == 204;
        } catch (Exception ignored) {
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private String escapeSessionJson(String value) {
        StringBuffer result = new StringBuffer();
        if (value == null) return "";
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == '\"') result.append('\\').append(c);
            else if (c == '\n') result.append("\\n");
            else if (c == '\r') result.append("\\r");
            else if (c == '\t') result.append("\\t");
            else if (c < 32) result.append(' ');
            else result.append(c);
        }
        return result.toString();
    }

    private void forwardRequest(Socket client, InputStream clientInput, String method, URL requestUrl, List<String> headers) throws IOException {
        if (!requestUrl.getProtocol().equalsIgnoreCase("http")) {
            writeError(client, 502, "Bad Gateway");
            return;
        }

        int remotePort = requestUrl.getPort() > 0 ? requestUrl.getPort() : 80;
        Socket remote = new Socket();
        try {
            remote.connect(new InetSocketAddress(requestUrl.getHost(), remotePort), 10000);
            remote.setSoTimeout(15000);

            OutputStream remoteOutput = remote.getOutputStream();
            String requestTarget = requestUrl.getFile();
            if (requestTarget == null || requestTarget.length() == 0) {
                requestTarget = "/";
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
                body.append("<ETag>&quot;&quot;</ETag>");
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

    /**
     * Builds the legacy audio aliases understood by pre-1.6 clients. Older
     * clients in the supplied Indev/Infdev/Alpha/Beta/Release JARs recognize
     * sound/newsound and music/newmusic. sound3/sound4 belong to later client
     * generations and must not be injected into these older indexes.
     *
     * Directory aliases are included for the S3 listing, while the text index
     * writer below naturally ignores directories and emits file rows only.
     */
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

    /** Returns the compatible legacy directory names for one audio family. */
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

    /**
     * The old sound registries derive a category by taking the part before
     * the first dot and stripping trailing digits. A stem such as "1.ogg"
     * therefore becomes empty and their subsequent charAt(length - 1) throws
     * StringIndexOutOfBoundsException. Filter such keys, extensionless files,
     * and hidden metadata files from both legacy indexes.
     */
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

    private void serveResourceFile(Socket socket, String relativePath, boolean headOnly) throws IOException {
        if (relativePath == null || relativePath.length() == 0) {
            writeError(socket, 404, "Not Found");
            return;
        }

        File file = resolveResourceFile(relativePath);
        if (file == null) {
            writeError(socket, 404, "Not Found");
            return;
        }

        OutputStream out = socket.getOutputStream();
        writeHeaders(out, 200, "OK", "application/octet-stream", file.length());

        if (!headOnly) {
            FileInputStream fileInput = new FileInputStream(file);
            try {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = fileInput.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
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

class ModernLaunchEngine {

    public interface ProgressListener {
        void update(String message);
    }

    public static class PreparedGame {
        public File gameDirectory;
        public File assetsDirectory;
        public File nativesDirectory;
        public File modernNativeDirectory;
        public String nativeLibraryPath;
        public int lwjglMajor;
        public boolean usingModernLwjglJars;
        public boolean usingModernLwjglNatives;
        public boolean usingModernJInputJar;
        public boolean usingModernJInputNatives;
        public File clientJar;
        public String versionId;
        public String versionType;
        public String mainClass;
        public String assetIndexName;
        public String classPath;
        public String loggingArgument;
        public File loggingConfigFile;
        public boolean requiresMicrosoftAuthentication;
        public java.util.List<String> jvmArguments = new java.util.ArrayList<String>();
        public java.util.List<String> gameArguments = new java.util.ArrayList<String>();
        public Map versionJson;
    }

    public static boolean isModernClient(File clientJar) throws IOException {
        java.util.jar.JarFile jar = new java.util.jar.JarFile(clientJar);
        try {
            if (jar.getEntry("net/minecraft/client/main/Main.class") != null) return true;
            if (jar.getEntry("net/minecraft/client/Main.class") != null) return true;
            java.util.jar.Manifest manifest = jar.getManifest();
            if (manifest != null) {
                String main = manifest.getMainAttributes().getValue("Main-Class");
                if ("net.minecraft.client.main.Main".equals(main) || "net.minecraft.client.Main".equals(main)) return true;
            }
        } finally {
            jar.close();
        }
        return false;
    }

    public static PreparedGame prepare(File clientJar, String versionLabel, File gameDirectory, String osName, String osArch, ProgressListener progress, File launcherDirectory) throws Exception {
        if (progress != null) progress.update("Identifying Minecraft version...");

        String requestedId = guessVersionId(versionLabel);
        String baseVersionId = requestedId;
        File adjacentJson = new File(clientJar.getParentFile(), stripJar(clientJar.getName()) + ".json");
        Map metadata = null;

        File versionsRoot = new File(gameDirectory, "versions");
        File versionFolder = requestedId == null ? null : new File(versionsRoot, requestedId);
        File versionJsonFile = requestedId == null ? null : new File(versionFolder, requestedId + ".json");

        if (adjacentJson.isFile()) {
            metadata = MiniJson.asMap(MiniJson.parse(readText(adjacentJson)));
            String sidecarId = MiniJson.string(metadata.get("id"));
            if (sidecarId != null && sidecarId.length() > 0) requestedId = sidecarId;
            if (progress != null && isFabricProfile(metadata)) {
                progress.update("Using the adjacent Fabric Loader profile " + requestedId + ".");
            }
        }

        if (requestedId == null) {
            throw new IOException("The client JAR contains a modern Minecraft main class, but its filename does not identify a version and no matching sidecar JSON was found. Put a matching JSON file beside the JAR with the same filename and an 'id' field.");
        }

        if (baseVersionId != null && !isFabricProfile(metadata)) {
            Map fabricProfile = findInstalledFabricProfile(baseVersionId, versionsRoot, progress, launcherDirectory);
            if (fabricProfile == null && countModernModArchives(new File(gameDirectory, "mods")) > 0) {
                try {
                    fabricProfile = downloadLatestFabricProfile(baseVersionId, versionsRoot, progress);
                } catch (Exception fabricError) {
                    if (progress != null) progress.update("Could not prepare Fabric Loader automatically: " + (fabricError.getMessage() == null ? fabricError.toString() : fabricError.getMessage()));
                }
            }
            if (fabricProfile != null) {
                metadata = fabricProfile;
                String profileId = MiniJson.string(metadata.get("id"));
                if (profileId != null && profileId.length() > 0) requestedId = profileId;
            }
        }

        versionFolder = new File(versionsRoot, requestedId);
        if (!versionFolder.isDirectory() && !versionFolder.mkdirs()) {
            throw new IOException("Could not create version metadata directory: " + versionFolder.getAbsolutePath());
        }
        versionJsonFile = new File(versionFolder, requestedId + ".json");

        if (metadata == null && versionJsonFile.isFile()) {
            metadata = MiniJson.asMap(MiniJson.parse(readText(versionJsonFile)));
        }

        if (metadata == null) {
            metadata = downloadVersionMetadata(requestedId, versionsRoot, progress);
            String downloadedId = MiniJson.string(metadata.get("id"));
            if (downloadedId != null && downloadedId.length() > 0) requestedId = downloadedId;
        }

        String inheritedVersion = MiniJson.string(metadata.get("inheritsFrom"));
        if (inheritedVersion != null && inheritedVersion.length() > 0 && !inheritedVersion.equals(requestedId)) {
            Map parentMetadata = downloadVersionMetadata(inheritedVersion, versionsRoot, progress);
            metadata = mergeInheritedMetadata(parentMetadata, metadata);
            if (progress != null && isFabricProfile(metadata)) {
                progress.update("Resolved Fabric Loader profile " + requestedId + " over Minecraft " + inheritedVersion + ".");
            }
        }

        String metadataId = MiniJson.string(metadata.get("id"));
        if (metadataId != null && metadataId.length() > 0) requestedId = metadataId;
        if (metadataId == null) metadata.put("id", requestedId);
        versionFolder = new File(versionsRoot, requestedId);
        if (!versionFolder.isDirectory()) versionFolder.mkdirs();
        versionJsonFile = new File(versionFolder, requestedId + ".json");
        if (!versionJsonFile.isFile()) writeBytes(versionJsonFile, MiniJson.stringify(metadata).getBytes("UTF-8"));

        File modernModsDirectory = new File(gameDirectory, "mods");
        if (!modernModsDirectory.isDirectory()) modernModsDirectory.mkdirs();
        int modernModCount = countModernModArchives(modernModsDirectory);
        File defaultMinecraftMods = new File(new File(System.getProperty("user.home", ""), ".minecraft"), "mods");
        if (modernModCount == 0 && countModernModArchives(defaultMinecraftMods) > 0 && progress != null) {
            progress.update("Mod archives were found in the default Minecraft mods directory, but this 9xCraft instance uses its own mods folder: " + modernModsDirectory.getAbsolutePath() + ". Copy the required mod JARs into this folder to use them here.");
        }
        if (isFabricProfile(metadata)) {
            if (!modernModsDirectory.isDirectory()) modernModsDirectory.mkdirs();
            if (progress != null) progress.update("Fabric Loader is active. Found " + modernModCount + " mod archive(s) in " + modernModsDirectory.getAbsolutePath() + ".");
        } else if (modernModCount > 0 && progress != null) {
            progress.update("Found " + modernModCount + " mod archive(s), but no Fabric Loader profile is selected for " + requestedId + ". A vanilla profile will not load Fabric mods; install a matching Fabric profile into this 9xCraft instance.");
        }

        PreparedGame prepared = new PreparedGame();
        prepared.versionId = requestedId;
        prepared.versionJson = metadata;
        prepared.clientJar = clientJar;
        prepared.gameDirectory = gameDirectory;
        prepared.assetsDirectory = new File(gameDirectory, "assets");
        prepared.nativesDirectory = new File(gameDirectory, "natives-" + safeName(osName));
        if (!prepared.nativesDirectory.isDirectory()) prepared.nativesDirectory.mkdirs();
        prepared.versionType = MiniJson.string(metadata.get("type"));
        if (prepared.versionType == null) prepared.versionType = "release";
        prepared.mainClass = MiniJson.string(metadata.get("mainClass"));
        if (prepared.mainClass == null || prepared.mainClass.length() == 0) {
            prepared.mainClass = detectMainClass(clientJar);
        }
        if (prepared.mainClass == null) {
            throw new IOException("The selected client contains a modern Minecraft main class, but its version metadata does not identify a usable mainClass.");
        }

        java.util.List<String> classPathEntries = new java.util.ArrayList<String>();
        classPathEntries.add(clientJar.getAbsolutePath());
        File librariesDirectory = new File(gameDirectory, "libraries");
        if (!librariesDirectory.isDirectory()) librariesDirectory.mkdirs();
        java.util.List libraries = MiniJson.asList(metadata.get("libraries"));
        prepared.lwjglMajor = detectMetadataLwjglMajor(libraries);

        File modernRoot = launcherDirectory == null ? null : new File(launcherDirectory, "Modern");
        File modernJarDirectory = modernRoot == null ? null : new File(modernRoot, "jar");
        File modernNativeRoot = modernRoot == null ? null : new File(modernRoot, "native");
        File[] modernJars = listModernJars(modernJarDirectory);
        int modernJarMajor = detectModernLwjglMajor(modernJars);
        boolean modernJInputJarFound = detectModernJInputJar(modernJars);
        if (modernJars.length > 0 && prepared.lwjglMajor > 0 && modernJarMajor == prepared.lwjglMajor) {
            prepared.usingModernLwjglJars = true;
            prepared.usingModernJInputJar = modernJInputJarFound;
            for (int i = 0; i < modernJars.length; i++) {
                classPathEntries.add(modernJars[i].getAbsolutePath());
            }
            if (progress != null) progress.update("Using custom LWJGL " + prepared.lwjglMajor + " JARs from " + modernJarDirectory.getAbsolutePath());
        } else if (modernJars.length > 0 && progress != null) {
            String reason;
            if (prepared.lwjglMajor == 0) reason = "the version metadata did not identify an LWJGL generation";
            else if (modernJarMajor == 0) reason = "the JAR files could not be identified as LWJGL 2 or LWJGL 3";
            else reason = "the Minecraft version needs LWJGL " + prepared.lwjglMajor + " but the Modern folder contains LWJGL " + modernJarMajor;
            progress.update("Ignoring Modern/jar: " + reason + ". Using the version metadata libraries instead.");
        }

        if (prepared.usingModernLwjglJars && modernNativeRoot != null) {
            File selectedNativeDirectory = selectModernNativeDirectory(modernNativeRoot, osName, osArch);
            if (selectedNativeDirectory != null) {
                prepared.modernNativeDirectory = selectedNativeDirectory;
                prepared.usingModernLwjglNatives = true;
                prepared.usingModernJInputNatives = hasJInputNatives(selectedNativeDirectory, osName, osArch);
                if (progress != null) progress.update("Using custom native libraries from " + selectedNativeDirectory.getAbsolutePath());
                if (progress != null && prepared.usingModernJInputNatives) progress.update("Using custom JInput native libraries from Modern/native.");
            }
        }

        for (int i = 0; i < libraries.size(); i++) {
            Map library = MiniJson.asMap(libraries.get(i));
            if (!libraryAllowed(library, osName, osArch)) continue;
            String libraryName = MiniJson.string(library.get("name"));
            boolean lwjglLibrary = isLwjglLibrary(libraryName, prepared.lwjglMajor);
            boolean jinputLibrary = isJInputCoreLibrary(libraryName);
            boolean jinputPlatformLibrary = isJInputPlatformLibrary(libraryName);
            Map downloads = MiniJson.asMap(library.get("downloads"));
            Map artifact = MiniJson.asMap(downloads.get("artifact"));
            Map classifierDefinitions = MiniJson.asMap(downloads.get("classifiers"));
            boolean classifierOnlyLibrary = artifact.size() == 0 && classifierDefinitions.size() > 0;
            boolean useLocalJInputJar = prepared.usingModernJInputJar && jinputLibrary;
            if (!(prepared.usingModernLwjglJars && lwjglLibrary) && !useLocalJInputJar) {
                if (artifact.size() > 0 || (libraryName != null && !classifierOnlyLibrary)) {
                    File artifactFile = resolveLibraryFile(librariesDirectory, library, artifact, libraryName);
                    String artifactUrl = MiniJson.string(artifact.get("url"));
                    String sha1 = MiniJson.string(artifact.get("sha1"));
                    long size = MiniJson.longValue(artifact.get("size"), -1L);
                    if (artifactUrl == null) artifactUrl = mavenUrl(library, libraryName, artifactFile);
                    if (progress != null) progress.update("Checking library " + (libraryName == null ? artifactFile.getName() : libraryName));
                    ensureDownloaded(artifactUrl, artifactFile, sha1, size);
                    classPathEntries.add(artifactFile.getAbsolutePath());
                }
            }
            Map natives = MiniJson.asMap(library.get("natives"));
            String platform = platformName(osName);
            String classifierName = MiniJson.string(natives.get(platform));
            if (classifierName != null) {
                classifierName = classifierName.replace("${arch}", nativeArch(osArch));
                Map classifiers = MiniJson.asMap(downloads.get("classifiers"));
                Map classifier = MiniJson.asMap(classifiers.get(classifierName));
                boolean useLocalJInputNatives = prepared.usingModernJInputNatives && jinputPlatformLibrary;
                if (!(prepared.usingModernLwjglNatives && lwjglLibrary) && !useLocalJInputNatives) {
                    if (classifier.size() > 0 || libraryName != null) {
                        File nativeFile = resolveLibraryFile(librariesDirectory, library, classifier, libraryName + ":" + classifierName);
                        String nativeUrl = MiniJson.string(classifier.get("url"));
                        String nativeSha1 = MiniJson.string(classifier.get("sha1"));
                        long nativeSize = MiniJson.longValue(classifier.get("size"), -1L);
                        if (nativeUrl == null) nativeUrl = mavenUrl(library, libraryName + ":" + classifierName, nativeFile);
                        if (progress != null) progress.update("Checking native library " + nativeFile.getName());
                        ensureDownloaded(nativeUrl, nativeFile, nativeSha1, nativeSize);
                        extractNatives(nativeFile, prepared.nativesDirectory, MiniJson.asList(MiniJson.asMap(library.get("extract")).get("exclude")));
                    }
                }
            }
        }

        prepared.nativeLibraryPath = prepared.nativesDirectory.getAbsolutePath();
        if (prepared.usingModernLwjglNatives && prepared.modernNativeDirectory != null) {
            prepared.nativeLibraryPath = prepared.modernNativeDirectory.getAbsolutePath() + File.pathSeparator + prepared.nativesDirectory.getAbsolutePath();
        }
        prepared.classPath = join(classPathEntries, File.pathSeparator);
        Map assetIndex = MiniJson.asMap(metadata.get("assetIndex"));
        prepared.assetIndexName = MiniJson.string(assetIndex.get("id"));
        String assetIndexUrl = MiniJson.string(assetIndex.get("url"));
        if (assetIndexUrl != null && prepared.assetIndexName != null) {
            File indexes = new File(prepared.assetsDirectory, "indexes");
            if (!indexes.isDirectory()) indexes.mkdirs();
            File indexFile = new File(indexes, prepared.assetIndexName + ".json");
            String indexSha = MiniJson.string(assetIndex.get("sha1"));
            long indexSize = MiniJson.longValue(assetIndex.get("size"), -1L);
            if (progress != null) progress.update("Checking asset index " + prepared.assetIndexName + "...");
            ensureDownloaded(assetIndexUrl, indexFile, indexSha, indexSize);
            Map index = MiniJson.asMap(MiniJson.parse(readText(indexFile)));
            Map objects = MiniJson.asMap(index.get("objects"));
            int total = objects.size();
            int done = 0;
            for (Object keyObject : objects.keySet()) {
                String name = String.valueOf(keyObject);
                Map object = MiniJson.asMap(objects.get(keyObject));
                String hash = MiniJson.string(object.get("hash"));
                if (hash == null || hash.length() < 2) continue;
                File objectFile = new File(new File(new File(prepared.assetsDirectory, "objects"), hash.substring(0, 2)), hash);
                long objectSize = MiniJson.longValue(object.get("size"), -1L);
                String objectUrl = "https://resources.download.minecraft.net/" + hash.substring(0, 2) + "/" + hash;
                ensureDownloaded(objectUrl, objectFile, hash, objectSize);
                done++;
                if (progress != null && (done == total || done % 100 == 0)) {
                    progress.update("Checking Minecraft assets: " + done + " / " + total);
                }
            }
            if (Boolean.TRUE.equals(index.get("virtual")) || Boolean.TRUE.equals(index.get("map_to_resources"))) {
                createVirtualAssets(index, prepared.assetsDirectory, gameDirectory);
            }
        } else {
            prepared.assetIndexName = MiniJson.string(metadata.get("assets"));
        }

        Map logging = MiniJson.asMap(metadata.get("logging"));
        Map clientLogging = MiniJson.asMap(logging.get("client"));
        Map loggingFile = MiniJson.asMap(clientLogging.get("file"));
        String loggingId = MiniJson.string(loggingFile.get("id"));
        String loggingUrl = MiniJson.string(loggingFile.get("url"));
        if (loggingId != null && loggingUrl != null) {
            File logDirectory = new File(prepared.assetsDirectory, "log_configs");
            if (!logDirectory.isDirectory()) logDirectory.mkdirs();
            prepared.loggingConfigFile = new File(logDirectory, loggingId);
            if (progress != null) progress.update("Checking Minecraft logging configuration...");
            ensureDownloaded(loggingUrl, prepared.loggingConfigFile, MiniJson.string(loggingFile.get("sha1")), MiniJson.longValue(loggingFile.get("size"), -1L));
            prepared.loggingArgument = MiniJson.string(clientLogging.get("argument"));
        }

        Map arguments = MiniJson.asMap(metadata.get("arguments"));
        if (arguments.size() > 0) {
            prepared.jvmArguments.addAll(readArgumentList(arguments.get("jvm"), osName, osArch));
            prepared.gameArguments.addAll(readArgumentList(arguments.get("game"), osName, osArch));
        } else {
            String oldArguments = MiniJson.string(metadata.get("minecraftArguments"));
            if (oldArguments != null) prepared.gameArguments.addAll(splitArguments(oldArguments));
        }
        if (prepared.gameArguments.size() == 0) {
            prepared.gameArguments.add("--username");
            prepared.gameArguments.add("${auth_player_name}");
            prepared.gameArguments.add("--version");
            prepared.gameArguments.add("${version_name}");
            prepared.gameArguments.add("--gameDir");
            prepared.gameArguments.add("${game_directory}");
            prepared.gameArguments.add("--assetsDir");
            prepared.gameArguments.add("${assets_root}");
            if (prepared.assetIndexName != null) {
                prepared.gameArguments.add("--assetIndex");
                prepared.gameArguments.add("${assets_index_name}");
            }
            prepared.gameArguments.add("--uuid");
            prepared.gameArguments.add("${auth_uuid}");
            prepared.gameArguments.add("--accessToken");
            prepared.gameArguments.add("${auth_access_token}");
            prepared.gameArguments.add("--userType");
            prepared.gameArguments.add("${user_type}");
            prepared.gameArguments.add("--versionType");
            prepared.gameArguments.add("${version_type}");
        }
        prepared.requiresMicrosoftAuthentication = requiresMicrosoftAuthentication(prepared.gameArguments);
        return prepared;
    }

    private static boolean isFabricProfile(Map metadata) {
        if (metadata == null) return false;
        String id = MiniJson.string(metadata.get("id"));
        String mainClass = MiniJson.string(metadata.get("mainClass"));
        if (id != null && id.toLowerCase(java.util.Locale.ENGLISH).startsWith("fabric-loader-")) return true;
        return mainClass != null && mainClass.toLowerCase(java.util.Locale.ENGLISH).indexOf("net.fabricmc.loader") >= 0;
    }

    private static Map findInstalledFabricProfile(String baseVersionId, File versionsRoot, ProgressListener progress, File launcherDirectory) {
        if (baseVersionId == null) return null;
        java.util.List<File> roots = new java.util.ArrayList<File>();
        if (versionsRoot != null) roots.add(versionsRoot);
        String userHome = System.getProperty("user.home", "");
        if (userHome.length() > 0) roots.add(new File(new File(userHome, ".minecraft"), "versions"));
        String appData = System.getenv("APPDATA");
        if (appData != null && appData.length() > 0) roots.add(new File(new File(appData, ".minecraft"), "versions"));
        if (launcherDirectory != null) roots.add(new File(launcherDirectory, "Versions"));

        File selectedFile = null;
        Map selectedMetadata = null;
        long selectedModified = Long.MIN_VALUE;
        java.util.HashSet<String> inspected = new java.util.HashSet<String>();
        for (int rootIndex = 0; rootIndex < roots.size(); rootIndex++) {
            File root = roots.get(rootIndex);
            if (root == null || !root.isDirectory()) continue;
            String canonicalRoot;
            try { canonicalRoot = root.getCanonicalPath(); }
            catch (IOException ignored) { canonicalRoot = root.getAbsolutePath(); }
            if (!inspected.add(canonicalRoot)) continue;
            File[] folders = root.listFiles();
            if (folders == null) continue;
            for (int i = 0; i < folders.length; i++) {
                if (!folders[i].isDirectory()) continue;
                File jsonFile = new File(folders[i], folders[i].getName() + ".json");
                if (!jsonFile.isFile()) continue;
                try {
                    Map candidate = MiniJson.asMap(MiniJson.parse(readText(jsonFile)));
                    String inherited = MiniJson.string(candidate.get("inheritsFrom"));
                    if (!baseVersionId.equals(inherited) || !isFabricProfile(candidate)) continue;
                    long modified = jsonFile.lastModified();
                    if (selectedMetadata == null || modified > selectedModified) {
                        selectedFile = jsonFile;
                        selectedMetadata = candidate;
                        selectedModified = modified;
                    }
                } catch (Exception ignored) {}
            }
        }
        if (selectedMetadata != null && progress != null) {
            String profileId = MiniJson.string(selectedMetadata.get("id"));
            progress.update("Detected installed Fabric profile " + (profileId == null ? selectedFile.getParentFile().getName() : profileId) + " from " + selectedFile.getParentFile().getParentFile().getAbsolutePath() + ".");
        }
        return selectedMetadata;
    }

    private static Map downloadLatestFabricProfile(String gameVersion, File versionsRoot, ProgressListener progress) throws Exception {
        if (progress != null) progress.update("No installed Fabric profile was found. Checking the official Fabric metadata service for Minecraft " + gameVersion + "...");
        String encodedGameVersion = java.net.URLEncoder.encode(gameVersion, "UTF-8");
        String loaderListText = downloadText("https://meta.fabricmc.net/v2/versions/loader/" + encodedGameVersion);
        java.util.List loaderVersions = MiniJson.asList(MiniJson.parse(loaderListText));
        if (loaderVersions.size() == 0) throw new IOException("Fabric does not currently list a loader for Minecraft " + gameVersion + ".");

        Map selectedLoader = null;
        for (int i = 0; i < loaderVersions.size(); i++) {
            Map entry = MiniJson.asMap(loaderVersions.get(i));
            Map loader = MiniJson.asMap(entry.get("loader"));
            if (Boolean.TRUE.equals(loader.get("stable"))) {
                selectedLoader = entry;
                break;
            }
        }
        if (selectedLoader == null) selectedLoader = MiniJson.asMap(loaderVersions.get(0));
        Map loader = MiniJson.asMap(selectedLoader.get("loader"));
        String loaderVersion = MiniJson.string(loader.get("version"));
        if (loaderVersion == null || loaderVersion.length() == 0) throw new IOException("Fabric's version list did not contain a loader version.");

        String encodedLoaderVersion = java.net.URLEncoder.encode(loaderVersion, "UTF-8");
        String profileUrl = "https://meta.fabricmc.net/v2/versions/loader/" + encodedGameVersion + "/" + encodedLoaderVersion + "/profile/json";
        if (progress != null) progress.update("Downloading Fabric Loader " + loaderVersion + " profile for Minecraft " + gameVersion + "...");
        String profileText = downloadText(profileUrl);
        Map profile = MiniJson.asMap(MiniJson.parse(profileText));
        String inherited = MiniJson.string(profile.get("inheritsFrom"));
        String profileId = MiniJson.string(profile.get("id"));
        if (!gameVersion.equals(inherited) || profileId == null || !isFabricProfile(profile)) {
            throw new IOException("Fabric returned a launcher profile that does not match Minecraft " + gameVersion + ".");
        }
        if (profileId.indexOf("/") >= 0 || profileId.indexOf("\\") >= 0 || profileId.indexOf("..") >= 0) {
            throw new IOException("Fabric returned an invalid loader profile identifier.");
        }
        File profileDirectory = new File(versionsRoot, profileId);
        if (!profileDirectory.isDirectory() && !profileDirectory.mkdirs()) {
            throw new IOException("Could not create Fabric profile directory: " + profileDirectory.getAbsolutePath());
        }
        File profileFile = new File(profileDirectory, profileId + ".json");
        writeBytes(profileFile, profileText.getBytes("UTF-8"));
        if (progress != null) progress.update("Installed Fabric Loader profile " + profileId + " into this 9xCraft instance.");
        return profile;
    }

    private static int countModernModArchives(File modsDirectory) {
        if (modsDirectory == null || !modsDirectory.isDirectory()) return 0;
        File[] files = modsDirectory.listFiles();
        if (files == null) return 0;
        int count = 0;
        for (int i = 0; i < files.length; i++) {
            if (!files[i].isFile()) continue;
            String name = files[i].getName().toLowerCase(java.util.Locale.ENGLISH);
            if (name.endsWith(".jar") || name.endsWith(".zip")) count++;
        }
        return count;
    }

    private static Map downloadVersionMetadata(String versionId, File versionsRoot, ProgressListener progress) throws Exception {
        File versionFolder = new File(versionsRoot, versionId);
        if (!versionFolder.isDirectory() && !versionFolder.mkdirs()) {
            throw new IOException("Could not create version metadata directory: " + versionFolder.getAbsolutePath());
        }
        File versionJsonFile = new File(versionFolder, versionId + ".json");
        if (versionJsonFile.isFile()) {
            Map cached = MiniJson.asMap(MiniJson.parse(readText(versionJsonFile)));
            if (cached.size() > 0) return cached;
        }
        if (progress != null) progress.update("Retrieving Mojang version manifest for " + versionId + "...");
        String manifestText = downloadText("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json");
        Map manifest = MiniJson.asMap(MiniJson.parse(manifestText));
        java.util.List versions = MiniJson.asList(manifest.get("versions"));
        Map selected = null;
        for (int i = 0; i < versions.size(); i++) {
            Map item = MiniJson.asMap(versions.get(i));
            String id = MiniJson.string(item.get("id"));
            if (versionId.equals(id)) {
                selected = item;
                break;
            }
        }
        if (selected == null) {
            for (int i = 0; i < versions.size(); i++) {
                Map item = MiniJson.asMap(versions.get(i));
                String id = MiniJson.string(item.get("id"));
                if (id != null && id.startsWith(versionId + "-")) {
                    selected = item;
                    versionId = id;
                    versionFolder = new File(versionsRoot, versionId);
                    if (!versionFolder.isDirectory()) versionFolder.mkdirs();
                    versionJsonFile = new File(versionFolder, versionId + ".json");
                    break;
                }
            }
        }
        if (selected == null) {
            throw new IOException("Minecraft version '" + versionId + "' was not found in Mojang's version manifest.");
        }
        String metadataUrl = MiniJson.string(selected.get("url"));
        if (metadataUrl == null) throw new IOException("The version manifest did not provide a metadata URL for " + versionId + ".");
        if (progress != null) progress.update("Downloading metadata for Minecraft " + versionId + "...");
        String metadataText = downloadText(metadataUrl);
        writeBytes(versionJsonFile, metadataText.getBytes("UTF-8"));
        return MiniJson.asMap(MiniJson.parse(metadataText));
    }

    private static Map mergeInheritedMetadata(Map parent, Map child) {
        Map merged = new java.util.LinkedHashMap();
        if (parent != null) merged.putAll(parent);
        if (child != null) merged.putAll(child);

        java.util.List parentLibraries = MiniJson.asList(parent == null ? null : parent.get("libraries"));
        java.util.List childLibraries = MiniJson.asList(child == null ? null : child.get("libraries"));
        java.util.List mergedLibraries = new java.util.ArrayList();
        Map libraryPositions = new java.util.HashMap();
        for (int i = 0; i < childLibraries.size(); i++) {
            Object library = childLibraries.get(i);
            String name = MiniJson.string(MiniJson.asMap(library).get("name"));
            if (name != null && libraryPositions.containsKey(name)) {
                int position = ((Integer)libraryPositions.get(name)).intValue();
                mergedLibraries.set(position, library);
            } else {
                if (name != null) libraryPositions.put(name, Integer.valueOf(mergedLibraries.size()));
                mergedLibraries.add(library);
            }
        }
        for (int i = 0; i < parentLibraries.size(); i++) {
            Object library = parentLibraries.get(i);
            String name = MiniJson.string(MiniJson.asMap(library).get("name"));
            if (name != null && libraryPositions.containsKey(name)) continue;
            if (name != null) libraryPositions.put(name, Integer.valueOf(mergedLibraries.size()));
            mergedLibraries.add(library);
        }
        if (parentLibraries.size() > 0 || childLibraries.size() > 0) merged.put("libraries", mergedLibraries);

        Map parentArguments = MiniJson.asMap(parent == null ? null : parent.get("arguments"));
        Map childArguments = MiniJson.asMap(child == null ? null : child.get("arguments"));
        if (parentArguments.size() > 0 || childArguments.size() > 0) {
            Map combinedArguments = new java.util.LinkedHashMap();
            combinedArguments.putAll(parentArguments);
            combinedArguments.putAll(childArguments);
            java.util.List inheritedJvm = MiniJson.asList(parentArguments.get("jvm"));
            java.util.List loaderJvm = MiniJson.asList(childArguments.get("jvm"));
            if (inheritedJvm.size() > 0 || loaderJvm.size() > 0) {
                java.util.List combinedJvm = new java.util.ArrayList(loaderJvm);
                combinedJvm.addAll(inheritedJvm);
                combinedArguments.put("jvm", combinedJvm);
            }
            java.util.List inheritedGame = MiniJson.asList(parentArguments.get("game"));
            java.util.List loaderGame = MiniJson.asList(childArguments.get("game"));
            if (inheritedGame.size() > 0 || loaderGame.size() > 0) {
                java.util.List combinedGame = new java.util.ArrayList(inheritedGame);
                combinedGame.addAll(loaderGame);
                combinedArguments.put("game", combinedGame);
            }
            merged.put("arguments", combinedArguments);
        }
        if (child == null || child.get("minecraftArguments") == null) {
            if (parent != null && parent.get("minecraftArguments") != null) merged.put("minecraftArguments", parent.get("minecraftArguments"));
        }
        if (child == null || child.get("logging") == null) {
            if (parent != null && parent.get("logging") != null) merged.put("logging", parent.get("logging"));
        }
        if (child == null || child.get("assetIndex") == null) {
            if (parent != null && parent.get("assetIndex") != null) merged.put("assetIndex", parent.get("assetIndex"));
        }
        if (child == null || child.get("assets") == null) {
            if (parent != null && parent.get("assets") != null) merged.put("assets", parent.get("assets"));
        }
        if (child == null || child.get("downloads") == null) {
            if (parent != null && parent.get("downloads") != null) merged.put("downloads", parent.get("downloads"));
        }
        if (child == null || child.get("javaVersion") == null) {
            if (parent != null && parent.get("javaVersion") != null) merged.put("javaVersion", parent.get("javaVersion"));
        }
        return merged;
    }

    public static java.util.List<String> buildGameCommand(PreparedGame prepared, String javaExecutable, String minMemory, String maxMemory, String username, String width, String height, MicrosoftAuth.Account account, String clientId, String customJvmArguments, boolean fullscreen, boolean softwareRendering, boolean disableDirectDraw) throws IOException {
        java.util.List<String> command = new java.util.ArrayList<String>();
        command.add(javaExecutable);
        command.add("-Xms" + minMemory + "M");
        command.add("-Xmx" + maxMemory + "M");

        String playerName = username;
        String uuid = offlineUuid(username);
        String accessToken = "0";
        String userType = "legacy";
        String xuid = "";
        String session = "-";
        if (account != null) {
            playerName = account.name;
            uuid = account.uuid;
            accessToken = account.minecraftAccessToken;
            userType = "msa";
            xuid = account.xuid == null ? "" : account.xuid;
            session = "token:" + accessToken + ":" + uuid;
        }

        Map values = new java.util.HashMap();
        values.put("auth_player_name", playerName);
        values.put("version_name", prepared.versionId);
        values.put("game_directory", prepared.gameDirectory.getAbsolutePath());
        values.put("assets_root", prepared.assetsDirectory.getAbsolutePath());
        values.put("assets_index_name", prepared.assetIndexName == null ? "legacy" : prepared.assetIndexName);
        values.put("auth_uuid", uuid.replace("-", ""));
        values.put("auth_access_token", accessToken);
        values.put("user_type", userType);
        values.put("version_type", prepared.versionType);
        values.put("auth_session", session);
        values.put("auth_xuid", xuid);
        values.put("user_properties", "{}");
        values.put("clientid", clientId == null ? "" : clientId);
        values.put("auth_client_id", clientId == null ? "" : clientId);
        values.put("natives_directory", prepared.nativesDirectory.getAbsolutePath());
        values.put("classpath", prepared.classPath);
        values.put("library_directory", new File(prepared.gameDirectory, "libraries").getAbsolutePath());
        values.put("launcher_name", "9xCraft");
        values.put("launcher_version", "VER_113R120126");
        values.put("resolution_width", width);
        values.put("resolution_height", height);
        values.put("quickPlayPath", "");
        values.put("path", prepared.loggingConfigFile == null ? "" : prepared.loggingConfigFile.getAbsolutePath());

        boolean hasClassPath = false;
        boolean hasNativePath = false;
        boolean hasLwjglNativePath = false;
        String nativePath = prepared.nativeLibraryPath == null ? prepared.nativesDirectory.getAbsolutePath() : prepared.nativeLibraryPath;
        String lwjglNativePath = prepared.modernNativeDirectory == null ? prepared.nativesDirectory.getAbsolutePath() : prepared.modernNativeDirectory.getAbsolutePath();
        for (int i = 0; i < prepared.jvmArguments.size(); i++) {
            String arg = substitute(prepared.jvmArguments.get(i), values);
            if (arg == null || arg.length() == 0) continue;
            if (arg.equals("-cp") || arg.equals("-classpath") || arg.equals("--class-path")) hasClassPath = true;
            if (arg.startsWith("-Djava.library.path=")) {
                hasNativePath = true;
                arg = "-Djava.library.path=" + nativePath;
            } else if (arg.startsWith("-Dorg.lwjgl.librarypath=")) {
                hasLwjglNativePath = true;
                arg = "-Dorg.lwjgl.librarypath=" + lwjglNativePath;
            }
            if (arg.startsWith("-Xms") || arg.startsWith("-Xmx")) continue;
            command.add(arg);
        }
        if (!hasNativePath) command.add("-Djava.library.path=" + nativePath);
        if (prepared.lwjglMajor == 2 && !hasLwjglNativePath) command.add("-Dorg.lwjgl.librarypath=" + lwjglNativePath);
        if (!hasClassPath) {
            command.add("-cp");
            command.add(prepared.classPath);
        }

        if (customJvmArguments != null && customJvmArguments.trim().length() > 0) {
            String[] customParts = customJvmArguments.trim().split("\\s+");
            for (int i = 0; i < customParts.length; i++) {
                String lower = customParts[i].toLowerCase();
                if (lower.startsWith("-dhttp.proxy") || lower.startsWith("-dhttp.nonproxyhosts")) continue;
                if (customParts[i].equals("-cp") || customParts[i].equals("-classpath") || customParts[i].equals("--class-path")) continue;
                command.add(customParts[i]);
            }
        }

        if (softwareRendering && !containsArgumentPrefix(command, "-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL=")) {
            command.add("-Dorg.lwjgl.opengl.Display.allowSoftwareOpenGL=true");
        }
        if (disableDirectDraw && !containsArgumentPrefix(command, "-Dsun.java2d.noddraw=")) {
            command.add("-Dsun.java2d.noddraw=true");
        }

        if (prepared.loggingArgument != null && prepared.loggingArgument.length() > 0) {
            String loggingArg = substitute(prepared.loggingArgument, values);
            if (loggingArg != null && loggingArg.length() > 0) command.add(loggingArg);
        }

        command.add(prepared.mainClass);
        boolean hasWidth = false;
        boolean hasHeight = false;
        for (int i = 0; i < prepared.gameArguments.size(); i++) {
            String arg = substitute(prepared.gameArguments.get(i), values);
            if (arg != null) {
                if ("--width".equals(arg) || "--width".equals(arg.trim())) hasWidth = true;
                if ("--height".equals(arg) || "--height".equals(arg.trim())) hasHeight = true;
                command.add(arg);
            }
        }
        if (!hasWidth) {
            command.add("--width");
            command.add(width);
        }
        if (!hasHeight) {
            command.add("--height");
            command.add(height);
        }
        if (fullscreen && !containsGameArgument(command, "--fullscreen", prepared.mainClass)) {
            command.add("--fullscreen");
        }
        return command;
    }

    private static boolean containsArgumentPrefix(java.util.List<String> arguments, String prefix) {
        for (int i = 0; i < arguments.size(); i++) {
            if (arguments.get(i).startsWith(prefix)) return true;
        }
        return false;
    }

    private static boolean containsGameArgument(java.util.List<String> arguments, String value, String mainClass) {
        boolean afterMainClass = false;
        for (int i = 0; i < arguments.size(); i++) {
            String argument = arguments.get(i);
            if (mainClass != null && mainClass.equals(argument)) {
                afterMainClass = true;
                continue;
            }
            if (afterMainClass && value.equals(argument)) return true;
        }
        return false;
    }

    public static int requiredJavaMajor(PreparedGame prepared) {
        Map javaVersion = MiniJson.asMap(prepared.versionJson.get("javaVersion"));
        return (int)MiniJson.longValue(javaVersion.get("majorVersion"), 0L);
    }

    public static int detectJavaMajor(String javaExecutable) {
        try {
            String executable = javaExecutable;
            String lower = executable.toLowerCase(java.util.Locale.ENGLISH);
            if (lower.endsWith("javaw.exe")) {
                File sibling = new File(new File(executable).getParentFile(), "java.exe");
                if (sibling.isFile()) executable = sibling.getAbsolutePath();
            }
            ProcessBuilder builder = new ProcessBuilder(new String[] { executable, "-version" });
            builder.redirectErrorStream(true);
            Process process = builder.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            StringBuffer versionText = new StringBuffer();
            while ((line = reader.readLine()) != null) versionText.append(line).append(' ');
            reader.close();
            process.waitFor();
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?:version \"|openjdk )(?:(?:1\\.)?)([0-9]+)").matcher(versionText.toString().toLowerCase(java.util.Locale.ENGLISH));
            if (matcher.find()) return Integer.parseInt(matcher.group(1));
        } catch (Exception ignored) {}
        return 0;
    }

    public static boolean requiresMicrosoftAuthentication(java.util.List<String> args) {
        for (int i = 0; i < args.size(); i++) {
            String value = args.get(i);
            if (value.indexOf("${auth_access_token}") >= 0 ||
                value.indexOf("${auth_session}") >= 0 ||
                value.equals("--accessToken") || value.equals("--access-token")) return true;
        }
        return false;
    }

    private static String guessVersionId(String label) {
        String base = stripJar(label);
        String lower = base.toLowerCase(java.util.Locale.ENGLISH);
        if (lower.startsWith("release ")) base = base.substring(8).trim();
        else if (lower.startsWith("release_")) base = base.substring(8).trim();
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("([0-9]+\\.[0-9]+(?:\\.[0-9]+)?(?:-[A-Za-z0-9._-]+)?)").matcher(base);
        if (matcher.find()) return matcher.group(1);
        return base.length() == 0 ? null : base;
    }

    private static String detectMainClass(File jarFile) throws IOException {
        java.util.jar.JarFile jar = new java.util.jar.JarFile(jarFile);
        try {
            if (jar.getEntry("net/minecraft/client/main/Main.class") != null) return "net.minecraft.client.main.Main";
            if (jar.getEntry("net/minecraft/client/Main.class") != null) return "net.minecraft.client.Main";
        } finally {
            jar.close();
        }
        return null;
    }

    private static String stripJar(String name) {
        if (name != null && name.toLowerCase(java.util.Locale.ENGLISH).endsWith(".jar")) return name.substring(0, name.length() - 4);
        return name == null ? "" : name;
    }

    private static String safeName(String value) {
        if (value == null) return "default";
        return value.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private static File[] listModernJars(File directory) {
        if (directory == null || !directory.isDirectory()) return new File[0];
        File[] files = directory.listFiles();
        if (files == null) return new File[0];
        java.util.List<File> result = new java.util.ArrayList<File>();
        for (int i = 0; i < files.length; i++) {
            if (files[i].isFile() && files[i].getName().toLowerCase(java.util.Locale.ENGLISH).endsWith(".jar")) result.add(files[i]);
        }
        java.util.Collections.sort(result, new java.util.Comparator<File>() {
            public int compare(File first, File second) {
                return first.getName().compareToIgnoreCase(second.getName());
            }
        });
        return result.toArray(new File[result.size()]);
    }

    private static int detectMetadataLwjglMajor(java.util.List libraries) {
        int detected = 0;
        for (int i = 0; i < libraries.size(); i++) {
            Map library = MiniJson.asMap(libraries.get(i));
            String name = MiniJson.string(library.get("name"));
            if (name == null) continue;
            int major = 0;
            if (name.startsWith("org.lwjgl.lwjgl:")) major = 2;
            else if (name.startsWith("org.lwjgl:")) major = 3;
            if (major != 0) {
                if (detected != 0 && detected != major) return 0;
                detected = major;
            }
        }
        return detected;
    }

    private static boolean isLwjglLibrary(String name, int major) {
        if (name == null || major == 0) return false;
        if (major == 2) return name.startsWith("org.lwjgl.lwjgl:");
        if (major == 3) return name.startsWith("org.lwjgl:");
        return false;
    }

    private static boolean isJInputCoreLibrary(String name) {
        return name != null && name.startsWith("net.java.jinput:jinput:");
    }

    private static boolean isJInputPlatformLibrary(String name) {
        return name != null && name.startsWith("net.java.jinput:jinput-platform:");
    }

    private static boolean detectModernJInputJar(File[] jars) {
        for (int i = 0; i < jars.length; i++) {
            java.util.jar.JarFile jar = null;
            try {
                jar = new java.util.jar.JarFile(jars[i]);
                if (jar.getEntry("net/java/games/input/ControllerEnvironment.class") != null ||
                    jar.getEntry("net/java/games/input/Controller.class") != null) return true;
            } catch (IOException ignored) {
            } finally {
                if (jar != null) try { jar.close(); } catch (IOException ignored) {}
            }
        }
        return false;
    }

    private static boolean hasJInputNatives(File directory, String osName, String osArch) {
        if (directory == null || !directory.isDirectory()) return false;
        String arch = osArch == null ? "" : osArch.toLowerCase(java.util.Locale.ENGLISH);
        boolean is64 = arch.indexOf("64") >= 0 || arch.indexOf("aarch64") >= 0 || arch.indexOf("arm64") >= 0;
        String[] names;
        if ("windows".equals(osName)) {
            if (is64) names = new String[] { "jinput-raw_64.dll", "jinput-dx8_64.dll" };
            else names = new String[] { "jinput-raw.dll", "jinput-dx8.dll" };
        } else if ("mac".equals(osName) || "osx".equals(osName)) {
            names = new String[] { "libjinput-osx.jnilib", "libjinput-osx.dylib" };
        } else {
            if (is64) names = new String[] { "libjinput-linux64.so", "libjinput-linux.so" };
            else names = new String[] { "libjinput-linux.so", "libjinput-linux64.so" };
        }
        for (int i = 0; i < names.length; i++) {
            if (new File(directory, names[i]).isFile()) return true;
        }
        return false;
    }

    private static int detectModernLwjglMajor(File[] jars) {
        boolean foundTwo = false;
        boolean foundThree = false;
        for (int i = 0; i < jars.length; i++) {
            java.util.jar.JarFile jar = null;
            try {
                jar = new java.util.jar.JarFile(jars[i]);
                if (jar.getEntry("org/lwjgl/opengl/Display.class") != null) foundTwo = true;
                if (jar.getEntry("org/lwjgl/system/Library.class") != null || jar.getEntry("org/lwjgl/system/MemoryUtil.class") != null) foundThree = true;
            } catch (IOException ignored) {
            } finally {
                if (jar != null) try { jar.close(); } catch (IOException ignored) {}
            }
        }
        if (foundTwo == foundThree) return 0;
        return foundTwo ? 2 : 3;
    }

    private static File selectModernNativeDirectory(File nativeRoot, String osName, String osArch) {
        if (nativeRoot == null || !nativeRoot.isDirectory()) return null;
        String[] names;
        if ("windows".equals(osName)) names = new String[] { "windows", "win", "win32", "win64" };
        else if ("mac".equals(osName) || "osx".equals(osName)) names = new String[] { "macosx", "osx", "mac" };
        else names = new String[] { "linux", "unix" };

        File platformDirectory = null;
        for (int i = 0; i < names.length; i++) {
            File candidate = new File(nativeRoot, names[i]);
            if (candidate.isDirectory()) {
                platformDirectory = candidate;
                break;
            }
        }
        if (platformDirectory == null) {
            File[] nativeChildren = nativeRoot.listFiles();
            if (nativeChildren != null) {
                for (int i = 0; i < nativeChildren.length; i++) {
                    if (!nativeChildren[i].isDirectory()) continue;
                    for (int j = 0; j < names.length; j++) {
                        if (nativeChildren[i].getName().equalsIgnoreCase(names[j])) {
                            platformDirectory = nativeChildren[i];
                            break;
                        }
                    }
                    if (platformDirectory != null) break;
                }
            }
        }
        if (platformDirectory == null) {
            if (containsNativeFile(nativeRoot)) platformDirectory = nativeRoot;
            else return null;
        }

        String arch = osArch == null ? "" : osArch.toLowerCase(java.util.Locale.ENGLISH);
        String[] archNames;
        if (arch.indexOf("64") >= 0 || arch.indexOf("aarch64") >= 0 || arch.indexOf("arm64") >= 0) {
            archNames = new String[] { "64", "x86_64", "amd64", "x64" };
        } else {
            archNames = new String[] { "32", "x86", "i386", "i686" };
        }
        for (int i = 0; i < archNames.length; i++) {
            File candidate = new File(platformDirectory, archNames[i]);
            if (candidate.isDirectory() && containsNativeFile(candidate)) return candidate;
        }
        return containsNativeFile(platformDirectory) ? platformDirectory : null;
    }

    private static boolean containsNativeFile(File directory) {
        if (directory == null || !directory.isDirectory()) return false;
        File[] files = directory.listFiles();
        if (files == null) return false;
        for (int i = 0; i < files.length; i++) {
            if (!files[i].isFile()) continue;
            String name = files[i].getName().toLowerCase(java.util.Locale.ENGLISH);
            if (name.endsWith(".dll") || name.endsWith(".so") || name.endsWith(".dylib") || name.endsWith(".jnilib")) return true;
        }
        return false;
    }

    private static String platformName(String os) {
        if ("windows".equals(os)) return "windows";
        if ("mac".equals(os) || "osx".equals(os)) return "osx";
        return "linux";
    }

    private static String nativeArch(String arch) {
        if (arch == null) return "64";
        String value = arch.toLowerCase(java.util.Locale.ENGLISH);
        if (value.indexOf("64") >= 0 || value.indexOf("aarch64") >= 0 || value.indexOf("arm64") >= 0) return "64";
        return "32";
    }

    private static boolean libraryAllowed(Map library, String os, String arch) {
        Object rulesObject = library.get("rules");
        if (!(rulesObject instanceof java.util.List)) return true;
        return rulesAllow(rulesObject, os, arch);
    }

    private static boolean rulesAllow(Object rulesObject, String os, String arch) {
        java.util.List rules = MiniJson.asList(rulesObject);
        if (rules.size() == 0) return true;
        boolean allowed = false;
        for (int i = 0; i < rules.size(); i++) {
            Map rule = MiniJson.asMap(rules.get(i));
            if (ruleMatches(rule, os, arch)) {
                String action = MiniJson.string(rule.get("action"));
                allowed = "allow".equals(action);
            }
        }
        return allowed;
    }

    private static boolean ruleMatches(Map rule, String os, String arch) {
        Map osRule = MiniJson.asMap(rule.get("os"));
        if (osRule.size() > 0) {
            String expected = MiniJson.string(osRule.get("name"));
            if (expected != null && !expected.equals(platformName(os))) return false;
            String expectedArch = MiniJson.string(osRule.get("arch"));
            if (expectedArch != null && expectedArch.length() > 0) {
                String archValue = arch == null ? "" : arch.toLowerCase(java.util.Locale.ENGLISH);
                boolean isX86_64 = archValue.equals("amd64") || archValue.equals("x86_64") || archValue.equals("x64");
                boolean isX86 = archValue.equals("x86") || archValue.equals("i386") || archValue.equals("i486") || archValue.equals("i586") || archValue.equals("i686");
                if (expectedArch.equals("x86") && !isX86) return false;
                if (expectedArch.equals("x86_64") && !isX86_64) return false;
            }
            String versionRegex = MiniJson.string(osRule.get("version"));
            if (versionRegex != null) {
                try {
                    if (!java.util.regex.Pattern.compile(versionRegex).matcher(System.getProperty("os.version", "")).find()) return false;
                } catch (Exception ignored) {}
            }
        }
        Map features = MiniJson.asMap(rule.get("features"));
        if (features.size() > 0) {
            for (Object keyObject : features.keySet()) {
                String key = String.valueOf(keyObject);
                Object expectedValue = features.get(keyObject);
                boolean expected = Boolean.TRUE.equals(expectedValue);
                if (featureEnabled(key) != expected) return false;
            }
        }
        return true;
    }

    private static boolean featureEnabled(String feature) {
        if ("has_custom_resolution".equals(feature)) return true;
        return false;
    }

    private static java.util.List<String> readArgumentList(Object source, String os, String arch) {
        java.util.List<String> result = new java.util.ArrayList<String>();
        java.util.List values = MiniJson.asList(source);
        for (int i = 0; i < values.size(); i++) {
            Object item = values.get(i);
            if (item instanceof String) {
                result.add((String)item);
            } else if (item instanceof Map) {
                Map conditional = MiniJson.asMap(item);
                if (!rulesAllow(conditional.get("rules"), os, arch)) continue;
                Object value = conditional.get("value");
                if (value instanceof String) result.add((String)value);
                else {
                    java.util.List nested = MiniJson.asList(value);
                    for (int j = 0; j < nested.size(); j++) {
                        if (nested.get(j) instanceof String) result.add((String)nested.get(j));
                    }
                }
            }
        }
        return result;
    }

    private static File resolveLibraryFile(File librariesDirectory, Map library, Map artifact, String name) throws IOException {
        String path = MiniJson.string(artifact.get("path"));
        if (path == null) {
            if (name == null) throw new IOException("A Minecraft library entry had no artifact path or Maven name.");
            String[] parts = name.split(":");
            if (parts.length < 3) throw new IOException("Invalid Minecraft library coordinate: " + name);
            String groupPath = parts[0].replace('.', '/');
            String artifactName = parts[1];
            String version = parts[2];
            String classifier = parts.length > 3 ? "-" + parts[3] : "";
            path = groupPath + "/" + artifactName + "/" + version + "/" + artifactName + "-" + version + classifier + ".jar";
        }
        File file = new File(librariesDirectory, path.replace('/', File.separatorChar)).getCanonicalFile();
        String root = librariesDirectory.getCanonicalPath() + File.separator;
        if (!file.getPath().startsWith(root)) throw new IOException("Unsafe library path in version metadata: " + path);
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory()) parent.mkdirs();
        return file;
    }

    private static String mavenUrl(Map library, String name, File file) {
        String base = MiniJson.string(library.get("url"));
        if (base == null) base = "https://libraries.minecraft.net/";
        if (!base.endsWith("/")) base += "/";
        String path = MiniJson.string(MiniJson.asMap(MiniJson.asMap(library.get("downloads")).get("artifact")).get("path"));
        if (path == null) {
            String canonical = file.getPath().replace(File.separatorChar, '/');
            int index = canonical.lastIndexOf("/libraries/");
            path = index >= 0 ? canonical.substring(index + 11) : file.getName();
        }
        return base + path;
    }

    private static void ensureDownloaded(String url, File file, String expectedSha1, long expectedSize) throws IOException {
        if (file.isFile()) {
            boolean sizeGood = expectedSize < 0 || file.length() == expectedSize;
            boolean hashGood = expectedSha1 == null || expectedSha1.length() == 0 || expectedSha1.equalsIgnoreCase(sha1(file));
            if (sizeGood && hashGood) return;
            file.delete();
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) throw new IOException("Could not create download directory: " + parent.getAbsolutePath());
        File temporary = new File(file.getPath() + ".part");
        temporary.delete();
        java.net.HttpURLConnection connection = null;
        InputStream input = null;
        OutputStream output = null;
        try {
            connection = (java.net.HttpURLConnection)new URL(url).openConnection();
            connection.setConnectTimeout(20000);
            connection.setReadTimeout(60000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("User-Agent", "9xCraft Launcher/111");
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) throw new IOException("HTTP " + status + " while downloading " + url);
            input = new BufferedInputStream(connection.getInputStream());
            output = new BufferedOutputStream(new FileOutputStream(temporary));
            byte[] buffer = new byte[16384];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            output.flush();
        } finally {
            if (input != null) try { input.close(); } catch (IOException ignored) {}
            if (output != null) try { output.close(); } catch (IOException ignored) {}
            if (connection != null) connection.disconnect();
        }
        if (expectedSize >= 0 && temporary.length() != expectedSize) {
            temporary.delete();
            throw new IOException("Downloaded file has an unexpected size: " + url);
        }
        if (expectedSha1 != null && expectedSha1.length() > 0 && !expectedSha1.equalsIgnoreCase(sha1(temporary))) {
            temporary.delete();
            throw new IOException("SHA-1 verification failed for downloaded file: " + url);
        }
        if (file.exists() && !file.delete()) {
            temporary.delete();
            throw new IOException("Could not replace cached file: " + file.getAbsolutePath());
        }
        if (!temporary.renameTo(file)) {
            copyFile(temporary, file);
            temporary.delete();
        }
    }

    private static void copyFile(File source, File target) throws IOException {
        InputStream in = new FileInputStream(source);
        OutputStream out = new FileOutputStream(target);
        try {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
        } finally {
            in.close();
            out.close();
        }
    }

    private static String sha1(File file) throws IOException {
        java.security.MessageDigest digest;
        try { digest = java.security.MessageDigest.getInstance("SHA-1"); }
        catch (Exception e) { throw new IOException("SHA-1 is unavailable: " + e.getMessage()); }
        InputStream input = new BufferedInputStream(new FileInputStream(file));
        try {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        } finally { input.close(); }
        byte[] hash = digest.digest();
        StringBuffer result = new StringBuffer();
        for (int i = 0; i < hash.length; i++) result.append(String.format(java.util.Locale.ENGLISH, "%02x", new Object[] { new Integer(hash[i] & 255) }));
        return result.toString();
    }

    private static void extractNatives(File archive, File destination, java.util.List exclude) throws IOException {
        java.util.zip.ZipInputStream input = new java.util.zip.ZipInputStream(new BufferedInputStream(new FileInputStream(archive)));
        try {
            java.util.zip.ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                String name = entry.getName();
                if (entry.isDirectory() || name.startsWith("META-INF/") || name.startsWith("META-INF\\")) continue;
                boolean excluded = false;
                for (int i = 0; i < exclude.size(); i++) {
                    String prefix = String.valueOf(exclude.get(i));
                    if (name.startsWith(prefix)) { excluded = true; break; }
                }
                if (excluded) continue;
                File outputFile = new File(destination, name.replace('/', File.separatorChar)).getCanonicalFile();
                String root = destination.getCanonicalPath() + File.separator;
                if (!outputFile.getPath().startsWith(root)) continue;
                File parent = outputFile.getParentFile();
                if (parent != null && !parent.isDirectory()) parent.mkdirs();
                OutputStream output = new BufferedOutputStream(new FileOutputStream(outputFile));
                try {
                    byte[] buffer = new byte[8192];
                    int count;
                    while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                } finally { output.close(); }
            }
        } finally { input.close(); }
    }

    private static void createVirtualAssets(Map index, File assetsDirectory, File gameDirectory) throws IOException {
        Map objects = MiniJson.asMap(index.get("objects"));
        File virtualDirectory = new File(assetsDirectory, "virtual/legacy");
        if (Boolean.TRUE.equals(index.get("map_to_resources"))) virtualDirectory = new File(gameDirectory, "resources");
        for (Object keyObject : objects.keySet()) {
            String name = String.valueOf(keyObject);
            Map object = MiniJson.asMap(objects.get(keyObject));
            String hash = MiniJson.string(object.get("hash"));
            if (hash == null || hash.length() < 2) continue;
            File source = new File(new File(new File(assetsDirectory, "objects"), hash.substring(0, 2)), hash);
            File target = new File(virtualDirectory, name.replace('/', File.separatorChar));
            if (!source.isFile() || target.isFile()) continue;
            File parent = target.getParentFile();
            if (parent != null && !parent.isDirectory()) parent.mkdirs();
            copyFile(source, target);
        }
    }

    private static java.util.List<String> splitArguments(String text) {
        java.util.List<String> result = new java.util.ArrayList<String>();
        StringBuffer current = new StringBuffer();
        boolean quoted = false;
        char quote = 0;
        boolean escaped = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) { current.append(c); escaped = false; continue; }
            if (c == '\\') { escaped = true; continue; }
            if (quoted) {
                if (c == quote) quoted = false;
                else current.append(c);
            } else if (c == '\'' || c == '"') {
                quoted = true; quote = c;
            } else if (Character.isWhitespace(c)) {
                if (current.length() > 0) { result.add(current.toString()); current.setLength(0); }
            } else current.append(c);
        }
        if (escaped) current.append('\\');
        if (current.length() > 0) result.add(current.toString());
        return result;
    }

    private static String substitute(String value, Map values) {
        if (value == null) return null;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\\$\\{([^}]+)\\}").matcher(value);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            Object replacement = values.get(matcher.group(1));
            String text = replacement == null ? "" : String.valueOf(replacement);
            matcher.appendReplacement(result, java.util.regex.Matcher.quoteReplacement(text));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private static String offlineUuid(String username) {
        try {
            java.util.UUID uuid = java.util.UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes("UTF-8"));
            return uuid.toString();
        } catch (Exception e) { return "00000000-0000-0000-0000-000000000000"; }
    }

    private static String downloadText(String address) throws IOException {
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)new URL(address).openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(60000);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", "9xCraft Launcher/111");
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) {
            connection.disconnect();
            throw new IOException("HTTP " + status + " while retrieving " + address);
        }
        InputStream input = new BufferedInputStream(connection.getInputStream());
        try { return readText(input); }
        finally { input.close(); connection.disconnect(); }
    }

    private static String readText(File file) throws IOException {
        InputStream input = new BufferedInputStream(new FileInputStream(file));
        try { return readText(input); }
        finally { input.close(); }
    }

    private static String readText(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int count;
        while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
        return new String(output.toByteArray(), "UTF-8");
    }

    private static void writeBytes(File file, byte[] data) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory()) parent.mkdirs();
        OutputStream output = new FileOutputStream(file);
        try { output.write(data); }
        finally { output.close(); }
    }

    private static String join(java.util.List values, String separator) {
        StringBuffer result = new StringBuffer();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) result.append(separator);
            result.append(String.valueOf(values.get(i)));
        }
        return result.toString();
    }
}

class MicrosoftAuth {

    public static class Account {
        public String name;
        public String uuid;
        public String xuid;
        public String minecraftAccessToken;
        public String refreshToken;
    }

    public static File getAccountFile() {
        File accountDirectory = new File(new File(System.getProperty("user.home"), ".9xcraft"), "accounts");
        if (!accountDirectory.isDirectory()) accountDirectory.mkdirs();
        return new File(accountDirectory, "microsoft-account.properties");
    }

    public static final String MICROSOFT_CLIENT_ID = "14641d3f-afd8-4cde-8b22-88fb7bbfc999";

    public static String readClientId(File launcherDirectory) {
        return MICROSOFT_CLIENT_ID;
    }

    public static boolean hasSavedAccount(File accountFile) {
        if (accountFile == null || !accountFile.isFile()) return false;
        java.util.Properties saved = loadProperties(accountFile);
        String refreshToken = saved.getProperty("refresh_token", "");
        return refreshToken != null && refreshToken.trim().length() > 0;
    }

    public static String getSavedProfileName(File accountFile) {
        if (accountFile == null || !accountFile.isFile()) return "";
        java.util.Properties saved = loadProperties(accountFile);
        return saved.getProperty("profile_name", "");
    }

    public static long getSavedAuthTimestamp(File accountFile) {
        if (accountFile == null || !accountFile.isFile()) return 0L;
        java.util.Properties saved = loadProperties(accountFile);
        try { return Long.parseLong(saved.getProperty("last_auth_success", "0")); }
        catch (Exception ignored) { return 0L; }
    }

    public static void removeSavedAccount(File accountFile) throws IOException {
        if (accountFile == null) throw new IOException("The Microsoft account file could not be located.");
        if (accountFile.exists() && !accountFile.delete()) {
            throw new IOException("Could not remove the saved Microsoft account file: " + accountFile.getAbsolutePath());
        }
    }

    public static Account authenticate(final JFrame parent, final String clientId, final File accountFile) throws Exception {
        if (clientId == null || clientId.trim().length() == 0 || clientId.indexOf("REPLACE") >= 0) {
            throw new IOException("9xCraft's Microsoft Application (client) ID is not configured correctly in the source. Minecraft Services approval is a separate step.");
        }

        final javax.swing.JDialog dialog = new javax.swing.JDialog(parent, "Microsoft Account Sign-In", true);
        dialog.setResizable(false);
        dialog.setSize(ZoomSupport.scaleDimension(new Dimension(440, 235)));
        dialog.setLayout(new BorderLayout(8, 8));
        JPanel content = new JPanel(new BorderLayout(6, 6));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel heading = new JLabel("Sign in with your Microsoft account");
        heading.setFont(ZoomSupport.scaleFont(heading.getFont().deriveFont(Font.BOLD)));
        final JLabel status = new JLabel("Checking saved account...");
        final JLabel instructions = new JLabel(" ");
        final JLabel verificationUrl = new JLabel(" ");
        final JLabel codeLabel = new JLabel(" ", SwingConstants.CENTER);
        codeLabel.setFont(new Font("Monospaced", Font.BOLD, ZoomSupport.scale(24)));
        JButton copyButton = new JButton("Copy code");
        JButton cancelButton = new JButton("Cancel");
        JPanel codePanel = new JPanel(new GridLayout(3, 1, 2, 2));
        codePanel.add(instructions);
        codePanel.add(verificationUrl);
        codePanel.add(codeLabel);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(copyButton);
        buttons.add(cancelButton);
        content.add(heading, BorderLayout.NORTH);
        content.add(codePanel, BorderLayout.CENTER);
        content.add(status, BorderLayout.SOUTH);
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(buttons, BorderLayout.SOUTH);

        final boolean[] cancelled = new boolean[] { false };
        final Account[] result = new Account[1];
        final String[] error = new String[1];
        final String[] currentCode = new String[1];

        copyButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (currentCode[0] != null) {
                    try {
                        java.awt.datatransfer.StringSelection selection = new java.awt.datatransfer.StringSelection(currentCode[0]);
                        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, selection);
                        status.setText("Verification code copied.");
                    } catch (Exception ex) { status.setText("Could not copy the code; select it manually."); }
                }
            }
        });
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { cancelled[0] = true; dialog.dispose(); }
        });
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent e) { cancelled[0] = true; }
        });

        Thread worker = new Thread(new Runnable() {
            public void run() {
                try {
                    Account account = authenticateWorker(clientId, accountFile, cancelled, new DeviceCodeListener() {
                        public void onDeviceCode(final String userCode, final String uri) {
                            currentCode[0] = userCode;
                            SwingUtilities.invokeLater(new Runnable() {
                                public void run() {
                                    instructions.setText("Open this address in a browser and enter the code:");
                                    verificationUrl.setText(uri);
                                    codeLabel.setText(userCode);
                                    status.setText("Waiting for Microsoft sign-in...");
                                }
                            });
                        }
                        public void onStatus(final String message) {
                            SwingUtilities.invokeLater(new Runnable() {
                                public void run() { status.setText(message); }
                            });
                        }
                    });
                    result[0] = account;
                } catch (Throwable e) {
                    error[0] = e.getMessage() == null ? e.toString() : e.getMessage();
                }
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() { dialog.dispose(); }
                });
            }
        }, "9xCraft Microsoft Authentication");
        worker.setDaemon(true);
        worker.start();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);

        if (cancelled[0]) return null;
        if (result[0] == null) throw new IOException(error[0] == null ? "Microsoft sign-in did not complete." : error[0]);
        return result[0];
    }

    private interface DeviceCodeListener {
        void onDeviceCode(String userCode, String verificationUri);
        void onStatus(String message);
    }

    private static Account authenticateWorker(String clientId, File accountFile, boolean[] cancelled, DeviceCodeListener listener) throws Exception {
        java.util.Properties saved = loadProperties(accountFile);
        String refreshToken = saved.getProperty("refresh_token", "");
        Map oauthToken = null;
        if (refreshToken.length() > 0) {
            listener.onStatus("Refreshing saved Microsoft account...");
            try {
                oauthToken = refreshMicrosoftToken(clientId, refreshToken);
            } catch (Exception e) {
                oauthToken = null;
            }
        }
        if (cancelled[0]) return null;
        if (oauthToken == null) {
            listener.onStatus("Requesting a Microsoft device code...");
            Map device = requestDeviceCode(clientId);
            String deviceCode = getString(device, "device_code");
            String userCode = getString(device, "user_code");
            String verificationUri = getString(device, "verification_uri");
            int expires = (int)getLong(device, "expires_in", 900L);
            int interval = (int)getLong(device, "interval", 5L);
            if (deviceCode == null || userCode == null || verificationUri == null) throw new IOException("Microsoft did not return a complete device authorization code.");
            listener.onDeviceCode(userCode, verificationUri);
            oauthToken = pollDeviceCode(clientId, deviceCode, expires, interval, cancelled, listener);
        }
        if (cancelled[0] || oauthToken == null) return null;
        String newRefresh = getString(oauthToken, "refresh_token");
        if (newRefresh == null || newRefresh.length() == 0) newRefresh = refreshToken;
        if (newRefresh != null && newRefresh.length() > 0) {
            saved.setProperty("refresh_token", newRefresh);
            saved.setProperty("client_id", clientId);
            storeProperties(accountFile, saved);
        }
        String microsoftAccessToken = getString(oauthToken, "access_token");
        if (microsoftAccessToken == null) throw new IOException("Microsoft did not return an access token.");
        listener.onStatus("Authorizing with Xbox Live...");
        Map xbox = xboxAuthenticate(microsoftAccessToken);
        String xboxToken = getString(xbox, "Token");
        Map xui = firstXui(MiniJson.asMap(xbox.get("DisplayClaims")));
        String userHash = MiniJson.string(xui.get("uhs"));
        String xuid = MiniJson.string(xui.get("xid"));
        if (xboxToken == null || userHash == null) throw new IOException("Xbox Live authentication did not return the required user token.");

        listener.onStatus("Authorizing with Xbox security services...");
        Map xsts = xstsAuthorize(xboxToken);
        String xstsToken = getString(xsts, "Token");
        Map xstsXui = firstXui(MiniJson.asMap(xsts.get("DisplayClaims")));
        if (MiniJson.string(xstsXui.get("xid")) != null) xuid = MiniJson.string(xstsXui.get("xid"));
        if (xstsToken == null) throw new IOException("Xbox security authorization did not return an XSTS token.");

        listener.onStatus("Signing in to Minecraft Services...");
        Map minecraftLogin = minecraftAuthenticate(userHash, xstsToken);
        String minecraftToken = getString(minecraftLogin, "access_token");
        if (minecraftToken == null) throw new IOException("Minecraft Services did not return an access token.");

        listener.onStatus("Checking Minecraft ownership...");
        Map entitlements = minecraftGet("https://api.minecraftservices.com/entitlements/mcstore", minecraftToken);
        java.util.List items = MiniJson.asList(entitlements.get("items"));
        if (items.size() == 0) throw new IOException("This Microsoft account does not appear to own Minecraft Java Edition, or Minecraft Services returned no entitlements.");

        listener.onStatus("Retrieving Minecraft profile...");
        Map profile = minecraftGet("https://api.minecraftservices.com/minecraft/profile", minecraftToken);
        String name = getString(profile, "name");
        String uuid = getString(profile, "id");
        if (name == null || uuid == null) throw new IOException("Minecraft Services did not return a Java Edition profile. Check that the account owns Minecraft Java Edition and has created a profile.");

        Account account = new Account();
        account.name = name;
        account.uuid = formatUuid(uuid);
        account.xuid = xuid;
        account.minecraftAccessToken = minecraftToken;
        account.refreshToken = newRefresh;
        saved.setProperty("refresh_token", newRefresh == null ? "" : newRefresh);
        saved.setProperty("client_id", clientId);
        saved.setProperty("profile_name", name);
        saved.setProperty("profile_uuid", account.uuid);
        saved.setProperty("profile_xuid", xuid == null ? "" : xuid);
        saved.setProperty("last_auth_success", String.valueOf(System.currentTimeMillis()));
        storeProperties(accountFile, saved);
        listener.onStatus("Signed in as " + name + ".");
        return account;
    }

    private static Map requestDeviceCode(String clientId) throws IOException {
        Map params = new java.util.LinkedHashMap();
        params.put("client_id", clientId);
        params.put("scope", "XboxLive.signin offline_access");
        return postForm("https://login.microsoftonline.com/consumers/oauth2/v2.0/devicecode", params);
    }

    private static Map refreshMicrosoftToken(String clientId, String refreshToken) throws IOException {
        Map params = new java.util.LinkedHashMap();
        params.put("client_id", clientId);
        params.put("grant_type", "refresh_token");
        params.put("refresh_token", refreshToken);
        params.put("scope", "XboxLive.signin offline_access");
        return postForm("https://login.microsoftonline.com/consumers/oauth2/v2.0/token", params);
    }

    private static Map pollDeviceCode(String clientId, String deviceCode, int expires, int interval, boolean[] cancelled, DeviceCodeListener listener) throws IOException {
        long deadline = System.currentTimeMillis() + ((long)expires * 1000L);
        if (interval < 1) interval = 5;
        while (!cancelled[0] && System.currentTimeMillis() < deadline) {
            try { Thread.sleep(interval * 1000L); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException("Microsoft sign-in was interrupted."); }
            if (cancelled[0]) return null;
            Map params = new java.util.LinkedHashMap();
            params.put("client_id", clientId);
            params.put("grant_type", "urn:ietf:params:oauth:grant-type:device_code");
            params.put("device_code", deviceCode);
            Map response;
            try {
                response = postForm("https://login.microsoftonline.com/consumers/oauth2/v2.0/token", params);
            } catch (HttpStatusException e) {
                String error = e.errorCode;
                if ("authorization_pending".equals(error)) continue;
                if ("slow_down".equals(error)) { interval += 5; continue; }
                if ("authorization_declined".equals(error)) throw new IOException("Microsoft sign-in was declined.");
                if ("expired_token".equals(error)) throw new IOException("The Microsoft verification code expired. Please try signing in again.");
                throw e;
            }
            if (getString(response, "access_token") != null) return response;
        }
        if (cancelled[0]) return null;
        throw new IOException("The Microsoft verification code expired. Please try signing in again.");
    }

    private static Map xboxAuthenticate(String microsoftAccessToken) throws IOException {
        String json = "{\"Properties\":{\"AuthMethod\":\"RPS\",\"SiteName\":\"user.auth.xboxlive.com\",\"RpsTicket\":\"d=" + jsonEscape(microsoftAccessToken) + "\"},\"RelyingParty\":\"http://auth.xboxlive.com\",\"TokenType\":\"JWT\"}";
        return postJson("https://user.auth.xboxlive.com/user/authenticate", json, null);
    }

    private static Map xstsAuthorize(String xboxToken) throws IOException {
        String json = "{\"Properties\":{\"SandboxId\":\"RETAIL\",\"UserTokens\":[\"" + jsonEscape(xboxToken) + "\"]},\"RelyingParty\":\"rp://api.minecraftservices.com/\",\"TokenType\":\"JWT\"}";
        return postJson("https://xsts.auth.xboxlive.com/xsts/authorize", json, null);
    }

    private static Map minecraftAuthenticate(String userHash, String xstsToken) throws IOException {
        String identity = "XBL3.0 x=" + userHash + ";" + xstsToken;
        String json = "{\"identityToken\":\"" + jsonEscape(identity) + "\"}";
        return postJson("https://api.minecraftservices.com/authentication/login_with_xbox", json, null);
    }

    private static Map minecraftGet(String url, String bearer) throws IOException {
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)new URL(url).openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty("Authorization", "Bearer " + bearer);
        connection.setRequestProperty("Accept", "application/json");
        return readJsonResponse(connection);
    }

    private static Map postJson(String url, String json, String bearer) throws IOException {
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)new URL(url).openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(30000);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        connection.setRequestProperty("Accept", "application/json");
        if (bearer != null) connection.setRequestProperty("Authorization", "Bearer " + bearer);
        OutputStream output = connection.getOutputStream();
        try { output.write(json.getBytes("UTF-8")); }
        finally { output.close(); }
        return readJsonResponse(connection);
    }

    private static Map postForm(String url, Map parameters) throws IOException {
        StringBuffer body = new StringBuffer();
        for (Object keyObject : parameters.keySet()) {
            if (body.length() > 0) body.append('&');
            String key = String.valueOf(keyObject);
            String value = String.valueOf(parameters.get(keyObject));
            body.append(java.net.URLEncoder.encode(key, "UTF-8"));
            body.append('=');
            body.append(java.net.URLEncoder.encode(value, "UTF-8"));
        }
        java.net.HttpURLConnection connection = (java.net.HttpURLConnection)new URL(url).openConnection();
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(30000);
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        connection.setRequestProperty("Accept", "application/json");
        OutputStream output = connection.getOutputStream();
        try { output.write(body.toString().getBytes("UTF-8")); }
        finally { output.close(); }
        return readJsonResponse(connection);
    }

    private static Map readJsonResponse(java.net.HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        InputStream input = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
        String text = "";
        if (input != null) {
            try {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
                text = new String(output.toByteArray(), "UTF-8");
            } finally { input.close(); }
        }
        connection.disconnect();
        Map result = MiniJson.asMap(MiniJson.parse(text));
        if (status < 200 || status >= 300) {
            String error = getString(result, "error");
            String description = getString(result, "error_description");
            if (status == 403 && text.toLowerCase().indexOf("invalid app registration") >= 0) {
                throw new HttpStatusException(status, error, "Microsoft and Xbox authentication completed, but Minecraft Services rejected the 9xCraft application ID as unapproved. Submit the Client ID through Minecraft's third-party application review process, then retry. Your Microsoft refresh token has been retained.");
            }
            String message = description == null ? text : description;
            if (message == null || message.length() == 0) message = "HTTP " + status;
            throw new HttpStatusException(status, error, message);
        }
        return result;
    }

    private static Map firstXui(Map displayClaims) {
        java.util.List xui = MiniJson.asList(displayClaims.get("xui"));
        if (xui.size() > 0) return MiniJson.asMap(xui.get(0));
        return new java.util.HashMap();
    }

    private static String getString(Map map, String key) {
        Object value = map.get(key);
        return value == null ? null : String.valueOf(value);
    }

    private static long getLong(Map map, String key, long fallback) {
        return MiniJson.longValue(map.get(key), fallback);
    }

    private static String formatUuid(String uuid) {
        if (uuid == null) return null;
        String value = uuid.replace("-", "");
        if (value.length() != 32) return uuid;
        return value.substring(0, 8) + "-" + value.substring(8, 12) + "-" + value.substring(12, 16) + "-" + value.substring(16, 20) + "-" + value.substring(20);
    }

    private static String jsonEscape(String value) {
        StringBuffer result = new StringBuffer();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == '"') result.append('\\').append(c);
            else if (c == '\n') result.append("\\n");
            else if (c == '\r') result.append("\\r");
            else if (c == '\t') result.append("\\t");
            else if (c < 32) result.append(String.format("\\u%04x", new Object[] { new Integer(c) }));
            else result.append(c);
        }
        return result.toString();
    }

    private static java.util.Properties loadProperties(File file) {
        java.util.Properties properties = new java.util.Properties();
        if (!file.isFile()) return properties;
        InputStream input = null;
        try { input = new FileInputStream(file); properties.load(input); }
        catch (Exception ignored) {}
        finally { if (input != null) try { input.close(); } catch (Exception ignored) {} }
        return properties;
    }

    private static void storeProperties(File file, java.util.Properties properties) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.isDirectory() && !parent.mkdirs()) throw new IOException("Could not create account storage directory.");
        OutputStream output = new FileOutputStream(file);
        try { properties.store(output, "9xCraft Microsoft account tokens - do not share this file"); }
        finally { output.close(); }
    }

    private static class HttpStatusException extends IOException {
        int status;
        String errorCode;
        HttpStatusException(int status, String errorCode, String message) {
            super(message);
            this.status = status;
            this.errorCode = errorCode;
        }
    }
}

class MiniJson {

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

    public static String stringify(Object value) {
        if (value == null) return "null";
        if (value instanceof String) return "\"" + escape((String)value) + "\"";
        if (value instanceof Number || value instanceof Boolean) return String.valueOf(value);
        if (value instanceof Map) {
            StringBuffer b = new StringBuffer("{");
            Map map = (Map)value;
            int i = 0;
            for (Object key : map.keySet()) {
                if (i++ > 0) b.append(',');
                b.append(stringify(String.valueOf(key))).append(':').append(stringify(map.get(key)));
            }
            return b.append('}').toString();
        }
        if (value instanceof java.util.List) {
            StringBuffer b = new StringBuffer("[");
            java.util.List list = (java.util.List)value;
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) b.append(',');
                b.append(stringify(list.get(i)));
            }
            return b.append(']').toString();
        }
        return stringify(String.valueOf(value));
    }

    private static String escape(String text) {
        StringBuffer b = new StringBuffer();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' || c == '"') b.append('\\').append(c);
            else if (c == '\n') b.append("\\n");
            else if (c == '\r') b.append("\\r");
            else if (c == '\t') b.append("\\t");
            else if (c < 32) b.append(String.format("\\u%04x", new Object[] { new Integer(c) }));
            else b.append(c);
        }
        return b.toString();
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


class ModernLaunchHelper {
    private static volatile Process gameProcess;

    public static void main(String[] args) {
        if (args == null || args.length < 11) {
            System.err.println("9xCraft modern helper: Invalid launch arguments.");
            System.exit(2);
            return;
        }

        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            public void run() {
                Process process = gameProcess;
                if (process != null) {
                    try { process.destroy(); } catch (Exception ignored) {}
                }
            }
        }, "9xCraft Modern Game Shutdown"));

        try {
            ZoomSupport.configureFromSystemProperty();
            if (Boolean.valueOf(System.getProperty("9xcraft.darkMode", "false")).booleanValue()) {
                DarkMode.apply(true);
            }

            File clientJar = new File(args[0]);
            String versionName = args[1];
            File gameDirectory = new File(args[2]);
            File launcherDirectory = new File(args[3]);
            String javaExecutable = args[4];
            String username = args[5];
            String width = args[6];
            String height = args[7];
            String minMemory = args[8];
            String maxMemory = args[9];
            String customJvmArguments = args[10];
            boolean fullscreen = args.length > 11 && Boolean.valueOf(args[11]).booleanValue();
            boolean softwareRendering = args.length > 12 && Boolean.valueOf(args[12]).booleanValue();
            boolean disableDirectDraw = args.length > 13 && Boolean.valueOf(args[13]).booleanValue();
            File discordStateFile = args.length > 14 && args[14] != null && args[14].length() > 0 ? new File(args[14]) : null;
            File discordAgentJar = args.length > 15 && args[15] != null && args[15].length() > 0 ? new File(args[15]) : null;

            if (!clientJar.isFile()) throw new IOException("The selected Minecraft client JAR no longer exists: " + clientJar.getAbsolutePath());
            if (!gameDirectory.isDirectory() && !gameDirectory.mkdirs()) throw new IOException("Could not create game directory: " + gameDirectory.getAbsolutePath());

            if (discordStateFile != null && discordAgentJar != null &&
                discordStateFile.isFile() && discordAgentJar.isFile()) {
                File originalClientJar = clientJar;
                clientJar = NineXCraftLauncher.createUnsignedDiscordClientJar(clientJar, gameDirectory);
                if (!clientJar.equals(originalClientJar)) {
                    File stagedDirectory = clientJar.getParentFile();
                    stagedDirectory.deleteOnExit();
                    clientJar.deleteOnExit();
                    String stagedName = clientJar.getName();
                    int stagedExtension = stagedName.toLowerCase(Locale.ENGLISH).lastIndexOf(".jar");
                    String stagedBaseName = stagedExtension >= 0 ? stagedName.substring(0, stagedExtension) : stagedName;
                    File stagedSidecar = new File(stagedDirectory, stagedBaseName + ".json");
                    if (stagedSidecar.isFile()) stagedSidecar.deleteOnExit();
                    System.out.println("Launcher: Using a temporary client copy with JAR signing metadata removed for Discord Rich Presence compatibility; original JAR unchanged.");
                }
            }

            System.out.println("Launcher: Reading Mojang version metadata...");
            final ModernLaunchEngine.PreparedGame prepared = ModernLaunchEngine.prepare(
                clientJar,
                versionName,
                gameDirectory,
                operatingSystemName(),
                System.getProperty("os.arch"),
                new ModernLaunchEngine.ProgressListener() {
                    public void update(String message) {
                        System.out.println("Launcher: " + message);
                    }
                },
                launcherDirectory
            );

            int requiredJava = ModernLaunchEngine.requiredJavaMajor(prepared);
            int actualJava = currentJavaMajor();
            if (requiredJava > 0 && actualJava > 0 && actualJava < requiredJava) {
                throw new IOException("Minecraft " + prepared.versionId + " requires Java " + requiredJava + " or newer, but the selected game runtime is Java " + actualJava + ". Change the Java selection in 9xCraft and try again.");
            }

            MicrosoftAuth.Account account = null;
            String clientId = MicrosoftAuth.readClientId(launcherDirectory);
            if (prepared.requiresMicrosoftAuthentication) {
                if (clientId.length() == 0) {
                    throw new IOException("Minecraft " + prepared.versionId + " requires Microsoft account authentication, but 9xCraft's embedded Application (client) ID is not configured. Minecraft Services approval is a separate step.");
                }
                System.out.println("Launcher: Microsoft authentication is required for this version.");
                account = MicrosoftAuth.authenticate(null, clientId, MicrosoftAuth.getAccountFile());
                if (account == null) {
                    System.out.println("Launcher: Microsoft sign-in was cancelled.");
                    System.exit(0);
                    return;
                }
            } else {
                System.out.println("Launcher: This version does not require Microsoft account sign-in for its configured game arguments; using the entered offline username.");
            }

            java.util.List<String> command = ModernLaunchEngine.buildGameCommand(
                prepared,
                javaExecutable,
                minMemory,
                maxMemory,
                username,
                width,
                height,
                account,
                clientId,
                customJvmArguments,
                fullscreen,
                softwareRendering,
                disableDirectDraw
            );

            if (discordStateFile != null && discordAgentJar != null &&
                discordStateFile.isFile() && discordAgentJar.isFile()) {
                String agentConfiguration = discordStateFile.getAbsolutePath() + "\n" + versionName;
                String agentArgument = "-javaagent:" + discordAgentJar.getAbsolutePath() + "=" +
                    java.net.URLEncoder.encode(agentConfiguration, "UTF-8");
                int mainClassIndex = command.indexOf(prepared.mainClass);
                if (mainClassIndex < 0) {
                    throw new IOException("Could not locate the Minecraft main class while adding the Discord state monitor.");
                }
                command.add(mainClassIndex, agentArgument);
            }

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(gameDirectory);
            Map environment = builder.environment();
            environment.put("APPDATA", gameDirectory.getAbsolutePath());
            environment.put("USERPROFILE", gameDirectory.getAbsolutePath());
            System.out.println("Launcher: Starting Minecraft " + prepared.versionId + " with " + prepared.mainClass + "...");
            System.out.println("Launcher: Game directory: " + gameDirectory.getAbsolutePath());
            System.out.println("Launcher: Assets directory: " + prepared.assetsDirectory.getAbsolutePath());
            if (account != null) System.out.println("Launcher: Signed in as " + account.name + ".");
            gameProcess = builder.start();

            final Process running = gameProcess;
            Thread stdout = copyProcessStream(running.getInputStream(), System.out, "9xCraft Modern Game Stdout");
            Thread stderr = copyProcessStream(running.getErrorStream(), System.err, "9xCraft Modern Game Stderr");
            int exitCode = running.waitFor();
            stdout.join(2000L);
            stderr.join(2000L);
            gameProcess = null;
            System.out.println("Launcher: Minecraft process exited with code " + exitCode + ".");
            System.exit(exitCode);
        } catch (Throwable e) {
            System.err.println("9xCraft modern Minecraft launch failed: " + (e.getMessage() == null ? e.toString() : e.getMessage()));
            e.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static int currentJavaMajor() {
        String version = System.getProperty("java.specification.version", "");
        try {
            if (version.startsWith("1.")) return Integer.parseInt(version.substring(2));
            int dot = version.indexOf('.');
            if (dot >= 0) version = version.substring(0, dot);
            return Integer.parseInt(version);
        } catch (Exception ignored) {
            return 0;
        }
    }

    private static Thread copyProcessStream(final InputStream input, final OutputStream output, String name) {
        Thread thread = new Thread(new Runnable() {
            public void run() {
                byte[] buffer = new byte[8192];
                int count;
                try {
                    while ((count = input.read(buffer)) != -1) {
                        synchronized (output) {
                            output.write(buffer, 0, count);
                            output.flush();
                        }
                    }
                } catch (IOException ignored) {
                } finally {
                    try { input.close(); } catch (IOException ignored) {}
                }
            }
        }, name);
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private static String operatingSystemName() {
        String os = System.getProperty("os.name", "").toLowerCase(java.util.Locale.ENGLISH);
        if (os.indexOf("win") >= 0) return "windows";
        if (os.indexOf("mac") >= 0 || os.indexOf("darwin") >= 0) return "mac";
        return "linux";
    }
}


final class DiscordRichPresence {
    private static final String DISCORD_APPLICATION_ID = "1576334198577299606";
    private static final Object STATE_LOCK = new Object();
    private static final Object LOG_LOCK = new Object();
    private static volatile String currentVersion = "Minecraft";
    private static volatile String currentMode = "Menu";
    private static volatile long sessionStartTimestamp = 0L;
    private static volatile boolean sessionRunning = false;
    private static volatile long sessionGeneration = 0L;
    private static volatile DiscordTransport transport;
    private static volatile DiscordTransport pendingTransport;
    private static Thread worker;

    private DiscordRichPresence() {}

    public static void beginSession(String version) {
        beginSession(version, true);
    }

    public static void beginSession(String version, boolean enabled) {
        beginSession(version, enabled, false);
    }

    public static void beginSession(String version, boolean enabled, boolean singleplayerOnly) {
        endSession();
        if (!enabled) {
            log("Presence disabled in launcher settings.");
            return;
        }
        final long generation;
        synchronized (STATE_LOCK) {
            currentVersion = normalizeVersion(version);
            currentMode = singleplayerOnly ? "Singleplayer" : initialMode(currentVersion);
            sessionStartTimestamp = System.currentTimeMillis() / 1000L;
            sessionRunning = true;
            generation = ++sessionGeneration;
            if (!isModernOperatingSystem() || !isConfigured()) {
                log("Presence disabled on this operating system or application ID is invalid.");
                return;
            }
            worker = new Thread(new Runnable() {
                public void run() {
                    connectionLoop(generation);
                }
            }, "9xCraft Discord Rich Presence");
            worker.setDaemon(true);
            worker.setPriority(Thread.MIN_PRIORITY);
            worker.start();
        }
        log("Session started: " + currentVersion + " - " + currentMode);
    }

    public static void endSession() {
        DiscordTransport oldTransport;
        DiscordTransport oldPending;
        Thread oldWorker;
        synchronized (STATE_LOCK) {
            if (!sessionRunning && transport == null && pendingTransport == null && worker == null) return;
            sessionRunning = false;
            sessionGeneration++;
            oldTransport = transport;
            oldPending = pendingTransport;
            transport = null;
            pendingTransport = null;
            oldWorker = worker;
            worker = null;
            STATE_LOCK.notifyAll();
        }
        if (oldTransport != null) {
            try {
                oldTransport.writeFrame(1, buildClearPayload());
                log("Activity cleared.");
            } catch (Exception e) {
                log("Could not send activity clear: " + e.toString());
            }
            closeTransport(oldTransport);
        }
        if (oldPending != null && oldPending != oldTransport) closeTransport(oldPending);
        if (oldWorker != null) oldWorker.interrupt();
        log("Session ended.");
    }

    public static boolean isConfigured() {
        return DISCORD_APPLICATION_ID != null && DISCORD_APPLICATION_ID.matches("[0-9]{16,22}");
    }

    private static boolean isModernOperatingSystem() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH);
        if (os.indexOf("windows 95") >= 0 || os.indexOf("windows 98") >= 0 ||
            os.indexOf("windows me") >= 0 || os.indexOf("windows millennium") >= 0 ||
            os.indexOf("windows nt 4") >= 0) return false;
        return os.indexOf("windows") >= 0 || os.indexOf("linux") >= 0 ||
               os.indexOf("mac") >= 0 || os.indexOf("darwin") >= 0;
    }

    private static String normalizeVersion(String version) {
        if (version == null || version.trim().length() == 0) return "Minecraft";
        String value = version.trim();
        if (value.toLowerCase(Locale.ENGLISH).endsWith(".jar")) {
            value = value.substring(0, value.length() - 4);
        }
        return value;
    }

    private static String initialMode(String version) {
        String lower = version == null ? "" : version.toLowerCase(Locale.ENGLISH);
        if (lower.indexOf("rubydung") >= 0 || lower.indexOf("cavegame") >= 0 ||
            lower.indexOf("1207") >= 0 || lower.indexOf("1223") >= 0 ||
            lower.indexOf("1231") >= 0 || lower.indexOf("20100104") >= 0 ||
            lower.indexOf("20100105") >= 0 || lower.indexOf("20100106") >= 0 ||
            lower.indexOf("20100107") >= 0 || lower.indexOf("20100108") >= 0 ||
            lower.indexOf("20100109") >= 0 || lower.indexOf("20100110") >= 0) {
            return "Singleplayer";
        }
        return "Menu";
    }

    public static void setActivity(String version, boolean multiplayer) {
        setMode(version, multiplayer ? "Multiplayer" : "Singleplayer");
    }

    private static void setMode(String version, String mode) {
        DiscordTransport current;
        synchronized (STATE_LOCK) {
            if (!sessionRunning) return;
            if (version != null && version.trim().length() > 0) currentVersion = normalizeVersion(version);
            if (mode == null || mode.length() == 0) return;
            if (mode.equals(currentMode)) return;
            currentMode = mode;
            current = transport;
            STATE_LOCK.notifyAll();
        }
        log("State changed: " + currentVersion + " - " + mode);
        if (current != null) {
            try {
                sendActivity(current);
            } catch (Exception e) {
                log("Activity update failed: " + e.toString());
                closeTransport(current);
            }
        }
    }

    public static void clearWorldActivity() {
        setMode(null, "Menu");
    }

    public static void onLogLine(String line) {
        if (line == null || !sessionRunning) return;
        String lower = line.toLowerCase(Locale.ENGLISH);

        if (lower.indexOf("9xcraft_mode: menu") >= 0 ||
            lower.indexOf("returning to main menu") >= 0 ||
            lower.indexOf("returning to title screen") >= 0 ||
            lower.indexOf("back to title screen") >= 0 ||
            lower.indexOf("disconnecting from server") >= 0 ||
            lower.indexOf("disconnected from server") >= 0 ||
            lower.indexOf("unloading world") >= 0 ||
            lower.indexOf("leaving world") >= 0 ||
            lower.indexOf("stopping integrated server") >= 0 ||
            lower.indexOf("stopping server") >= 0 ||
            lower.indexOf("stopping minecraft server") >= 0 ||
            lower.indexOf("stopping!") >= 0) {
            clearWorldActivity();
            return;
        }

        if (lower.indexOf("9xcraft_mode: multiplayer") >= 0 ||
            lower.indexOf("connecting to ") >= 0 ||
            lower.indexOf("connecting to server") >= 0 ||
            lower.indexOf("connecting to multiplayer") >= 0 ||
            lower.indexOf("connected to server") >= 0 ||
            lower.indexOf("joined the game") >= 0 ||
            lower.indexOf("joined server") >= 0 ||
            lower.indexOf("joining server") >= 0 ||
            lower.indexOf("connection established") >= 0) {
            setMode(null, "Multiplayer");
            return;
        }

        if (lower.indexOf("9xcraft_mode: singleplayer") >= 0 ||
            lower.indexOf("starting integrated minecraft server") >= 0 ||
            lower.indexOf("starting integrated server") >= 0 ||
            lower.indexOf("integrated server is starting") >= 0 ||
            lower.indexOf("integrated minecraft server started") >= 0 ||
            lower.indexOf("singleplayer game started") >= 0 ||
            lower.indexOf("loading world") >= 0 ||
            lower.indexOf("loading level") >= 0 ||
            lower.indexOf("setting up level") >= 0 ||
            lower.indexOf("entering world") >= 0 ||
            lower.indexOf("generating level") >= 0 ||
            lower.indexOf("preparing spawn area") >= 0 ||
            lower.indexOf("preparing level") >= 0 ||
            lower.indexOf("level loaded") >= 0 ||
            lower.indexOf("world loaded") >= 0) {
            setMode(null, "Singleplayer");
        }
    }


    public static void watchStateFile(final File stateFile, final File agentJar, final Process gameProcess) {
        Thread watcher = new Thread(new Runnable() {
            public void run() {
                String lastMode = "";
                try {
                    while (true) {
                        if (stateFile != null && stateFile.isFile()) {
                            BufferedReader reader = null;
                            try {
                                reader = new BufferedReader(new FileReader(stateFile));
                                String mode = reader.readLine();
                                if (mode != null) {
                                    mode = mode.trim().toLowerCase(Locale.ENGLISH);
                                    if (!mode.equals(lastMode)) {
                                        if (mode.equals("menu")) setMode(null, "Menu");
                                        else if (mode.equals("singleplayer")) setMode(null, "Singleplayer");
                                        else if (mode.equals("multiplayer")) setMode(null, "Multiplayer");
                                        lastMode = mode;
                                    }
                                }
                            } catch (IOException ignored) {
                            } finally {
                                if (reader != null) try { reader.close(); } catch (IOException ignored) {}
                            }
                        }

                        try {
                            gameProcess.exitValue();
                            break;
                        } catch (IllegalThreadStateException stillRunning) {}

                        try { Thread.sleep(250L); }
                        catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
                    }
                } finally {
                    if (stateFile != null) stateFile.delete();
                    if (agentJar != null) agentJar.delete();
                }
            }
        }, "9xCraft Discord State File Watcher");
        watcher.setDaemon(true);
        watcher.setPriority(Thread.MIN_PRIORITY);
        watcher.start();
    }

    private static boolean isCurrentSession(long generation) {
        synchronized (STATE_LOCK) {
            return sessionRunning && sessionGeneration == generation;
        }
    }

    private static void connectionLoop(long generation) {
        while (isCurrentSession(generation)) {
            DiscordTransport connection = null;
            try {
                connection = openTransport();
                synchronized (STATE_LOCK) {
                    if (!sessionRunning || sessionGeneration != generation) throw new IOException("Session ended before IPC handshake.");
                    pendingTransport = connection;
                }
                log("IPC transport opened: " + connection.description);
                connection.writeFrame(0, "{\"v\":1,\"client_id\":\"" + DISCORD_APPLICATION_ID + "\"}");
                String ready = connection.readFrame();
                if (ready.indexOf("\"evt\":\"READY\"") < 0 && ready.indexOf("\"evt\": \"READY\"") < 0) {
                    throw new IOException("Discord did not send READY after handshake: " + ready);
                }
                synchronized (STATE_LOCK) {
                    if (!sessionRunning || sessionGeneration != generation) throw new IOException("Session ended during IPC handshake.");
                    pendingTransport = null;
                    transport = connection;
                }
                log("Discord IPC handshake completed.");
                sendActivity(connection);
                log("Presence sent: " + currentVersion + " - " + currentMode);
                while (isCurrentSession(generation) && transport == connection) {
                    String response = connection.readFrame();
                    if (response.indexOf("\"evt\":\"ERROR\"") >= 0 || response.indexOf("\"evt\": \"ERROR\"") >= 0) {
                        log("Discord RPC error response: " + response);
                    }
                }
            } catch (Exception e) {
                if (isCurrentSession(generation)) log("IPC connection failed: " + e.toString());
            } finally {
                if (connection != null) closeTransport(connection);
            }
            if (isCurrentSession(generation)) {
                try { Thread.sleep(2000L); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); return; }
            }
        }
    }

    private static void sendActivity(DiscordTransport connection) throws IOException {
        String version;
        String mode;
        long startTimestamp;
        synchronized (STATE_LOCK) {
            if (!sessionRunning) return;
            version = currentVersion;
            mode = currentMode;
            startTimestamp = sessionStartTimestamp;
        }
        String details = jsonEscape(version + " - " + mode);
        String payload = "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":" + getProcessId() +
            ",\"activity\":{\"type\":0,\"details\":\"" + details +
            "\",\"timestamps\":{\"start\":" + startTimestamp + "}}},\"nonce\":\"" +
            System.currentTimeMillis() + "\"}";
        connection.writeFrame(1, payload);
    }

    private static String buildClearPayload() {
        return "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":" + getProcessId() +
            ",\"activity\":null},\"nonce\":\"" + System.currentTimeMillis() + "\"}";
    }

    private static String getProcessId() {
        try {
            String name = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
            int at = name.indexOf('@');
            if (at > 0) return Long.toString(Long.parseLong(name.substring(0, at)));
        } catch (Exception ignored) {}
        return "0";
    }

    private static String jsonEscape(String value) {
        StringBuffer result = new StringBuffer();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == '"') result.append('\\').append(c);
            else if (c == '\n') result.append("\\n");
            else if (c == '\r') result.append("\\r");
            else if (c == '\t') result.append("\\t");
            else if (c < 32) result.append(' ');
            else result.append(c);
        }
        return result.toString();
    }

    private static DiscordTransport openTransport() throws IOException {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH);
        if (os.indexOf("windows") >= 0) {
            IOException lastError = null;
            for (int i = 0; i < 10; i++) {
                String[] pipeNames = new String[] {
                    "\\\\?\\pipe\\discord-ipc-" + i,
                    "\\\\.\\pipe\\discord-ipc-" + i
                };
                for (int p = 0; p < pipeNames.length; p++) {
                    try {
                        RandomAccessFile file = new RandomAccessFile(pipeNames[p], "rw");
                        return DiscordTransport.forPipe(file, pipeNames[p]);
                    } catch (IOException e) {
                        lastError = e;
                    }
                }
            }
            if (lastError != null) throw lastError;
            throw new IOException("Discord named pipe was not found.");
        }

        ArrayList<String> directories = new ArrayList<String>();
        addDirectory(directories, System.getenv("XDG_RUNTIME_DIR"));
        addDirectory(directories, System.getenv("TMPDIR"));
        addDirectory(directories, System.getenv("TMP"));
        addDirectory(directories, System.getenv("TEMP"));
        addDirectory(directories, "/tmp");
        String home = System.getProperty("user.home", "");
        if (home.length() > 0) {
            addDirectory(directories, home + "/.var/app/com.discordapp.Discord/config/discord");
            addDirectory(directories, home + "/snap/discord/current/.config/discord");
            addDirectory(directories, home + "/.config/discord");
        }

        IOException lastError = null;
        for (int d = 0; d < directories.size(); d++) {
            for (int i = 0; i < 10; i++) {
                File socket = new File(directories.get(d), "discord-ipc-" + i);
                if (!socket.exists()) continue;
                try {
                    Process process = new ProcessBuilder(new String[] { "nc", "-U", socket.getAbsolutePath() }).start();
                    drainProcessError(process);
                    if (isProcessAliveAfterConnect(process)) return DiscordTransport.forProcess(process, socket.getAbsolutePath());
                    lastError = new IOException("nc exited before connecting to " + socket.getAbsolutePath());
                } catch (IOException e) {
                    lastError = e;
                }
                try {
                    Process process = new ProcessBuilder(new String[] { "socat", "STDIO", "UNIX-CONNECT:" + socket.getAbsolutePath() }).start();
                    drainProcessError(process);
                    if (isProcessAliveAfterConnect(process)) return DiscordTransport.forProcess(process, socket.getAbsolutePath());
                    lastError = new IOException("socat exited before connecting to " + socket.getAbsolutePath());
                } catch (IOException e) {
                    lastError = e;
                }
            }
        }
        if (lastError != null) throw lastError;
        throw new IOException("Discord IPC socket was not found in the standard runtime directories.");
    }

    private static boolean isProcessAliveAfterConnect(Process process) {
        try {
            Thread.sleep(100L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
        try {
            process.exitValue();
            return false;
        } catch (IllegalThreadStateException e) {
            return true;
        }
    }

    private static void drainProcessError(final Process process) {
        Thread drain = new Thread(new Runnable() {
            public void run() {
                BufferedReader reader = null;
                try {
                    reader = new BufferedReader(new InputStreamReader(process.getErrorStream()));
                    String line;
                    while ((line = reader.readLine()) != null) log("IPC helper: " + line);
                } catch (IOException ignored) {
                } finally {
                    if (reader != null) try { reader.close(); } catch (IOException ignored) {}
                }
            }
        }, "9xCraft Discord IPC Error Drain");
        drain.setDaemon(true);
        drain.start();
    }

    private static void addDirectory(ArrayList<String> list, String value) {
        if (value == null || value.length() == 0) return;
        File directory = new File(value);
        String path = directory.getAbsolutePath();
        if (!list.contains(path)) list.add(path);
    }

    private static void closeTransport(DiscordTransport connection) {
        if (connection == null) return;
        synchronized (STATE_LOCK) {
            if (transport == connection) transport = null;
            if (pendingTransport == connection) pendingTransport = null;
        }
        try { connection.close(); } catch (Exception e) { log("Error closing IPC transport: " + e.toString()); }
    }

    private static void log(String message) {
        synchronized (LOG_LOCK) {
            PrintWriter writer = null;
            try {
                File file = new File(NineXCraftLauncher.getLauncherDirectory(), "discord-presence.log");
                writer = new PrintWriter(new FileWriter(file, true));
                writer.println(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date()) + " " + message);
            } catch (Exception ignored) {
            } finally {
                if (writer != null) writer.close();
            }
        }
    }

    private static class DiscordTransport {
        private InputStream input;
        private OutputStream output;
        private Process process;
        private RandomAccessFile pipe;
        private volatile boolean closed;
        private final String description;

        private DiscordTransport(InputStream input, OutputStream output, Process process, RandomAccessFile pipe, String description) {
            this.input = input;
            this.output = output;
            this.process = process;
            this.pipe = pipe;
            this.description = description;
        }

        static DiscordTransport forProcess(Process process, String description) {
            return new DiscordTransport(process.getInputStream(), process.getOutputStream(), process, null, description);
        }

        static DiscordTransport forPipe(final RandomAccessFile file, String description) {
            final boolean[] pipeClosed = new boolean[] { false };
            InputStream input = new InputStream() {
                public int read() throws IOException {
                    byte[] value = new byte[1];
                    int count = read(value, 0, 1);
                    return count < 0 ? -1 : value[0] & 255;
                }
                public int read(byte[] data, int offset, int length) throws IOException {
                    if (length == 0) return 0;
                    while (!isPipeClosed(pipeClosed)) {
                        long available;
                        try {
                            available = file.length();
                        } catch (IOException e) {
                            throw e;
                        }
                        if (available > 0) {
                            synchronized (file) {
                                available = file.length();
                                if (available > 0) {
                                    int amount = (int)Math.min((long)length, available);
                                    return file.read(data, offset, amount);
                                }
                            }
                        }
                        try { Thread.sleep(10L); }
                        catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            throw new IOException("Interrupted while waiting for Discord IPC data.");
                        }
                    }
                    return -1;
                }
                public void close() throws IOException {
                    setPipeClosed(pipeClosed);
                    file.close();
                }
            };
            OutputStream output = new OutputStream() {
                public void write(int value) throws IOException {
                    synchronized (file) { file.write(value); }
                }
                public void write(byte[] data, int offset, int length) throws IOException {
                    synchronized (file) { file.write(data, offset, length); }
                }
                public void flush() throws IOException {}
                public void close() throws IOException {
                    setPipeClosed(pipeClosed);
                    file.close();
                }
            };
            return new DiscordTransport(input, output, null, file, description);
        }

        private static boolean isPipeClosed(boolean[] closed) {
            synchronized (closed) { return closed[0]; }
        }

        private static void setPipeClosed(boolean[] closed) {
            synchronized (closed) { closed[0] = true; }
        }

        synchronized void writeFrame(int opcode, String json) throws IOException {
            if (closed) throw new IOException("Discord IPC is closed.");
            byte[] data = json.getBytes("UTF-8");
            writeIntLittleEndian(output, opcode);
            writeIntLittleEndian(output, data.length);
            output.write(data);
            output.flush();
        }

        String readFrame() throws IOException {
            while (true) {
                int opcode = readIntLittleEndian(input);
                int length = readIntLittleEndian(input);
                if (length < 0 || length > 1048576) throw new IOException("Invalid Discord IPC frame length.");
                byte[] data = new byte[length];
                int offset = 0;
                while (offset < length) {
                    int count = input.read(data, offset, length - offset);
                    if (count < 0) throw new EOFException("Discord IPC closed.");
                    offset += count;
                }
                String payload = new String(data, "UTF-8");
                if (opcode == 3) {
                    writeFrame(4, payload);
                    continue;
                }
                if (opcode == 2) throw new EOFException("Discord IPC sent CLOSE.");
                return payload;
            }
        }

        synchronized void close() throws IOException {
            if (closed) return;
            closed = true;
            try { if (input != null) input.close(); } catch (Exception ignored) {}
            try { if (output != null) output.close(); } catch (Exception ignored) {}
            if (process != null) process.destroy();
            if (pipe != null) try { pipe.close(); } catch (Exception ignored) {}
        }

        private static void writeIntLittleEndian(OutputStream output, int value) throws IOException {
            output.write(value & 255);
            output.write((value >>> 8) & 255);
            output.write((value >>> 16) & 255);
            output.write((value >>> 24) & 255);
        }

        private static int readIntLittleEndian(InputStream input) throws IOException {
            int a = input.read();
            int b = input.read();
            int c = input.read();
            int d = input.read();
            if ((a | b | c | d) < 0) throw new EOFException("Discord IPC closed.");
            return a | (b << 8) | (c << 16) | (d << 24);
        }
    }
}
class LauncherTextureWindow extends JDialog {
    private final NineXCraftLauncher launcher;
    private final File textureDirectory;

    LauncherTextureWindow(NineXCraftLauncher parent) {
        super(parent, " ", true);
        launcher = parent;
        textureDirectory = new File(NineXCraftLauncher.getLauncherDirectory(), "Tex");
        setSize(ZoomSupport.scaleDimension(new Dimension(690, 310)));
        setResizable(false);
        setLocationRelativeTo(parent);

        JPanel background = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image stone = LauncherResources.getStoneImage(DarkMode.isEnabled());
                int tile = ZoomSupport.scale(64);
                if (stone != null) {
                    for (int x = 0; x < getWidth(); x += tile) {
                        for (int y = 0; y < getHeight(); y += tile) {
                            g.drawImage(stone, x, y, tile, tile, this);
                        }
                    }
                }
                Image shadow = LauncherResources.getImage("/17.png");
                if (shadow != null) {
                    int shadowHeight = Math.min(getHeight() / 4, ZoomSupport.scale(Math.max(1, shadow.getHeight(null))));
                    g.drawImage(shadow, 0, 0, getWidth(), shadowHeight,
                        0, shadow.getHeight(null), shadow.getWidth(null), 0, this);
                }
            }
        };
        background.setOpaque(false);

        JPanel textureRow = new JPanel(new GridLayout(1, 4, ZoomSupport.scale(6), 0));
        textureRow.setOpaque(false);
        textureRow.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(15), ZoomSupport.scale(8), ZoomSupport.scale(8), ZoomSupport.scale(8)));
        textureRow.add(createTextureColumn("1.png", "/1.png"));
        textureRow.add(createTextureColumn("3.png", "/3.png"));
        textureRow.add(createTextureColumn("0.png", "/0.png"));
        textureRow.add(createTextureColumn("2.png", "/2.png"));

        JPanel footer = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Image grass = LauncherResources.getImage(DarkMode.isEnabled() ? "/3.png" : "/1.png");
                int tile = ZoomSupport.scale(64);
                if (grass != null) {
                    for (int x = 0; x < getWidth(); x += tile) {
                        for (int y = 0; y < getHeight(); y += tile) {
                            g.drawImage(grass, x, y, tile, tile, this);
                        }
                    }
                }
                Image shadow = LauncherResources.getImage("/17.png");
                if (shadow != null) {
                    int shadowHeight = Math.min(getHeight(), ZoomSupport.scale(Math.max(1, shadow.getHeight(null))));
                    g.drawImage(shadow, 0, 0, getWidth(), shadowHeight,
                        0, 0, shadow.getWidth(null), shadow.getHeight(null), this);
                }
            }
        };
        footer.setOpaque(false);
        JLabel note = new JLabel("Please only use 64x64 PNG textures, everything else is unsupported.", SwingConstants.CENTER);
        note.setForeground(Color.WHITE);
        note.setFont(ZoomSupport.scaleFont(note.getFont().deriveFont(Font.BOLD)));
        footer.setBorder(BorderFactory.createEmptyBorder(ZoomSupport.scale(3), ZoomSupport.scale(4), ZoomSupport.scale(3), ZoomSupport.scale(4)));
        footer.add(note, BorderLayout.CENTER);

        background.add(textureRow, BorderLayout.CENTER);
        background.add(footer, BorderLayout.SOUTH);
        setContentPane(background);
    }

    private JPanel createTextureColumn(final String fileName, final String resourcePath) {
        JPanel column = new JPanel(new BorderLayout(0, ZoomSupport.scale(5)));
        column.setOpaque(false);
        JLabel textureName = new JLabel(fileName, SwingConstants.CENTER);
        textureName.setForeground(Color.WHITE);
        textureName.setFont(ZoomSupport.scaleFont(textureName.getFont().deriveFont(Font.BOLD)));
        column.add(textureName, BorderLayout.NORTH);

        JLabel preview = new JLabel();
        preview.setHorizontalAlignment(SwingConstants.CENTER);
        preview.setVerticalAlignment(SwingConstants.CENTER);
        Image image = LauncherResources.getImage(resourcePath);
        if (image != null) {
            int previewSize = ZoomSupport.scale(84);
            Image scaled = image.getScaledInstance(previewSize, previewSize, Image.SCALE_FAST);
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

    private void chooseTexture(String fileName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a 64x64 PNG texture");
        chooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File file) {
                return file.isDirectory() || file.getName().toLowerCase(Locale.ENGLISH).endsWith(".png");
            }
            public String getDescription() { return "PNG images (*.png)"; }
        });
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File selected = chooser.getSelectedFile();
        try {
            BufferedImage image = ImageIO.read(selected);
            if (image == null || image.getWidth() != 64 || image.getHeight() != 64) {
                JOptionPane.showMessageDialog(this, "Please select a PNG image measuring exactly 64x64 pixels.", "Unsupported Texture", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!textureDirectory.isDirectory() && !textureDirectory.mkdirs()) {
                throw new IOException("Could not create the Tex directory: " + textureDirectory.getAbsolutePath());
            }
            File destination = new File(textureDirectory, fileName);
            File temporary = new File(textureDirectory, fileName + ".tmp");
            if (!ImageIO.write(image, "png", temporary)) throw new IOException("No PNG writer is available.");
            if (destination.exists() && !destination.delete()) {
                temporary.delete();
                throw new IOException("Could not replace the existing custom texture.");
            }
            if (!temporary.renameTo(destination)) {
                temporary.delete();
                throw new IOException("Could not save the selected texture.");
            }
            restartAfterTextureChange();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Could not use that texture.\n\n" + e.getMessage(), "Texture Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetTexture(String fileName) {
        File target = new File(textureDirectory, fileName);
        if (target.exists() && !target.delete()) {
            JOptionPane.showMessageDialog(this, "Could not remove " + target.getAbsolutePath(), "Texture Reset Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        File[] remaining = textureDirectory.listFiles();
        if (remaining == null || remaining.length == 0) textureDirectory.delete();
        restartAfterTextureChange();
    }

    private void restartAfterTextureChange() {
        dispose();
        if (!launcher.restartLauncherProcess()) {
            JOptionPane.showMessageDialog(launcher, "The texture was saved, but the launcher could not restart. Close and reopen 9xCraft to apply it.", "Launcher Restart", JOptionPane.WARNING_MESSAGE);
        }
    }
}
