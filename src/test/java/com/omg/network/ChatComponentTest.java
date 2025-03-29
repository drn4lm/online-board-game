package com.omg.network;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;

import java.util.List;
import java.util.Set;

public class ChatComponentTest {
    private static GameServer gameServer;
    private static ChatComponent chatComponent;
    private static GameClient gameClient;
    private static GameFramework gameFramework;

    @BeforeEach
    public void setUp() {
        gameServer = new GameServer(8080); // Create a server
        gameServer.start(); // Start the server
        gameClient = new GameClient("localhost", 8080); // Create a client
        gameClient.connect(); // Connect the client to the server through port 8080
        chatComponent = new ChatComponent(gameFramework); // Create a chat component
    }

    @AfterAll
    public static void endTests() {
      gameClient.disconnect(); // Disconnect the client
    }
    @Test
    void testFilterMessageReplacesBannedWords() {
        // Set up banned words
        Set<String> bannedWords = Set.of("badword", "inappropriate");
        ChatComponent.readFile("src/main/resources/bad-words.txt", bannedWords);

        // Test: Filter a message containing banned words
        String filteredMessage = chatComponent.filterMessage("This is a badword example");
        assertEquals("This is a ******* example", filteredMessage);

        filteredMessage = chatComponent.filterMessage("This message is clean");
        assertEquals("This message is clean", filteredMessage);  // Should remain unchanged
    }
}