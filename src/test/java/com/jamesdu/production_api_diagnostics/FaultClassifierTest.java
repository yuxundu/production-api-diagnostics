package com.jamesdu.production_api_diagnostics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FaultClassifierTest {

    private final FaultClassifier classifier = new FaultClassifier();

    @Test
    void status401IsAuth() {
        assertEquals(FaultType.AUTH_401, classifier.classify(401, false));
    }

    @Test
    void status403IsForbidden() {
        assertEquals(FaultType.FORBIDDEN_403, classifier.classify(403, false));
    }

    @Test
    void status429IsRateLimit() {
        assertEquals(FaultType.RATE_LIMIT_429, classifier.classify(429, false));
    }

    @Test
    void status500IsServerError() {
        assertEquals(FaultType.SERVER_500, classifier.classify(500, false));
    }

    @Test
    void timeoutBeatsStatusCode() {
        assertEquals(FaultType.TIMEOUT, classifier.classify(0, true));
    }
}
