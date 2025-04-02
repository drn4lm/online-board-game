package com.omg.network;

import java.util.List;

public record RoomInfo(
  String roomName,
  String admin,
  int participantCount,
  List<String> participants
) {}
