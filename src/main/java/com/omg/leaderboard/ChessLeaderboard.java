package com.omg.leaderboard;

import com.omg.profile.GameStats;
import com.omg.profile.User;
import com.omg.usermanagement.UserDatabase;
import com.omg.types.Result;
import java.util.*;

public class ChessLeaderboard {
  private List<User> rankings = new ArrayList<>(); // List of ranked users
  private final Map<String, User> playerMap = new HashMap<>();

  /**
   * Updates the rankings by sorting players based on ELO in descending order.
   */
  public void updateRankings() {
    rankings.sort(Comparator.comparingInt(this::calculateELO).reversed());
  }

  /**
   * Loads all users from the UserDatabase and adds them to the leaderboard.
   */
  public void addPlayers() {
    Result<Collection<User>> result = UserDatabase.getInstance().getAllUsers();
    result.getValue().ifPresent(users -> {
      for (User user : users) {
        String username = user.getUsername();
        if (!playerMap.containsKey(username)) {
          rankings.add(user);
          playerMap.put(username, user);
        }
      }
      updateRankings();
    });
  }

  /**
   * Looks up a player by username.
   *
   * @param username the username to find.
   * @return the User object, or null if not found.
   */
  public GameStats playerLookUp(String username) {
    User user = playerMap.getOrDefault(username, null);
    if (user != null) {
      return user.getGameStats(); // Returns the stats and info of the user or null if username dont exist
    } else {
      return null;
    }
  }

  /**
   * Gets the current leaderboard rankings.
   *
   * @return a copy of the ranked user list.
   */
  public List<User> getRankings() { // this is just there to be able to get the rankings from the arraylist that we
                                    // have that holds all the sorted rankings
    return new ArrayList<>(rankings);
  }

  /**
   * Calculates ELO for a given user based on chess performance.
   *
   * @param user the user whose ELO to calculate.
   * @return the calculated ELO score.
   */
  private int calculateELO(User user) {
    GameStats stats = user.getGameStats();

    int wins = stats.getChessWins();
    int losses = stats.getChessLosses();
    int draws = stats.getChessDraws();
    int bestStreak = stats.getChessBestWinStreak();

    int baseELO = 1000;

    // Core performance-based ELO logic:
    int elo = baseELO;
    elo = elo + (wins * 15); // Add points for wins
    elo = elo + (draws * 5); // Add points for draws
    elo = elo - (losses * 10); // penalize for losses
    elo = elo + (bestStreak * 2); // Add points for win streaks

    return elo;
  }

  /**
   * Refreshes the leaderboard periodically (e.g., if part of a game framework).
   */
  public void update() {
    addPlayers();
  }

  /**
   * Retrieves the number of chess losses for a given player.
   *
   * @param username the username of the player
   * @return the number of losses if the player exists; otherwise, 0
   */
  public int getLosses(String username) {
    GameStats stats = playerLookUp(username);
    if (stats != null) {
      return stats.getChessLosses();
    } else {
      return 0;
    }
  }

  /**
   * Retrieves the number of chess draws for a given player.
   *
   * @param username the username of the player
   * @return the number of draws if the player exists; otherwise, 0
   */
  public int getDraws(String username) {
    GameStats stats = playerLookUp(username);
    if (stats != null) {
      return stats.getChessDraws();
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
    GameStats stats = playerLookUp(username);
    if (stats != null) {
      return stats.calculateChessWinRate();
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
    GameStats stats = playerLookUp(username);
    if (stats != null) {
      return stats.getChessBestWinStreak();
    } else {
      return 0;
    }
  }

  /**
   * Gets the number of games played by a specific user.
   *
   * @param username The username of the player.
   * @return The number of games played, or 0 if the user is not found.
   */
  public int getGamesPlayed(String username) {
    GameStats stats = playerLookUp(username);
    if (stats != null) {
      return stats.getChessGamesPlayed();
    } else {
      return 0;
    }
  }

  /**
   * Gets the number of wins for a specific user.
   *
   * @param username The username of the player.
   * @return The number of wins, or 0 if the user is not found.
   */
  public int getWins(String username) {
    GameStats stats = playerLookUp(username);
    if (stats != null) {
      return stats.getChessWins();
    } else {
      return 0;
    }
  }

}
