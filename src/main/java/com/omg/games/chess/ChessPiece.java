package com.omg.games.chess;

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
   * @param direction the direction to move
   * @param steps     number of steps to move
   * @return true if the move is valid, false otherwise
   */
  public abstract boolean validMove(Vector2 position);

  /**
   * Moves the piece in the given direction and steps.
   * 
   * @param direction the direction to move
   * @param steps     number of steps to move
   * @return true if the move is successful, false otherwise
   */
  public Result<Void> move(Vector2 position)
  {
    if (!validMove(position))
      return Result.failure("not a valid move");

    this.position.set(position);
    return Result.success();
  }

  /**
   * Determines if this piece can capture the target piece.
   * 
   * @param target the piece to capture
   * @return true if the target can be captured (not null and different color),
   *         false otherwise
   */
  public boolean canCapture(ChessPiece target)
  {
    return target != null && target.getColor() != this.color;
  }
}
