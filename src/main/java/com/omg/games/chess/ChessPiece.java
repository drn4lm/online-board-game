package com.omg.games.chess;

import com.omg.games.Vector2;
import com.omg.types.Result;

/**
 * ChessPiece is a generic class which includes chess piece with type, color,
 * and position. This is an abstract class to be extended by specific piece
 * types .
 */
public abstract class ChessPiece
{
  protected PieceType  type;     // Type of the piece
  protected PieceColor color;    // Color of the piece
  protected Vector2    position; // Current position on the board

  /**
   * Gets the type of the piece.
   * 
   * @return the type of the piece
   */
  public PieceType getType()
  {
    return type;
  }

  /**
   * Sets the type of the piece.
   * 
   * @param type the type to set
   */
  public void setType(PieceType type)
  {
    this.type = type;
  }

  /**
   * Gets the color of the piece.
   * 
   * @return the color of the piece
   */
  public PieceColor getColor()
  {
    return color;
  }

  /**
   * Sets the color of the piece.
   * 
   * @param color the color to set
   */
  public void setColor(PieceColor color)
  {
    this.color = color;
  }

  /**
   * Gets the position of the piece.
   * 
   * @return the current position of the piece
   */
  public Vector2 getPosition()
  {
    return position;
  }

  /**
   * Sets the position of the piece.
   * 
   * @param position the position to set
   */
  public void setPosition(Vector2 position)
  {
    this.position = position;
  }

  /**
   * Checks if a move in the given direction and number of steps is valid.
   * 
   * @return true if the move is valid, false otherwise
   */
  public abstract boolean validMove(Vector2 position, ChessBoard board);

  /**
   * Moves the piece in the given direction and steps.
   * 
   * @param direction the direction to move
   * @param steps     number of steps to move
   * @return true if the move is successful, false otherwise
   */
  public Result<Void> move(Vector2 position, ChessBoard board)
  {
    if (!validMove(position, board))
      return Result.failure("not a valid move");

    this.position.set(position);
    board.setPieceAt(this.position, this);
    return Result.success();
  }

  /**
   * Recursively checks that all squares along the path are free (i.e. no blocking
   * pieces).
   *
   * @param current the current square to start checking from
   * @param stepX   the horizontal step (e.g. 1 or -1 for diagonals)
   * @param stepY   the vertical step (e.g. 1 or -1 for diagonals)
   * @param steps   how many squares (not counting the final one) to check
   * @param board   the board reference
   * @return true if all squares in the path are clear; false otherwise
   */
  protected boolean isPathClearRecursive(Vector2 current, int stepX, int stepY, int steps, ChessBoard board)
  {
    // Base case: if there are no more intermediate squares to check
    if (steps == 0)
    {
      return true;
    }

    // Calculate the next square along the path
    int     nextX   = current.getX() + stepX;
    int     nextY   = current.getY() + stepY;
    Vector2 nextPos = new Vector2(nextX, nextY);

    // If there's a piece on this intermediate square, path is blocked
    if (board.getPieceAt(nextPos) != null)
    {
      return false;
    }

    // Recursively check the remaining squares
    return isPathClearRecursive(nextPos, stepX, stepY, steps - 1, board);
  }

  protected boolean isFriendlyPieceAtDestination(Vector2 destination, ChessBoard board)
  {
    ChessPiece destinationPiece = board.getPieceAt(destination);
    return destinationPiece != null && destinationPiece.getColor() == this.color;
  }
}
