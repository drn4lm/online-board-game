package com.omg.room;

import com.omg.log.Log;
import com.omg.user.User;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Room {
  private final String roomName;
  private final User admin;
  private final Set<User> participants = ConcurrentHashMap.newKeySet();
  private final Map<String, Object> roomProperties = new ConcurrentHashMap<>();

  public Room(String roomName, User admin) {
    this.roomName = roomName;
    this.admin = admin;
    this.participants.add(admin);
  }

  public boolean addUser(User user) {
    if (participants.contains(user)) {
      Log.warn("User already in room: " + user.getUsername());
      return false;
    }

    participants.add(user);
    broadcastMessage(user.getUsername() + " joined the room");
    Log.info("User " + user.getUsername() + " joined room " + roomName);
    return true;
  }

  public boolean addUser(User user) {
    if (participants.contains(user)) {
      Log.warn("User already in room: " + user.getUsername());
      return false;
    }

    participants.add(user);
    broadcastMessage(user.getUsername() + " joined the room");
    Log.info("User " + user.getUsername() + " joined room " + roomName);
    return true;
  }

  public boolean removeUser(User user) {
    if (!participants.contains(user)) {
      Log.warn("User not in room: " + user.getUsername());
      return false;
    }

    participants.remove(user);
    broadcastMessage(user.getUsername() + " left the room");
    Log.info("User " + user.getUsername() + " left room " + roomName);

    // If admin leaves, assign new admin
    if (isAdmin(user) && !participants.isEmpty()) {
      User newAdmin = participants.iterator().next();
      admin = newAdmin;
      broadcastMessage(newAdmin.getUsername() + " is now the room admin");
      Log.info("New admin assigned: " + newAdmin.getUsername());
    }

    return true;
  }

  public void broadcastMessage(String message) {
    participants.forEach(user -> user.sendMessage(roomName + ": " + message));
  }

  public boolean isAdmin(User user) {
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
  public void setProperty(String key, Object value) {
    roomProperties.put(key, value);
  }

  public Object getProperty(String key) {
    return roomProperties.get(key);
  }
}

public record RoomInfo(
  String roomName,
  String admin,
  int participantCount,
  List<String> participants
){}