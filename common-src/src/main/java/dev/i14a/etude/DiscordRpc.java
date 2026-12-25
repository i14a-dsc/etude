package dev.i14a.etude;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class DiscordRpc {
    private static final String CLIENT_ID = "1586012509205438616";
    private static final long START = System.currentTimeMillis() / 1000;
    private static SocketChannel channel;
    private static String lastPayload = "";
    private static long lastAttempt;

    private DiscordRpc() {
    }

    public static synchronized void update() {
        EtudeConfig config = EtudeConfig.get();
        if (!config.enabled || !config.discordRpc) {
            disconnect();
            return;
        }
        String payload = payload(config);
        if (channel != null && payload.equals(lastPayload)) {
            return;
        }
        try {
            if (channel == null) {
                long now = System.currentTimeMillis();
                if (now - lastAttempt < 15000) {
                    return;
                }
                lastAttempt = now;
                connect();
            }
            send(1, payload);
            lastPayload = payload;
        } catch (IOException e) {
            disconnect();
        }
    }

    private static String payload(EtudeConfig config) {
        String server = VersionShim.serverName();
        String details = server == null ? "In the menus"
                : config.showServer ? server : "Playing Minecraft";
        StringBuilder stateBuilder = new StringBuilder();
        if (config.showUsername) {
            stateBuilder.append(VersionShim.username());
        }
        StringBuilder versionPart = new StringBuilder();
        if (config.showLoader) {
            versionPart.append(loaderName());
        }
        if (config.showVersion) {
            if (!versionPart.isEmpty()) {
                versionPart.append(" ");
            }
            versionPart.append(dev.architectury.platform.Platform.getMinecraftVersion());
        }
        if (!versionPart.isEmpty()) {
            if (!stateBuilder.isEmpty()) {
                stateBuilder.append(" - ");
            }
            stateBuilder.append(versionPart);
        }
        String state = stateBuilder.toString();
        String asset = server == null ? "unknown" : VersionShim.dimensionAsset();
        String assetText = server == null ? "Etude" : VersionShim.dimensionName();
        return "{\"cmd\":\"SET_ACTIVITY\",\"args\":{\"pid\":" + ProcessHandle.current().pid()
                + ",\"activity\":{\"details\":\"" + escape(details) + "\""
                + (state.isEmpty() ? "" : ",\"state\":\"" + escape(state) + "\"")
                + ",\"timestamps\":{\"start\":" + START + "}"
                + ",\"assets\":{\"large_image\":\"" + asset + "\",\"large_text\":\""
                + escape(assetText) + "\",\"small_image\":\"etude\",\"small_text\":\"Etude\"}}},\"nonce\":\""
                + System.nanoTime() + "\"}";
    }

    private static String loaderName() {
        if (dev.architectury.platform.Platform.isNeoForge()) {
            return "NeoForge";
        }
        if (dev.architectury.platform.Platform.isFabric()) {
            return "Fabric";
        }
        return "Unknown";
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static void connect() throws IOException {
        for (Path path : socketPaths()) {
            if (!Files.exists(path)) {
                continue;
            }
            SocketChannel candidate = SocketChannel.open(StandardProtocolFamily.UNIX);
            try {
                candidate.connect(UnixDomainSocketAddress.of(path));
                channel = candidate;
                send(0, "{\"v\":1,\"client_id\":\"" + CLIENT_ID + "\"}");
                readFrame();
                lastPayload = "";
                return;
            } catch (IOException e) {
                candidate.close();
                channel = null;
            }
        }
        throw new IOException("Discord IPC socket not found");
    }

    private static List<Path> socketPaths() {
        List<Path> dirs = new ArrayList<>();
        String runtime = System.getenv("XDG_RUNTIME_DIR");
        if (runtime != null) {
            dirs.add(Path.of(runtime));
            dirs.add(Path.of(runtime, "app/com.discordapp.Discord"));
            dirs.add(Path.of(runtime, "snap.discord"));
        }
        dirs.add(Path.of("/tmp"));
        List<Path> paths = new ArrayList<>();
        for (Path dir : dirs) {
            for (int i = 0; i < 10; i++) {
                paths.add(dir.resolve("discord-ipc-" + i));
            }
        }
        return paths;
    }

    private static void send(int opcode, String json) throws IOException {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.allocate(8 + data.length).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(opcode).putInt(data.length).put(data).flip();
        while (buffer.hasRemaining()) {
            channel.write(buffer);
        }
    }

    private static void readFrame() throws IOException {
        ByteBuffer header = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        while (header.hasRemaining()) {
            if (channel.read(header) < 0) {
                throw new IOException("Discord IPC closed");
            }
        }
        int length = header.getInt(4);
        ByteBuffer body = ByteBuffer.allocate(length);
        while (body.hasRemaining()) {
            if (channel.read(body) < 0) {
                throw new IOException("Discord IPC closed");
            }
        }
    }

    private static synchronized void disconnect() {
        lastPayload = "";
        if (channel != null) {
            try {
                channel.close();
            } catch (IOException ignored) {
            }
            channel = null;
        }
    }
}
