package dev.mediahud;

import dev.mediahud.core.Protocol;
import dev.mediahud.core.Track;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Runs the PowerShell helper and keeps the latest track. */
public final class MediaBridge {
    private volatile Track track;
    private volatile int[] art;
    private volatile String problem;
    private volatile Process process;
    private BufferedWriter commands;

    public Track track() { return track; }
    public int[] art() { return art; }
    public String problem() { return problem; }

    public void start(String preferredSource) {
        if (!System.getProperty("os.name", "").startsWith("Windows")) {
            problem = "Media HUD only works on Windows";
            return;
        }
        try (InputStream in = MediaBridge.class.getResourceAsStream("/mediahud-bridge.ps1")) {
            Path script = Files.createTempFile("mediahud-bridge", ".ps1");
            script.toFile().deleteOnExit();
            Files.copy(in, script, StandardCopyOption.REPLACE_EXISTING);
            process = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive",
                    "-ExecutionPolicy", "Bypass", "-File", script.toString())
                    .redirectError(ProcessBuilder.Redirect.DISCARD)
                    .start();
            commands = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
            Thread reader = new Thread(this::read, "mediahud-bridge");
            reader.setDaemon(true);
            reader.start();
            Runtime.getRuntime().addShutdownHook(new Thread(process::destroy));
            send("pref " + preferredSource);
        } catch (Exception e) {
            problem = "Media HUD could not start PowerShell";
            System.err.println("[mediahud] " + e);
        }
    }

    private void read() {
        try (BufferedReader out = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = out.readLine()) != null) {
                if (line.startsWith("S\t")) {
                    Track t = Protocol.track(line, System.currentTimeMillis());
                    track = t;
                } else if (line.startsWith("A\t")) {
                    int[] pixels = Protocol.art(line);
                    if (pixels != null) art = pixels;
                } else if (line.equals("C")) {
                    art = null;
                } else if (line.equals("N")) {
                    track = null;
                } else if (line.startsWith("E\t")) {
                    System.err.println("[mediahud] helper error (base64): " + line.substring(2));
                    problem = "Windows media info is unavailable, see the game log";
                }
            }
        } catch (Exception e) {
            System.err.println("[mediahud] " + e);
        }
        track = null;
        if (problem == null) problem = "Media HUD helper stopped, restart the game";
    }

    public synchronized void send(String command) {
        if (commands == null) return;
        try {
            commands.write(command);
            commands.newLine();
            commands.flush();
        } catch (Exception e) {
            System.err.println("[mediahud] " + e);
        }
    }
}
