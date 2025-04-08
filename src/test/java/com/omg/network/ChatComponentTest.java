package com.omg.network;

import com.omg.games.components.ChatFlag;
import com.omg.games.components.ChatMessage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;

import org.junit.jupiter.params.ParameterizedTest;

import java.util.List;

public class ChatComponentTest {

  private GameFramework mockGameFramework;
  private GameClient mockGameClient;
  private ChatComponent chatComponent; //create an instance of ChatComponent class

  public ChatComponentTest(GameFramework mockGameFramework) {
    super();
    chatComponent = new ChatComponent(mockGameFramework);
  }

  private ChatComponentTest chatComponentTest;

  @BeforeEach
  void setup() {
    mockGameClient = new GameClient("localhost", 12345);
    mockGameFramework = new GameFramework(mockGameClient)
    {
      @Override
      public void initializeGame()
      {

      }
    };
    chatComponentTest = new ChatComponentTest(mockGameFramework);
  }

    @Test
    public void testReceiveMessage() {
        // Assume you have a JSON message that gets parsed
        String jsonMessage = "{\"username\":\"player1\", \"message\":\"Hello, player!\"}";

        // call recieveMessage to simulate receiving a message
        chatComponent.receiveMessage(jsonMessage);
        
        // Get the message log after calling receiveMessage
        List<ChatMessage> messageLog = chatComponent.getMessageLog();

        // Assert that the log contains one message
        assertEquals(1, messageLog.size(), "The message log should contain exactly one message.");

        // Assert that the logged message matches the expected message
        ChatMessage loggedMessage = messageLog.get(0);
        assertEquals("player1", loggedMessage.getUsername(), "The username should be 'player1'.");
        assertEquals("Hello, player!", loggedMessage.getMessage(), "The message content should match the received message.");
    }


    @Test
    public void testDetectSpam() throws InterruptedException
    {
      // Generic username
      String username = "dog123";

      //send two messages from the same user 2 seconds apart, anything sent less than 4 seconds apart counts as spam
      String message = "hey!";
      chatComponent.logMessage(username, message);
      Thread.sleep(2000);
      chatComponent.logMessage(username, message);

      //checks to see the message was flagged as spam but stays unchanged
      assertEquals("hey!", chatComponent.detectSpam(chatComponent.getMessageLog().getLast()), "the message should remain unchanged");
      assertEquals(ChatFlag.SPAM, ChatComponent.checkFlag(chatComponent.getMessageLog().getLast()), "should be flagged as spam due to frequency");

      //wait 5 seconds to avoid triggering frequency spam
      Thread.sleep(5000);
      chatComponent.logMessage(username, message);
      Thread.sleep(5000);
      chatComponent.logMessage(username, message);

      //ensures that there is not a false positive, and message remains unflagged
      assertEquals("hey!", chatComponent.detectSpam(chatComponent.getMessageLog().getLast()), "the message should remain unchanged");
      assertEquals(ChatFlag.NONE, ChatComponent.checkFlag(chatComponent.getMessageLog().getLast()), "message should not be flagged as spam");

      //wait 5 seconds to avoid triggering frequency spam
      Thread.sleep(5000);
      //message with character "i" repeating more than 6 times in a row
      message = "hiiiiiiiiiiiiiiii";
      chatComponent.logMessage(username, message);

      //checks to make sure message is shortened to "hii" and is flagged as spam
      assertEquals("hii", chatComponent.detectSpam(chatComponent.getMessageLog().getLast()), "should shorten to two of the repeated characters");
      assertEquals(ChatFlag.SPAM, ChatComponent.checkFlag(chatComponent.getMessageLog().getLast()), "should be flagged as spam due to character repetitions");

      //wait 5 seconds to avoid triggering frequency spam
      Thread.sleep(5000);
      //message made entirely of the substring "hey" repeated
      message = "heyheyheyheyheyheyheyhey";
      chatComponent.logMessage(username, message);
      //checks to make sure the message is shortened to one iteration of "hey" and is flagged as spam
      assertEquals("hey", chatComponent.detectSpam(chatComponent.getMessageLog().getLast()), "should shorten to one iteration of the repeating substring");
      assertEquals(ChatFlag.SPAM, ChatComponent.checkFlag(chatComponent.getMessageLog().getLast()), "should be flagged as spam due to substring repetitions");

    }


    @Test
    public void testDecidePunishmentFirstFlagDoesNotMute() {
      ChatMessage message = new ChatMessage("player1", "First offense");
      chatComponent.decidePunishment(message);

      assertFalse(chatComponent.isMuted("player 1"),
                  "User should not be muted on first flag — only a warning is given.");
    }

    @Test
    public void testDecidePunishmentSecondFlagMutesFor3Minutes() {
      ChatMessage message = new ChatMessage("player 1", "Offense 2");
      chatComponent.decidePunishment(message); // 1st flag (warning)
      chatComponent.decidePunishment(message); // 2nd flag (3-minute mute)

      assertTrue(chatComponent.isMuted("player 1"),
                 "User should be muted on second flag.");
    }

    @Test
    public void testIsMutedReturnsFalseWhenNotMuted() {
      assertFalse(chatComponent.isMuted("goodPlayer"),
                  "User with no flags should not be muted.");
    }

    @Test
    public void testIsMutedReturnsTrueImmediatelyAfterMute() {
      ChatMessage message = new ChatMessage("badPlayer", "Spam here");
      // simulate multiple offenses
      for (int i = 0; i < 4; i++) {
        chatComponent.decidePunishment(message);
      }
      assertTrue(chatComponent.isMuted("badPlayer"),
                 "User should be muted after repeated offenses.");
    }
}
