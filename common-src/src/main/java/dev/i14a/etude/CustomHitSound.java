package dev.i14a.etude;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.system.MemoryUtil;

/**
 * Plays the user-supplied hit sound through Minecraft's own OpenAL context.
 * Never opens a device/context of its own: doing so (alcMakeContextCurrent +
 * destroy) corrupts Minecraft's sound engine and silences all game audio.
 * Must be called from the client/render thread where MC's context is current.
 */
public final class CustomHitSound {
    private static final int MAX_SOURCES = 8;
    private static final Deque<Playing> PLAYING = new ArrayDeque<>();
    private static Cached cached;

    private CustomHitSound() {
    }

    private record Playing(int source, int buffer, long endsAtMillis) {
    }

    private record Cached(String key, byte[] data, int channels, int sampleRate) {
    }

    public static void play() {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.hitParticle
                || config.hitSound != EtudeConfig.HitSound.CUSTOM) {
            return;
        }
        if (ALC10.alcGetCurrentContext() == 0) {
            return;
        }
        Path dir = dev.architectury.platform.Platform.getConfigFolder().resolve("etude");
        for (String name : new String[]{"hit-sound.wav", "hit-sound.ogg"}) {
            Path file = dir.resolve(name);
            if (Files.exists(file)) {
                playFile(file.toFile());
                return;
            }
        }
    }

    /** Deletes finished sources. Call every client tick on the render thread. */
    public static void tick() {
        if (PLAYING.isEmpty()) {
            return;
        }
        if (ALC10.alcGetCurrentContext() == 0) {
            // Sound engine was torn down; ids are stale, just forget them.
            PLAYING.clear();
            return;
        }
        long now = System.currentTimeMillis();
        PLAYING.removeIf(p -> {
            boolean done = now >= p.endsAtMillis()
                    || AL10.alGetSourcei(p.source(), AL10.AL_SOURCE_STATE) != AL10.AL_PLAYING;
            if (done) {
                delete(p);
            }
            return done;
        });
    }

    private static void delete(Playing p) {
        AL10.alSourceStop(p.source());
        AL10.alDeleteSources(p.source());
        AL10.alDeleteBuffers(p.buffer());
        AL10.alGetError();
    }

    private static void playFile(File file) {
        try {
            Cached pcm = decode(file);
            if (pcm == null || pcm.data().length == 0) {
                return;
            }
            tick();
            while (PLAYING.size() >= MAX_SOURCES) {
                delete(PLAYING.pollFirst());
            }
            AL10.alGetError();
            int buffer = AL10.alGenBuffers();
            if (buffer == 0 || AL10.alGetError() != AL10.AL_NO_ERROR) {
                return;
            }
            ByteBuffer data = MemoryUtil.memAlloc(pcm.data().length);
            try {
                data.put(pcm.data()).flip();
                int format = pcm.channels() == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16;
                AL10.alBufferData(buffer, format, data, pcm.sampleRate());
            } finally {
                MemoryUtil.memFree(data);
            }
            int source = AL10.alGenSources();
            if (source == 0 || AL10.alGetError() != AL10.AL_NO_ERROR) {
                AL10.alDeleteBuffers(buffer);
                AL10.alGetError();
                return;
            }
            AL10.alSourcei(source, AL10.AL_BUFFER, buffer);
            AL10.alSourcef(source, AL10.AL_GAIN, 1.0f);
            AL10.alSourcePlay(source);
            if (AL10.alGetError() != AL10.AL_NO_ERROR) {
                delete(new Playing(source, buffer, 0));
                return;
            }
            long millis = (long) pcm.data().length / (pcm.channels() * 2) * 1000 / pcm.sampleRate();
            PLAYING.addLast(new Playing(source, buffer, System.currentTimeMillis() + millis + 200));
        } catch (Exception ignored) {
            // Fail silently; never disturb Minecraft's sound engine.
            try {
                AL10.alGetError();
            } catch (Exception ignored2) {
            }
        }
    }

    private static Cached decode(File file) throws Exception {
        String key = file.getAbsolutePath() + ":" + file.lastModified() + ":" + file.length();
        if (cached != null && cached.key().equals(key)) {
            return cached;
        }
        Cached decoded = file.getName().endsWith(".ogg") ? decodeOgg(file, key) : decodeWav(file, key);
        if (decoded != null) {
            cached = decoded;
        }
        return decoded;
    }

    private static Cached decodeWav(File file, String key) throws Exception {
        byte[] bytes = Files.readAllBytes(file.toPath());
        ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int channels = 2;
        int sampleRate = 44100;
        int bits = 16;
        int pos = 12;
        while (pos + 8 <= bytes.length) {
            String id = new String(bytes, pos, 4, java.nio.charset.StandardCharsets.US_ASCII);
            int size = buf.getInt(pos + 4);
            if (id.equals("fmt ")) {
                channels = buf.getShort(pos + 10);
                sampleRate = buf.getInt(pos + 12);
                bits = buf.getShort(pos + 22);
            } else if (id.equals("data")) {
                if (bits != 16) {
                    return null;
                }
                int len = Math.min(size, bytes.length - pos - 8);
                byte[] data = new byte[len];
                System.arraycopy(bytes, pos + 8, data, 0, len);
                return new Cached(key, data, channels, sampleRate);
            }
            pos += 8 + size + (size % 2);
        }
        return null;
    }

    private static Cached decodeOgg(File file, String key) {
        org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush();
        try {
            java.nio.IntBuffer channels = stack.mallocInt(1);
            java.nio.IntBuffer sampleRate = stack.mallocInt(1);
            java.nio.ShortBuffer shorts = org.lwjgl.stb.STBVorbis.stb_vorbis_decode_filename(
                    file.getAbsolutePath(), channels, sampleRate);
            if (shorts == null) {
                return null;
            }
            byte[] data = new byte[shorts.remaining() * 2];
            ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(shorts);
            Cached pcm = new Cached(key, data, channels.get(0), sampleRate.get(0));
            MemoryUtil.memFree(shorts);
            return pcm;
        } finally {
            stack.close();
        }
    }
}
