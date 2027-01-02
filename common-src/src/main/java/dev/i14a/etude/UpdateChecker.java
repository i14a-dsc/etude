package dev.i14a.etude;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class UpdateChecker {
    public record Update(String version, String url, long date) {
    }

    private static volatile Update available;
    private static volatile boolean checked;

    private UpdateChecker() {
    }

    public static Update available() {
        return available;
    }

    public static void checkAsync() {
        EtudeConfig config = EtudeConfig.get();
        if (!config.checkUpdates || checked) {
            return;
        }
        checked = true;
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        String channel = config.updateChannel == EtudeConfig.UpdateChannel.AUTO
                ? (EtudeMod.VERSION.contains("-indev") ? "indev"
                        : EtudeMod.VERSION.contains("-beta") ? "beta" : "release")
                : config.updateChannel.name().toLowerCase();
        java.util.List<String> urls = new java.util.ArrayList<>();
        urls.add(config.updateUrl.replace("version.json", "version-" + channel + ".json"));
        for (String fallback : FALLBACK_UPDATE_URLS) {
            String url = fallback.replace("version.json", "version-" + channel + ".json");
            if (!urls.contains(url)) {
                urls.add(url);
            }
        }
        check(client, urls, 0);
    }

    // Alternate update servers, tried in order when the main server
    // answers 4xx/5xx (or cannot be reached at all).
    private static final java.util.List<String> FALLBACK_UPDATE_URLS = java.util.List.of(
            EtudeConfig.LEGACY_UPDATE_URL);

    private static void check(HttpClient client, java.util.List<String> urls, int index) {
        String requestUrl = urls.get(index);
        HttpRequest request = HttpRequest.newBuilder(URI.create(requestUrl))
                .timeout(Duration.ofSeconds(10))
                .header("User-Agent", "Etude/" + EtudeMod.VERSION)
                .GET()
                .build();
        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) {
                        EtudeMod.LOGGER.warn("Etude update check failed: HTTP {} from {}",
                                response.statusCode(), requestUrl);
                        if (index + 1 < urls.size()) {
                            check(client, urls, index + 1);
                        }
                        return;
                    }
                    JsonObject json = new Gson().fromJson(response.body(), JsonObject.class);
                    String latest = json.get("version").getAsString();
                    String url = json.has("url") ? json.get("url").getAsString()
                            : "https://github.com/i14a-dsc/etude/releases";
                    long date = json.has("date") ? json.get("date").getAsLong() : 0;
                    if (isNewer(latest, EtudeMod.VERSION)) {
                        available = new Update(latest, url, date);
                        EtudeMod.LOGGER.info("Etude update available: {} (current {})", latest, EtudeMod.VERSION);
                    }
                })
                .exceptionally(error -> {
                    EtudeMod.LOGGER.warn("Etude update check failed for {}", requestUrl, error);
                    if (index + 1 < urls.size()) {
                        check(client, urls, index + 1);
                    }
                    return null;
                });
    }

    static boolean isNewer(String candidate, String current) {
        int[] a = parse(candidate);
        int[] b = parse(current);
        for (int i = 0; i < Math.max(a.length, b.length); i++) {
            int x = i < a.length ? a[i] : 0;
            int y = i < b.length ? b[i] : 0;
            if (x != y) {
                return x > y;
            }
        }
        return channelRank(candidate) > channelRank(current);
    }

    private static int channelRank(String version) {
        String v = version.toLowerCase();
        if (v.contains("-indev")) {
            return 0;
        }
        if (v.contains("-beta")) {
            return 1;
        }
        return 2;
    }

    private static int[] parse(String version) {
        String core = version.trim().replaceFirst("^v", "").split("[-+]")[0];
        String[] parts = core.split("\\.");
        int[] numbers = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                numbers[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                numbers[i] = 0;
            }
        }
        return numbers;
    }
}
