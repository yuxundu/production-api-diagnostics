package com.jamesdu.production_api_diagnostics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.UUID;

/**
 * Calls an HTTP endpoint once and records what happened as a DiagnosticResult:
 * a fresh request ID, how long the call took, the status code, the first
 * 200 characters of the response body, and the classified fault type.
 * Every step is logged with the request ID held in the MDC, so all log lines
 * belonging to one call can be pulled together by that ID.
 */
public class ApiProbe {

    static final int MAX_SNIPPET_LENGTH = 200;
    private static final Duration TIMEOUT = Duration.ofSeconds(2);
    private static final Logger log = LoggerFactory.getLogger(ApiProbe.class);

    private final HttpClient client = HttpClient.newHttpClient();
    private final FaultClassifier classifier = new FaultClassifier();

    public DiagnosticResult probe(String url) {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        long startNanos = System.nanoTime();
        try {
            log.info("Probe started: url={}", url);
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(TIMEOUT)
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            long durationMs = elapsedMs(startNanos);
            DiagnosticResult result = buildResult(requestId, response.statusCode(), false, durationMs, response.body());
            log.info("Probe finished: status={} durationMs={} faultType={}",
                    response.statusCode(), durationMs, result.faultType());
            return result;
        } catch (HttpTimeoutException e) {
            long durationMs = elapsedMs(startNanos);
            DiagnosticResult result = buildResult(requestId, 0, true, durationMs, "");
            log.warn("Probe timed out after {} ms: faultType={}", durationMs, result.faultType());
            return result;
        } catch (IOException e) {
            long durationMs = elapsedMs(startNanos);
            DiagnosticResult result = buildResult(requestId, 0, false, durationMs, String.valueOf(e));
            log.warn("Probe failed after {} ms: {}", durationMs, e.toString());
            return result;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            long durationMs = elapsedMs(startNanos);
            DiagnosticResult result = buildResult(requestId, 0, false, durationMs, String.valueOf(e));
            log.warn("Probe interrupted after {} ms", durationMs);
            return result;
        } finally {
            MDC.remove("requestId");
        }
    }

    /**
     * Assembles one diagnosis record. Package-private so tests can check the
     * snippet truncation and the timeout rule without any network call.
     */
    DiagnosticResult buildResult(String requestId, int statusCode, boolean timedOut, long durationMs, String body) {
        String snippet = body == null ? "" : body.substring(0, Math.min(body.length(), MAX_SNIPPET_LENGTH));
        FaultType faultType = classifier.classify(statusCode, timedOut);
        return new DiagnosticResult(requestId, faultType, statusCode, durationMs, snippet);
    }

    private long elapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }
}
