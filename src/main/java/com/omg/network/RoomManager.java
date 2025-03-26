package com.omg.network;

import com.omg.log.Log;
import com.omg.user.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
}