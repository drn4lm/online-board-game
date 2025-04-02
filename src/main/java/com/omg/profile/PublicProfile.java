package com.omg.profile;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import com.omg.games.GameDoesNotExistException;
import com.omg.games.GameManager;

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

  String[] defaultIcons = {"icon1.png", "icon2.png", "icon3.png", "icon4.png"};

  protected PublicProfile(Optional<String> name, String sUsername, RegionEnum region, Map<String, PublicGameStats> gameStatsMap, Set<String> friendUsernames, String sProfileIcon, Instant joinTime) throws GameStatsNotRecordedException, GameDoesNotExistException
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
        throw new GameStatsNotRecordedException(gameName);
      }
    }

    for (String gameName : m_GameStatsMap.keySet())
    {
      if (!GameManager.getInstance().doesGameExist(gameName))
      {
        throw new GameDoesNotExistException(gameName);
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
  public PublicGameStats findGameStats(String sGame) throws GameDoesNotExistException, GameStatsNotRecordedException
  {
    try
    {
      return m_GameStatsMap.get(sGame);
    } catch (NullPointerException e)
    {
      if (GameManager.getInstance().doesGameExist(sGame))
      {
        throw new GameStatsNotRecordedException(sGame);
      }
      throw new GameDoesNotExistException(sGame);
    }
  }

  /**
   * Assigns a default profile icon when a player first registers
   * @return string of the default icon
   */
  public String assignDefaultIcon(){
    Random randomIcon = new Random();
    int    icon       = randomIcon.nextInt(defaultIcons.length);
    return defaultIcons[icon];
  }

  public void chooseCustomIcon(String customIcon){
    //set it
  }

}
