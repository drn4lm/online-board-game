package com.omg.games.chess;

import com.omg.games.Vector2;

public class Knight extends ChessPiece
{

  public Knight(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.KNIGHT;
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

    // Knight L-shape: 2+1 or 1+2
    boolean isLShape = ((dx == 2 && dy == 1) || (dx == 1 && dy == 2));
    if (!isLShape)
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
