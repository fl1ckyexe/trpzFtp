package org.example.ftp.common.protocol;

public final class Responses {

    private Responses() {}

    public static FtpResponse ok(int code, String msg) {
        return FtpResponse.builder()
                .code(code)
                .message(msg)
                .build();
    }
}
