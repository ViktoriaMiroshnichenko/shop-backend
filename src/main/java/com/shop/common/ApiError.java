package com.shop.common;

import java.time.Instant;

/**
 * Unified response body for errors.
 */
public record ApiError(Instant timestamp, int status, String error, String message) {
}
