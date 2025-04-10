package com.omg.games.matchmaking;

import com.omg.profile.User;
import com.omg.types.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.omg.profile.Region;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest
{
  private Room m_Room;
  private User m_User1;
  private User m_User2;
  private User m_User3;

  @BeforeEach
  void setUp()
  {
    // Create a Room with capacity 2.
    m_Room  = new Room("Room-1", "TestRoom", 2);
    m_User1 = new User("alice", "hash1", "salt1", "alice@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    m_User2 = new User("bob", "hash2", "salt2", "bob@example.com", Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
    m_User3 = new User("charlie", "hash3", "salt3", "charlie@example.com",Optional.empty(), Region.NORTH_AMERICA, Instant.MIN, "name");
  }

  @Test
  void testAddUserSuccess()
  {
    // Add a new user and verify the result and room state.
    Result<Void> result = m_Room.addUser(m_User1);
    assertTrue(result.succeeded(), "User should be added successfully");

    List<User> listUsers = m_Room.getUsers();
    assertEquals(1, listUsers.size(), "Room should contain exactly one user");
    assertTrue(listUsers.contains(m_User1), "Room should contain the added user");
  }

  @Test
  void testAddUserDuplicate()
  {
    // Add the same user twice.
    m_Room.addUser(m_User1);
    Result<Void> result = m_Room.addUser(m_User1);
    assertFalse(result.succeeded(), "Adding the same user twice should fail");

    // The error message should indicate the duplicate.
    assertTrue(result.getErrorMessage().contains("already in the room"));
    assertEquals(1, m_Room.getUsers().size(), "Room should still contain only one user");
  }

  @Test
  void testRoomIsFull()
  {
    // Fill the room to capacity.
    m_Room.addUser(m_User1);
    m_Room.addUser(m_User2);
    assertTrue(m_Room.isFull(), "Room should be reported as full");

    // Attempt to add an extra user.
    Result<Void> result = m_Room.addUser(m_User3);
    assertFalse(result.succeeded(), "Adding user to full room should fail");
    assertTrue(result.getErrorMessage().contains("full"));
  }

  @Test
  void testRemoveUserSuccess()
  {
    // Add a user and then remove them.
    m_Room.addUser(m_User1);
    Result<Void> result = m_Room.removeUser(m_User1);
    assertTrue(result.succeeded(), "User removal should succeed");
    assertFalse(m_Room.getUsers().contains(m_User1), "User should no longer be in the room");
    assertTrue(m_Room.isEmpty(), "Room should be empty after removal");
  }

  @Test
  void testRemoveUserNotPresent()
  {
    // Try to remove a user that was never added.
    Result<Void> result = m_Room.removeUser(m_User1);
    assertFalse(result.succeeded(), "Removing a non-existent user should fail");
    assertTrue(result.getErrorMessage().contains("not found"));
  }

  @Test
  void testGetters()
  {
    // Verify that getters return the proper values.
    assertEquals("Room-1", m_Room.getRoomId());
    assertEquals("TestRoom", m_Room.getRoomName());
    assertEquals(2, m_Room.getCapacity());
  }
}