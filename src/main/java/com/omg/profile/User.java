package com.omg.profile;

import javafx.util.Pair;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * The User class represents a user profile containing a username, hashed
 * password, an email, and security questions for account recovery.
 */
public class User
{
  private String m_sUsername;
  private String m_sPasswordHash;
  private String m_sPasswordSalt;
  private String m_sEmail;

  private Optional<String>  m_Name;
  private Region            m_Region;
  private final GameStats   m_GameStats;
  private final Set<String> m_FriendUsernames;
  private String            m_sProfileIcon;
  private Instant           m_JoinTime;
  private int               m_iTotalExp;

  private List<Pair<String, String>> m_SecurityQuestions;

  public static final int MAX_LEVEL = 100;
  public static final int MAX_EXP   = 495000;

  /**
   * Constructs a new User with username, password hash, password salt, and email.
   *
   * @param sUsername     the username.
   * @param sPasswordHash the hashed password.
   * @param sPasswordSalt the password salt.
   * @param sEmail        the email address.
   */
  public User(String sUsername, String sPasswordHash, String sPasswordSalt, String sEmail, Optional<String> name, Region region, Instant joinTime, String sProfileIcon)
  {
    m_sUsername     = sUsername;
    m_sPasswordHash = sPasswordHash;
    m_sPasswordSalt = sPasswordSalt;
    m_sEmail        = sEmail;

    m_Name         = name;
    m_Region       = region;
    m_JoinTime     = joinTime;
    m_sProfileIcon = sProfileIcon;

    m_iTotalExp = 0;

    m_FriendUsernames = new HashSet<>();
    m_GameStats       = new GameStats();

    m_SecurityQuestions = new ArrayList<>();
  }

  /**
   * Constructs a new User with username, password hash, password salt, and email.
   *
   * @param sUsername     the username.
   * @param sPasswordHash the hashed password.
   * @param sPasswordSalt the password salt.
   * @param sEmail        the email address.
   */
  public User(String sUsername, String sPasswordHash, String sPasswordSalt, String sEmail, Optional<String> name, Region region)
  {
    m_sUsername     = sUsername;
    m_sPasswordHash = sPasswordHash;
    m_sPasswordSalt = sPasswordSalt;
    m_sEmail        = sEmail;

    m_Name         = name;
    m_Region       = region;
    m_JoinTime     = Instant.now();
    m_sProfileIcon = ProfileIcon.assignDefaultIcon();

    m_iTotalExp = 0;

    m_FriendUsernames = new HashSet<>();
    m_GameStats       = new GameStats();

    m_SecurityQuestions = new ArrayList<>();
  }

  /**
   * Returns the username of the user.
   *
   * @return the username.
   */
  public String getUsername()
  {
    return m_sUsername;
  }

  /**
   *
   * @return the level from 1 to 100 using the triangular number series starting
   *         from 100
   */
  public int calculateLevel()
  {
    return (int) Math.floor((-1 + Math.sqrt(1 + 0.08 * m_iTotalExp)) / 2) + 1;
  }

  /**
   *
   * @return total exp; starting from level 1, exp 0 to level 100, exp 0 (level
   *         100 is max). Using the level formula, the max exp is 495000
   */
  public int getTotalExp()
  {
    return m_iTotalExp;
  }

  /**
   *
   * @param iTotalExp the new total; starting from level 1, exp 0 to level 100,
   *                  exp 0 (level 100 is max). the max exp is 495000
   *
   * @return the overflow exp which is discarded
   */
  public int setTotalExp(int iTotalExp)
  {
    m_iTotalExp = iTotalExp;
    if (m_iTotalExp > MAX_EXP)
    {
      m_iTotalExp = MAX_EXP;
      return iTotalExp - MAX_EXP;
    }
    return 0;
  }

  public void addExp(int iExp)
  {
    setTotalExp(m_iTotalExp + iExp);
  }

  /**
   * Returns the hashed password of the user.
   *
   * @return the hashed password.
   */
  public String getPasswordHash()
  {
    return m_sPasswordHash;
  }

  /**
   * Returns the password salt of the user.
   *
   * @return the password salt.
   */
  public String getPasswordSalt()
  {
    return m_sPasswordSalt;
  }

  /**
   * Returns the email address of the user.
   *
   * @return the email address.
   */
  public String getEmail()
  {
    return m_sEmail;
  }

  /**
   * Sets the username of the user.
   *
   * @param sUsername the new username.
   */
  public void setUsername(String sUsername)
  {
    m_sUsername = sUsername;
  }

  /**
   * Sets the user's password hash.
   *
   * @param sPasswordHash the new hashed password.
   */
  public void setPassword(String sPasswordHash)
  {
    m_sPasswordHash = sPasswordHash;
  }

  /**
   * Sets the user's hashed password salt.
   *
   * @param sPasswordSalt the new hashed password salt.
   */
  public void setPasswordSalt(String sPasswordSalt)
  {
    m_sPasswordSalt = sPasswordSalt;
  }

  /**
   * Sets the email address of the user.
   *
   * @param sEmail the new email address.
   */
  public void setEmail(String sEmail)
  {
    m_sEmail = sEmail;
  }

  /**
   * Retrieves the list of security question–answer pairs.
   *
   * @return a list of pairs, where each pair contains a security question and its
   *         corresponding answer.
   */
  public List<Pair<String, String>> getSecurityQA()
  {
    return m_SecurityQuestions;
  }

  /**
   * Sets the security questions and answers.
   *
   * @param securityQA a list of question–answer pairs.
   */
  public void setSecurityQA(List<Pair<String, String>> securityQA)
  {
    m_SecurityQuestions = securityQA;
  }

  /**
   * Adds a security question and its corresponding answer.
   *
   * @param sQuestion the security question.
   * @param sAnswer   the answer to the security question.
   */
  public void addSecurityQA(String sQuestion, String sAnswer)
  {
    m_SecurityQuestions.add(new Pair<>(sQuestion, sAnswer));
  }

  /**
   * Returns the Optional name of the user.
   *
   * @return an Optional containing the user's name.
   */
  public Optional<String> getName()
  {
    return m_Name;
  }

  /**
   * Sets the name of the user.
   *
   * @param name the new name.
   */
  public void setName(Optional<String> name)
  {
    m_Name = name;
  }

  /**
   * Returns the region of the user.
   *
   * @return the region.
   */
  public Region getRegion()
  {
    return m_Region;
  }

  /**
   * Sets the region of the user.
   *
   * @param region the new region.
   */
  public void setRegion(Region region)
  {
    m_Region = region;
  }

  /**
   * Returns the profile icon of the user.
   *
   * @return the profile icon.
   */
  public String getProfileIcon()
  {
    return m_sProfileIcon;
  }

  /**
   * Sets the profile icon of the user.
   *
   * @param sProfileIcon the new profile icon.
   */
  public void setProfileIcon(String sProfileIcon)
  {
    m_sProfileIcon = sProfileIcon;
  }

  /**
   * Returns the join time of the user.
   *
   * @return the join time.
   */
  public Instant getJoinTime()
  {
    return m_JoinTime;
  }

  /**
   * Sets the join time of the user.
   *
   * @param joinTime the new join time.
   */
  public void setJoinTime(Instant joinTime)
  {
    m_JoinTime = joinTime;
  }

  /**
   * Returns the a copy of the set of friend usernames of the user.
   *
   * @return a set of friend usernames.
   */
  public Set<String> getFriendUsernames()
  {
    return new HashSet<>(m_FriendUsernames);
  }

  /**
   * Adds a friend username to the user's friend list.
   *
   * @param friendUsername the friend username to add.
   * @return true if the friend username was added, false if it was already
   *         present.
   */
  public boolean befriend(String friendUsername)
  {
    return m_FriendUsernames.add(friendUsername);
  }

  /**
   * Removes a friend username from the user's friend list.
   *
   * @param friendUsername the friend username to remove.
   * @return true if the friend username was removed, false if it was not present.
   */
  public boolean unfriend(String friendUsername)
  {
    return m_FriendUsernames.remove(friendUsername);
  }

  /**
   * Returns the game statistics of the user.
   *
   * @return the game statistics.
   */
  public GameStats getGameStats()
  {
    return m_GameStats;
  }

}
