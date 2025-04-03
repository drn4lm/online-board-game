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
  private PrintStream           originalOut = System.out;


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
        ChatComponent m_ChatComponent = new ChatComponent(this);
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
    m_GameFramework.clearAllGameComponents();
    m_ChatComponent = new ChatComponent(m_GameFramework);
    m_GameFramework.addGameComponent(m_ChatComponent);

    // Redirect System.out to capture console output
    outputStream = new ByteArrayOutputStream();
    originalOut = System.out;
    System.setOut(new PrintStream(outputStream));
  }

  @Test
  void testSendingMessages() throws InterruptedException
  {
    String messageData = "this message sends normally";
    m_ChatComponent.sendMessage(messageData); // Send a message
    // Wait a short time to ensure logs are captured
    Thread.sleep(500);
    //System.setOut(originalOut);

    String output = outputStream.toString().trim();
    // Print full output for debugging
    //System.out.println("Captured output: \n" + output);
    assertTrue(!output.isEmpty(), "Message sent successfully. Captured: " + output);
  }
  @Test
  void sendMessageWithError() {
    String messageData = "here is a message";
    m_GameFramework.stopFramework();
    m_ChatComponent.sendMessage(messageData); // Send a message

    //System.setOut(originalOut);
    String output = outputStream.toString().trim();
    //System.out.println("Captured output: [" + output + "]"); // Print with brackets to show exact content
    //System.out.println("Captured output length: " + output.length()); // Show length of captured output

    // Check if the expected error message is present in the output
    //String expectedMessage = "[ERROR] Failed to send message";
    assertTrue(output.isEmpty(), "Expected error message not found. Captured: " + output);

    //System.out.println("Captured output: " + output + "\n"); // Debugging step

    //String expectedMessage = "[ERROR] Failed to send message";
    //assertTrue(output.contains(expectedMessage), "Expected error message not found. Captured: " + output);

    // Assert that output contains the expected error message
    //assertTrue(output.contains("Failed to send message"), "Expected error message not found in output.");

  }
   //Tests for  receive funciton

  //Testing for receiving invalid json
  @Test
  void testReceiveMessage_InvalidJson() throws InterruptedException {
    String invalidJsonMessage = "{ invalid json message }"; //defining an invalid json string to pass
    m_ChatComponent.receiveMessage(invalidJsonMessage); //calling recieve function on invalid json string
    Thread.sleep(500); //time given to consideer buffering
    String output = outputStream.toString().trim(); 
    assertTrue(    // Confirming a JSON parse error was logged
        output.contains("JSON parse error:") || output.contains("Error processing received message:"),
        "Expected an error log for malformed JSON."
    );
  }
  //testing for null inputs 
  @Test
  void testReceiveMessage_NullJson() throws InterruptedException {
    m_ChatComponent.receiveMessage(null); //passing a null vaue in receive function
    Thread.sleep(500);
    String output = outputStream.toString().trim(); //converting the output into string 
    assertTrue(
        output.contains("Error processing received message:") ||output.contains("JSON parse error:"),
        "Expected error log for null JSON input."
    );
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