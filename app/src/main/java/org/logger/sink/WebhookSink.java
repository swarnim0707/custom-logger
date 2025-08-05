package org.logger.sink;

import org.logger.core.LogLevel;
import org.logger.core.LogMessage;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.EnumSet;
import java.util.Set;

public class WebhookSink implements Sink {
    private final URL endpoint;
    private final Set<LogLevel> levels;
    private final DateTimeFormatter formatter;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    public WebhookSink(String endpointUrl, String formatPattern, Set<LogLevel> levels,
                       int connectTimeoutMs, int readTimeoutMs) throws Exception {
        this.endpoint = new URL(endpointUrl);
        this.levels = EnumSet.copyOf(levels);
        this.formatter = DateTimeFormatter.ofPattern(formatPattern);
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
    }

    @Override
    public void log(LogMessage msg) {
        if (!levels.contains(msg.getLevel())) return;

        String payload = String.format(
                "{\"timestamp\":\"%s\", \"level\":\"%s\", \"namespace\":\"%s\", \"message\":\"%s\"}",
                msg.getTimestamp().format(formatter),
                msg.getLevel(),
                msg.getNamespace(),
                msg.getContent().replace("\"", "\\\"")
        );

        try {
            HttpURLConnection conn = (HttpURLConnection) endpoint.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(connectTimeoutMs);
            conn.setReadTimeout(readTimeoutMs);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes());
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            if (responseCode >= 400) {
                System.err.printf("WebhookSink error %d: %s%n", responseCode, conn.getResponseMessage());
            }

            conn.disconnect();
        } catch (Exception e) {
            System.err.println("Failed to send log to webhook: " + e.getMessage());
        }
    }
}