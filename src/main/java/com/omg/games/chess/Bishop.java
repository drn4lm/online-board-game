package com.omg.games.chess;

import com.omg.games.Vector2;

public class Bishop extends ChessPiece
{

  public Bishop(PieceColor color, Vector2 position) {
    this.type = PieceType.BISHOP;
    this.color = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Direction direction, int steps) {
    return direction == Direction.DIAGONAL_LEFT || direction == Direction.DIAGONAL_RIGHT;
  }

  @Override
  public boolean move(Direction direction, int steps) {
    if (!validMove(direction, steps)) return false;

    if (direction == Direction.DIAGONAL_LEFT) {
      position.setX(position.getX() - steps);
      position.setY(position.getY() + steps);
    } else if (direction == Direction.DIAGONAL_RIGHT) {
      position.setX(position.getX() + steps);
      position.setY(position.getY() + steps);
    }
    return true;
  }
}
