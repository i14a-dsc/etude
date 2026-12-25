package dev.i14a.etude;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;

public final class CustomHitSound {
    private CustomHitSound() {
    }

    public static void play() {
        Path dir = dev.architectury.platform.Platform.getConfigFolder().resolve("etude");
        for (String name : new String[]{"hit-sound.wav", "hit-sound.ogg", "hit-sound.mp3"}) {
            Path file = dir.resolve(name);
            if (Files.exists(file)) {
                Thread thread = new Thread(() -> playFile(file.toFile()), "etude-hit-sound");
                thread.setDaemon(true);
                thread.start();
                return;
            }
        }
    }

    private static void playFile(File file) {
        try {
            if (file.getName().endsWith(".ogg")) {
                playOgg(file);
                return;
            }
            var stream = AudioSystem.getAudioInputStream(file);
            AudioFormat format = stream.getFormat();
            if (format.getEncoding() != AudioFormat.Encoding.PCM_SIGNED) {
                AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                        format.getSampleRate(), 16, format.getChannels(),
                        format.getChannels() * 2, format.getSampleRate(), false);
                stream = AudioSystem.getAudioInputStream(pcm, stream);
                format = pcm;
            }
            Clip clip = (Clip) AudioSystem.getLine(new DataLine.Info(Clip.class, format));
            clip.open(stream);
            clip.start();
            Thread.sleep(clip.getMicrosecondLength() / 1000 + 100);
            clip.close();
        } catch (Exception ignored) {
        }
    }

    private static void playOgg(File file) throws Exception {
        org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush();
        java.nio.IntBuffer channels = stack.mallocInt(1);
        java.nio.IntBuffer sampleRate = stack.mallocInt(1);
        java.nio.ShortBuffer pcm = org.lwjgl.stb.STBVorbis.stb_vorbis_decode_filename(
                file.getAbsolutePath(), channels, sampleRate);
        if (pcm == null) {
            return;
        }
        int channelCount = channels.get(0);
        AudioFormat format = new AudioFormat(sampleRate.get(0), 16, channelCount, true, false);
        byte[] bytes = new byte[pcm.remaining() * 2];
        java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN).asShortBuffer().put(pcm);
        Clip clip = (Clip) AudioSystem.getLine(new DataLine.Info(Clip.class, format));
        clip.open(format, bytes, 0, bytes.length);
        clip.start();
        Thread.sleep(clip.getMicrosecondLength() / 1000 + 100);
        clip.close();
        org.lwjgl.system.MemoryUtil.memFree(pcm);
        stack.close();
    }
}
