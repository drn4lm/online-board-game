package com.omg.profile;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.omg.games.GameDoesNotExistException;
import com.omg.games.GameManager;
import com.omg.types.Result;
import com.omg.types.ResultEnum;
import com.omg.types.Result.ResultException;

/**
 * Contains generic information of a profile. Does not contain sensitive
 * information, only publicly available information.
 *
 * @version 1.0.0
 */
public class PublicProfile
{
  private final Optional<String>             m_Name;
  private final String                       m_sUsername;
  private final RegionEnum                   m_Region;
  private final Map<String, PublicGameStats> m_GameStatsMap;
  private final Set<String>                  m_FriendUsernames;
  private final String                       m_sProfileIcon;
  private final Instant                      m_JoinTime;

  protected PublicProfile(Optional<String> name, String sUsername, RegionEnum region, Map<String, PublicGameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon, Instant joinTime) throws ResultException
  {
    m_Name            = name;
    m_sUsername       = sUsername;
    m_Region          = region;
    m_GameStatsMap    = Collections.unmodifiableMap(gameStatsMap);
    m_FriendUsernames = Collections.unmodifiableSet(friendUsernames);
    m_sProfileIcon    = sProfileIcon;
    m_JoinTime        = joinTime;

    for (String gameName : GameManager.getInstance().getGameNames())
    {
      if (!m_GameStatsMap.containsKey(gameName))
      {
        Result.failure().assertSuccess("GameStatsNotRecorded");
      }
    }

    for (String gameName : m_GameStatsMap.keySet())
    {
      if (!GameManager.getInstance().doesGameExist(gameName))
      {
        Result.failure().assertSuccess("GameDoesNotExist");
      }
    }
  }

  /**
   * Gets the profile of a user.
   * 
   * @param sUsername String object containing the username
   * @return The profile associated with the inputed username from the server.
   */
  public static PublicProfile retrieve(String sUsername)
  {
    throw new UnsupportedOperationException("Not implemented");
  }

  public Instant getJoinTime()
  {
    return m_JoinTime;
  }

  public Optional<String> getName()
  {
    return m_Name;
  }

  public String getUsername()
  {
    return m_sUsername;
  }

  public RegionEnum getRegion()
  {
    return m_Region;
  }

  public String getProfileIcon()
  {
    return m_sProfileIcon;
  }

  public Set<String> getFriendUsernames()
  {
    return m_FriendUsernames;
  }

  /**
   * Gets statistics of a player in a certain game. (Chess, tictactoe, or connect
   * four)
   * 
   * @param sGame "chess" "tictactoe" or "connectfour"
   */
  public Result<PublicGameStats> findGameStats(String sGame)
  {
    try
    {
      return Result.success(m_GameStatsMap.get(sGame));
    } catch (NullPointerException e)
    {
      if (GameManager.getInstance().doesGameExist(sGame))
      {
        return Result.failure("GameStatsNotRecorded");
      }
      return Result.failure("GameDoesNotExist");
    }
  }
}
