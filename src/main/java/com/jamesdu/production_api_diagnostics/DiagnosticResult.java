package com.jamesdu.production_api_diagnostics;

/**
 * One diagnosis result: which request, what went wrong, how long it took.
 * responseSnippet keeps only the first part of the response body,
 * so logs and reports stay small.
 */
public record DiagnosticResult(
        String requestId,
        FaultType faultType,
        int statusCode,
        long durationMs,
        String responseSnippet
) {
}
