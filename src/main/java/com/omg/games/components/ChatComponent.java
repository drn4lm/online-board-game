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

import java.time.Duration;
import java.util.List;
import java.util.Map;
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
import java.util.HashSet;
import java.util.HashMap;
import java.time.LocalDateTime;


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
  private int               m_uiMessageCursor;

  private static Set<String> s_BannedWords = new CopyOnWriteArraySet<>();

  /**
   * Initializes the ChatComponent with an empty message log.
   */
  public ChatComponent(GameFramework gameFramework)
  {
    super(gameFramework);

    m_MessageLog      = new ArrayList<>();
    m_uiMessageCursor = 0;

    setUpdateRateMilliseconds(512);

    if (s_BannedWords.isEmpty())
    {
      Result<Void> result = readBannedWordsFromFile("src/main/resources/bad-words.txt");

      if (result.failed())
      {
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

  /*
   * Clears the chat log.
   */
  public void clearMessageLog()
  {
    m_MessageLog.clear();
  }

  @Override
  public void update()
  {
    // Schedule message to update chat messages.
    {
      Map<String, Object> messageContent = Map.of("roomid", "someval", "cursor", m_uiMessageCursor);

      Types.ignoreUnused(getGameFramework().sendMessageWithTypeToServer(messageContent, "[Chat-Update]", TransmitMode.RELIABLE));
    }
  }

  /**
   * Sends a chat message to the server for broadcasting to all connected clients.
   *
   * @param sChatMessage The content of the chat message.
   */
  public void sendChatMessage(String sChatMessage)
  {
    Optional<User>      user           = ServiceProvider.getInstance().getService(UserService.class).getUser();
    Map<String, Object> messageContent = Map.of("username", user.get().getUsername(), "chatmessage", sChatMessage, "roomid", "someval");

    getGameFramework().sendMessageWithTypeToServer(messageContent, "[Chat-Message]", TransmitMode.RELIABLE).thenAccept(response ->
    {
      if (response.containsKey("success") && !response.get("status").equals("success"))
      {
        Log.error("Failed to send message content.");
      }
    });
  }

  /**
   * Processes incoming messages from the server and logs them in the message log.
   */
  @MessageHandler("[Chat-Update]")
  public Result<Void> updateChatMessage(Map<String, Object> content)
  {
    @SuppressWarnings("unchecked")
    List<List<String>> chatMessages = (List<List<String>>) content.get("messages");

    for (var chatMessage : chatMessages)
    {
      m_MessageLog.add(new ChatMessage(chatMessage.get(0), chatMessage.get(1)));
  /**
   * Filters chat messages to prevent inappropriate content from being sent as chat messages
   * @param message
   * @return a String that is the filtered message, or the regular message if it didnt have any bad words
   */
  public String filterMessage(ChatMessage message) {
    Set<String> bannedWords = new HashSet<>();
    readFile("src/main/resources/bad-words.txt", bannedWords);
    for (String word : bannedWords) {
      if (message.getMessage().toLowerCase().contains(word)) { //if the message has a bad word, filter it out
        message.setM_sFlag(ChatFlag.INAPPROPRIATE);
        return replaceWord(message.getMessage(), bannedWords);
      }
    }
    return message.getMessage(); //otherwise return the message
  }

  /**
   * Tests message and character frequency to prevent spam from being sent as chat messages
   *
   * @param chatMessage
   * @return a String that is the filtered message, or the regular message if it wasn't spam
   */
  public String detectSpam(ChatMessage chatMessage) {
    ChatMessage prevMessage = getMessageLog().get(getMessageLog().size() - 2); //Finds previous chat message sent

    chatMessage.setM_sFlag(checkFrequency(chatMessage.getM_sTimestamp(), prevMessage.getM_sTimestamp()));
    if (chatMessage.getM_sFlag() == ChatFlag.SPAM){ //Timeout user if spam is detected

      return chatMessage.getMessage();
    }

    String newMsg = checkCharRepetitions(chatMessage); //update message to potential filtered message

    chatMessage.setM_sMessage(newMsg);
    newMsg = checkSubStrRepetitions(chatMessage);
    chatMessage.setM_sMessage(newMsg);

    return newMsg;
  }

  /**
   * Checks if a user is sending consecutive messages less than 4 seconds apart, which constitutes spam
   *
   * @param m1 current message being handled
   * @param m2 previous message sent, according to the message log
   * @return   the flag "SPAM" or "NONE" depending on whether the user is spamming
   */
  public static ChatFlag checkFrequency(LocalDateTime m1, LocalDateTime m2)
    {
      //Checks if user is sending messages less than 4 seconds apart
      long timeBetween = Duration.between(m2, m1).toSeconds();
      if (timeBetween < 4)
      {
        return ChatFlag.SPAM;
      }
      return ChatFlag.NONE;
    }

  private Map<String, Integer> FlagCounter = new HashMap<>();
  private Map<String, LocalDateTime> muteList = new HashMap<>();
  /**
   * Handles Punishment based on User's flag count
   * Warning on first flag, timeout on subsequent flags
   *
   * @param message
   */
  public void decidePunishment (ChatMessage message) {
    String username = message.getUsername();
    int flagcount = FlagCounter.getOrDefault(username, 0) + 1;
    FlagCounter.put(username, flagcount);

    if (flagcount == 1) {
      Log.info(username + " has been warning for bad chat behaviour");
    } else if (flagcount > 1) {
      Duration muteDuration = calculateMuteDuration(flagcount);
      LocalDateTime muteUntil = LocalDateTime.now().plus(muteDuration);
      muteList.put(username, muteUntil);
      Log.info(username + " has been muted for " + formatDuration(muteDuration) + ".");
    }
  }

  /**
   * Checks if a player is muted
   *
   * @param username
   */
  public boolean isMuted(String username) {
    if (!muteList.containsKey(username)) return false;
    return LocalDateTime.now().isBefore(muteList.get(username));
  }

  /**
   * Determines how long a user should be mutes
   *
   * @param flagcount
   * @return Duration of Mute
   */
  private Duration calculateMuteDuration(int flagcount) {
    switch (flagcount) {
      case 2: return Duration.ofMinutes(3);
      case 3: return Duration.ofMinutes(15);
      case 4: return Duration.ofMinutes(30);
      case 5: return Duration.ofHours(1);
      case 6: return Duration.ofHours(3);
      default: return Duration.ofHours((long)Math.pow(2,flagcount - 4));
    }
  }

  /**
   * Formats durations for logging
   *
   * @param duration
   * @return proper format
   */
  private String formatDuration(Duration duration) {
    long hours = duration.toHours();
    long minutes = duration.toMinutesPart();
    return (hours > 0 ? hours + "h " : "") + minutes + "m ";
  }

  /**
   * Checks for characters repeated more than six times in a row, and replaces them with two characters.
   * Changes ChatMessage flag to SPAM if detected.
   * e.g. "LMAOOOOOOOO" -> "LMAOO"
   *
   * @param m1 message being handled
   * @return   potentially modified message
   */
  public static String checkCharRepetitions(ChatMessage m1) {
    String message = m1.getMessage();
    int repeatCounter;
    for (int i = 0; i < message.length(); i++) {
      repeatCounter = 1;

      for (int j = i + 1; j < message.length(); j++) {
        if (message.charAt(i) != message.charAt(j)) {
          break;
        }
        repeatCounter++;
      }

      if (repeatCounter > 4) {
        message = message.substring(0, i + 2) + message.substring(i + repeatCounter);
        m1.setM_sFlag(ChatFlag.SPAM);
        break;
      }
    }

    return message;
  }

  /**
   * Checks for strings made up solely of repeating substrings. Replaces them with one instance of the substring.
   * Changes ChatMessage flag to SPAM if detected.
   * e.g. "hellohellohellohellohello" -> "hello"
   *
   * @param message
   * @return
   */
  public static String checkSubStrRepetitions (ChatMessage message) {
    String m1 = message.getMessage();
    int len = m1.length();

    for(int i = 1; i <= len / 2; i++) {
      if(len % i == 0) {
        String rep = m1.substring(0, i);
        StringBuilder possiblem1 = new StringBuilder();

        for (int j = 0; j < len / i; j++) {
          possiblem1.append(rep);
        }

        if (possiblem1.toString().equals(m1)) {
          message.setM_sFlag(ChatFlag.SPAM);
          return rep;
        }
      }
    }
    return m1;
  }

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
  public static String filterChatMessage(String sMessageContent)
  {
    // Split the message and collect banned words in one pass.
    Set<String> bannedWordsInMessage = Arrays.stream(sMessageContent.split("\\s+")).map(String::toLowerCase).filter(s_BannedWords::contains).collect(Collectors.toSet());

    // Check for banned words and replace if necessary.
    return bannedWordsInMessage.isEmpty() ? sMessageContent : replaceWord(sMessageContent, bannedWordsInMessage);
  }

  public static String replaceWord(String sMessage, Set<String> bannedWords)
  {
    // Build a single regex pattern for all banned words
    String sRegexPattern = bannedWords.stream().map(Pattern::quote).collect(Collectors.joining("|", "\\b", "\\b")); // Boundary match for whole words.

    Pattern pattern = Pattern.compile(sRegexPattern, Pattern.CASE_INSENSITIVE);
    Matcher matcher = pattern.matcher(sMessage);

    // Use Matcher to dynamically replace words with asterisks.
    StringBuffer sResult = new StringBuffer();
    while (matcher.find())
    {
      String sWord        = matcher.group();
      String sReplacement = "*".repeat(sWord.length());
      matcher.appendReplacement(sResult, sReplacement);
    }
    matcher.appendTail(sResult);

    return sResult.toString();
  }

  public static Result<Void> readBannedWordsFromFile(String sFilePath)
  {
    try (BufferedReader reader = new BufferedReader(new FileReader(sFilePath)))
    {
      s_BannedWords.addAll(reader.lines().map(String::trim).toList());
    } catch (FileNotFoundException e)
    {
      return Result.failure("File not found: " + e.getMessage());
    } catch (IOException e)
    {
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
