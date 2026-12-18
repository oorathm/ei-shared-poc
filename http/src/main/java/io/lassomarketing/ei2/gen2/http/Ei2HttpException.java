package io.lassomarketing.ei2.gen2.http;

public class Ei2HttpException extends RuntimeException {
    private final String code;
    private final boolean retryable;
    private final int httpStatus;

    public Ei2HttpException(String code, String message, boolean retryable, int httpStatus) {
        super(message);
        this.code = code;
        this.retryable = retryable;
        this.httpStatus = httpStatus;
    }

    public String code() { return code; }
    public boolean retryable() { return retryable; }
    public int httpStatus() { return httpStatus; }
}
