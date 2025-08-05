package org.logger.core;

import java.time.LocalDateTime;

public class LogMessage {
    private final String content;
    private final LogLevel level;
    private final String namespace;
    private final LocalDateTime timestamp;

    public LogMessage(String content, LogLevel level, String namespace) {
        this.content = content;
        this.level = level;
        this.namespace = namespace;
        this.timestamp = LocalDateTime.now();
    }

    public String getContent() { return content; }
    public LogLevel getLevel() { return level; }
    public String getNamespace() { return namespace; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
