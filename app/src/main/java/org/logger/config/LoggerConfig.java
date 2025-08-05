package org.logger.config;

import org.logger.core.LogLevel;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

public class LoggerConfig {
    private final Properties props = new Properties();
    private final List<String> sinks;

    public LoggerConfig(String configFile) {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(configFile)) {
            if (in == null) throw new RuntimeException("Config file not found: " + configFile);
            props.load(in);
            sinks = getSinkTypes();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config: " + e.getMessage());
        }
    }

    // Getter methods to read config details from the config file

    public String getTimestampFormat() {
        return props.getProperty("ts_format", "dd-MM-yyyy HH:mm:ss");
    }

    public LogLevel getLogLevel() {
        return LogLevel.valueOf(props.getProperty("log_level", "INFO"));
    }

    public List<String> getSinkTypes() {
        String raw = props.getProperty("sink_type", "FILE");
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(String::toUpperCase)
                .collect(Collectors.toList());
    }

    public String getFileLocation() {
        return props.getProperty("file_location", "logs/app.log");
    }

    public long getMaxFileSizeBytes() {
        return Long.parseLong(props.getProperty("max_file_size_bytes", "1048576")); // default 1MB
    }

    public int getMaxBackupFiles() {
        return Integer.parseInt(props.getProperty("max_backup_files", "2")); // default 1MB
    }

    public String getWebhookUrl() {
        return props.getProperty("webhook_url");
    }

    public int getWebhookConnectTimeoutMs() {
        return Integer.parseInt(props.getProperty("webhook_connect_timeout_ms", "2000"));
    }

    public int getWebhookReadTimeoutMs() {
        return Integer.parseInt(props.getProperty("webhook_read_timeout_ms", "5000"));
    }

    public LogLevel getWebhookLogLevel() {
        String lvl = props.getProperty("webhook_log_level");
        return (lvl != null ? LogLevel.valueOf(lvl) : getLogLevel());
    }
}
