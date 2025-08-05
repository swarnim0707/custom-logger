package org.logger.core;

import org.logger.sink.Sink;

import java.util.ArrayList;
import java.util.List;

public class Logger {
    private final List<Sink> sinks = new ArrayList<>();

    public void registerSink(Sink sink) {
        sinks.add(sink);
    }

    public void log(String content, LogLevel level, String namespace) {
        LogMessage message = new LogMessage(content, level, namespace);
        for(Sink sink: sinks) {
            sink.log(message);
        }
    }
}