package com.jamesdu.production_api_diagnostics;

/**
 * The kinds of faults this tool knows how to classify.
 * Each name pairs the fault with its HTTP status code.
 */
public enum FaultType {
    AUTH_401,
    FORBIDDEN_403,
    RATE_LIMIT_429,
    SERVER_500,
    TIMEOUT,
    UNKNOWN
}
