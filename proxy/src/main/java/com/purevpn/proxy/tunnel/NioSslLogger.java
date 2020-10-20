package com.purevpn.proxy.tunnel;

/**
 * Bridge for your logging library.
 */
public interface NioSslLogger {
    /**
     * @return Is logging at level debug enabled?
     */
    boolean logDebugs();

    /**
     * Log if at level debug are higher.
     *
     * @param message The log message.
     */
    void debug(String message);

    /**
     * Log if at level error are higher.
     *
     * @param message The log message.
     */
    void error(String message);

    /**
     * Log if at level error are higher.
     *
     * @param message   The log message.
     * @param exception An exception to include with the given message.
     */
    void error(String message, Throwable exception);
}