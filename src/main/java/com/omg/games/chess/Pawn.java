package com.omg.games.chess;

import com.omg.games.Vector2;

public class Pawn extends ChessPiece
{

  public Pawn(PieceType type, PieceColor color, Vector2 position) {
    this.type = type;
    this.color = color;
    this.position = position;
  }

  public boolean validMove(Direction direction, int steps) {
    // Basic forward move logic (no diagonal, no en passant, etc.)
    if (this.color == PieceColor.WHITE) {
      return direction == Direction.UP && (steps == 1 || (position.getY() == 1 && steps == 2));
    } else {
      return direction == Direction.DOWN && (steps == 1 || (position.getY() == 6 && steps == 2));
    }
  }

  @Override
  public boolean move(Direction direction, int steps) {
    if (validMove(direction, steps)) {
      if (direction == Direction.UP) {
        position.setY(position.getY() + steps);
      } else if (direction == Direction.DOWN) {
        position.setY(position.getY() - steps);
      }
      return true;
    }
    return false;
  }
}

