package com.omg.profile;

/**
 * @version 1.0.0
 */
public class GameStatsNotRecordedException extends Exception
{
  public GameStatsNotRecordedException(String sGame)
  {
    super("Game \"" + sGame + "\" does not have stats recorded");
  }
}
