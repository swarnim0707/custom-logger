package org.logger.sink;

import org.logger.core.LogMessage;

public interface Sink {
    void log(LogMessage message);
}