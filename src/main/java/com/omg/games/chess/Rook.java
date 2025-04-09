package com.omg.games.chess;

public class Rook extends ChessPiece
{

  public Rook(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.ROOK;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 position)
  {
    int dx = Math.abs(position.getX() - this.position.getX());
    int dy = Math.abs(position.getY() - this.position.getY());
    // valid if moving horizontally or vertically (but not staying in place)
    return (dx == 0 && dy != 0) || (dy == 0 && dx != 0);
  }
}
