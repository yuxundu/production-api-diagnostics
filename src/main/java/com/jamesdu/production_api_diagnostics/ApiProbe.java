package com.jamesdu.production_api_diagnostics;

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
 */
public class ApiProbe {

    static final int MAX_SNIPPET_LENGTH = 200;
    private static final Duration TIMEOUT = Duration.ofSeconds(2);

    private final HttpClient client = HttpClient.newHttpClient();
    private final FaultClassifier classifier = new FaultClassifier();

    public DiagnosticResult probe(String url) {
        String requestId = UUID.randomUUID().toString();
        long startNanos = System.nanoTime();
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(TIMEOUT)
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return buildResult(requestId, response.statusCode(), false, elapsedMs(startNanos), response.body());
        } catch (HttpTimeoutException e) {
            return buildResult(requestId, 0, true, elapsedMs(startNanos), "");
        } catch (IOException e) {
            return buildResult(requestId, 0, false, elapsedMs(startNanos), String.valueOf(e));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return buildResult(requestId, 0, false, elapsedMs(startNanos), String.valueOf(e));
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
