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
