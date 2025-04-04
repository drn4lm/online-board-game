package com.omg.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.ChatComponent;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

class ChatComponentTest {

  private TestChatComponent chatComponent;
  private TestGameFramework gameFramework;
  private TestGameClient gameClient;

  // Test implementations
  private static class TestGameClient extends GameClient {
    public TestGameClient() {
      super("test://localhost");
    }

    @Override
    public CompletableFuture<Map<String, Object>> sendMessage(
      Map<String, Object> messageMap,
      Optional<String> type,
      TransmitMode mode) {
      // Simulate successful response
      return CompletableFuture.completedFuture(
        Map.of("status", "success", "content", messageMap.get("content"))
                                              );
    }
  }

  private static class TestGameFramework extends GameFramework {
    public TestGameFramework(GameClient client) {
      super(client);
    }

    @Override
    public void initializeGame() {
      // No special initialization needed for tests
    }
  }

  private static abstract class TestChatComponent extends ChatComponent
  {
    public TestChatComponent(GameFramework framework) {
      super(framework);
    }
  }

  @BeforeEach
  void setUp() {
    gameClient = new TestGameClient();
    gameFramework = new TestGameFramework(gameClient);
    chatComponent = new TestChatComponent(gameFramework);
  }

  @Test
  void testInitialState() {
    Set<String> rooms = chatComponent.getAllRooms();
    assertEquals(1, rooms.size());
    assertTrue(rooms.contains("global"));
    assertTrue(chatComponent.getMessageLog().isEmpty());
  }

  @Test
  void testRoomManagement() {
    // Create room
    assertTrue(chatComponent.createRoom("testRoom"));
    assertEquals(2, chatComponent.getAllRooms().size());

    // Try duplicate creation
    assertFalse(chatComponent.createRoom("testRoom"));

    // Delete room
    assertTrue(chatComponent.deleteRoom("testRoom"));
    assertEquals(1, chatComponent.getAllRooms().size());

    // Try delete default room
    assertFalse(chatComponent.deleteRoom("global"));
  }

  @Test
  void testUserManagement() {
    chatComponent.createRoom("testRoom");

    // Add users
    assertTrue(chatComponent.addUserToRoom("user1", "testRoom"));
    assertTrue(chatComponent.addUserToRoom("user2", "testRoom"));

    // Verify users
    Set<String> users = chatComponent.getUsersInRoom("testRoom");
    assertEquals(2, users.size());
    assertTrue(users.contains("user1"));
    assertTrue(users.contains("user2"));

    // Remove user
    assertTrue(chatComponent.removeUserFromRoom("user1", "testRoom"));
    users = chatComponent.getUsersInRoom("testRoom");
    assertEquals(1, users.size());
    assertFalse(users.contains("user1"));
  }

  @Test
  void testMessageHandling() {
    // Log messages
    chatComponent.logMessage("user1", "Hello", "global");
    chatComponent.logMessage("user2", "World", "global");

    // Verify messages
    assertEquals(2, chatComponent.getMessageLog().size());
    assertEquals(2, chatComponent.getRoomMessageHistory("global").size());

    // Test room-specific history
    chatComponent.createRoom("testRoom");
    chatComponent.logMessage("user3", "Test", "testRoom");
    assertEquals(1, chatComponent.getRoomMessageHistory("testRoom").size());
  }

  @Test
  void testMessageSending() {
    chatComponent.createRoom("testRoom");

    // Test successful message send
    chatComponent.sendMessage("Test message", "testRoom");

    // Verify message was logged (assuming send was successful)
    assertEquals(1, chatComponent.getMessageLog().size());
  }

  @Test
  void testMessageFiltering() {
    // Test with banned word (assuming "badword" is in the list)
    String filtered = chatComponent.filterMessage("This is a badword test");
    assertTrue(filtered.contains("*******"));

    // Test clean message
    String clean = chatComponent.filterMessage("This is clean");
    assertEquals("This is clean", clean);
  }

  @Test
  void testInvalidRoomOperations() {
    // Test operations on non-existent room
    assertEquals(0, chatComponent.getUsersInRoom("invalid").size());
    assertEquals(0, chatComponent.getRoomMessageHistory("invalid").size());
    assertFalse(chatComponent.addUserToRoom("user1", "invalid"));
    assertFalse(chatComponent.removeUserFromRoom("user1", "invalid"));
  }
}