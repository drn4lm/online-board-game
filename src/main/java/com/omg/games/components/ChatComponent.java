package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;

import java.util.List;
import java.io.IOException;
import java.util.ArrayList;

/**
 * The ChatComponent class is responsible for managing the chat system in the
 * game. It handles sending and receiving messages, room management, and message
 * logging.
 *
 * @version 1.0.0
 */
public class ChatComponent extends AbstractGameComponent
{
  /**
   * Stores a log of chat messages along with the usernames of their senders. Each
   * entry in the log contains the sender's username and their message.
   */
  private List<ChatMessage> m_MessageLog;

  /**
   * Initializes the ChatComponent with an empty message log.
   */
  public ChatComponent(GameFramework gameFramework)
  {
    super(gameFramework);

    m_MessageLog = new ArrayList<>();

    setUpdateRateMilliseconds(512);
  }

  /**
   * Logs a chat message sent by a specific user.
   *
   * @param sUsername The username of the sender.
   * @param sMessage  The content of the chat message.
   */
  public void logMessage(String sUsername, String sMessage)
  {
    m_MessageLog.add(new ChatMessage(sUsername, sMessage));
  }

  /**
   * Retrieves the log of all chat messages for reference or moderation.
   *
   * @return List of all logged chat messages.
   */
  public List<ChatMessage> getMessageLog()
  {
    return new ArrayList<>(m_MessageLog); // Return a (shallow?) copy for data integrity.
  }

  @Override
  public void update()
  {
  }

  /**
   * Sends a chat message to the server for broadcasting to all connected clients.
   * 
   * @param sUsername The username of the sender.
   * @param sMessage  The content of the chat message.
   */

  public void sendMessage(String sUsername, String sMessage) {
    // Send the message to the server for broadcasting.
    try{
      ChatMessage message = new ChatMessage(sUsername, sMessage); // Create a new ChatMessage object.
      String jsonMessage = message.toString(); // Convert the ChatMessage object to a JSON string. 
      // TODO: Send the JSON message to the server.
    }catch (IOException e){
      e.printStackTrace();
    }
  }

  /**
   * Processes incoming messages from the server and logs them in the message log.
   * 
   * @param jsonMessage The incoming message from the server in JSON format.
   */
  public void receiveMessage(String jsonMessage) {
    // Parse the JSON message and log it.
  }
}

/**
 * Represents a chat message with the sender's username and message content.
 *
 * @version 1.0.0
 */
class ChatMessage
{
  private String m_sUsername;
  private String m_sMessage;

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

  @Override
  public String toString()
  {
    return String.format("%s: %s", m_sUsername, m_sMessage);
  }
}
