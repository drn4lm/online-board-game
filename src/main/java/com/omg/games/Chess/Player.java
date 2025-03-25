package com.omg.games.Chess;

import java.util.*;
class Player {
  private String name;
  private PieceColor color;
  private List<ChessPiece> pieces;

  public String getName() {
    return name;
  }
  public void setName(String name) {
    this.name = name;
  }
  public PieceColor getColor() {
    return color;
  }
  public void setColor(PieceColor color) {
    this.color = color;
  }
  public List<ChessPiece> getPieces() {
    return pieces;
  }
  public void setPieces(List<ChessPiece> pieces) {
    this.pieces = pieces;
  }

  //public Move makeMove() {
  // Make and doMove? similar functions?
  //}

  public void removePiece(ChessPiece piece) {
    pieces.remove(piece);
  }
}
