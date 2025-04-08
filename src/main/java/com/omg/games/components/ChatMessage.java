package com.omg.games.components;

import java.time.LocalDateTime; /**
 * Represents a chat message with the sender's username, message content, timestamp, and optional
 * content flags.
 *
 * @version 1.0.0
 */
public class ChatMessage
{
  private String m_sUsername;
  private String m_sMessage;
  private LocalDateTime m_sTimestamp;
  private ChatFlag m_sFlag;

  /**
   * Constructor to initialize a ChatMessage.
   *
   * @param sUsername The username of the message sender.
   * @param sMessage  The content of the message.
   */
  public ChatMessage(String sUsername, String sMessage)
  {
    m_sUsername = sUsername;
    m_sMessage  = sMessage;
    m_sTimestamp = LocalDateTime.now();
    m_sFlag = ChatFlag.NONE;
  }

  /**
   * Gets the username of the message sender.
   *
   * @return The sender's username.
   */
  public String getUsername()
  {
    return m_sUsername;
  }

  /**
   * Gets the content of the chat message.
   *
   * @return The message content.
   */
  public String getMessage()
  {
    return m_sMessage;
  }

  public void setM_sMessage(String message) {
    this.m_sMessage = message;
  }

  /**
   * Gets the timestamp of the chat message.
   *
   * @return The timestamp.
   */
  public LocalDateTime getM_sTimestamp() { return m_sTimestamp; }

  /**
   * Modifies message flags to indicate bad behaviour.
   *
   * @param flag the flag assigned to the message
   */
  public void setM_sFlag(ChatFlag flag) { m_sFlag = flag; }

  /**
   * Gets any flag applied to a message
   *
   * @return flag
   */
  public ChatFlag getM_sFlag() { return m_sFlag; }

  @Override
  public String toString()
  {
    return String.format("%s: %s", m_sUsername, m_sMessage);
  }
}
