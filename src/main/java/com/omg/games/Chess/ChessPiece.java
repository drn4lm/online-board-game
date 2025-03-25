package com.omg.games.Chess;

public abstract class ChessPiece {
  protected PieceType type;
  protected PieceColor color;
  protected Vector2 position;

  public PieceType getType() {
    return type;
  }
  public void setType(PieceType type) {
    this.type = type;
  }

  public PieceColor getColor() {
    return color;
  }
  public void setColor(PieceColor color) {
    this.color = color;
  }

  public Vector2 getPosition() {
    return position;
  }
  public void setPosition(Vector2 position) {
    this.position = position;
  }

  public abstract boolean validMove(Direction direction, int steps);
  public abstract boolean move(Direction direction, int steps);

  public boolean capture(ChessPiece target) {
    return target != null && target.getColor() != this.color;
  }
}

