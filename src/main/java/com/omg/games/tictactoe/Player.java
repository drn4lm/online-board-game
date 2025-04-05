package com.omg.games.tictactoe;

import com.omg.gameframework.GameTimer;

public abstract class Player {
  private String name;
  private Marker marker;
  GameTimer timer;

  public Player(String name, Marker marker, int timeLimitInSeconds) {
    this.name = name;
    this.marker = marker;
    timer = new GameTimer(timeLimitInSeconds);
  }

  public String getName() {
    return this.name;
  }

  public Marker getMarker() {
    return this.marker;
  }

  public abstract Move makeMove();
}
