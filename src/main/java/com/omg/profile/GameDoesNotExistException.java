package com.omg.profile;

/**
 * @version 1.0.0
 */
public class GameDoesNotExistException extends Exception
{
  public GameDoesNotExistException(String sMessage)
  {
    super("Game of name \"" + sMessage + "\" does not exist");
  }
}
