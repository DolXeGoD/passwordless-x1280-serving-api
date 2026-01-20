package com.x1280.passwordless_serving_server.constant;

public enum PasswordlessApiUrl {
    IS_AP("/ap/rest/auth/isAp"),
    JOIN_AP("/ap/rest/auth/joinAp"),
    GET_TOKEN("/ap/rest/auth/getTokenForOneTime"),
    GET_SP("/ap/rest/auth/getSp"),
    CHECK_RESULT("/ap/rest/auth/result"),
    CANCEL("/ap/rest/auth/cancel"),
    WITHDRAWAL_AP("/ap/rest/auth/withdrawalAp");

    private final String path;

    PasswordlessApiUrl(String path) {
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}
