package com.omg.games.components;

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

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The ChatComponent class manages in-game chat functionality including logging
 * messages, filtering content, detecting spam, and communicating with the
 * server.
 */
public class ChatComponent extends AbstractGameComponent
{
  /** List holding all chat messages. */
  private final List<ChatMessage> m_MessageLog;

  /** Cursor position for tracking message updates (a nonnegative integer). */
  private int m_uiMessageCursor;

  /** Set of banned words loaded from a resource file. */
  private static final Set<String> s_BannedWords = new CopyOnWriteArraySet<>();

  /**
   * Constructs a ChatComponent instance.
   *
   * @param gameFramework the game framework instance
   */
  public ChatComponent(GameFramework gameFramework)
  {
    super(gameFramework);
    m_MessageLog      = new ArrayList<>();
    m_uiMessageCursor = 0;

    setUpdateRateMilliseconds(1024);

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
   * Logs a chat message.
   *
   * @param sUsername the sender's username
   * @param sMessage  the content of the chat message
   */
  public void logMessage(String sUsername, String sMessage)
  {
    m_MessageLog.add(new ChatMessage(sUsername, sMessage));
  }

  /**
   * Retrieves a copy of the chat message log.
   *
   * @return a list containing all chat messages
   */
  public List<ChatMessage> getMessageLog()
  {
    return new ArrayList<>(m_MessageLog);
  }

  /**
   * Clears the current chat message log.
   */
  public void clearMessageLog()
  {
    m_MessageLog.clear();
  }

  /**
   * Sends a periodic update to the server with the current chat state.
   */
  @Override
  public void update()
  {
    Map<String, Object> mMapMessageContent = Map.of("roomid", "someval", "cursor", m_uiMessageCursor);

    // Ignoring the result since this is an asynchronous update.
    Types.ignoreUnused(getGameFramework().sendMessageWithTypeToServer(mMapMessageContent, "[Chat-Update]", TransmitMode.RELIABLE));
  }

  /**
   * Sends a chat message to the server.
   *
   * @param sChatMessageText the text of the chat message to send
   */
  public void sendChatMessage(String sChatMessageText)
  {
    Optional<User> optUser = ServiceProvider.getInstance().getService(UserService.class).getUser();
    if (optUser.isEmpty())
    {
      Log.error("User not found.");
      return;
    }

    User        user        = optUser.get();
    ChatMessage chatMessage = new ChatMessage(user.getUsername(), sChatMessageText);

    // Invoke spam resolution (side-effect on the message if needed)
    Types.ignoreUnused(resolveSpam(chatMessage));

    Map<String, Object> mMapMessageContent = Map.of("username", user.getUsername(), "chatmessage", chatMessage.getMessage(), "roomid", "someval");

    getGameFramework().sendMessageWithTypeToServer(mMapMessageContent, "[Chat-Message]", TransmitMode.RELIABLE).thenAccept(response ->
    {
      if (response.containsKey("success") && !response.get("status").equals("success"))
      {
        Log.error("Failed to send message content.");
      }
    });
  }

  /**
   * Handles a server update for chat messages.
   *
   * @param content a map containing update information from the server
   * @return a success result if the update was processed correctly
   */
  @MessageHandler("[Chat-Update]")
  public Result<Void> updateChatMessage(Map<String, Object> content)
  {
    if (!content.containsKey("messages"))
      return Result.success();

    @SuppressWarnings("unchecked")
    List<List<String>> chatMessages = (List<List<String>>) content.get("messages");

    if (chatMessages == null)
      return Result.success();

    for (List<String> chatMessageData : chatMessages)
    {
      m_MessageLog.add(new ChatMessage(chatMessageData.get(0), chatMessageData.get(1)));
      ++m_uiMessageCursor;
    }
    return Result.success();
  }

  /**
   * Filters a chat message by replacing banned words with asterisks.
   *
   * @param sMessageContent the original chat message content
   * @return the filtered message with banned words obscured
   */
  public static String filterChatMessage(String sMessageContent)
  {
    Set<String> sBannedWordsInMessage = Arrays.stream(sMessageContent.split("\\s+")).map(String::toLowerCase).filter(s_BannedWords::contains).collect(Collectors.toSet());

    return sBannedWordsInMessage.isEmpty() ? sMessageContent : replaceWord(sMessageContent, sBannedWordsInMessage);
  }

  /**
   * Replaces instances of banned words in a message with asterisks.
   *
   * @param sMessage       the original message
   * @param bannedWordsSet the set of banned words found in the message
   * @return the message with banned words replaced by asterisks
   */
  public static String replaceWord(String sMessage, Set<String> bannedWordsSet)
  {
    String       sRegexPattern = bannedWordsSet.stream().map(Pattern::quote).collect(Collectors.joining("|", "\\b", "\\b"));
    Pattern      pattern       = Pattern.compile(sRegexPattern, Pattern.CASE_INSENSITIVE);
    Matcher      matcher       = pattern.matcher(sMessage);
    StringBuffer sResult       = new StringBuffer();

    while (matcher.find())
    {
      String sWord        = matcher.group();
      String sReplacement = "*".repeat(sWord.length());
      matcher.appendReplacement(sResult, sReplacement);
    }
    matcher.appendTail(sResult);
    return sResult.toString();
  }

  /**
   * Reads a list of banned words from a file and stores them in the banned words
   * set.
   *
   * @param sFilePath the path to the banned words file
   * @return a Result indicating success or failure, with an error message on
   *         failure
   */
  public static Result<Void> readBannedWordsFromFile(String sFilePath)
  {
    try (BufferedReader oReader = new BufferedReader(new FileReader(sFilePath)))
    {
      s_BannedWords.addAll(oReader.lines().map(String::trim).toList());
    } catch (FileNotFoundException e)
    {
      return Result.failure("File not found: " + e.getMessage());
    } catch (IOException e)
    {
      return Result.failure("I/O error: " + e.getMessage());
    }
    return Result.success();
  }

  /**
   * Checks whether a chat message should be flagged as spam based on its
   * frequency or repetition patterns.
   *
   * @param chatMessage the chat message to evaluate
   * @return true if the message is considered spam, false otherwise
   */
  public boolean resolveSpam(ChatMessage chatMessage)
  {
    if (m_MessageLog.size() >= 2)
    {
      ChatMessage previousMessage = getMessageLog().get(getMessageLog().size() - 2);
      chatMessage.setMessageFlag(checkFrequency(chatMessage.getDateTime(), previousMessage.getDateTime()));
      if (chatMessage.getMessageFlag() == MessageFlag.SPAM)
      {
        return true;
      }
    }

    boolean bWasSpam = false;
    bWasSpam = bWasSpam | resolveCharacterRepetitions(chatMessage);
    bWasSpam = bWasSpam | resolveSubstringRepetitions(chatMessage);

    return bWasSpam;
  }

  /**
   * Checks the frequency between two messages to detect potential spam.
   *
   * @param currentTimestamp  the timestamp of the current message
   * @param previousTimestamp the timestamp of the previous message
   * @return MessageFlag.SPAM if the messages are sent too quickly together;
   *         otherwise, MessageFlag.NONE
   */
  public static MessageFlag checkFrequency(LocalDateTime currentTimestamp, LocalDateTime previousTimestamp)
  {
    long uiTimeBetweenMillis = Duration.between(previousTimestamp, currentTimestamp).toMillis();
    if (uiTimeBetweenMillis < 1000)
    {
      return MessageFlag.SPAM;
    }
    return MessageFlag.NONE;
  }

  /**
   * Resolves excessive character repetitions in a chat message by truncating
   * repeated sequences.
   *
   * @param chatMessage the chat message to evaluate
   * @return true if the message has excessive character repetitions and is
   *         flagged as spam, false otherwise
   */
  public static boolean resolveCharacterRepetitions(ChatMessage chatMessage)
  {
    String sMessage = chatMessage.getMessage();
    for (int uiIndex = 0; uiIndex < sMessage.length(); ++uiIndex)
    {
      int uiRepetitionCounter = 1;
      for (int uiInnerIndex = uiIndex + 1; uiInnerIndex < sMessage.length(); ++uiInnerIndex)
      {
        if (sMessage.charAt(uiIndex) != sMessage.charAt(uiInnerIndex))
        {
          break;
        }
        ++uiRepetitionCounter;
      }
      if (uiRepetitionCounter > 6)
      {
        sMessage = sMessage.substring(0, uiIndex + 2) + sMessage.substring(uiIndex + uiRepetitionCounter);
        chatMessage.setMessage(sMessage);
        chatMessage.setMessageFlag(MessageFlag.SPAM);
        return true;
      }
    }
    return false;
  }

  /**
   * Resolves repeated substrings in a chat message by condensing them.
   *
   * @param chatMessage the chat message to evaluate
   * @return true if the message consists entirely of repeated substrings, false
   *         otherwise
   */
  public static boolean resolveSubstringRepetitions(ChatMessage chatMessage)
  {
    String sMessage        = chatMessage.getMessage();
    int    uiMessageLength = sMessage.length();
    for (int uiIndex = 1; uiIndex <= uiMessageLength / 2; ++uiIndex)
    {
      if (uiMessageLength % uiIndex == 0)
      {
        String        sSubstring    = sMessage.substring(0, uiIndex);
        StringBuilder sb            = new StringBuilder();
        int           uiRepeatCount = uiMessageLength / uiIndex;
        for (int uiCounter = 0; uiCounter < uiRepeatCount; ++uiCounter)
        {
          sb.append(sSubstring);
        }
        if (sb.toString().equals(sMessage))
        {
          chatMessage.setMessage(sSubstring);
          chatMessage.setMessageFlag(MessageFlag.SPAM);
          return true;
        }
      }
    }
    return false;
  }
}

/**
 * The MessageFlag enum represents the state of a chat message regarding spam or
 * inappropriateness.
 */
enum MessageFlag
{
  NONE, SPAM, INAPPROPRIATE
}

/**
 * The ChatMessage class encapsulates a chat message with sender information,
 * the actual message, a timestamp, and a flag to indicate if it is spam or
 * otherwise inappropriate.
 */
class ChatMessage
{

  /** The username of the sender. */
  private String m_Username;

  /** The content of the chat message. */
  private String m_sMessage;

  /** The timestamp when the message was created. */
  private LocalDateTime m_TimeStamp;

  /** Flag indicating whether the message is spam or inappropriate. */
  private MessageFlag m_MessageFlag;

  /**
   * Constructs a ChatMessage with the specified timestamp and flag.
   *
   * @param sUsername   the sender's username
   * @param sMessage    the chat message content
   * @param timeStamp   the timestamp of the message
   * @param messageFlag the flag for the message
   */
  public ChatMessage(String sUsername, String sMessage, LocalDateTime timeStamp, MessageFlag messageFlag)
  {
    m_Username    = sUsername;
    m_sMessage    = sMessage;
    m_TimeStamp   = timeStamp;
    m_MessageFlag = messageFlag;
  }

  /**
   * Constructs a ChatMessage with the current timestamp and a default spam flag.
   *
   * @param sUsername the sender's username
   * @param sMessage  the chat message content
   */
  public ChatMessage(String sUsername, String sMessage)
  {
    this(sUsername, sMessage, LocalDateTime.now(), MessageFlag.NONE);
  }

  /**
   * Returns the username of the sender.
   *
   * @return the sender's username
   */
  public String getUsername()
  {
    return m_Username;
  }

  /**
   * Sets the chat message content.
   *
   * @param sMessage the new message content
   */
  public void setMessage(String sMessage)
  {
    m_sMessage = sMessage;
  }

  /**
   * Returns the content of the chat message.
   *
   * @return the message content
   */
  public String getMessage()
  {
    return m_sMessage;
  }

  /**
   * Returns the timestamp of the chat message.
   *
   * @return the timestamp when the message was sent
   */
  public LocalDateTime getDateTime()
  {
    return m_TimeStamp;
  }

  /**
   * Sets the timestamp of the chat message.
   *
   * @param timeStamp the new timestamp for the message
   */
  public void setDateTime(LocalDateTime timeStamp)
  {
    m_TimeStamp = timeStamp;
  }

  /**
   * Returns the message flag indicating spam or inappropriateness.
   *
   * @return the message flag
   */
  public MessageFlag getMessageFlag()
  {
    return m_MessageFlag;
  }

  /**
   * Sets the message flag.
   *
   * @param messageFlag the new flag for the message
   */
  public void setMessageFlag(MessageFlag messageFlag)
  {
    m_MessageFlag = messageFlag;
  }

  /**
   * Returns a string representation of the chat message.
   *
   * @return the string in "username:message" format
   */
  @Override
  public String toString()
  {
    return String.format("%s: %s", m_Username, m_sMessage);
  }
}
