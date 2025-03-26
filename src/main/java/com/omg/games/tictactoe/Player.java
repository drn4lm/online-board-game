package com.omg.games.tictactoe;

public abstract class Player {
  private String name;
  private Marker marker;

  public Player(String name, Marker marker) {
    this.name = name;
    this.marker = marker;
  }

  public String getName() {
    return this.name;
  }

  public Marker getMarker() {
    return this.marker;
  }

  public abstract Move makeMove();
}
