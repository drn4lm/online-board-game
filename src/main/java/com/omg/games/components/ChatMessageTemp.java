package com.omg.games.components;

public class ChatMessageTemp {
    private String m_sUsername;
    private String m_sMessage;

    public ChatMessageTemp(String sUsername, String sMessage) {
        this.m_sUsername = sUsername;
        this.m_sMessage = sMessage;
    }

    public String getUsername() {
        return m_sUsername;
    }

    public String getMessage() {
        return m_sMessage;
    }

    @Override
    public String toString() {
        return String.format("%s: %s", m_sUsername, m_sMessage);
    }
}
