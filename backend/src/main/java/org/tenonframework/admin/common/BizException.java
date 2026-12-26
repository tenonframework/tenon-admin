package org.tenonframework.admin.common;

/**
 * Business exception carrying an HTTP status and a user-facing message.
 */
public class BizException extends RuntimeException {

    private final int status;

    public BizException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
