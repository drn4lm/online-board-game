package com.omg.leaderboard;

import com.omg.gameframework.GameFramework;
import com.omg.games.components.LeaderboardComponent;
import com.omg.profile.PublicGameStats;
import com.omg.profile.PublicProfile;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Leaderboard component for the Connect Four game.
 * Tracks and displays player rankings based on their game statistics.
 *
 * @version 1.0.0
 */
public class Connect4Leaderboard extends LeaderboardComponent {
  private final Result<Collection<User>> m_UsersResult = UserDatabase.getInstance().getAllUsers();
  private final ArrayList<PublicGameStats> m_Rankings = new ArrayList<>();
  private final Map<String, PublicGameStats> m_PlayerStats = new HashMap<>();
  private final String m_GameType = "connectfour";

  /**
   * Constructs a new Connect4Leaderboard with the specified game framework.
   *
   * @param gameFramework The game framework this leaderboard belongs to.
   */
  public Connect4Leaderboard(GameFramework gameFramework) {
    super(gameFramework);
  }

  /**
   * Adds all players from the UserDatabase to the leaderboard.
   * Retrieves their Connect Four game stats and updates the rankings.
   */
  public void addPlayers() {
    m_UsersResult.getValue().ifPresent(users -> {
      for (User user : users) {
        String username = user.getUsername();
        PublicProfile profile = PublicProfile.retrieve(username);
        Result<PublicGameStats> stats = profile.findGameStats(m_GameType);

        stats.getValue().ifPresent(gameStats -> {
          if (!m_Rankings.contains(gameStats)) {
            m_Rankings.add(gameStats);
            m_PlayerStats.put(username, gameStats);
            updateRankings();
          }
        });
      }
    });
  }

  /**
   * Updates the rankings based on various game statistics.
   * Sorts players by games played, wins, losses, draws, win streak, win rate, and average moves per game.
   */
  public void updateRankings() {
    m_Rankings.sort(Comparator.comparingInt(PublicGameStats::getGamesPlayed).reversed());
    m_Rankings.sort(Comparator.comparingInt(PublicGameStats::getWins).reversed());
    m_Rankings.sort(Comparator.comparingInt(PublicGameStats::getLosses));
    m_Rankings.sort(Comparator.comparingInt(PublicGameStats::getDraws));
    m_Rankings.sort(Comparator.comparingInt(PublicGameStats::getBestWinStreak).reversed());
    m_Rankings.sort(Comparator.comparingDouble(PublicGameStats::getWinRate).reversed());
    m_Rankings.sort(Comparator.comparingDouble(PublicGameStats::getAverageMovesPerGame).reversed());
  }

  /**
   * Finds the username associated with the given game stats.
   *
   * @param stats The game stats to find the username for.
   * @return The username associated with the stats, or "Unknown" if not found.
   */
  private String findUsernameByStats(PublicGameStats stats) {
    for (Map.Entry<String, PublicGameStats> entry : m_PlayerStats.entrySet()) {
      if (entry.getValue() == stats) {
        return entry.getKey();
      }
    }
    return "Unknown";
  }

  /**
   * Looks up a player's stats by their username.
   *
   * @param username The username of the player to look up.
   * @return The player's game stats, or null if not found.
   */
  public PublicGameStats playerLookUp(String username) {
    return m_PlayerStats.getOrDefault(username, null);
  }

  /**
   * Updates a player's stats after a game.
   *
   * @param username The username of the player.
   * @param won Whether the player won the game.
   */
  public void updatePlayerStats(String username, boolean won) {
    PublicGameStats stats = m_PlayerStats.get(username);
    if (stats != null) {
      // This is a placeholder for the actual implementation
      // For now, we'll just update our local copy and refresh from the database

      // Refresh the stats from the database
      PublicProfile profile = PublicProfile.retrieve(username);
      Result<PublicGameStats> updatedStats = profile.findGameStats(m_GameType);

      updatedStats.getValue().ifPresent(newStats -> {
        m_Rankings.remove(stats);
        m_Rankings.add(newStats);
        m_PlayerStats.put(username, newStats);
        updateRankings();
      });
    }
  }

  /**
   * Gets the current rankings.
   *
   * @return A list of game stats sorted by ranking.
   */
  public List<PublicGameStats> getRankings() {
    return new ArrayList<>(m_Rankings);
  }

  @Override
  public void update() {
    // Refresh the leaderboard data periodically
    addPlayers();
  }
}
