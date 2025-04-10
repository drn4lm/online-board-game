package com.omg.games.matchmaking;

import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.types.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class MatchmakingManagerTest
{
  private MatchmakingManager m_MatchmakingManager;
  // We'll use a small default capacity for testing.
  private final int m_uiDefaultCapacity = 4;

  @BeforeEach
  void setUp()
  {
    m_MatchmakingManager = new MatchmakingManager(m_uiDefaultCapacity);
  }

  @Test
  void testCreateRoom()
  {
    // Create a custom room with capacity 3.
    Result<Room> result = m_MatchmakingManager.createRoom("TestRoom", 3);
    assertTrue(result.succeeded(), "Room creation should succeed");

    Room room = result.getValue().get();
    assertNotNull(room, "Created room should not be null");
    assertEquals("TestRoom", room.getRoomName());
    assertEquals(3, room.getCapacity());
    // Verify that the room is registered within the MatchmakingManager.
    assertNotNull(m_MatchmakingManager.getRoom(room.getRoomId()));
  }

  @Test
  void testJoinRoomSuccess()
  {
    // Create a room, then attempt to join a user.
    Result<Room> result = m_MatchmakingManager.createRoom("JoinRoom", 3);
    assertTrue(result.succeeded());

    Room         room       = result.getValue().get();
    User         user       = new User("ivy", "hash", "salt", "ivy@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    Result<Void> joinResult = m_MatchmakingManager.joinRoom(room.getRoomId(), user);
    assertTrue(joinResult.succeeded(), "User should join the room successfully");
    assertTrue(room.getUsers().contains(user), "Room should contain the joined user");
  }

  @Test
  void testJoinRoomNonexistent()
  {
    // Attempt to join a room that does not exist.
    User         user       = new User("john", "hash", "salt", "john@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    Result<Void> joinResult = m_MatchmakingManager.joinRoom("NonexistentRoom", user);
    assertFalse(joinResult.succeeded(), "Joining a non-existent room should fail");
    assertTrue(joinResult.getErrorMessage().contains("does not exist"));
  }

  @Test
  void testLeaveRoomSuccess()
  {
    // Create a room and add a user; then remove the user.
    Result<Room> result = m_MatchmakingManager.createRoom("LeaveRoom", 3);
    assertTrue(result.succeeded());

    Room room = result.getValue().get();
    User user = new User("mike", "hash", "salt", "mike@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    m_MatchmakingManager.joinRoom(room.getRoomId(), user);
    Result<Void> leaveResult = m_MatchmakingManager.leaveRoom(room.getRoomId(), user);
    assertTrue(leaveResult.succeeded(), "User should leave the room successfully");
    // When the room becomes empty, it is automatically removed.
    assertNull(m_MatchmakingManager.getRoom(room.getRoomId()), "Empty room should be removed from MatchmakingManager");
  }

  @Test
  void testLeaveRoomNonexistent()
  {
    // Attempt to leave a room that does not exist.
    User         user        = new User("nancy", "hash", "salt", "nancy@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    Result<Void> leaveResult = m_MatchmakingManager.leaveRoom("NonexistentRoom", user);
    assertFalse(leaveResult.succeeded(), "Leaving a non-existent room should fail");
    assertTrue(leaveResult.getErrorMessage().contains("does not exist"));
  }

  @Test
  void testProcessMatchmakingQueueCreatesAutoRoom()
  {
    // Enqueue exactly m_uiDefaultCapacity users.
    User user1 = new User("alice", "hash1", "salt1", "alice@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    User user2 = new User("bob", "hash2", "salt2", "bob@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    User user3 = new User("charlie", "hash3", "salt3", "charlie@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    User user4 = new User("diana", "hash4", "salt4", "diana@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");

    m_MatchmakingManager.addToMatchmakingQueue(user1);
    m_MatchmakingManager.addToMatchmakingQueue(user2);
    m_MatchmakingManager.addToMatchmakingQueue(user3);
    m_MatchmakingManager.addToMatchmakingQueue(user4);

    m_MatchmakingManager.processMatchmakingQueue();

    List<Room> listRooms = m_MatchmakingManager.listRooms();
    assertFalse(listRooms.isEmpty(), "At least one auto-created room should be present");
    // Verify that the auto-created room has exactly m_uiDefaultCapacity users.
    boolean bFoundAutoRoom = false;
    for (Room room : listRooms)
    {
      if (room.getRoomName().startsWith("AutoRoom-"))
      {
        bFoundAutoRoom = true;
        assertEquals(m_uiDefaultCapacity, room.getUsers().size(), "Auto room should contain the default number of users");
      }
    }
    assertTrue(bFoundAutoRoom, "At least one auto-created room should be found");
  }

  @Test
  void testMultipleMatchmakingQueueProcessing()
  {
    // Enqueue enough users to form two auto rooms.
    int uiRoomsToCreate = 2;
    int uiTotalUsers    = uiRoomsToCreate * m_uiDefaultCapacity;
    for (int i = 1; i <= uiTotalUsers; ++i)
    {
      User user = new User("user" + i, "hash" + i, "salt" + i, "user" + i + "@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name" + i);
      m_MatchmakingManager.addToMatchmakingQueue(user);
    }

    m_MatchmakingManager.processMatchmakingQueue();
    List<Room> listRooms = m_MatchmakingManager.listRooms();
    // Count auto-created rooms.
    long uiAutoRoomCount = listRooms.stream().filter(oRoom -> oRoom.getRoomName().startsWith("AutoRoom-")).count();
    assertEquals(uiRoomsToCreate, uiAutoRoomCount, "Should create exactly two auto-rooms");
  }
}
