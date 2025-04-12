package com.omg.games.chess;

import com.omg.games.Vector2;

public class King extends ChessPiece
{

  public King(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.KING;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 newPosition, ChessBoard board)
  {
    if (!board.isWithinBounds(newPosition))
    {
      return false;
    }

    int dx = Math.abs(newPosition.getX() - this.position.getX());
    int dy = Math.abs(newPosition.getY() - this.position.getY());

    // King moves exactly 1 square in any direction (but not 0,0).
    boolean withinOneSquare = (dx <= 1 && dy <= 1 && (dx + dy > 0));
    if (!withinOneSquare)
    {
      return false;
    }

    if (isFriendlyPieceAtDestination(newPosition, board))
    {
      return false;
    }

    return true;
  }
}
