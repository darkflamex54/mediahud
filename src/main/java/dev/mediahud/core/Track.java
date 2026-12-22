package dev.mediahud.core;

/** One reading of what is playing. Times are in milliseconds. */
public record Track(boolean playing, String app, String title, String artist, String album,
                    long positionMs, long durationMs, long readAt) {

    public boolean isAppleMusic() {
        return app.toLowerCase(java.util.Locale.ROOT).contains("applemusic");
    }

    /** Position now, moved forward from the last reading while playing. */
    public long positionAt(long now) {
        long p = positionMs + (playing ? Math.max(0, now - readAt) : 0);
        if (durationMs > 0) p = Math.min(p, durationMs);
        return Math.max(0, p);
    }

    public String key() {
        return title + "\n" + artist + "\n" + album;
    }

    public String sourceName() {
        String a = app.toLowerCase(java.util.Locale.ROOT);
        if (isAppleMusic()) return "Apple Music";
        if (a.contains("spotify")) return "Spotify";
        if (a.contains("chrome")) return "Chrome";
        if (a.contains("msedge")) return "Edge";
        if (a.contains("firefox") || a.startsWith("308046b0af4a39cb")) return "Firefox";
        if (a.contains("brave")) return "Brave";
        if (a.contains("opera")) return "Opera";
        return "Media";
    }
}
