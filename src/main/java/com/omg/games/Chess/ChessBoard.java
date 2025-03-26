package com.omg.games.Chess;

/**
 * Represents a 8x8 chess board.
 */
public class ChessBoard
{
  private ChessPiece[][] board;

  /**
   * Initializes the board as an empty 8x8 grid.
   */
  public void setBoard()
  {
    board = new ChessPiece[8][8];
  }

  /**
   * Returns the 2D chess board array.
   *
   * @return the board
   */
  public ChessPiece[][] getBoard()
  {
    return board;
  }
}

