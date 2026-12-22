package dev.mediahud.core;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Synced lyrics in LRC format. */
public final class Lrc {
    public record Line(long timeMs, String text) {}

    private static final Pattern STAMP = Pattern.compile("\\[(\\d{1,3}):(\\d{2})(?:[.:](\\d{1,3}))?]");

    private Lrc() {}

    public static List<Line> parse(String lrc) {
        List<Line> lines = new ArrayList<>();
        for (String raw : lrc.split("\n")) {
            Matcher m = STAMP.matcher(raw);
            List<Long> times = new ArrayList<>();
            int end = 0;
            while (m.find() && m.start() == end) {
                String frac = m.group(3) == null ? "" : m.group(3);
                long ms = Long.parseLong((frac + "000").substring(0, 3));
                times.add(Long.parseLong(m.group(1)) * 60000 + Long.parseLong(m.group(2)) * 1000 + ms);
                end = m.end();
            }
            String text = raw.substring(end).trim();
            for (long t : times) lines.add(new Line(t, text));
        }
        lines.sort(java.util.Comparator.comparingLong(Line::timeMs));
        return lines;
    }

    /** Index of the line being sung, or -1 before the first line. */
    public static int indexAt(List<Line> lines, long ms) {
        int lo = 0, hi = lines.size() - 1, found = -1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (lines.get(mid).timeMs() <= ms) {
                found = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return found;
    }
}
