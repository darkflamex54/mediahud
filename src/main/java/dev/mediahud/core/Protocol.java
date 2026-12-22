package dev.mediahud.core;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Parses the lines printed by mediahud-bridge.ps1. */
public final class Protocol {
    public static final int ART = 32;

    private Protocol() {}

    private static String text(String b64) {
        return new String(Base64.getDecoder().decode(b64), StandardCharsets.UTF_8).trim();
    }

    /** Returns null if the line is not a valid track line. */
    public static Track track(String line, long now) {
        String[] f = line.split("\t", -1);
        if (f.length != 9 || !f[0].equals("S")) return null;
        try {
            String app = text(f[2]), title = text(f[3]), artist = text(f[4]), album = text(f[5]);
            // Apple Music for Windows reports the artist as "Artist \u2014 Album".
            if (app.toLowerCase(java.util.Locale.ROOT).contains("applemusic")) {
                int dash = artist.indexOf(" \u2014 ");
                if (dash > 0) {
                    if (album.isEmpty()) album = artist.substring(dash + 3).trim();
                    artist = artist.substring(0, dash).trim();
                }
            }
            if (title.isEmpty()) return null;
            boolean playing = f[1].equals("Playing");
            long position = Long.parseLong(f[6]);
            long age = Long.parseLong(f[8]);
            if (playing) position += age;
            return new Track(playing, app, title, artist, album, position, Long.parseLong(f[7]), now);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Returns ART x ART pixels as ARGB, or null if the line is not valid artwork. */
    public static int[] art(String line) {
        if (!line.startsWith("A\t")) return null;
        try {
            byte[] b = Base64.getDecoder().decode(line.substring(2));
            if (b.length != ART * ART * 3) return null;
            int[] px = new int[ART * ART];
            for (int i = 0; i < px.length; i++) {
                px[i] = 0xFF000000 | (b[i * 3] & 0xFF) << 16 | (b[i * 3 + 1] & 0xFF) << 8 | (b[i * 3 + 2] & 0xFF);
            }
            return px;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
