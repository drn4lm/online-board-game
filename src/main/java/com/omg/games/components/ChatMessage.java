package com.omg.games.components;

public class ChatMessage
{
  private String m_sUsername;
  private String m_sMessage;
  private String m_sRoomName;
  private long   m_timestamp;

  public ChatMessage(String sUsername, String sMessage, String sRoomName)
  {
    m_sUsername = sUsername;
    m_sMessage  = sMessage;
    m_sRoomName = sRoomName;
    m_timestamp = System.currentTimeMillis();
  }

  public String getUsername()
  {
    return m_sUsername;
  }

  public String getMessage()
  {
    return m_sMessage;
  }

  public String getRoomName()
  {
    return m_sRoomName;
  }

  public long getTimestamp()
  {
    return m_timestamp;
  }

  @Override
  public String toString()
  {
    return String.format("[%s] %s: %s", m_sRoomName, m_sUsername, m_sMessage);
  }

}
