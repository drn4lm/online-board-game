package com.omg.games;

public class Vector2
{
  Integer x; // Integer corresponding to the x coordinate of the vector
  Integer y; // Integer corresponding to the y coordinate of the vector

  /**
   * Constructor for the Vector2 class Initializes the x and y variables
   *
   * @param x - Integer corresponding to the new x coordinate of the vector
   * @param y - Integer corresponding to the new y coordinate of the vector
   */
  public Vector2(Integer x, Integer y)
  {
    this.x = x;
    this.y = y;
  }

  /**
   * Getter for the x coordinate of the vector
   *
   * @return x - the x coordinate of the vector
   */
  public Integer getX()
  {
    return x;
  }

  /**
   * Setter for the x coordinate of the vector
   *
   * @param x - Integer corresponding to the new x coordinate of the vector
   */
  public void setX(Integer x)
  {
    this.x = x;
  }

  /**
   * Getter for the y coordinate of the vector
   *
   * @return y - the y coordinate of the vector
   */
  public Integer getY()
  {
    return y;
  }

  /**
   * Setter for the y coordinate of the vector
   *
   * @param y - Integer corresponding to the new y coordinate of the vector
   */
  public void setY(Integer y)
  {
    this.y = y;
  }
}
