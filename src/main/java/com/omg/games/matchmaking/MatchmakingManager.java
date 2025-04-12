package com.omg.games.matchmaking;

import com.omg.types.Result;
import com.omg.log.Log;
import com.omg.profile.User;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles matchmaking and room management on the server side. It employs our
 * Result API to report operation outcomes.
 *
 * @version 1.0.0
 */
public class MatchmakingManager
{
  private final ConcurrentHashMap<String, Room> m_RoomMap          = new ConcurrentHashMap<>();
  private final ConcurrentLinkedQueue<User>     m_MatchmakingQueue = new ConcurrentLinkedQueue<>();
  private final AtomicInteger                   m_RoomCounter      = new AtomicInteger(0);
  private IRoomAssignmentAlgorithm              m_RoomAssignmentAlgorithm;
  private final int                             m_uiDefaultRoomCapacity;

  /**
   * Constructs a MatchmakingManager with a specified default room capacity.
   *
   * @param uiDefaultRoomCapacity The maximum number of users allowed in a room.
   */
  public MatchmakingManager(int uiDefaultRoomCapacity)
  {
    if (uiDefaultRoomCapacity < 1)
    {
      throw new IllegalArgumentException("Room capacity must be at least 1.");
    }
    m_uiDefaultRoomCapacity = uiDefaultRoomCapacity;
  }

  /**
   * Creates a new room with a given name and capacity.
   *
   * @param sRoomName  The desired room name.
   * @param uiCapacity The maximum number of users in the room.
   * @return A Result containing the new Room or an error message.
   */
  public Result<Room> createRoom(String sRoomName, int uiCapacity)
  {
    String sRoomId = "Room-" + m_RoomCounter.incrementAndGet();
    Room   room    = new Room(sRoomId, sRoomName, uiCapacity);
    m_RoomMap.put(sRoomId, room);
    return Result.success(room);
  }

  /**
   * Overloaded method to create a room using the default room capacity.
   *
   * @param sRoomName The desired room name.
   * @return A Result containing the new Room.
   */
  public Result<Room> createRoom(String sRoomName)
  {
    return createRoom(sRoomName, m_uiDefaultRoomCapacity);
  }

  /**
   * Allows a user to join an existing room.
   *
   * @param sRoomId The identifier of the room.
   * @param user    The user requesting to join.
   * @return A Result<Void> indicating success or the reason for failure.
   */
  public Result<Void> joinRoom(String sRoomId, User user)
  {
    for (Room room : m_RoomMap.values())
    {
      List<User> roomUsers = room.getUsers();
      for (int i = 0 ; i < roomUsers.size(); ++i)
      {
        User roomUser = roomUsers.get(i);

        if (roomUser.getUsername().equals(user.getUsername()))
        {
          room.removeUser(roomUser);
          roomUsers.remove(i);
          break;
        }
      }
    }
    Room room = m_RoomMap.get(sRoomId);
    if (room != null)
    {
      return room.addUser(user);
    }
    return Result.failure("Room " + sRoomId + " does not exist.");
  }

  /**
   * Allows a user to leave a specified room. If the room becomes empty after
   * removal, it is automatically removed.
   *
   * @param sRoomId The identifier of the room.
   * @param user    The user leaving the room.
   * @return A Result<Void> indicating the outcome.
   */
  public Result<Void> leaveRoom(String sRoomId, User user)
  {
    Room room = m_RoomMap.get(sRoomId);
    if (room != null)
    {
      Result<Void> resultRemove = room.removeUser(user);
      if (resultRemove.succeeded() && room.isEmpty())
      {
        m_RoomMap.remove(sRoomId);
      }
      return resultRemove;
    }
    return Result.failure("Room " + sRoomId + " does not exist.");
  }

  /**
   * Adds a user to the matchmaking queue.
   *
   * @param user The user to queue.
   */
  public void addToMatchmakingQueue(User user)
  {
    m_MatchmakingQueue.offer(user);
  }

  public void removeFromMatchmakingQueue(User user)
  {
    m_MatchmakingQueue.remove(user);
  }

  /**
   * Sets a custom room assignment algorithm for processing the matchmaking queue.
   *
   * @param assignmentAlgorithm The algorithm to use.
   */
  public void setRoomAssignmentAlgorithm(IRoomAssignmentAlgorithm assignmentAlgorithm)
  {
    m_RoomAssignmentAlgorithm = assignmentAlgorithm;
  }

  /**
   * Processes the matchmaking queue. When enough users are waiting (>=
   * m_uiDefaultRoomCapacity), an auto room is created and the users are added to
   * that room.
   */
  public synchronized void processMatchmakingQueue()
  {
    if (m_RoomAssignmentAlgorithm != null)
    {
      // Delegate the grouping logic to the provided algorithm.
      m_RoomAssignmentAlgorithm.processQueue(m_MatchmakingQueue, this, m_uiDefaultRoomCapacity);
    } else
    {
      // Default behavior: group users based solely on m_uiDefaultRoomCapacity.
      while (m_MatchmakingQueue.size() >= m_uiDefaultRoomCapacity)
      {
        List<User> listUsersForRoom = new ArrayList<>();
        for (int i = 0; i < m_uiDefaultRoomCapacity; ++i)
        {
          User user = m_MatchmakingQueue.poll();
          if (user != null)
          {
            listUsersForRoom.add(user);
          }
        }

        // Create a new auto-named room.
        Result<Room> roomResult = createRoom("AutoRoom-" + m_RoomCounter.get(), m_uiDefaultRoomCapacity);
        if (roomResult.succeeded())
        {
          Room room = roomResult.getValue().get();
          for (User user : listUsersForRoom)
          {
            Result<Void> addResult = room.addUser(user);
            if (addResult.failed())
            {
              // Log error if a user cannot be added (e.g., duplicate or room full).
              Log.error("Failed to add user " + user.getUsername() + ": " + addResult.getErrorMessage());
            }
          }
          Log.info("Created room: " + room.getRoomId() + " with users: " + room.getUsers());
        } else
        {
          Log.error("Failed to create room: " + roomResult.getErrorMessage());
        }
      }
    }
  }

  /**
   * Retrieves a room by its ID.
   *
   * @param sRoomId The room identifier.
   * @return The Room object, or null if not found.
   */
  public Room getRoom(String sRoomId)
  {
    return m_RoomMap.get(sRoomId);
  }

  /**
   * Returns a list of all active rooms.
   *
   * @return A list of Room objects.
   */
  public List<Room> listRooms()
  {
    return new ArrayList<>(m_RoomMap.values());
  }
}