package com.omg.games.chess;

/**
 * Class to represent a 2D coordinate (x, y) on the chessboard.
 */
public class Vector2
{
  private int x; // X-coordinate
  private int y; // Y-coordinate

  public Vector2(int x, int y)
  {
    this.x = x;
    this.y = y;
  }

  public Vector2(Vector2 other)
  {
    this.x = other.getX();
    this.y = other.getY();
  }

  @Override
  public boolean equals(Object other)
  {
    if (other == this)
    {
      return true;
    }
    if (!(other instanceof Vector2))
    {
      return false;
    }

    Vector2 pos = (Vector2) other;

    return pos.x == x && pos.y == y;
  }

  /**
   * Gets the x-coordinate.
   * 
   * @return the x value
   */
  public int getX()
  {
    return x;
  }

  /**
   * Sets the x-coordinate.
   * 
   * @param x the x value to set
   */
  public void setX(int x)
  {
    this.x = x;
  }

  /**
   * Gets the y-coordinate.
   * 
   * @return the y value
   */
  public int getY()
  {
    return y;
  }

  /**
   * Sets the y-coordinate.
   * 
   * @param y the y value to set
   */
  public void setY(int y)
  {
    this.y = y;
  }

  public void set(int x, int y)
  {
    this.x = x;
    this.y = y;
  }

  public void set(Vector2 other)
  {
    this.x = other.x;
    this.y = other.y;
  }

  public Vector2 rightOf()
  {
    return new Vector2(x + 1, y);
  }

  public Vector2 leftOf()
  {
    return new Vector2(x - 1, y);
  }

  public Vector2 below()
  {
    return new Vector2(x, y - 1);
  }

  public Vector2 above()
  {
    return new Vector2(x, y + 1);
  }

  public Vector2 translateBy(int x, int y)
  {
    this.x += x;
    this.y += y;
    return this;
  }
}
