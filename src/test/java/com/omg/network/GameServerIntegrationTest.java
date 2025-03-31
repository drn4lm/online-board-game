package com.omg.network;

import com.omg.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RoomManagerTest {
  private RoomManager roomManager;
  private User adminUser;
  private User regularUser;

  @BeforeEach
  void setUp() {
    roomManager = new RoomManager();
    adminUser = mock(User.class);
    when(adminUser.getUsername()).thenReturn("admin");
    regularUser = mock(User.class);
    when(regularUser.getUsername()).thenReturn("user1");
  }

  @Test
  void testCreateRoom() {
    Room room = roomManager.createRoom("TestRoom", adminUser);
    assertNotNull(room);
    assertEquals(1, roomManager.getRoomList().size());
  }

  @Test
  void testCreateDuplicateRoom() {
    roomManager.createRoom("TestRoom", adminUser);
    Room duplicateRoom = roomManager.createRoom("TestRoom", adminUser);
    assertNull(duplicateRoom);
  }

  @Test
  void testDeleteRoom() {
    roomManager.createRoom("TestRoom", adminUser);
    assertTrue(roomManager.deleteRoom("TestRoom", adminUser));
    assertEquals(0, roomManager.getRoomList().size());
  }

  @Test
  void testDeleteRoomUnauthorized() {
    roomManager.createRoom("TestRoom", adminUser);
    assertFalse(roomManager.deleteRoom("TestRoom", regularUser));
    assertEquals(1, roomManager.getRoomList().size());
  }

  @Test
  void testJoinLeaveRoom() {
    roomManager.createRoom("TestRoom", adminUser);
    assertTrue(roomManager.joinRoom("TestRoom", regularUser));

    RoomInfo info = roomManager.getRoomInfo("TestRoom");
    assertEquals(2, info.participantCount());
    assertTrue(info.participants().contains("user1"));

    assertTrue(roomManager.leaveRoom("TestRoom", regularUser));
    info = roomManager.getRoomInfo("TestRoom");
    assertEquals(1, info.participantCount());
  }

  @Test
  void testAutoCleanupEmptyRoom() {
    Room room = roomManager.createRoom("TestRoom", adminUser);
    assertTrue(roomManager.leaveRoom("TestRoom", adminUser));
    assertEquals(0, roomManager.getRoomList().size());
  }

  @Test
  void testAdminReassignment() {
    User user2 = mock(User.class);
    when(user2.getUsername()).thenReturn("user2");

    roomManager.createRoom("TestRoom", adminUser);
    roomManager.joinRoom("TestRoom", regularUser);
    roomManager.joinRoom("TestRoom", user2);

    // Admin leaves, should reassign to one of the remaining users
    roomManager.leaveRoom("TestRoom", adminUser);

    RoomInfo info = roomManager.getRoomInfo("TestRoom");
    assertTrue(info.admin().equals("user1") || info.admin().equals("user2"));
    assertEquals(2, info.participantCount());
  }

  @Test
  void testConcurrentOperations() throws InterruptedException {
    // Test concurrent room creation
    int threadCount = 10;
    Thread[] threads = new Thread[threadCount];

    for (int i = 0; i < threadCount; i++) {
      final int index = i;
      threads[i] = new Thread(() -> {
        User user = mock(User.class);
        when(user.getUsername()).thenReturn("user" + index);
        roomManager.createRoom("room" + index, user);
      });
      threads[i].start();
    }

    for (Thread thread : threads) {
      thread.join();
    }

    assertEquals(threadCount, roomManager.getRoomList().size());
  }
}