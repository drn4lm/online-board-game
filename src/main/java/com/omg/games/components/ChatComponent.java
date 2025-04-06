package com.omg.games.components;//package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.log.Log;
import com.omg.network.TransmitMode;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import org.json.JSONObject;
import org.json.JSONException;

/**
 * The ChatComponent class is responsible for managing the chat system in the
 * game. It handles sending and receiving messages, room management, and message
 * logging.
 *
 * @version 1.0.0
 */
public class ChatComponent extends AbstractGameComponent {
  /**
   * Stores a log of chat messages along with the usernames of their senders. Each
   * entry in the log contains the sender's username and their message.
   */
  private List<ChatMessage> m_MessageLog;
  GameFramework gameFramework;
  private Set<String> bannedWords;

  /**
   * Initializes the ChatComponent with an empty message log.
   */
  public ChatComponent(GameFramework gameFramework) {
    super(gameFramework);

    m_MessageLog = new ArrayList<>();

    setUpdateRateMilliseconds(512);

    if (bannedWords == null || bannedWords.isEmpty()) {  // Check if the bannedWords set is empty before reading
      this.bannedWords = readFile("src/main/resources/bad-words.txt");
    }
  }

  
  /**
   * Logs a chat message sent by a specific user.
   *
   * @param sUsername The username of the sender.
   * @param sMessage  The content of the chat message.
   */
  public void logMessage(String sUsername, String sMessage) {
    m_MessageLog.add(new ChatMessage(sUsername, sMessage));
  }

  /**
   * Retrieves the log of all chat messages for reference or moderation.
   *
   * @return List of all logged chat messages.
   */
  public List<ChatMessage> getMessageLog() {
    return new ArrayList<>(m_MessageLog); // Return a (shallow?) copy for data integrity.
  }

  /*
   * Clears the chat log.
   */
  public void clearMessageLog()
  {
    m_MessageLog.clear();
  }

  @Override
  public void update() {
  }

  /**
   * Sends a chat message to the server for broadcasting to all connected clients.
   * 
   * @param messageContent  The content of the chat message.
   * - sendMessage originally only took messageContent as a String, but now it takes a Map<String, Object> and i just pass in the entire map into the function
   * Map.of(
            "action", "chat",
            "username", "player1",
            "message", messageContent)
   */

  public void sendMessage(String messageContent) {
    getGameFramework().sendMessageWithTypeToServer(
      Map.of("content", messageContent),
        "[Chat-Message]",
        TransmitMode.RELIABLE).thenAccept(response -> {
          if (response.containsKey("success") && response.get("status").equals("success")) {
            Log.info("Message sent successfully");
          } else if (response.isEmpty()){
            Log.error("Failed to send message");
          }
        });
  }

  /**
   * Processes incoming messages from the server and logs them in the message log.
   * 
   * @param jsonMessage The incoming message from the server in JSON format.
   */
  public void receiveMessage(String jsonMessage) {
    try {
        // Parses the JSON message
        JSONObject jsonObject = new JSONObject(jsonMessage);
        String username = jsonObject.getString("username");
        String messageContent = jsonObject.getString("message");
        messageContent = filterMessage(messageContent); // Filtering the message for banned  words
        logMessage(username, messageContent); // Records the message in the chat log
        Log.info("Received message from " + username + ": " + messageContent); // confirming if message was recieved  
    }catch (JSONException e) {
        Log.error("JSON parse error: " + e.getMessage());
    } catch (Exception e) {
        Log.error("Error processing received message: " + e.getMessage());
    }

    
    

  }
  /**
   * Filters chat messages to prevent inappropriate content from being sent as chat messages.
   * @param messageContent The message to be filtered.
   * @return The filtered message with bad words replaced, or the original message if no bad words are found.
   */
  public String filterMessage(String messageContent) {
      //Set<String> bannedStrings = readFile("src/main/resources/banned-words.txt");
      String[] words = messageContent.split("\\s+"); // Split by spaces
      Set<String> bannedWordsInMessage = new HashSet<>();
      for (String word : words) {
          if (bannedWords.contains(word.toLowerCase())) { // Check if word is banned
            bannedWordsInMessage.add(word.toLowerCase()); // Add to bannedStrings set
          }
      }

      return bannedWordsInMessage.isEmpty() ? messageContent : replaceWord(messageContent, bannedWordsInMessage); // check if bannedStrings is empty
      // return the original message if no bad words are found
      // otherwise, replace the bad words with asterisks
  }
  public static Set<String> readFile(String filePath) {
    Set<String> bannedWords = new HashSet<>();
    try {
      BufferedReader reader = new BufferedReader(new FileReader(filePath));
      String line = reader.readLine();
      while (line != null) {
        bannedWords.add(line.trim()); // Add the word to the set
        // Read the next line
        line = reader.readLine();
      }
      reader.close();
    } catch (IOException e) {
      e.printStackTrace();
    }

    return bannedWords;
  }
  
  /**
   * 
   * @param message
   * @param bannedWords
   * @return a string that replaces the bad word with * based on the length of the word
   */
  public static String replaceWord(String message, Set<String> bannedWords) {
        for (String word : bannedWords) {
            // Generate a string of asterisks matching the length of the word
            String replacement = "*".repeat(word.length());
            // Replace the banned word with the generated asterisks
            message = message.replaceAll("(?i)\\b" + Pattern.quote(word) + "\\b", replacement);
        }
        return message;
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
