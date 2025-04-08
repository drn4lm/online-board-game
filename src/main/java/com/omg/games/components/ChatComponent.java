package com.omg.games.components;//package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.log.Log;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.types.Types;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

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
  private List<ChatMessageTemp> m_MessageLog;
  private int m_uiMessageCursor;

  private static Set<String> s_BannedWords = new CopyOnWriteArraySet<>();

  /**
   * Initializes the ChatComponent with an empty message log.
   */
  public ChatComponent(GameFramework gameFramework) {
    super(gameFramework);

    m_MessageLog = new ArrayList<>();
    m_uiMessageCursor = 0;

    setUpdateRateMilliseconds(512);

    if (s_BannedWords.isEmpty()) {
      Result<Void> result = readBannedWordsFromFile("src/main/resources/bad-words.txt");

      if (result.failed()) {
        Log.error(result.getErrorMessage());
      }
    }
  }

  /**
   * Logs a chat message sent by a specific user.
   *
   * @param sUsername The username of the sender.
   * @param sMessage  The content of the chat message.
   */
  public void logMessage(String sUsername, String sMessage) {
    m_MessageLog.add(new ChatMessageTemp(sUsername, sMessage));
  }

  /**
   * Retrieves the log of all chat messages for reference or moderation.
   *
   * @return List of all logged chat messages.
   */
  public List<ChatMessageTemp> getMessageLog() {
    return new ArrayList<>(m_MessageLog); // Return a (shallow?) copy for data integrity.
  }

  /*
   * Clears the chat log.
   */
  public void clearMessageLog() {
    m_MessageLog.clear();
  }

  @Override
  public void update() {
    // Schedule message to update chat messages.
    {
      Map<String, Object> messageContent = Map.of("roomid", "someval", "cursor", m_uiMessageCursor);

      Types.ignoreUnused(
          getGameFramework().sendMessageWithTypeToServer(messageContent, "[Chat-Update]", TransmitMode.RELIABLE));
    }
  }

  /**
   * Sends a chat message to the server for broadcasting to all connected clients.
   *
   * @param sChatMessage The content of the chat message.
   */
  public void sendChatMessage(String sChatMessage) {
    Optional<User> user = ServiceProvider.getInstance().getService(UserService.class).getUser();
    Map<String, Object> messageContent = Map.of("username", user.get().getUsername(), "chatmessage", sChatMessage,
        "roomid", "someval");

    getGameFramework().sendMessageWithTypeToServer(messageContent, "[Chat-Message]", TransmitMode.RELIABLE)
        .thenAccept(response -> {
          if (response.containsKey("success") && !response.get("status").equals("success")) {
            Log.error("Failed to send message content.");
          }
        });
  }

  /**
   * Processes incoming messages from the server and logs them in the message log.
   */
  @MessageHandler("[Chat-Update]")
  public Result<Void> updateChatMessage(Map<String, Object> content) {
    @SuppressWarnings("unchecked")
    List<List<String>> chatMessages = (List<List<String>>) content.get("messages");

    for (var chatMessage : chatMessages) {
      m_MessageLog.add(new ChatMessageTemp(chatMessage.get(0), chatMessage.get(1)));

      ++m_uiMessageCursor;
    }

    return Result.success();
  }

  /**
   * Filters chat messages to prevent inappropriate content from being sent as
   * chat messages.
   *
   * @param sMessageContent The message to be filtered.
   * @return The filtered message with bad words replaced, or the original message
   *         if no bad words are found.
   */
  public static String filterChatMessage(String sMessageContent) {
    // Split the message and collect banned words in one pass.
    Set<String> bannedWordsInMessage = Arrays.stream(sMessageContent.split("\\s+")).map(String::toLowerCase)
        .filter(s_BannedWords::contains).collect(Collectors.toSet());

    // Check for banned words and replace if necessary.
    return bannedWordsInMessage.isEmpty() ? sMessageContent : replaceWord(sMessageContent, bannedWordsInMessage);
  }

  public static String replaceWord(String sMessage, Set<String> bannedWords) {
    // Build a single regex pattern for all banned words
    String sRegexPattern = bannedWords.stream().map(Pattern::quote).collect(Collectors.joining("|", "\\b", "\\b")); // Boundary
                                                                                                                    // match
                                                                                                                    // for
                                                                                                                    // whole
                                                                                                                    // words.

    Pattern pattern = Pattern.compile(sRegexPattern, Pattern.CASE_INSENSITIVE);
    Matcher matcher = pattern.matcher(sMessage);

    // Use Matcher to dynamically replace words with asterisks.
    StringBuffer sResult = new StringBuffer();
    while (matcher.find()) {
      String sWord = matcher.group();
      String sReplacement = "*".repeat(sWord.length());
      matcher.appendReplacement(sResult, sReplacement);
    }
    matcher.appendTail(sResult);

    return sResult.toString();
  }

  public static Result<Void> readBannedWordsFromFile(String sFilePath) {
    try (BufferedReader reader = new BufferedReader(new FileReader(sFilePath))) {
      s_BannedWords.addAll(reader.lines().map(String::trim).toList());
    } catch (FileNotFoundException e) {
      return Result.failure("File not found: " + e.getMessage());
    } catch (IOException e) {
      return Result.failure("I/O error: " + e.getMessage());
    }
    return Result.success();
  }
}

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
