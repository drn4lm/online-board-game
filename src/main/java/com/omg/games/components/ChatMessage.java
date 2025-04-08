package com.omg.games.components;

/**
 * Represents a chat message with the sender's username and message content.
 *
 * @version 1.0.0
 */
class ChatMessage {
    private String m_sUsername;
    private String m_sMessage;

    /**
     * Constructor to initialize a ChatMessage.
     *
     * @param sUsername The username of the message sender.
     * @param sMessage  The content of the message.
     */
    public ChatMessage(String sUsername, String sMessage) {
        m_sUsername = sUsername;
        m_sMessage = sMessage;
    }

    /**
     * Gets the username of the message sender.
     *
     * @return The sender's username.
     */
    public String getUsername() {
        return m_sUsername;
    }

    /**
     * Gets the content of the chat message.
     *
     * @return The message content.
     */
    public String getMessage() {
        return m_sMessage;
    }

    @Override
    public String toString() {
        return String.format("%s: %s", m_sUsername, m_sMessage);
    }
}
