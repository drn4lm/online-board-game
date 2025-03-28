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