package com.omg.network;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ChatComponentTest {
    private static GameServer gameServer;
    private static ChatComponent chatComponent;
    private static GameClient gameClient;
    private static GameFramework gameFramework;
    // for checking output:
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    PrintStream originalSystemOut = System.out; // Save the original System.out
        
    @BeforeEach
    public void setUp() {
        gameServer = new GameServer(8080); // Create a server
        gameServer.start(); // Start the server
        gameClient = new GameClient("localhost", 8080); // Create a client
        gameClient.connect(); // Connect the client to the server through port 8080
        System.setOut(new PrintStream(outputStream)); // Redirect System.out
    }

    @AfterAll
    public static void endTests() {
      gameClient.disconnect(); // Disconnect the client
    }
    @Test
    void testSendingMessages() {
        chatComponent = new ChatComponent(gameFramework); // Create a chat component
        String testMessage = "Hello World";
        chatComponent.sendMessage(testMessage); // Send a message
        String output = outputStream.toString().trim();

        assertTrue(output.contains("Message sent successfully: " + testMessage));
    }

    @Test
    void sendMessageWithError(){
      chatComponent = new ChatComponent(gameFramework);
      String testMessage = "Testing send message feature";

      chatComponent.sendMessage(testMessage); // Send a message

      String output = outputStream.toString().trim();

      // Assert that the error message is present in the output
      assertTrue(output.contains("Failed to send message:"));
    }

  @Test
  void testFilterMessage_NoBannedWords() {
    //Set<String> bannedWords = new HashSet<>();

    chatComponent = new ChatComponent(gameFramework);

    //bannedWords.add("badword");

    String message = "Hello there";
    String filteredMessage = chatComponent.filterMessage(message);

    // The message should doesnt change since there are no banned words
    assertEquals("Hello there", filteredMessage);
  }

  @Test
  void testFilterMessageWithBannedWords() {
    // Initialize the ChatComponent (the constructor handles reading banned words)
    chatComponent = new ChatComponent(gameFramework);

    // Test message containing a banned word from the file
    String message = "this is a bad word from the file: 1337";
    String filteredMessage = chatComponent.filterMessage(message);

    // The bad word should be replaced with asterisks
    String expectedMessage = "this is a bad word from the file: ****"; // Replace with asterisks
    assertEquals(expectedMessage, filteredMessage);
  }

  @Test
  void testFilterMessageWithMultipleBannedWords() {
    String message = "abbo This is a sentence with addy multiple banned words: 420";
    String filteredMessage = chatComponent.filterMessage(message);
    assertEquals("**** This is a sentence with *** multiple banned words: ***", filteredMessage);
  }
}