package com.omg.games.chess;

/**
 * Class to represent a 2D coordinate (x, y) on the chessboard.
 */
public class Vector2 {
  private int x;  // X-coordinate
  private int y;  // Y-coordinate


  public Vector2(int x, int y) {
    this.x = x;
    this.y = y;
  }
  /**
   * Gets the x-coordinate.
   * @return the x value
   */
  public int getX() {
    return x;
  }

  /**
   * Sets the x-coordinate.
   * @param x the x value to set
   */
  public void setX(int x) {
    this.x = x;
  }

  /**
   * Gets the y-coordinate.
   * @return the y value
   */
  public int getY() {
    return y;
  }

  /**
   * Sets the y-coordinate.
   * @param y the y value to set
   */
  public void setY(int y) {
    this.y = y;
  }
}

