package com.omg.network;

import com.omg.log.Log;
import com.omg.usermanagement.User;
import com.omg.types.Result;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class Room {
  private final String roomName;
  private User admin;  // Removed final to allow admin reassignment
  private final Set<User> participants = ConcurrentHashMap.newKeySet();
  private final Map<String, Object> roomProperties = new ConcurrentHashMap<>();
  private final ReentrantLock adminLock = new ReentrantLock();

  public Room(String roomName, User admin) {
    if (roomName == null || roomName.isEmpty()) {
      throw new IllegalArgumentException("Room name cannot be null or empty");
    }
    if (admin == null) {
      throw new IllegalArgumentException("Admin user cannot be null");
    }

    this.roomName = roomName;
    this.admin = admin;
    this.participants.add(admin);
  }

  public Result<Void> addUser(User user) {
    if (user == null) {
      return Result.failure("User cannot be null");
    }

    if (participants.contains(user)) {
      Log.warn("User already in room: " + user.getUsername());
      return Result.failure("User already in room");
    }

    participants.add(user);
    broadcastMessage(user.getUsername() + " joined the room");
    Log.info("User " + user.getUsername() + " joined room " + roomName);
    return Result.success();
  }

  public Result<Void> removeUser(User user) {
    if (user == null) {
      return Result.failure("User cannot be null");
    }

    if (!participants.contains(user)) {
      Log.warn("User not in room: " + user.getUsername());
      return Result.failure("User not in room");
    }

    participants.remove(user);
    broadcastMessage(user.getUsername() + " left the room");
    Log.info("User " + user.getUsername() + " left room " + roomName);

    // Handle admin reassignment if needed
    if (isAdmin(user) && !participants.isEmpty()) {
      adminLock.lock();
      try {
        // Double-check in case another thread already reassigned
        if (isAdmin(user) && !participants.isEmpty()) {
          User newAdmin = participants.iterator().next();
          admin = newAdmin;
          broadcastMessage(newAdmin.getUsername() + " is now the room admin");
          Log.info("New admin assigned: " + newAdmin.getUsername());
        }
      } finally {
        adminLock.unlock();
      }
    }

    return Result.success();
  }

  public void broadcastMessage(String message) {
    if (message == null) return;

    participants.forEach(user -> {
      try {
        user.sendMessage(roomName + ": " + message);
      } catch (Exception e) {
        Log.error("Failed to send message to user " + user.getUsername(), e);
      }
    });
  }

  public boolean isAdmin(User user) {
    if (user == null) return false;
    return admin.equals(user);
  }

  public boolean isEmpty() {
    return participants.isEmpty();
  }

  public RoomInfo getRoomInfo() {
    return new RoomInfo(
      roomName,
      admin.getUsername(),
      participants.size(),
      new ArrayList<>(participants.stream().map(User::getUsername).toList())
    );
  }

  // Additional room management methods
  public Result<Void> setProperty(String key, Object value) {
    if (key == null || key.isEmpty()) {
      return Result.failure("Property key cannot be null or empty");
    }
    roomProperties.put(key, value);
    return Result.success();
  }

  public Result<Object> getProperty(String key) {
    if (key == null || key.isEmpty()) {
      return Result.failure("Property key cannot be null or empty");
    }
    return Result.success(roomProperties.get(key));
  }

  // Additional utility methods
  public String getRoomName() {
    return roomName;
  }

  public User getAdmin() {
    return admin;
  }
}