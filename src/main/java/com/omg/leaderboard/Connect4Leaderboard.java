package com.omg.leaderboard;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.omg.profile.GameStats;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

/**
 * Leaderboard component for the Connect Four game.
 * Tracks and displays player rankings based on their game statistics.
 *
 * @version 1.0.0
 */
public class Connect4Leaderboard {
  private final Result<Collection<User>> m_UsersResult = UserDatabase.getInstance().getAllUsers();
  private final ArrayList<User> m_Rankings = new ArrayList<>();
  private final Map<String, User> m_PlayerMap = new HashMap<>();

  /**
   * Adds all players from the UserDatabase to the leaderboard.
   * Retrieves their Connect Four game stats and updates the rankings.
   */
  public void addPlayers() {
    m_UsersResult.getValue().ifPresent(users -> {
      for (User user : users) {
        String username = user.getUsername();
        if (!m_PlayerMap.containsKey(username)) {
          m_Rankings.add(user);
          m_PlayerMap.put(username, user);
          updateRankings();
        }
      }
    });
  }

  /**
   * Updates the rankings based on various game statistics.
   * Sorts players by games played, wins, losses, draws, win streak, win rate, and average moves per game.
   */
  public void updateRankings() {
    m_Rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getConnect4GamesPlayed()).reversed());
    m_Rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getConnect4Wins()).reversed());
    m_Rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getConnect4Losses()));
    m_Rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getConnect4Draws()).reversed());
    m_Rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getConnect4BestWinStreak()).reversed());
    m_Rankings.sort(Comparator.comparingDouble((User user) -> user.getGameStats().calculateConnect4WinRate()).reversed());
  }

  /**
   * Looks up a player by their username.
   *
   * @param username The username of the player to look up.
   * @return The player, or null if not found.
   */
  public User playerLookUp(String username) {
    return m_PlayerMap.getOrDefault(username, null);
  }

  /**
   * Gets the current rankings.
   *
   * @return A list of users sorted by ranking.
   */
  public List<User> getRankings() {
    return new ArrayList<>(m_Rankings);
  }

  /**
   * Gets the game stats for a specific user.
   *
   * @param username The username of the player.
   * @return The player's game stats, or null if not found.
   */
  public GameStats getPlayerStats(String username) {
    User user = playerLookUp(username);
    if (user != null) {
      return user.getGameStats();
    } else {
      return null;
    }
  }

  /**
   * Gets the games played for a specific user.
   *
   * @param username The username of the player.
   * @return The number of games played, or 0 if not found.
   */
  public int getGamesPlayed(String username) {
    GameStats stats = getPlayerStats(username);
    if (stats != null) {
      return stats.getConnect4GamesPlayed();
    } else {
      return 0;
    }
  }

  /**
   * Gets the wins for a specific user.
   *
   * @param username The username of the player.
   * @return The number of wins, or 0 if not found.
   */
  public int getWins(String username) {
    GameStats stats = getPlayerStats(username);
    if (stats != null) {
      return stats.getConnect4Wins();
    } else {
      return 0;
    }
  }

  /**
   * Gets the losses for a specific user.
   *
   * @param username The username of the player.
   * @return The number of losses, or 0 if not found.
   */
  public int getLosses(String username) {
    GameStats stats = getPlayerStats(username);
    if (stats != null) {
      return stats.getConnect4Losses();
    } else {
      return 0;
    }
  }

  /**
   * Gets the draws for a specific user.
   *
   * @param username The username of the player.
   * @return The number of draws, or 0 if not found.
   */
  public int getDraws(String username) {
    GameStats stats = getPlayerStats(username);
    if (stats != null) {
      return stats.getConnect4Draws();
    } else {
      return 0;
    }
  }

  /**
   * Gets the win rate for a specific user.
   *
   * @param username The username of the player.
   * @return The win rate, or 0 if not found.
   */
  public double getWinRate(String username) {
    GameStats stats = getPlayerStats(username);
    if (stats != null) {
      return stats.calculateConnect4WinRate();
    } else {
      return 0;
    }
  }

  /**
   * Gets the best win streak for a specific user.
   *
   * @param username The username of the player.
   * @return The best win streak, or 0 if not found.
   */
  public int getBestWinStreak(String username) {
    GameStats stats = getPlayerStats(username);
    if (stats != null) {
      return stats.getConnect4BestWinStreak();
    } else {
      return 0;
    }
  }

  /**
   * Updates the leaderboard data.
   * This method can be called periodically to refresh the leaderboard.
   */
  public void update() {
    // Refresh the leaderboard data periodically
    addPlayers();
  }
}
