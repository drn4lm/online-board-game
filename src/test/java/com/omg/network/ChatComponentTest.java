package com.omg.network;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;
import java.util.List;

public class ChatComponentTest {
    private ChatComponent chatComponent; //create an instance of ChatComponent class

    public ChatComponentTest(GameFramework mockGameFramework) {
        super(mockGameFramework);

    }   
    @BeforeEach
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
}
