package com.omg.games.tictactoe;

/**
 * Implementation of Player for human interaction; might be used or deleted in future
 */
public class HumanPlayer extends Player {

  public HumanPlayer(String name, Marker marker, int timeLimitInSeconds) {
    super(name, marker, timeLimitInSeconds);
  }

  @Override
  public Move makeMove() {
    // This method won't be directly used in the GUI implementation
    // Moves are handled through the controller's handleCellClick
    throw new UnsupportedOperationException("Human player moves are handled by the UI");
  }

  /**
   * Creates a move object for the specified position
   * @param row Row position
   * @param col Column position
   * @return The created move
   */
  public Move createMove(int row, int col) {
    return new Move(row, col, getMarker());
  }
}