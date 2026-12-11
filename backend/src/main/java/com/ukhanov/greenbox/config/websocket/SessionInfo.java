package com.ukhanov.greenbox.config.websocket;

class SessionInfo {
    private final String sessionId;
    private final String host;
    private final String username;
    private final String hash;

    public String getSessionId() {
        return sessionId;
    }

    public String getHost() {
        return host;
    }

    public String getUsername() {
        return username;
    }

    public String getHash() {
        return hash;
    }

    public SessionInfo(String sessionId, String host, String username, String hash) {
        this.sessionId = sessionId;
        this.host = host;
        this.username = username;
        this.hash = hash;
    }
}

