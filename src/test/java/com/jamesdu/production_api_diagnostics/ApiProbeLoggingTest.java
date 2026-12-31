package com.jamesdu.production_api_diagnostics;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiProbeLoggingTest {

    @Test
    void failedProbeLogsItsRequestId() {
        Logger logger = (Logger) LoggerFactory.getLogger(ApiProbe.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            // Port 1 on localhost is closed: the call fails at once, no external network.
            DiagnosticResult result = new ApiProbe().probe("http://127.0.0.1:1/");
            assertEquals(FaultType.UNKNOWN, result.faultType());
            boolean logged = appender.list.stream()
                    .anyMatch(event -> result.requestId().equals(event.getMDCPropertyMap().get("requestId")));
            assertTrue(logged, "expected at least one log event carrying the requestId in its MDC");
        } finally {
            logger.detachAppender(appender);
        }
    }
}
