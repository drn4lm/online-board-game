package com.omg.games.chess;

import com.omg.games.Vector2;

public class Knight extends ChessPiece
{

  public Knight(PieceColor color, Vector2 position) {
    this.type = PieceType.KNIGHT;
    this.color = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Direction direction, int steps) {
    return direction == Direction.KNIGHT_MOVE;
  }

  @Override
  public boolean move(Direction direction, int steps) {
    if (!validMove(direction, steps)) {
      return false;
    }
    return true;
  }
}
