package com.omg.games.chess;

import com.omg.games.Vector2;

public class Rook extends ChessPiece
{

  public Rook(PieceColor color, Vector2 position) {
    this.type = PieceType.ROOK;
    this.color = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Direction direction, int steps) {
    return direction == Direction.UP || direction == Direction.DOWN ||
           direction == Direction.LEFT || direction == Direction.RIGHT;
  }

  @Override
  public boolean move(Direction direction, int steps) {
    if (!validMove(direction, steps)) {
      return false;
    }

    switch (direction) {
      case UP:
        position.setY(position.getY() + steps);
        break;
      case DOWN:
        position.setY(position.getY() - steps);
        break;
      case LEFT:
        position.setX(position.getX() - steps);
        break;
      case RIGHT:
        position.setX(position.getX() + steps);
        break;
    }
    return true;
  }
}
