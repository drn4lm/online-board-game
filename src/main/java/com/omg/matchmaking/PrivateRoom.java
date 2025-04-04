package com.omg.matchmaking;

import java.util.ArrayList;

public class PrivateRoom
{
  private final GameType type;
  protected final int roomID;
  protected String password;
  public ArrayList<Player> players;

  public PrivateRoom(int roomID, ArrayList<Player> players, GameType type) {
    this.roomID = roomID;
    this.players = players;
    this.type = type;
  }

  private void setPassword(String password)
  {
    this.password = password;
  }

  private void joinRoom(Player player, String password) {
    if(password.equals(this.password)) {
      players.add(player);
    }
  }

  private void leaveRoom(Player player) {
    players.remove(player);
  }
}
