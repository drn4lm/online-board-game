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

  public boolean validMove(Vector2 position)
  {
    int dx = Math.abs(this.position.getX() - position.getX());
    int dy = Math.abs(this.position.getY() - position.getY());
    return true;
  }

  @Override
  public Result<Void> move(Vector2 position)
  {

  }
}
