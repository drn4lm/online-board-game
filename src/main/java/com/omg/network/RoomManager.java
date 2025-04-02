package com.omg.network;

import com.omg.log.Log;
import com.omg.usermanagement.User;
import com.omg.types.Result;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class RoomManager {
  private final Map<String, Room> rooms = new ConcurrentHashMap<>();
  private final ReentrantLock roomOperationLock = new ReentrantLock();

  /**
   * Creates a new room with the specified name and admin user
   * @param roomName Name of the room to create (non-null, non-empty)
   * @param admin User who creates the room (becomes admin, non-null)
   * @return Result containing the created room or error message
   */
  public Result<Room> createRoom(String roomName, User admin) {
    if (roomName == null || roomName.isEmpty()) {
      return Result.failure("Room name cannot be null or empty");
    }
    if (admin == null) {
      return Result.failure("Admin user cannot be null");
    }

    roomOperationLock.lock();
    try {
      if (rooms.containsKey(roomName)) {
        Log.warn("Room already exists: " + roomName);
        return Result.failure("Room already exists");
      }

      Room newRoom = new Room(roomName, admin);
      rooms.put(roomName, newRoom);
      Log.info("Room created: " + roomName + " by " + admin.getUsername());
      return Result.success(newRoom);
    } finally {
      roomOperationLock.unlock();
    }
  }

  /**
   * Deletes a room and notifies all participants
   * @param roomName Name of the room to delete (non-null, non-empty)
   * @param requester User requesting the deletion (must be admin, non-null)
   * @return Result indicating success or failure
   */
  public Result<Void> deleteRoom(String roomName, User requester) {
    if (roomName == null || roomName.isEmpty()) {
      return Result.failure("Room name cannot be null or empty");
    }
    if (requester == null) {
      return Result.failure("Requester cannot be null");
    }

    roomOperationLock.lock();
    try {
      Room room = rooms.get(roomName);
      if (room == null) {
        Log.warn("Room not found for deletion: " + roomName);
        return Result.failure("Room not found");
      }

      if (!room.isAdmin(requester)) {
        Log.warn("Unauthorized deletion attempt by " + requester.getUsername());
        return Result.failure("Only room admin can delete the room");
      }

      room.broadcastMessage("Room is being deleted by admin");
      rooms.remove(roomName);
      Log.info("Room deleted: " + roomName);
      return Result.success();
    } finally {
      roomOperationLock.unlock();
    }
  }

  /**
   * Adds a user to a room
   * @param roomName Name of the room to join (non-null, non-empty)
   * @param user User joining the room (non-null)
   * @return Result indicating success or failure
   */
  public Result<Void> joinRoom(String roomName, User user) {
    if (roomName == null || roomName.isEmpty()) {
      return Result.failure("Room name cannot be null or empty");
    }
    if (user == null) {
      return Result.failure("User cannot be null");
    }

    Room room = rooms.get(roomName);
    if (room == null) {
      Log.warn("Room not found: " + roomName);
      return Result.failure("Room not found");
    }

    return room.addUser(user);
  }

  /**
   * Removes a user from a room
   * @param roomName Name of the room to leave (non-null, non-empty)
   * @param user User leaving the room (non-null)
   * @return Result indicating success or failure
   */
  public Result<Void> leaveRoom(String roomName, User user) {
    if (roomName == null || roomName.isEmpty()) {
      return Result.failure("Room name cannot be null or empty");
    }
    if (user == null) {
      return Result.failure("User cannot be null");
    }

    Room room = rooms.get(roomName);
    if (room == null) {
      Log.warn("Room not found: " + roomName);
      return Result.failure("Room not found");
    }

    Result<Void> result = room.removeUser(user);

    // Clean up empty rooms if removal was successful
    if (result.isSuccess() && room.isEmpty()) {
      roomOperationLock.lock();
      try {
        // Double-check if room is still empty
        if (room.isEmpty()) {
          rooms.remove(roomName);
          Log.info("Removed empty room: " + roomName);
        }
      } finally {
        roomOperationLock.unlock();
      }
    }

    return result;
  }

  /**
   * Gets a list of all active rooms
   * @return Result containing list of room names or error
   */
  public Result<List<String>> getRoomList() {
    return Result.success(new ArrayList<>(rooms.keySet()));
  }

  /**
   * Gets information about a specific room
   * @param roomName Name of the room (non-null, non-empty)
   * @return Result containing room information or error
   */
  public Result<RoomInfo> getRoomInfo(String roomName) {
    if (roomName == null || roomName.isEmpty()) {
      return Result.failure("Room name cannot be null or empty");
    }

    Room room = rooms.get(roomName);
    if (room == null) {
      return Result.failure("Room not found");
    }
    return Result.success(room.getRoomInfo());
  }

  /**
   * Gets a room by name
   * @param roomName Name of the room (non-null, non-empty)
   * @return Result containing the room or error
   */
  public Result<Room> getRoom(String roomName) {
    if (roomName == null || roomName.isEmpty()) {
      return Result.failure("Room name cannot be null or empty");
    }

    Room room = rooms.get(roomName);
    if (room == null) {
      return Result.failure("Room not found");
    }
    return Result.success(room);
  }
}