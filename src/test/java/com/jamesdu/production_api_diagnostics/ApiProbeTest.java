package com.jamesdu.production_api_diagnostics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiProbeTest {

    private final ApiProbe probe = new ApiProbe();

    @Test
    void longBodyIsTruncatedTo200Chars() {
        DiagnosticResult result = probe.buildResult("req-1", 500, false, 12, "x".repeat(300));
        assertEquals(ApiProbe.MAX_SNIPPET_LENGTH, result.responseSnippet().length());
        assertEquals(FaultType.SERVER_500, result.faultType());
    }

    @Test
    void shortBodyIsKeptAsIs() {
        DiagnosticResult result = probe.buildResult("req-2", 401, false, 5, "oops");
        assertEquals("oops", result.responseSnippet());
        assertEquals(FaultType.AUTH_401, result.faultType());
    }

    @Test
    void timeoutResultIsTimeoutWithStatusZero() {
        DiagnosticResult result = probe.buildResult("req-3", 0, true, 2000, "");
        assertEquals(FaultType.TIMEOUT, result.faultType());
        assertEquals(0, result.statusCode());
    }
}
