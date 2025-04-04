package com.omg.profile;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.omg.games.GameManager;
import com.omg.types.Result;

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

  private PublicProfile(Optional<String> name, String sUsername, RegionEnum region, Map<String, PublicGameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon, Instant joinTime)
  {
    m_Name            = name;
    m_sUsername       = sUsername;
    m_Region          = region;
    m_GameStatsMap    = Collections.unmodifiableMap(gameStatsMap);
    m_FriendUsernames = Collections.unmodifiableSet(friendUsernames);
    m_sProfileIcon    = sProfileIcon;
    m_JoinTime        = joinTime;
  }

  protected static Result<PublicProfile> newProfile(Optional<String> name, String sUsername, RegionEnum region, Map<String, PublicGameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon, Instant joinTime)
  {
    var profile = new PublicProfile(name, sUsername, region, gameStatsMap, friendUsernames, sProfileIcon, joinTime);

    for (String gameName : GameManager.getInstance().getGameNames())
    {
      if (!profile.m_GameStatsMap.containsKey(gameName))
      {
        return Result.failure("Game stats for " + gameName + " were not given!");
      }
    }

    for (String gameName : profile.m_GameStatsMap.keySet())
    {
      if (!GameManager.getInstance().doesGameExist(gameName))
      {
        return Result.failure("Game " + gameName + " does not exist!");
      }
    }

    return Result.success(profile);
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
    if (m_GameStatsMap.containsKey(sGame))
    {
      return Result.success(m_GameStatsMap.get(sGame));
    }

    if (GameManager.getInstance().doesGameExist(sGame))
    {
      return Result.failure("Game stats for " + sGame + " cannot be found!");
    }
    return Result.failure("Game " + sGame + " does not exist!");
  }
}
