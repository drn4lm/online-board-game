package com.omg.network;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import com.omg.types.Result;
import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ChatComponentTest
{
  private GameServerIntegrationTest m_GameServerIntegrationTest;
  private GameFramework m_GameFramework;
  private GameClient m_GameClient;
  private ChatComponent m_ChatComponent;
  // Capturing System.out output for assertions
  private ByteArrayOutputStream outputStream;
  private PrintStream originalSystemOut;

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
        // no implementation needed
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
    m_GameFramework.clearAllGameComponents();
    m_ChatComponent = new ChatComponent(m_GameFramework);
    m_GameFramework.addGameComponent(m_ChatComponent);

    // Redirect System.out to capture console output
    outputStream = new ByteArrayOutputStream();
    originalSystemOut = System.out;
    System.setOut(new PrintStream(outputStream));
  }

  @Test
  void testSendingMessages() {
    // Simulate a successful response from the server.
    String testMessage = "Hello World";

    // Create a mock response
    Map<String, Object> successResponse = Map.of(
      "success", "true",
      "status", "success",
      "message", testMessage
                                                );
    // Mock the GameFramework's sendMessageWithTypeToServer to return the mock response
    m_GameFramework = new GameFramework(m_GameClient) {
      @Override
      public void initializeGame() {// no implementation needed
        // Provide a mock implementation or no-op here since we're only testing the sendMessage behavior.
      }
      @Override
      public CompletableFuture<Map<String, Object>> sendMessageWithTypeToServer(Map<String, Object> message, String tag, TransmitMode mode) {
        CompletableFuture<Map<String, Object>> future = new CompletableFuture<>();
        future.complete(successResponse); // Simulate success response
        return future;
      }
    };

    // Send the test message
    m_ChatComponent.sendMessage(testMessage);

    // remove any whitespaces from output
    String output = outputStream.toString().trim();

    // Assert the output contains the success message
    assertTrue(output.contains("Message sent successfully: " + testMessage));

  }
  @Test
  void sendMessageWithError() {
    String testMessage = "Testing send message feature";
    m_ChatComponent.sendMessage(testMessage); // Send a message

    String output = outputStream.toString().trim();

    // Assert that the error message is present in the output
    assertTrue(output.contains("Failed to send message:"));
  }

  @Test
  void testFilterMessage_NoBannedWords() {
    String message = "This message doesnt have any banned words.";
    String filteredMessage = m_ChatComponent.filterMessage(message);

    // The message should remain unchanged since there are no banned words
    assertEquals("This message doesnt have any banned words.", filteredMessage);
  }

  @Test
  void testFilterMessageWithBannedWords() {
    String message = "test message: 1337";
    String filteredMessage = m_ChatComponent.filterMessage(message);

    // The bad word should be replaced with asterisks
    String expectedMessage = "test message: ****";
    assertEquals(expectedMessage, filteredMessage);
  }

  @Test
  void testFilterMessageWithMultipleBannedWords() {
    String message = "abbo This sentence has addy multiple banned words: 420";
    String filteredMessage = m_ChatComponent.filterMessage(message);

    assertEquals("**** This sentence has **** multiple banned words: ***", filteredMessage);
  }

  @Test
  void testCaseSensitivityOfFilterMessage() {
    String message = "This is an UGLY situation NO";
    String filteredMessage = m_ChatComponent.filterMessage(message);
    assertEquals("This is an **** situation **", filteredMessage);
  }

  @Test
  void testReplaceWord() {
    Set<String> bannedWords = new HashSet<>();
    bannedWords.add("test"); // add words to the set to test
    bannedWords.add("word");

    String message = "This is a test word.";
    String filteredMessage = ChatComponent.replaceWord(message, bannedWords);
    assertEquals("This is a **** ****.", filteredMessage);
  }

  @Test
  void testReadFile() {
    // Assuming "test-words.txt" is a real file containing "word1\nword2\nword3"
    Set<String> words = ChatComponent.readFile("src/main/resources/bad-words.txt");
    assertTrue(words.contains("Mantel"));
    assertTrue(words.contains("kick"));
    assertTrue(words.contains("harm"));
  }

}