package com.omg.matchmaking;

import java.util.ArrayList;

public class PrivateRoom
{
  private final GameType type;
  protected final int roomID;
  protected final String password;
  public ArrayList<Player> players;

  public PrivateRoom(int roomID, String password, ArrayList<Player> players, GameType type) {
    this.roomID = roomID;
    this.password = password;
    this.players = players;
    this.type = type;
  }


}
