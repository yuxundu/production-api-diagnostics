package com.jamesdu.production_api_diagnostics;

/**
 * Demo entry point: probes three public test endpoints on httpbin.org and
 * prints one diagnosis per call, so the classification can be checked by eye.
 * Expected: 401 -> AUTH_401, 500 -> SERVER_500, delay/3 -> TIMEOUT.
 */
public class ProbeDemo {

    public static void main(String[] args) {
        ApiProbe probe = new ApiProbe();
        String[] urls = {
                "https://httpbin.org/status/401",
                "https://httpbin.org/status/500",
                "https://httpbin.org/delay/3"
        };
        for (String url : urls) {
            DiagnosticResult result = probe.probe(url);
            System.out.println(url + " -> " + result);
        }
    }
}
