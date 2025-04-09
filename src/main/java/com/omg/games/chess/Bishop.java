package com.omg.games.chess;

public class Bishop extends ChessPiece
{

  public Bishop(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.BISHOP;
    this.color    = color;
    this.position = position;
  }

  // Check if the movement is strictly 1:1 diagonal.
  @Override
  public boolean validMove(Vector2 position)
  {
    int dx = Math.abs(position.getX() - this.position.getX());
    int dy = Math.abs(position.getY() - this.position.getY());
    return dx == dy && dx != 0;
  }
}
