package com.omg.network;

import com.omg.log.Log;
import com.omg.user.User;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class RoomManager {
  private final Map<String, Room> rooms = new ConcurrentHashMap<>();
  private final ReentrantLock roomOperationLock = new ReentrantLock();

  /**
   * Creates a new room with the specified name and admin user
   * @param roomName Name of the room to create
   * @param admin User who creates the room (becomes admin)
   * @return Created room or null if room already exists
   */
  public Room createRoom(String roomName, User admin) {
    roomOperationLock.lock();
    try {
      if (rooms.containsKey(roomName)) {
        Log.warn("Room already exists: " + roomName);
        return null;
      }

      Room newRoom = new Room(roomName, admin);
      rooms.put(roomName, newRoom);
      Log.info("Room created: " + roomName + " by " + admin.getUsername());
      return newRoom;
    } finally {
      roomOperationLock.unlock();
    }
  }

  /**
   * Deletes a room and notifies all participants
   * @param roomName Name of the room to delete
   * @param requester User requesting the deletion (must be admin)
   * @return true if deletion was successful
   */
  public boolean deleteRoom(String roomName, User requester) {
    roomOperationLock.lock();
    try {
      Room room = rooms.get(roomName);
      if (room == null) {
        Log.warn("Room not found for deletion: " + roomName);
        return false;
      }

      if (!room.isAdmin(requester)) {
        Log.warn("Unauthorized deletion attempt by " + requester.getUsername());
        return false;
      }

      room.broadcastMessage("Room is being deleted by admin");
      rooms.remove(roomName);
      Log.info("Room deleted: " + roomName);
      return true;
    } finally {
      roomOperationLock.unlock();
    }
  }

  /**
   * Adds a user to a room
   * @param roomName Name of the room to join
   * @param user User joining the room
   * @return true if join was successful
   */
  public boolean joinRoom(String roomName, User user) {
    Room room = rooms.get(roomName);
    if (room == null) {
      Log.warn("Room not found: " + roomName);
      return false;
    }

    return room.addUser(user);
  }

  /**
   * Removes a user from a room
   * @param roomName Name of the room to leave
   * @param user User leaving the room
   * @return true if leave was successful
   */
  public boolean leaveRoom(String roomName, User user) {
    Room room = rooms.get(roomName);
    if (room == null) {
      Log.warn("Room not found: " + roomName);
      return false;
    }

    boolean success = room.removeUser(user);

    // Clean up empty rooms
    if (success && room.isEmpty()) {
      rooms.remove(roomName);
      Log.info("Removed empty room: " + roomName);
    }

    return success;
  }

  /**
   * Gets a list of all active rooms
   * @return List of room names
   */
  public List<String> getRoomList() {
    return new ArrayList<>(rooms.keySet());
  }

  /**
   * Gets information about a specific room
   * @param roomName Name of the room
   * @return Room information or null if not found
   */
  public RoomInfo getRoomInfo(String roomName) {
    Room room = rooms.get(roomName);
    return room != null ? room.getRoomInfo() : null;
  }
}