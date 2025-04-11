package com.omg.games.chess;

import com.omg.games.Vector2;

public class King extends ChessPiece
{

  public King(PieceColor color, Vector2 position) {
    this.type = PieceType.KING;
    this.color = color;
    this.position = position;
  }

  @Override
  public boolean validMove(Direction direction, int steps) {
    return steps == 1 && (
      direction == Direction.UP || direction == Direction.DOWN ||
      direction == Direction.LEFT || direction == Direction.RIGHT ||
      direction == Direction.DIAGONAL_LEFT || direction == Direction.DIAGONAL_RIGHT
    );
  }

  @Override
  public boolean move(Direction direction, int steps) {
    if (!validMove(direction, steps)) {
      return false;
    }

    switch (direction) {
      case UP:
        position.setY(position.getY() + 1);
        break;
      case DOWN:
        position.setY(position.getY() - 1);
        break;
      case LEFT:
        position.setX(position.getX() - 1);
        break;
      case RIGHT:
        position.setX(position.getX() + 1);
        break;
      case DIAGONAL_LEFT:
        position.setX(position.getX() - 1);
        position.setY(position.getY() + 1);
        break;
      case DIAGONAL_RIGHT:
        position.setX(position.getX() + 1);
        position.setY(position.getY() + 1);
        break;
    }
    return true;
  }
}
