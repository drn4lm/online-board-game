package com.omg.leaderboard;

import com.omg.profile.GameStats;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

/**
 * Class to process data used to display the Tic Tac Toe leaderboard
 */
public class TicTacToeLeaderboard
{
  private final Result<Collection<User>> usersResult; // Stores the return of database
                                                      // query for all users
  protected     ArrayList<User>   rankings; // Stores the rank of users on the leaderboard
  private final Map<String, User> usersMap; // Map to store users gotten from database

  /**
   * Constructor for the TicTacToeLeaderboard class
   */
  public TicTacToeLeaderboard()
  {
    // Stores the UserDatabase
    usersResult = UserDatabase.getInstance().getAllUsers();
    // Arraylist to rank players based on sorting criteria
    rankings = new ArrayList<>();
    // Hashmap to store users
    usersMap = new HashMap<>();
  }

  /**
   * Function to add users to the rankings ArrayList
   */
  public void addUserToRanking()
  {
    usersResult.getValue().ifPresent(users -> {
      // Iterate through users
      for (User user : users) {
        String username = user.getUsername();
        // Check if user is already in rankings
        if (!usersMap.containsKey(username)) {
          rankings.add(user);
          usersMap.put(username, user);
          // Set ranking to sort by win rate by default
          updateRankings("winRate");
        }
      }
    });
  }

  /**
   * Update the ranking based on what category the user wants to see the rankings for
   */
  public void updateRankings(String category)
  {
      switch (category) {
          case "gamesPlayed" ->
                  rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getTicTacToeGamesPlayed()).reversed());
          case "wins" ->
                  rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getTicTacToeWins()).reversed());
          case "losses" ->
                  rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getTicTacToeLosses()));
          case "draws" ->
                  rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getTicTacToeDraws()));
          case "bestWinStreak" ->
                  rankings.sort(Comparator.comparingInt((User user) -> user.getGameStats().getTicTacToeBestWinStreak()).reversed());
          case "winRate" ->
                  rankings.sort(Comparator.comparingDouble((User user) -> user.getGameStats().calculateTicTacToeWinRate()).reversed());
      }
  }

  /**
   * Function to look up a player on the leaderboard
   *
   * @param username - the username the leaderboard is being searched for
   * @return - the user searched for, or null if no user was found with that name
   */
  public User playerLookUp(String username)
  {
    return usersMap.getOrDefault(username, null);
  }

  /**
   * Gets the current rankings.
   *
   * @return A list of users sorted by ranking.
   */
  public ArrayList<User> getRankings() {
    return new ArrayList<>(rankings);
  }

  /**
   * Gets the game stats for a specific user.
   *
   * @param username The username of the player.
   * @return The player's game stats, or null if not found.
   */
  public GameStats getPlayerStats(String username) {
    User user = playerLookUp(username);
    // Check if user exists
    if (user != null) {
      return user.getGameStats();
    } else {
      return null;
    }
  }

  /**
   * Function to get the current rank of the player
   *
   * @param username - the username of the player
   * @return - the rank of the player, or null if there is no user with the specified username
   */
  public Integer getPlayerRank(String username){
    User user = playerLookUp(username);
    // Check if user exists
    if (user != null){
      // Iterate through rankings
      for (int i = 0; i < rankings.size(); i++)
      {
        // Check if User matches username
        if (rankings.get(i).getUsername().equals(username))
        {
          // Return user rank
          return i + 1;
          // Return User
        }
      }
    }
    // No user found
    return null;
  }

  /**
   * Gets the games played for a specific user.
   *
   * @param username The username of the player.
   * @return The number of games played, or 0 if not found.
   */
  public int getGamesPlayed(String username) {
    GameStats stats = getPlayerStats(username);
    // Check if user stats could be found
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
    // Check if user stats could be found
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
    // Check if user stats could be found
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
    // Check if user stats could be found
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
    // Check if user stats could be found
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
    // Check if user stats could be found
    if (stats != null) {
      return stats.getConnect4BestWinStreak();
    } else {
      return 0;
    }
  }
}
