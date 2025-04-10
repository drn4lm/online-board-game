package com.omg.games.components;

import static org.junit.jupiter.api.Assertions.*;
import com.omg.gameframework.GameFramework;
import com.omg.network.GameClient;
import com.omg.network.GameServerIntegrationTest;
import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ChatComponentTest {
  private GameServerIntegrationTest m_GameServerIntegrationTest;
  private GameFramework m_GameFramework;
  private GameClient m_GameClient;
  private ChatComponent m_ChatComponent;
  private ByteArrayOutputStream outputStream;
  private PrintStream originalOut = System.out;

  @BeforeAll
  public void setupFramework() throws InterruptedException {
    m_GameServerIntegrationTest = new GameServerIntegrationTest();
    m_GameServerIntegrationTest.setupServer();

    m_GameClient = new GameClient("localhost", m_GameServerIntegrationTest.getLocalPort());
    Result<Void> connectionResult = m_GameClient.connect();
    assertTrue(connectionResult.succeeded(), "Client should connect successfully.");

    m_GameFramework = new GameFramework(m_GameClient) {
      @Override
      public void initializeGame() {
        m_ChatComponent = new ChatComponent(this);
        addGameComponent(m_ChatComponent);
      }
    };
  }

  @AfterAll
  public void tearDownFramework() throws InterruptedException {
    if (m_GameClient != null) {
      Result<Void> disconnectResult = m_GameClient.disconnect();
      assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully.");
    }
    m_GameServerIntegrationTest.tearDownServer();
  }

  @BeforeEach
  public void clearAllGameComponents() {
    m_ChatComponent.clearMessageLog();
    // Clear all rooms except global
    Set<String> rooms = new HashSet<>(m_ChatComponent.getAllRooms());
    rooms.stream()
      .filter(room -> !room.equals("global"))
      .forEach(room -> m_ChatComponent.deleteRoom(room));

    outputStream = new ByteArrayOutputStream();
    originalOut = System.out;
    System.setOut(new PrintStream(outputStream));
  }

  private User createTestUser(String username) {
    return new User(
      username,
      "hashed_pw",
      "salt",
      username + "@example.com",
      Optional.of(username),
      Region.NORTH_AMERICA,
      Instant.now(),
      "default_icon"
    );
  }
  @Test
  void testInitialRoomState() {
    Set<String> rooms = m_ChatComponent.getAllRooms();
    assertEquals(1, rooms.size());
    assertTrue(rooms.contains("global"));
    assertEquals("global", m_ChatComponent.getCurrentRoom());
  }

  @Test
  void testCreateRoom_Success() {
    Result<Void> result = m_ChatComponent.createRoom("testRoom");
    assertTrue(result.succeeded());
    assertEquals(2, m_ChatComponent.getAllRooms().size());
    assertTrue(m_ChatComponent.getAllRooms().contains("testRoom"));
  }

  @Test
  void testJoinRoom_Success() {
    m_ChatComponent.createRoom("testRoom");
    User testUser = createTestUser("testUser");
    Result<Void> result = m_ChatComponent.joinRoom("testRoom", testUser);

    assertTrue(result.succeeded());
    assertEquals("testRoom", m_ChatComponent.getCurrentRoom());
    assertTrue(m_ChatComponent.getRoomParticipants("testRoom").contains(testUser));
  }

  @Test
  void testMultipleUsersInRoom() {
    m_ChatComponent.createRoom("testRoom");

    User user1 = createTestUser("user1");
    User user2 = createTestUser("user2");

    m_ChatComponent.joinRoom("testRoom", user1);
    m_ChatComponent.joinRoom("testRoom", user2);

    Set<User> participants = m_ChatComponent.getRoomParticipants("testRoom");
    assertEquals(2, participants.size());
    assertTrue(participants.contains(user1));
    assertTrue(participants.contains(user2));
  }
  @Test
  void testSendingMessages() throws InterruptedException
  {
    // Set up dummy user
    User        dummyUser   = new User("testUser", "hashed_pw", "salt", "test@example.com", Optional.of(""), Region.NORTH_AMERICA);
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    userService.setUser(dummyUser);

    // Send chat message
    String messageData = "this message sends normally";
    m_ChatComponent.sendChatMessage(messageData);

    // Wait for the async response to complete
    Thread.sleep(500);

    // Get console output
    String output = outputStream.toString().trim();

    assertTrue(output.toLowerCase().contains("chat") || output.contains(messageData), "Expected chat-related output. Got: [" + output + "]");
  }

  @Test
  void testFilterMessage_NoBannedWords()
  {
    String message         = "This message doesnt have any banned words.";
    String filteredMessage = ChatComponent.filterChatMessage(message);

    // The message should remain unchanged since there are no banned words
    assertEquals("This message doesnt have any banned words.", filteredMessage);
  }

  @Test
  void testFilterMessageWithBannedWords()
  {
    String message         = "test message: 1337";
    String filteredMessage = ChatComponent.filterChatMessage(message);

    // The bad word should be replaced with asterisks
    String expectedMessage = "test message: ****";
    assertEquals(expectedMessage, filteredMessage);
  }

  @Test
  void testFilterMessageWithMultipleBannedWords()
  {
    String message         = "abbo This sentence has addy multiple banned words: 420";
    String filteredMessage = ChatComponent.filterChatMessage(message);

    assertEquals("**** This sentence has **** multiple banned words: ***", filteredMessage);
  }

  @Test
  void testCaseSensitivityOfFilterMessage()
  {
    String message         = "This is an UGLY situation NO";
    String filteredMessage = ChatComponent.filterChatMessage(message);
    assertEquals("This is an **** situation **", filteredMessage);
  }

  @Test
  void testReplaceWord()
  {
    Set<String> bannedWords = new HashSet<>();
    bannedWords.add("test"); // add words to the set to test
    bannedWords.add("word");

    String message         = "This is a test word.";
    String filteredMessage = ChatComponent.replaceWord(message, bannedWords);
    assertEquals("This is a **** ****.", filteredMessage);
  }

  @Test
  void testBannedWordsWithPunctuation()
  {
    Set<String> bannedWords = Set.of("bad");
    String      message     = "This is bad, really bad!";
    String      expected    = "This is ***, really ***!";
    assertEquals(expected, ChatComponent.replaceWord(message, bannedWords));
  }

  @Test
  void testUpdateChatMessage_ValidMessages()
  {
    List<List<String>>  messages = List.of(List.of("User1", "Hello!"), List.of("User2", "How are you?"));
    Map<String, Object> content  = Map.of("messages", messages);

    Result<Void> result = m_ChatComponent.updateChatMessage(content);

    assertTrue(result.succeeded());
    List<ChatMessage> log = m_ChatComponent.getMessageLog();
    assertEquals(2, log.size());
    assertEquals("User1", log.get(0).getUsername());
    assertEquals("Hello!", log.get(0).getMessage());
  }

  @Test
  void testUpdateChatMessage_MultipleUsers()
  {
    List<List<String>>  messages = List.of(List.of("Alice", "Hi there!"), List.of("Bob", "Hello Alice."), List.of("Charlie", "What's up?"));
    Map<String, Object> content  = Map.of("messages", messages);

    Result<Void> result = m_ChatComponent.updateChatMessage(content);

    assertTrue(result.succeeded());
    List<ChatMessage> log = m_ChatComponent.getMessageLog();
    assertEquals(3, log.size());
    assertEquals("Alice", log.get(0).getUsername());
    assertEquals("Hi there!", log.get(0).getMessage());
  }

  @Test
  void testUpdateChatMessage_SingleMessage()
  {
    List<List<String>>  messages = List.of(List.of("Dana", "Just one message"));
    Map<String, Object> content  = Map.of("messages", messages);
    Result<Void>        result   = m_ChatComponent.updateChatMessage(content);
    assertTrue(result.succeeded());
    List<ChatMessage> log = m_ChatComponent.getMessageLog();
    assertEquals(1, log.size());
    assertEquals("Dana", log.get(0).getUsername());
    assertEquals("Just one message", log.get(0).getMessage());
  }

  @Test
  void testUpdateChatMessage_WithEmojisAndSpecialChars()
  {
    List<List<String>>  messages = List.of(List.of("Eve", "Hello 😊!"), List.of("Frank", "@everyone check this out!"));
    Map<String, Object> content  = Map.of("messages", messages);

    Result<Void> result = m_ChatComponent.updateChatMessage(content);

    assertTrue(result.succeeded());
    List<ChatMessage> log = m_ChatComponent.getMessageLog();
    assertEquals(2, log.size());
    assertEquals("Eve", log.get(0).getUsername());
    assertEquals("Hello 😊!", log.get(0).getMessage());
  }

  @Test
  void testCheckFrequency_NoSpam()
  {
    LocalDateTime firstMessageTime  = LocalDateTime.now();
    LocalDateTime secondMessageTime = firstMessageTime.plusSeconds(2);

    assertEquals(MessageFlag.NONE, ChatComponent.checkFrequency(secondMessageTime, firstMessageTime));
  }

  @Test
  void testCheckFrequency_Spam()
  {
    LocalDateTime firstMessageTime  = LocalDateTime.now();
    LocalDateTime secondMessageTime = firstMessageTime.plusNanos(500 * 1_000_000); // Convert milliseconds to nanoseconds

    assertEquals(MessageFlag.SPAM, ChatComponent.checkFrequency(secondMessageTime, firstMessageTime));
  }

  @Test
  void testResolveCharacterRepetitions_NoSpam()
  {
    ChatMessage message = new ChatMessage("user", "Hello there!");

    assertFalse(ChatComponent.resolveCharacterRepetitions(message));
    assertEquals(MessageFlag.NONE, message.getMessageFlag());
  }

  @Test
  void testResolveCharacterRepetitions_Spam()
  {
    ChatMessage message = new ChatMessage("user", "Hiiiiiii there!");

    assertTrue(ChatComponent.resolveCharacterRepetitions(message));
    assertEquals(MessageFlag.SPAM, message.getMessageFlag());
    assertEquals("Hii there!", message.getMessage());
  }

  @Test
  void testResolveSubstringRepetitions_NoSpam()
  {
    ChatMessage message = new ChatMessage("user", "Hello there!");

    assertFalse(ChatComponent.resolveSubstringRepetitions(message));
    assertEquals(MessageFlag.NONE, message.getMessageFlag());
  }

  @Test
  void testResolveSubstringRepetitions_Spam()
  {
    ChatMessage message = new ChatMessage("user", "abcabcabcabc");

    assertTrue(ChatComponent.resolveSubstringRepetitions(message));
    assertEquals(MessageFlag.SPAM, message.getMessageFlag());
    assertEquals("abc", message.getMessage());
  }

  @Test
  void testResolveSpam_NoSpam()
  {
    m_ChatComponent.logMessage("user1", "Hello there!");

    try
    {
      Thread.sleep(1024);
    } catch (InterruptedException e)
    {
      e.printStackTrace();
    } // Avoid frequency detection.

    m_ChatComponent.logMessage("user2", "How are you?");

    ChatMessage message2 = m_ChatComponent.getMessageLog().get(1);

    assertFalse(m_ChatComponent.resolveSpam(message2));
    assertEquals(MessageFlag.NONE, message2.getMessageFlag());
  }

  @Test
  void testResolveSpam_Spam()
  {
    ChatMessage message2 = new ChatMessage("user2", "Hey!");

    m_ChatComponent.logMessage("user1", "Hey!");
    m_ChatComponent.logMessage("user2", "Hey!");

    assertTrue(m_ChatComponent.resolveSpam(message2));
    assertEquals(MessageFlag.SPAM, message2.getMessageFlag());
  }
}
