package com.omg.games.Chess;

import java.util.*;

/**
 * Class representing a player in the chess game. Each player has a name, a color (black or white),
 * and a list of chess pieces they control.
 */
public class Player {
  private String name;  // Player's name
  private PieceColor       color; // Color assigned to the player
  private List<ChessPiece> pieces;  // List of pieces controlled by the player

  /**
   * Gets the name of the player.
   * @return the player's name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the name of the player.
   * @param name the name to assign
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Gets the color of the player.
   * @return the player's color
   */
  public PieceColor getColor() {
    return color;
  }

  /**
   * Sets the color of the player.
   * @param color the color to assign
   */
  public void setColor(PieceColor color) {
    this.color = color;
  }

  /**
   * Gets the list of pieces the player controls.
   * @return a list of chess pieces
   */
  public List<ChessPiece> getPieces() {
    return pieces;
  }

  /**
   * Sets the list of pieces the player controls.
   * @param pieces the list of pieces to assign
   */
  public void setPieces(List<ChessPiece> pieces) {
    this.pieces = pieces;
  }

  //public Move makeMove() {
  // Make and doMove? similar functions?
  //}

  /**
   * Removes a captured piece from the player's list.
   * @param piece the piece to remove
   */
  public void removePiece(ChessPiece piece) {
    pieces.remove(piece);
  }
}
