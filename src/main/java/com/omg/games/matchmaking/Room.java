package com.omg.games.matchmaking;

import com.omg.types.Result;
import com.omg.profile.User;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a game room that holds a list of Users.
 *
 * @version 1.0.0
 */
public class Room
{
  // Member variables using m_ prefix and Hungarian notation:
  private final String m_sRoomId;
  private final String m_sRoomName;
  private final int    m_uiCapacity;

  // List of users in the room.
  private final List<User> m_UserList = new ArrayList<>();

  /**
   * Constructs a new Room.
   *
   * @param sRoomId    The unique room identifier.
   * @param sRoomName  The human-readable name of the room.
   * @param uiCapacity The maximum number of users allowed.
   */
  public Room(String sRoomId, String sRoomName, int uiCapacity)
  {
    m_sRoomId    = sRoomId;
    m_sRoomName  = sRoomName;
    m_uiCapacity = uiCapacity;
  }

  /**
   * Adds a user to the room.
   *
   * @param user The user to add.
   * @return A Result indicating success or failure. Failure occurs if the room is
   *         full or if the user is already present.
   */
  public synchronized Result<Void> addUser(User user)
  {
    if (isFull())
    {
      return Result.failure("Room " + m_sRoomId + " is full.");
    }
    if (m_UserList.contains(user))
    {
      return Result.failure("User " + user.getUsername() + " is already in the room.");
    }
    m_UserList.add(user);
    return Result.success();
  }

  /**
   * Removes a user from the room.
   *
   * @param user The user to remove.
   * @return A Result indicating success or failure if the user was not found.
   */
  public synchronized Result<Void> removeUser(User user)
  {
    if (!m_UserList.contains(user))
    {
      return Result.failure("User " + user.getUsername() + " not found in room " + m_sRoomId + ".");
    }
    m_UserList.remove(user);
    return Result.success();
  }

  /**
   * Checks if the room is full.
   *
   * @return true if the number of users reaches the capacity.
   */
  public synchronized boolean isFull()
  {
    return m_UserList.size() >= m_uiCapacity;
  }

  /**
   * Checks if the room is empty.
   *
   * @return true if no users remain.
   */
  public synchronized boolean isEmpty()
  {
    return m_UserList.isEmpty();
  }

  /**
   * Returns a copy of the list of users in the room.
   *
   * @return The list of users.
   */
  public synchronized List<User> getUsers()
  {
    return new ArrayList<>(m_UserList);
  }

  public String getRoomId()
  {
    return m_sRoomId;
  }

  public String getRoomName()
  {
    return m_sRoomName;
  }

  public int getCapacity()
  {
    return m_uiCapacity;
  }

  @Override
  public synchronized String toString()
  {
    return "Room{" + "roomId='" + m_sRoomId + '\'' + ", roomName='" + m_sRoomName + '\'' + ", capacity=" + m_uiCapacity + ", users=" + m_UserList + '}';
  }
}