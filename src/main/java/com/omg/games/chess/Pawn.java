package com.omg.games.chess;

public class Pawn extends ChessPiece
{

  public Pawn(PieceType type, PieceColor color, Vector2 position)
  {
    this.type     = type;
    this.color    = color;
    this.position = position;
  }

  public boolean validMove(Vector2 position)
  {
    // Basic forward move logic (no diagonal, no en passant, etc.)
    if (this.color == PieceColor.WHITE)
    {
      return direction == Direction.UP && (steps == 1 || (position.getY() == 1 && steps == 2));
    } else
    {
      return direction == Direction.DOWN && (steps == 1 || (position.getY() == 6 && steps == 2));
    }
  }
}
