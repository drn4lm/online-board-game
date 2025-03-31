package com.omg.games;

/**
 * @version 1.0.0
 */
public class GameDoesNotExistException extends Exception
{
  public GameDoesNotExistException(String sGame)
  {
    super("Game of name \"" + sGame + "\" does not exist");
  }
}

