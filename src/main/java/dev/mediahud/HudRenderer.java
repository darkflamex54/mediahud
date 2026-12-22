package dev.mediahud;

import dev.mediahud.core.Lrc;
import dev.mediahud.core.LyricsService;
import dev.mediahud.core.Protocol;
import dev.mediahud.core.Track;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

/** Draws the media card. Uses only fills and text, so it needs no textures. */
public final class HudRenderer {
    private static final int PAD = 6;
    private static final int ART_SIZE = 32;
    private static final int LINE = 10;

    /** Screen rectangle of the last drawn card, used for dragging. */
    public int left, top, width, height;

    private record Lyric(String text, int color) {}

    public void draw(GuiGraphicsExtractor g, Config c, Track t, int[] art, LyricsService lyrics) {
        Font font = Minecraft.getInstance().font;
        long now = System.currentTimeMillis();
        int w = c.width;
        List<Lyric> words = lyricLines(c, t, lyrics, font, w - PAD * 2, now);

        int h = PAD * 2 + ART_SIZE;
        if (c.showProgress && t.durationMs() > 0) h += 14;
        if (!words.isEmpty()) h += 4 + words.size() * LINE;

        float scale = (float) c.scale;
        width = Math.round(w * scale);
        height = Math.round(h * scale);
        left = (int) Math.round(c.x * Math.max(0, g.guiWidth() - width));
        top = (int) Math.round(c.y * Math.max(0, g.guiHeight() - height));

        g.pose().pushMatrix();
        g.pose().translate(left, top);
        g.pose().scale(scale, scale);

        int accent = Config.ACCENTS[c.accent];
        g.fill(0, 0, w, h, (c.opacity * 255 / 100) << 24 | 0x101014);
        g.fill(0, 0, 2, h, accent);

        int textX = PAD;
        if (c.showArt) {
            drawArt(g, art, PAD, PAD, accent);
            textX += ART_SIZE + PAD;
        }
        int textWidth = w - textX - PAD;
        scrolling(g, font, t.title(), textX, PAD + 1, textWidth, 0xFFFFFFFF, c.textShadow, now);
        scrolling(g, font, t.artist(), textX, PAD + 12, textWidth, 0xFFB8B8C0, c.textShadow, now);
        if (c.showSource) {
            String source = (t.playing() ? "" : "Paused - ") + t.sourceName();
            g.text(font, font.plainSubstrByWidth(source, textWidth), textX, PAD + 23, accent, c.textShadow);
        }

        int y = PAD + ART_SIZE;
        if (c.showProgress && t.durationMs() > 0) {
            long pos = t.positionAt(now);
            int barW = w - PAD * 2;
            g.fill(PAD, y + 4, PAD + barW, y + 6, 0x60FFFFFF);
            g.fill(PAD, y + 4, PAD + (int) (barW * pos / t.durationMs()), y + 6, accent);
            g.pose().pushMatrix();
            g.pose().translate(0, y + 8);
            g.pose().scale(0.75f, 0.75f);
            String end = time(t.durationMs());
            g.text(font, time(pos), Math.round(PAD / 0.75f), 0, 0xFFB8B8C0, c.textShadow);
            g.text(font, end, Math.round((w - PAD) / 0.75f) - font.width(end), 0, 0xFFB8B8C0, c.textShadow);
            g.pose().popMatrix();
            y += 14;
        }

        y += 4;
        for (Lyric line : words) {
            g.text(font, line.text(), PAD, y, line.color(), c.textShadow);
            y += LINE;
        }
        g.pose().popMatrix();
    }

    private List<Lyric> lyricLines(Config c, Track t, LyricsService service, Font font, int max, long now) {
        List<Lyric> out = new ArrayList<>();
        boolean wanted = c.lyricMode == 1 || (c.lyricMode == 0 && t.isAppleMusic());
        if (!wanted || service == null) return out;
        LyricsService.Result r = service.get(t);
        if (r.state() != LyricsService.State.FOUND) {
            String message = switch (r.state()) {
                case LOADING -> "Finding lyrics...";
                case ERROR -> "Lyrics unavailable";
                default -> "No synced lyrics";
            };
            out.add(new Lyric(message, 0xFF808088));
            return out;
        }
        int current = Lrc.indexAt(r.lines(), t.positionAt(now) + c.lyricOffsetMs);
        int around = c.lyricLines / 2;
        for (int i = current - around; i <= current + around; i++) {
            String text = i >= 0 && i < r.lines().size() ? r.lines().get(i).text() : "";
            if (i == current && text.isEmpty()) text = "...";
            if (font.width(text) > max) text = font.plainSubstrByWidth(text, max - font.width("...")) + "...";
            out.add(new Lyric(text, i == current ? Config.ACCENTS[c.accent] : 0xFF8C8C96));
        }
        return out;
    }

    private void drawArt(GuiGraphicsExtractor g, int[] art, int x, int y, int accent) {
        if (art == null) {
            g.fill(x, y, x + ART_SIZE, y + ART_SIZE, 0xFF2A2A32);
            // A simple music note.
            g.fill(x + 18, y + 7, x + 20, y + 23, accent);
            g.fill(x + 20, y + 7, x + 24, y + 11, accent);
            g.fill(x + 12, y + 20, x + 18, y + 25, accent);
            return;
        }
        int n = Protocol.ART;
        for (int row = 0; row < n; row++) {
            int start = 0;
            for (int col = 1; col <= n; col++) {
                if (col == n || art[row * n + col] != art[row * n + start]) {
                    g.fill(x + start, y + row, x + col, y + row + 1, art[row * n + start]);
                    start = col;
                }
            }
        }
    }

    /** Text that does not fit slides from side to side. */
    private void scrolling(GuiGraphicsExtractor g, Font font, String text, int x, int y, int max,
                           int color, boolean shadow, long now) {
        int over = font.width(text) - max;
        if (over <= 0) {
            g.text(font, text, x, y, color, shadow);
            return;
        }
        // Show the longest piece that fits, stepping one character at a time.
        int last = 0;
        while (last < text.length() && font.width(text.substring(last)) > max) last++;
        int hold = 5;
        int step = (int) ((now / 250) % (last + hold * 2));
        int from = Math.max(0, Math.min(last, step - hold));
        g.text(font, font.plainSubstrByWidth(text.substring(from), max), x, y, color, shadow);
    }

    private static String time(long ms) {
        long s = ms / 1000;
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }
}
