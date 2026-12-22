package dev.mediahud.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Looks up synced lyrics on lrclib.net in the background. */
public final class LyricsService {
    public enum State { LOADING, FOUND, NONE, ERROR }

    public record Result(State state, List<Lrc.Line> lines, long at) {}

    private static final long RETRY_MS = 30_000;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private final Map<String, Result> cache = new ConcurrentHashMap<>();

    /** Never blocks. Starts a lookup the first time a song is seen. */
    public Result get(Track t) {
        String key = t.key();
        Result r = cache.get(key);
        long now = System.currentTimeMillis();
        if (r == null || (r.state() == State.ERROR && now - r.at() > RETRY_MS)) {
            if (cache.size() > 200) cache.clear();
            r = new Result(State.LOADING, List.of(), now);
            cache.put(key, r);
            Thread thread = new Thread(() -> cache.put(key, fetch(t)), "mediahud-lyrics");
            thread.setDaemon(true);
            thread.start();
        }
        return r;
    }

    private Result fetch(Track t) {
        long now = System.currentTimeMillis();
        try {
            double seconds = t.durationMs() / 1000.0;
            String body = search(t.title(), t.artist());
            if (body == null) return new Result(State.ERROR, List.of(), now);
            String lrc = pick(body, seconds);
            String shorter = cleanTitle(t.title());
            if (lrc == null && !shorter.equals(t.title())) {
                body = search(shorter, t.artist());
                if (body != null) lrc = pick(body, seconds);
            }
            List<Lrc.Line> lines = lrc == null ? List.of() : Lrc.parse(lrc);
            return new Result(lines.isEmpty() ? State.NONE : State.FOUND, lines, now);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new Result(State.ERROR, List.of(), now);
        } catch (Exception e) {
            return new Result(State.ERROR, List.of(), now);
        }
    }

    /** Returns the response body, or null if the server refused. */
    private String search(String title, String artist) throws java.io.IOException, InterruptedException {
        String query = "track_name=" + enc(title) + "&artist_name=" + enc(artist);
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://lrclib.net/api/search?" + query))
                .header("User-Agent", "MediaHUD/1.0 (Minecraft mod)")
                .timeout(Duration.ofSeconds(15))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200 ? response.body() : null;
    }

    /** "Song (feat. X) - Remastered" becomes "Song". */
    public static String cleanTitle(String title) {
        String s = title.replaceAll("(?i)\\s*[(\\[](feat|ft|with)\\b[^)\\]]*[)\\]]", "")
                .replaceAll("(?i)\\s+-\\s+[^-]*remaster[^-]*$", "").trim();
        return s.isEmpty() ? title : s;
    }

    /** Picks the synced result whose length is closest to the song's. */
    static String pick(String json, double seconds) {
        String best = null;
        double bestGap = Double.MAX_VALUE;
        for (JsonElement e : JsonParser.parseString(json).getAsJsonArray()) {
            JsonObject o = e.getAsJsonObject();
            if (!o.has("syncedLyrics") || o.get("syncedLyrics").isJsonNull()) continue;
            double gap = seconds > 0 && o.has("duration") && !o.get("duration").isJsonNull()
                    ? Math.abs(o.get("duration").getAsDouble() - seconds) : 0;
            // A very different length means a different edit, and the timing would be wrong.
            if (gap > 5 || gap >= bestGap) continue;
            bestGap = gap;
            best = o.get("syncedLyrics").getAsString();
        }
        return best;
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
