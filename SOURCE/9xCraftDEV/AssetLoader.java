import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;

public class AssetLoader {
    private static final int MAGIC = 0x3958504B;
    private static final byte[] KEY = { 0x5A, 0x3C, 0x71, 0x19, 0x4E };
    private static final int MAX_ENTRIES = 10000;
    private static final int MAX_ENTRY_SIZE = 67108864;
    private final Map images = new HashMap();
    private final Map midis = new HashMap();
    private final Map data = new HashMap();
    private Sequencer sequencer;
    private File sourceFile;

    public synchronized void load(File pakFile) throws IOException {
        if (pakFile == null) {
            throw new IOException("No assets.pak file was specified.");
        }
        if (!pakFile.isFile()) {
            throw new IOException("assets.pak was not found: " + pakFile.getAbsolutePath());
        }

        InputStream input = new FileInputStream(pakFile);
        try {
            load(input);
            sourceFile = pakFile.getCanonicalFile();
        } finally {
            try {
                input.close();
            } catch (IOException ignored) {
            }
        }
    }

    public synchronized void load(InputStream pakStream) throws IOException {
        if (pakStream == null) {
            throw new IOException("The assets.pak classpath resource was not found.");
        }

        DataInputStream in = new DataInputStream(new BufferedInputStream(pakStream));
        try {
            if (in.readInt() != MAGIC) {
                throw new IOException("Invalid assets.pak header. Expected 9XPK.");
            }

            int count = in.readInt();
            if (count < 0 || count > MAX_ENTRIES) {
                throw new IOException("Invalid assets.pak entry count: " + count);
            }

            images.clear();
            midis.clear();
            data.clear();

            for (int i = 0; i < count; i++) {
                String name = in.readUTF();
                int length = in.readInt();
                if (name == null || name.length() == 0) {
                    throw new IOException("assets.pak contains an entry with no filename.");
                }
                if (length < 0 || length > MAX_ENTRY_SIZE) {
                    throw new IOException("Invalid asset size for " + name + ": " + length);
                }

                byte[] raw = new byte[length];
                in.readFully(raw);
                xor(raw);

                String key = normalizeName(name);
                data.put(key, raw);

                if (key.endsWith(".mid")) {
                    try {
                        Sequence sequence = MidiSystem.getSequence(new ByteArrayInputStream(raw));
                        midis.put(key, sequence);
                    } catch (InvalidMidiDataException e) {
                        throw new IOException("Invalid MIDI data in assets.pak: " + name);
                    }
                } else if (key.endsWith(".png") || key.endsWith(".jpg")) {
                    BufferedImage image = ImageIO.read(new ByteArrayInputStream(raw));
                    if (image == null) {
                        throw new IOException("Invalid image data in assets.pak: " + name);
                    }
                    images.put(key, image);
                } else if (!key.endsWith(".wav")) {
                    throw new IOException("Unsupported asset type in assets.pak: " + name);
                }
            }

            sourceFile = null;
        } finally {
            in.close();
        }
    }

    public synchronized BufferedImage getImage(String name) {
        return (BufferedImage) images.get(normalizeName(name));
    }

    public synchronized Sequence getMidi(String name) {
        return (Sequence) midis.get(normalizeName(name));
    }

    public synchronized byte[] getBytes(String name) {
        byte[] raw = (byte[]) data.get(normalizeName(name));
        if (raw == null) {
            return null;
        }
        byte[] copy = new byte[raw.length];
        System.arraycopy(raw, 0, copy, 0, raw.length);
        return copy;
    }

    public synchronized InputStream getInputStream(String name) {
        byte[] raw = getBytes(name);
        return raw == null ? null : new ByteArrayInputStream(raw);
    }

    public synchronized boolean contains(String name) {
        String key = normalizeName(name);
        return data.containsKey(key);
    }

    public synchronized int getEntryCount() {
        return data.size();
    }

    public synchronized File getSourceFile() {
        return sourceFile;
    }

    public synchronized void playMidi(String name, boolean loop)
            throws MidiUnavailableException, InvalidMidiDataException {
        Sequence sequence = getMidi(name);
        if (sequence == null) {
            return;
        }
        if (sequencer == null || !sequencer.isOpen()) {
            sequencer = MidiSystem.getSequencer();
            if (sequencer == null) {
                throw new MidiUnavailableException("No MIDI sequencer is available.");
            }
            sequencer.open();
        } else {
            sequencer.stop();
        }
        sequencer.setSequence(sequence);
        sequencer.setLoopCount(loop ? Sequencer.LOOP_CONTINUOUSLY : 0);
        sequencer.start();
    }

    public synchronized void stopMidi() {
        if (sequencer != null) {
            try {
                if (sequencer.isRunning()) {
                    sequencer.stop();
                }
            } catch (Exception ignored) {
            }
            try {
                if (sequencer.isOpen()) {
                    sequencer.close();
                }
            } catch (Exception ignored) {
            }
            sequencer = null;
        }
    }

    private static String normalizeName(String name) {
        if (name == null) {
            return "";
        }
        String value = name.replace('\\', '/');
        int slash = value.lastIndexOf('/');
        if (slash >= 0) {
            value = value.substring(slash + 1);
        }
        return value.toLowerCase(Locale.ENGLISH);
    }

    private static void xor(byte[] bytes) {
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) (bytes[i] ^ KEY[i % KEY.length]);
        }
    }
}
