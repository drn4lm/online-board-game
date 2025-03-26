package com.omg.games.tictactoe;

public class Move {
  private int row;
  private int col;
  private Marker marker;

  public Move(int row, int col, Marker marker) {
    this.row = row;
    this.col = col;
    this.marker = marker;
  }

  public int getRow() {
    return this.row;
  }

  public int getCol() {
    return this.col;
  }

  public Marker getMarker() {
    return this.marker;
  }
}
