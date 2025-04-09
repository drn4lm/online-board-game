package com.omg.games.chess;

public class Queen extends ChessPiece
{

  public Queen(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.QUEEN;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 position)
  {
    int dx = Math.abs(position.getX() - this.position.getX());
    int dy = Math.abs(position.getY() - this.position.getY());
    // valid if moving like a rook (dx==0 or dy==0) or a bishop (dx==dy and nonzero)
    return (dx == 0 || dy == 0) || (dx == dy && dx != 0);
  }
}
