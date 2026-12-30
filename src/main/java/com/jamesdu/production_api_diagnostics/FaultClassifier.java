package com.jamesdu.production_api_diagnostics;

/**
 * Turns a raw outcome (an HTTP status code, or a timeout) into a FaultType.
 * Timeout is checked first: a timed-out call often has no status code at all.
 */
public class FaultClassifier {

    public FaultType classify(int statusCode, boolean timedOut) {
        if (timedOut) {
            return FaultType.TIMEOUT;
        }
        return switch (statusCode) {
            case 401 -> FaultType.AUTH_401;
            case 403 -> FaultType.FORBIDDEN_403;
            case 429 -> FaultType.RATE_LIMIT_429;
            case 500 -> FaultType.SERVER_500;
            default -> FaultType.UNKNOWN;
        };
    }
}
