package com.omg.games.matchmaking;

import com.omg.types.Result;
import com.omg.usermanagement.ProfileService;
import com.omg.profile.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

  public static Result<Map<String, Object>> packRoomMap(Room room)
  {
    Map<String, Object> roomMap = new HashMap<>();

    roomMap.put("class", Room.class.toString());
    roomMap.put("id", room.getRoomId());
    roomMap.put("name", room.getRoomName());
    roomMap.put("capacity", room.getCapacity());
    roomMap.put("users", room.getUsers());

    List<Map<String, Object>> userList = new ArrayList<>();
    for (var user : room.getUsers())
    {
      Result<Map<String, Object>> userMap = ProfileService.packUserMap(user);
      if (userMap.failed())
      {
        return Result.failure(userMap.getErrorMessage());
      }
      userList.add(userMap.getValue().get());
    }

    return Result.success(roomMap);
  }

  public static Result<Room> parseRoomMap(Map<String, Object> roomMap)
  {
    if (!roomMap.containsKey("class"))
    {
      return Result.failure("No class field provided.");
    }
    if (!roomMap.containsKey("id"))
    {
      return Result.failure("No ID field provided.");
    }
    if (!roomMap.containsKey("name"))
    {
      return Result.failure("No name field provided.");
    }
    if (!roomMap.containsKey("capacity"))
    {
      return Result.failure("No capacity field provided.");
    }
    if (!roomMap.containsKey("users"))
    {
      return Result.failure("No users field provided.");
    }

    String sClassName = (String) roomMap.get("class");
    if (!sClassName.equals(Room.class.toString()))
    {
      return Result.failure("Mismatched class type.");
    }

    String  sID        = (String) roomMap.get("id");
    String  sRoomName  = (String) roomMap.get("name");
    Integer uiCapacity = (Integer) roomMap.get("capacity");

    Room room = new Room(sID, sRoomName, uiCapacity);

    @SuppressWarnings("unchecked")
    List<Map<String, Object>> userList = (List<Map<String, Object>>) roomMap.get("users");

    for (var userMap : userList)
    {
      Result<User> userResult = ProfileService.parseUserMap(userMap, false);
      if (userResult.failed())
      {
        return Result.failure(userResult.getErrorMessage());
      }
      room.addUser(userResult.getValue().get());
    }

    return Result.success(room);
  }
}