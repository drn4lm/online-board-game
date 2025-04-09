package com.omg.games.components;

import com.omg.gameframework.GameFramework;
import com.omg.network.GameClient;
import com.omg.network.GameServerIntegrationTest;
import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;

import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ChatComponentTest
{
  private GameServerIntegrationTest m_GameServerIntegrationTest;
  private GameFramework             m_GameFramework;
  private GameClient                m_GameClient;
  private ChatComponent             m_ChatComponent;
  // Capturing System.out output for assertions
  private ByteArrayOutputStream outputStream;
  private PrintStream           originalOut = System.out;

  @BeforeAll
  public void setupFramework() throws InterruptedException
  {
    m_GameServerIntegrationTest = new GameServerIntegrationTest();
    m_GameServerIntegrationTest.setupServer();

    m_GameClient = new GameClient("localhost", m_GameServerIntegrationTest.getLocalPort());
    Result<Void> connectionResult = m_GameClient.connect();
    assertTrue(connectionResult.succeeded(), "Client should connect successfully.");

    m_GameFramework = new GameFramework(m_GameClient)
    {
      @Override
      public void initializeGame()
      {
        m_ChatComponent = new ChatComponent(this);
        addGameComponent(m_ChatComponent);
      }
    };
  }

  @AfterAll
  public void tearDownFramework() throws InterruptedException
  {
    if (m_GameClient != null)
    {
      Result<Void> disconnectResult = m_GameClient.disconnect();
      assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully.");
    }
    m_GameServerIntegrationTest.tearDownServer();
  }

  @BeforeEach
  public void clearAllGameComponents()
  {
    m_GameFramework.clearAllGameComponents();
    m_ChatComponent = new ChatComponent(m_GameFramework);
    m_GameFramework.addGameComponent(m_ChatComponent);

    // Redirect System.out to capture console output
    outputStream = new ByteArrayOutputStream();
    originalOut  = System.out;
    System.setOut(new PrintStream(outputStream));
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
  public void testDetectSpam() throws InterruptedException
  {
    // Generic username
    String username = "dog123";

    //send two messages from the same user 2 seconds apart, anything sent less than 4 seconds apart counts as spam
    String message = "hey!";
    m_ChatComponent.logMessage(username, message);
    Thread.sleep(2000);
    m_ChatComponent.logMessage(username, message);

    //checks to see the message was flagged as spam but stays unchanged
    assertEquals("hey!", m_ChatComponent.detectSpam(m_ChatComponent.getMessageLog().getLast()), "the message should remain unchanged");
    assertEquals(ChatFlag.SPAM, m_ChatComponent.getMessageLog().getLast().getM_sFlag(), "should be flagged as spam due to frequency");

    //wait 5 seconds to avoid triggering frequency spam
    Thread.sleep(5000);
    m_ChatComponent.logMessage(username, message);
    Thread.sleep(5000);
    m_ChatComponent.logMessage(username, message);

    //ensures that there is not a false positive, and message remains unflagged
    assertEquals("hey!", m_ChatComponent.detectSpam(m_ChatComponent.getMessageLog().getLast()), "the message should remain unchanged");
    assertEquals(ChatFlag.NONE, m_ChatComponent.getMessageLog().getLast().getM_sFlag(), "message should not be flagged as spam");

    //wait 5 seconds to avoid triggering frequency spam
    Thread.sleep(10000);
    //message with character "i" repeating more than 6 times in a row
    message = "hiiiiiiiiiiiiiiii";
    m_ChatComponent.logMessage(username, message);

    //checks to make sure message is shortened to "hii" and is flagged as spam
    assertEquals("hii", m_ChatComponent.detectSpam(m_ChatComponent.getMessageLog().getLast()), "should shorten to two of the repeated characters");
    assertEquals(ChatFlag.SPAM, m_ChatComponent.getMessageLog().getLast().getM_sFlag(), "should be flagged as spam due to character repetitions");

    //wait 5 seconds to avoid triggering frequency spam
    Thread.sleep(5000);
    //message made entirely of the substring "hey" repeated
    message = "heyheyheyheyheyheyheyhey";
    m_ChatComponent.logMessage(username, message);
    //checks to make sure the message is shortened to one iteration of "hey" and is flagged as spam
    assertEquals("hey", m_ChatComponent.detectSpam(m_ChatComponent.getMessageLog().getLast()), "should shorten to one iteration of the repeating substring");
    assertEquals(ChatFlag.SPAM, m_ChatComponent.getMessageLog().getLast().getM_sFlag(), "should be flagged as spam due to substring repetitions");

  }


  @Test
  public void testDecidePunishmentFirstFlagDoesNotMute() {
    ChatMessage message = new ChatMessage("player1", "First offense");
    m_ChatComponent.decidePunishment(message);

    assertFalse(m_ChatComponent.isMuted("player 1"),
                "User should not be muted on first flag — only a warning is given.");
  }

  @Test
  public void testDecidePunishmentSecondFlagMutesFor3Minutes() {
    ChatMessage message = new ChatMessage("player 1", "Offense 2");
    m_ChatComponent.decidePunishment(message); // 1st flag (warning)
    m_ChatComponent.decidePunishment(message); // 2nd flag (3-minute mute)

    assertTrue(m_ChatComponent.isMuted("player 1"),
               "User should be muted on second flag.");
  }

  @Test
  public void testIsMutedReturnsFalseWhenNotMuted() {
    assertFalse(m_ChatComponent.isMuted("goodPlayer"),
                "User with no flags should not be muted.");
  }

  @Test
  public void testIsMutedReturnsTrueImmediatelyAfterMute() {
    ChatMessage message = new ChatMessage("badPlayer", "Spam here");
    // simulate multiple offenses
    for (int i = 0; i < 4; i++) {
      m_ChatComponent.decidePunishment(message);
    }
    assertTrue(m_ChatComponent.isMuted("badPlayer"),
               "User should be muted after repeated offenses.");
  }

}
