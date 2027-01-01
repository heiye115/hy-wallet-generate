package com.hy.wallet.cli;

/** Thrown for invalid command-line input; the message is already localized. */
public class CliUsageException extends RuntimeException {
    public CliUsageException(String message) {
        super(message);
    }
}
