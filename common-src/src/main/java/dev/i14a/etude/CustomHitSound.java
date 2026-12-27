package dev.i14a.etude;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALC10;
import org.lwjgl.system.MemoryUtil;

public final class CustomHitSound {
    private CustomHitSound() {
    }

    public static void play() {
        Path dir = dev.architectury.platform.Platform.getConfigFolder().resolve("etude");
        for (String name : new String[]{"hit-sound.wav", "hit-sound.ogg"}) {
            Path file = dir.resolve(name);
            if (Files.exists(file)) {
                Thread thread = new Thread(() -> playFile(file.toFile()), "etude-hit-sound");
                thread.setDaemon(true);
                thread.start();
                return;
            }
        }
    }

    private record Pcm(ByteBuffer data, int channels, int sampleRate) {
    }

    private static void playFile(File file) {
        long device = 0;
        long context = 0;
        try {
            Pcm pcm = file.getName().endsWith(".ogg") ? decodeOgg(file) : decodeWav(file);
            if (pcm == null) {
                return;
            }
            device = ALC10.alcOpenDevice((ByteBuffer) null);
            if (device == 0) {
                return;
            }
            context = ALC10.alcCreateContext(device, (java.nio.IntBuffer) null);
            ALC10.alcMakeContextCurrent(context);
            AL.createCapabilities(ALC.createCapabilities(device));
            int buffer = AL10.alGenBuffers();
            int format = pcm.channels() == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16;
            AL10.alBufferData(buffer, format, pcm.data(), pcm.sampleRate());
            int source = AL10.alGenSources();
            AL10.alSourcei(source, AL10.AL_BUFFER, buffer);
            AL10.alSourcePlay(source);
            long millis = (long) pcm.data().remaining() / (pcm.channels() * 2) * 1000 / pcm.sampleRate();
            Thread.sleep(millis + 200);
            AL10.alDeleteSources(source);
            AL10.alDeleteBuffers(buffer);
            MemoryUtil.memFree(pcm.data());
        } catch (Exception ignored) {
        } finally {
            if (context != 0) {
                ALC10.alcMakeContextCurrent(0);
                ALC10.alcDestroyContext(context);
            }
            if (device != 0) {
                ALC10.alcCloseDevice(device);
            }
        }
    }

    private static Pcm decodeWav(File file) throws Exception {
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
                ByteBuffer data = MemoryUtil.memAlloc(size);
                data.put(bytes, pos + 8, Math.min(size, bytes.length - pos - 8));
                data.flip();
                return new Pcm(data, channels, sampleRate);
            }
            pos += 8 + size + (size % 2);
        }
        return null;
    }

    private static Pcm decodeOgg(File file) {
        org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush();
        java.nio.IntBuffer channels = stack.mallocInt(1);
        java.nio.IntBuffer sampleRate = stack.mallocInt(1);
        java.nio.ShortBuffer shorts = org.lwjgl.stb.STBVorbis.stb_vorbis_decode_filename(
                file.getAbsolutePath(), channels, sampleRate);
        if (shorts == null) {
            stack.close();
            return null;
        }
        ByteBuffer data = MemoryUtil.memAlloc(shorts.remaining() * 2);
        data.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(shorts);
        data.position(0);
        Pcm pcm = new Pcm(data, channels.get(0), sampleRate.get(0));
        MemoryUtil.memFree(shorts);
        stack.close();
        return pcm;
    }
}
