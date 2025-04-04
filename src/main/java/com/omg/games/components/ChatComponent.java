package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.log.Log;
import com.omg.network.TransmitMode;

import java.util.*;
import java.util.regex.Pattern;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The ChatComponent class manages the chat system including room management,
 * message handling, and moderation features.
 */
public class ChatComponent extends AbstractGameComponent {
  private List<ChatMessage> m_MessageLog;
  private GameFramework gameFramework;
  private Set<String> bannedWords;
  private Map<String, ChatRoom> chatRooms;
  private String defaultRoomName = "global";

  public ChatComponent(GameFramework gameFramework) {
    super(gameFramework);
    this.gameFramework = gameFramework;
    m_MessageLog = new ArrayList<>();
    chatRooms = new ConcurrentHashMap<>();
    setUpdateRateMilliseconds(512);

    if (bannedWords == null || bannedWords.isEmpty()) {
      this.bannedWords = readFile("src/main/resources/bad-words.txt");
    }

    // Create default global room
    createRoom(defaultRoomName);
  }

  // Room Management Methods

  /**
   * Creates a new chat room
   * @param roomName Name of the room to create
   * @return true if room was created, false if room already exists
   */
  public boolean createRoom(String roomName) {
    if (chatRooms.containsKey(roomName)) {
      return false;
    }
    chatRooms.put(roomName, new ChatRoom(roomName));
    return true;
  }

  /**
   * Deletes a chat room
   * @param roomName Name of the room to delete
   * @return true if room was deleted, false if room didn't exist
   */
  public boolean deleteRoom(String roomName) {
    if (roomName.equals(defaultRoomName)) {
      Log.warning("Cannot delete default room");
      return false;
    }
    return chatRooms.remove(roomName) != null;
  }

  /**
   * Adds a user to a chat room
   * @param username User to add
   * @param roomName Room to add user to
   * @return true if operation was successful
   */
  public boolean addUserToRoom(String username, String roomName) {
    ChatRoom room = chatRooms.get(roomName);
    if (room != null) {
      room.addUser(username);
      return true;
    }
    return false;
  }

  /**
   * Removes a user from a chat room
   * @param username User to remove
   * @param roomName Room to remove user from
   * @return true if operation was successful
   */
  public boolean removeUserFromRoom(String username, String roomName) {
    ChatRoom room = chatRooms.get(roomName);
    if (room != null) {
      room.removeUser(username);
      return true;
    }
    return false;
  }

  /**
   * Gets all users in a room
   * @param roomName Room name
   * @return Set of usernames or empty set if room doesn't exist
   */
  public Set<String> getUsersInRoom(String roomName) {
    return Optional.ofNullable(chatRooms.get(roomName))
      .map(ChatRoom::getUsers)
      .orElse(Collections.emptySet());
  }

  /**
   * Gets all available rooms
   * @return Set of room names
   */
  public Set<String> getAllRooms() {
    return chatRooms.keySet();
  }

  // Message Handling Methods

  public void logMessage(String username, String message, String roomName) {
    ChatMessage chatMessage = new ChatMessage(username, message, roomName);
    m_MessageLog.add(chatMessage);

    // Also log to room-specific history if room exists
    if (chatRooms.containsKey(roomName)) {
      chatRooms.get(roomName).addMessage(chatMessage);
    }
  }

  public List<ChatMessage> getMessageLog() {
    return new ArrayList<>(m_MessageLog);
  }

  /**
   * Gets message history for a specific room
   * @param roomName Room name
   * @return List of messages or empty list if room doesn't exist
   */
  public List<ChatMessage> getRoomMessageHistory(String roomName) {
    return Optional.ofNullable(chatRooms.get(roomName))
      .map(ChatRoom::getMessageHistory)
      .orElse(Collections.emptyList());
  }

  @Override
  public void update() {
    // Periodic maintenance if needed
  }

  public void sendMessage(String messageContent, String roomName) {
    if (!chatRooms.containsKey(roomName)) {
      Log.error("Attempt to send message to non-existent room: " + roomName);
      return;
    }

    String filteredMessage = filterMessage(messageContent);

    getGameFramework().sendMessageWithTypeToServer(
      Map.of(
        "content", filteredMessage,
        "room", roomName
            ),
      "[Chat-Message]",
      TransmitMode.RELIABLE
                                                  ).thenAccept(response -> {
      if (response.containsKey("success") && response.get("status").equals("success")) {
        Log.info("Message sent successfully to room " + roomName);
      } else if (response.isEmpty()) {
        Log.error("Failed to send message to room " + roomName);
      }
    });
  }

  public String filterMessage(String messageContent) {
    String[] words = messageContent.split("\\s+");
    Set<String> bannedWordsInMessage = new HashSet<>();

    for (String word : words) {
      if (bannedWords.contains(word.toLowerCase())) {
        bannedWordsInMessage.add(word.toLowerCase());
      }
    }

    return bannedWordsInMessage.isEmpty() ?
           messageContent :
           replaceWord(messageContent, bannedWordsInMessage);
  }

  public static Set<String> readFile(String filePath) {
    Set<String> bannedWords = new HashSet<>();
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      String line;
      while ((line = reader.readLine()) != null) {
        bannedWords.add(line.trim());
      }
    } catch (IOException e) {
      Log.error("Error reading banned words file: " + e.getMessage());
    }
    return bannedWords;
  }

  public static String replaceWord(String message, Set<String> bannedWords) {
    for (String word : bannedWords) {
      String replacement = "*".repeat(word.length());
      message = message.replaceAll("(?i)\\b" + Pattern.quote(word) + "\\b", replacement);
    }
    return message;
  }

  /**
   * Inner class representing a chat room
   */
  private static class ChatRoom {
    private final String name;
    private final Set<String> users;
    private final List<ChatMessage> messageHistory;

    public ChatRoom(String name) {
      this.name = name;
      this.users = ConcurrentHashMap.newKeySet();
      this.messageHistory = new ArrayList<>();
    }

    public void addUser(String username) {
      users.add(username);
    }

    public void removeUser(String username) {
      users.remove(username);
    }

    public Set<String> getUsers() {
      return Collections.unmodifiableSet(users);
    }

    public void addMessage(ChatMessage message) {
      messageHistory.add(message);
      // Optional: Limit history size to prevent memory issues
      if (messageHistory.size() > 1000) {
        messageHistory.remove(0);
      }
    }

    public List<ChatMessage> getMessageHistory() {
      return new ArrayList<>(messageHistory);
    }
  }
}

class ChatMessage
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


