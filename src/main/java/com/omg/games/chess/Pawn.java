package com.omg.games.chess;

import java.util.Optional;

import com.omg.types.Result;

public class Pawn extends ChessPiece
{
  // contains a reference to a pawn if it is en passantable by this pawn
  private Optional<Pawn> googleEnPassant;
  // necessary for tracking if the pawn is able to move two spaces in one turn
  private boolean hasMoved;
  // tracks whether this pawn can be en passanted
  private boolean enPassantable;

  public Pawn(PieceType type, PieceColor color, Vector2 position)
  {
    this.type            = type;
    this.color           = color;
    this.position        = position;
    this.googleEnPassant = Optional.empty();
  }

  public Result<Void> setGoogleEnPassantable(Pawn other)
  {
    int dx = Math.abs(position.getX() - other.getPosition().getX());
    int dy = Math.abs(position.getY() - other.getPosition().getY());
    if (dy != 0)
    {
      return Result.failure("pawns must be on the same rank");
    }
    if (dx != 1)
    {
      return Result.failure("pawns must be in adjacent columns");
    }
    if (other.getColor() == getColor())
    {
      return Result.failure("pawns must be different colors");
    }
    googleEnPassant = Optional.of(other);
    return Result.success();
  }

  public boolean validMove(Vector2 position, ChessBoard board)
  {
    int dx = position.getX() - this.position.getX();
    int dy = position.getY() - this.position.getY();

    if (getColor() == PieceColor.WHITE)
    {
      // Normal forward move: one step
      if (dx == 0 && dy == 1)
        return true;
      // Two-step move from starting rank
      if (dx == 0 && dy == 2 && !hasMoved)
        return true;
      // Diagonal capture (or en passant): move one step diagonally
      if (Math.abs(dx) == 1 && dy == 1)
        return true;
    } else
    { // PieceColor.BLACK; black moves downward
      if (dx == 0 && dy == -1)
        return true;
      if (dx == 0 && dy == -2 && !hasMoved)
        return true;
      if (Math.abs(dx) == 1 && dy == -1)
        return true;
    }
    return false;
  }

  @Override
  public Result<Void> move(Vector2 position, ChessBoard board)
  {
    if (!validMove(position))
      return Result.failure("not a valid move");

    // Determine if the pawn moved two spaces (for en passant eligibility)
    int dy = position.getY() - this.position.getY();
    if (Math.abs(dy) == 2)
      enPassantable = true;
    else
      enPassantable = false;

    // Update pawn's position
    this.position.set(position);
    hasMoved = true;
    // Clear any en passant candidate
    googleEnPassant = Optional.empty();

    return Result.success();
  }

  public boolean getEnPassantable()
  {
    return enPassantable;
  }

  public Optional<Pawn> getGoogleEnPassant()
  {
    return googleEnPassant;
  }
}
