package com.omg.games.tictactoe;

public class Move {
  private final int row;
  private final int col;
  private final Marker marker;

  /**
   * Constructor for move class
   * @param row - The row that the player wishes to make a move in
   * @param col - The column that the player wishes to make a move in
   * @param marker - The marker that will be placed in the cell
   */
  public Move(int row, int col, Marker marker) {
    this.row = row;
    this.col = col;
    this.marker = marker;
  }

  /**
   * Getter for the row of the move
   * @return - the row of the move
   */
  public int getRow() {
    return this.row;
  }

  /**
   * Getter for the column of the move
   * @return - the column of the move
   */
  public int getCol() {
    return this.col;
  }

  /**
   * Getter for the marker that will be placed
   * @return - the marker that will be placed
   */
  public Marker getMarker() {
    return this.marker;
  }
}
