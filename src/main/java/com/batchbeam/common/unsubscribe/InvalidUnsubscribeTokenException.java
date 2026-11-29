package com.batchbeam.common.unsubscribe;

/** The unsubscribe link token is malformed, altered, from another secret or missing a claim. */
public class InvalidUnsubscribeTokenException extends RuntimeException {
    public InvalidUnsubscribeTokenException(Throwable cause) {
        super("Invalid unsubscribe token", cause);
    }
}
