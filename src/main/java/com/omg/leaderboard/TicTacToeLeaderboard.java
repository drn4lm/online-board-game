package com.omg.leaderboard;

import com.omg.gameframework.GameFramework;
import com.omg.log.Log;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;

public class TicTacToeLeaderboard
{
  // Stores the UserDatabase
  private final Result<Collection<User>> result   = UserDatabase.getInstance().getAllUsers();
  // Arraylist to rank players based on sorting criteria
  protected     ArrayList<User>          rankings = new ArrayList<>();

  /**
   * Constructor for the TicTacToeLeaderboard class
   *
   * @param gameFramework - Framework that handles server communication
   */
  public TicTacToeLeaderboard(GameFramework gameFramework)
  {
  }

  /**
   * Function to add users to the rankings ArrayList
   */
  public void addUserToRanking()
  {
    result.getValue().ifPresent(users ->
                                {
                                  for (User user : users)
                                  {
                                    // Add users to rankings
                                    rankings.add(user);
                                  }
                                });
  }

  /**
   * Update the ranking based on what category the user wants to see the rankings for
   */
  public void updateRankings(String category)
  {
    // TODO: Figure out how to get rankings to sort
    if (category.equals("gamesPlayed"))
    {
      rankings.sort(Comparator.comparingInt(User::getGameStats.getTicTacToeGamesPlayed()).reversed());
    } else if (category.equals("wins"))
    {
      rankings.sort(Comparator.comparingInt(user.getTicTacToeWins()).reversed());
    } else if (category.equals("losses"))
    {
      rankings.sort(Comparator.comparingInt(user.getTicTacToeLosses()));
    } else if (category.equals("draws"))
    {
      rankings.sort(Comparator.comparingInt(user.getTicTacToeDraws()));
    } else if (category.equals("bestWinStreak"))
    {
      rankings.sort(Comparator.comparingInt(user.getTicTacToeBestWinStreak()).reversed());
    } else
    {
      rankings.sort(Comparator.comparingDouble(user.calculateTicTacToeWinRate()).reversed());
    }
  }

  public void displayLeaderboard()
  {
    // Placeholder for displaying leaderboard logic
    int rank = 1;
    for (User user : rankings)
    {
      double winRate = user.getGameStats().calculateTicTacToeWinRate() * 100;
      //converts the win rate to percentage for easier readability
      Log.info(String.format("%4d | %11s | %4d | %6d | %.1f%%", rank++, user.getUsername(),
                             user.getGameStats().getTicTacToeWins(),
                             user.getGameStats().getTicTacToeLosses(),
                             user.getGameStats().calculateTicTacToeWinRate()));
    }
  }

  /**
   * Function to look up a player on the leaderboard
   *
   * @param username - the username the leaderboard is being searched for
   * @return - the user searched for, or null if no user was found with that name
   */
  public ArrayList<Object> playerLookUp(String username)
  {
    ArrayList<Object> userStatsAndRank = null; // Stores user in index 0, rank in index 1
    for (int i = 0; i < rankings.size(); i++)
    {
      // Check if User matches username
      if (rankings.get(i).getUsername().equals(username))
      {
        // Store user in index 0
        userStatsAndRank.add(rankings.get(i));
        // Store user rank in index 1
        userStatsAndRank.add(i + 1);
        // Return User
        return userStatsAndRank;
      }
    }
    // No user found
    return null;
  }

  private String generateLeaderboardString()
  {
    StringBuilder sb = new StringBuilder();
    // Add all rankings to the string
    for (int i = 0; i < rankings.size(); i++)
    {
      sb.append(i).append(",")
        .append(rankings.get(i).getUsername()).append(",")
        .append(rankings.get(i).getGameStats().getTicTacToeWins()).append(",")
        .append(rankings.get(i).getGameStats().getTicTacToeLosses()).append(",")
        .append(rankings.get(i).getGameStats().calculateTicTacToeWinRate() * 100).append("\n");
    }
    return sb.toString();
  }
}
