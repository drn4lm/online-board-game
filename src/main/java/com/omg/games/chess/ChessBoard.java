package com.omg.games.chess;

import com.omg.games.Vector2;

/**
 * Represents an 8x8 chess board.
 */
public class ChessBoard
{
  private ChessPiece[][] board;

  public ChessBoard()
  {
    setBoard();
  }

  @Override
  public String toString()
  {
    StringBuilder sb = new StringBuilder();

    // Column labels
    sb.append("   a  b  c  d  e  f  g  h\n");

    for (int rank = 7; rank >= 0; rank--)
    {
      // Row label
      sb.append(rank + 1).append(" "); // chess ranks are 1..8 in display
      for (int file = 0; file < 8; file++)
      {
        ChessPiece piece = board[file][rank];
        if (piece != null)
        {
          sb.append(" ").append(getAsciiSymbol(piece)).append(" ");
        } else
        {
          sb.append(" . ");
        }
      }
      sb.append(" ").append(rank + 1).append("\n");
    }
    sb.append("   a  b  c  d  e  f  g  h\n");

    return sb.toString();
  }

  private String getAsciiSymbol(ChessPiece piece)
  {
    PieceColor color = piece.getColor();
    PieceType  type  = piece.getType();

    // White pieces (uppercase)
    if (color == PieceColor.WHITE)
    {
      switch (type)
      {
        case KING:
          return "K";
        case QUEEN:
          return "Q";
        case ROOK:
          return "R";
        case BISHOP:
          return "B";
        case KNIGHT:
          return "N";
        case PAWN:
          return "P";
      }
    }
    // Black pieces (lowercase)
    else
    {
      switch (type)
      {
        case KING:
          return "k";
        case QUEEN:
          return "q";
        case ROOK:
          return "r";
        case BISHOP:
          return "b";
        case KNIGHT:
          return "n";
        case PAWN:
          return "p";
      }
    }
    return "?";
  }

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

  /**
   * Gets the piece at the given position.
   *
   * @param position the position to check
   * @return the piece at that position or null if empty
   */
  public ChessPiece getPieceAt(Vector2 position)
  {
    int x = position.getX();
    int y = position.getY();
    if (isWithinBounds(position))
    {
      return board[x][y];
    }
    return null;
  }

  /**
   * Places a piece at the given position on the board.
   *
   * @param position the position to place the piece
   * @param piece    the piece to place
   */
  public void setPieceAt(Vector2 position, ChessPiece piece)
  {
    if (isWithinBounds(position))
    {
      var pieceAtPosition = board[position.getX()][position.getY()];
      if (pieceAtPosition != null)
      {
        pieceAtPosition.setPosition(null);
      }
      board[position.getX()][position.getY()] = piece;
      if (piece != null)
      {
        piece.setPosition(position);
      }
    }
  }

  /**
   * Checks if the given position is within the board bounds.
   *
   * @param position the position to check
   * @return true if the position is on the board
   */
  public boolean isWithinBounds(Vector2 position)
  {
    int x = position.getX();
    int y = position.getY();
    return x >= 0 && x < 8 && y >= 0 && y < 8;
  }

  /**
   * Checks if the given position is free or not
   *
   * @param position the position to check
   * @return true if there's a piece on the square
   */
  public boolean PositionFree(Vector2 position)
  {
    return isWithinBounds(position) && board[position.getX()][position.getY()] != null;
  }
}
