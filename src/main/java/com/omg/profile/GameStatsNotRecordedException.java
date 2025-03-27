package com.omg.profile;

/**
 * @version 1.0.0
 */
public class GameStatsNotRecordedException extends Exception
{
  public GameStatsNotRecordedException(String sMessage)
  {
    super("Game \"" + sMessage + "\" does not have stats recorded");
  }
}
