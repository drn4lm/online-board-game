package com.omg.games.chess;

public class Knight extends ChessPiece
{

  public Knight(PieceColor color, Vector2 position)
  {
    this.type     = PieceType.KNIGHT;
    this.color    = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Vector2 position, ChessBoard board)
  {
    int dx = Math.abs(position.getX() - this.position.getX());
    int dy = Math.abs(position.getY() - this.position.getY());
    // valid if move is 2 squares in one direction and 1 in the other
    return (dx == 2 && dy == 1) || (dx == 1 && dy == 2);
  }
}
