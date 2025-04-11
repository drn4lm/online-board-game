package com.omg.games.chess;

public class King extends ChessPiece
{

  public King(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.KING;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 position, ChessBoard board)
  {
    int dx = Math.abs(position.getX() - this.position.getX());
    int dy = Math.abs(position.getY() - this.position.getY());
    // valid if moving one square in any direction (but not staying in place)
    return (dx <= 1 && dy <= 1) && (dx + dy > 0);
  }
}
