package com.omg.leaderboard;

import com.omg.log.Log;
import java.util.Comparator;
import java.util.List;

/**
 * Tictactoe class extends the abstractleaderboard to help manage the rankings for the
 * tic tac toe players which will be based off their win rate
 */

public class TicTacToeLeaderboard extends AbstractLeaderboard
{
  /**
   * Updates the rankings by sorting the players on their win rate in descending order
   */
  @Override
  public void updateRankings() {
    rankings.sort(Comparator.comparingDouble(TicTacToeLeaderboard::getWinRate).reversed());
  }

  /**
   * This calculates the win rate of player
   * @param player This is the player who's win rate is to be calcuated
   * @return The win rate the as the double value
   */

  private static double getWinRate(Player player) {
    if (player.getTotalGames() == 0) {
      return 0;
      //avoids the division by zero if the player has not played any games
    }
    return (double) player.getWins() / player.getTotalGames();
  }

  /**
   * This method dsiplays the leaderboard with a players ranking, their names, wins
   * losses, and their win rates
   */
  @Override
  public void displayLeaderboard() {
    //TODO fix placeholders
    Log.info("\n=== TicTacToe Leaderboard ===");
    Log.info("Rank | Player Name | Wins | Losses | Win Rate");

    List<Player> leaderboard = generateLeaderboard();
    int rank = 1;
    for (Player player : leaderboard) {
      double winRate = getWinRate(player) * 100;
      //converts the win rate to percentage for easier readability
      Log.info(String.format("%4d | %11s | %4d | %6d | %.1f%%", rank++, player.getName(), player.getWins(), player.getLosses(), winRate));
    }
  }

  /**
   * This loooks up a player by their name in the rankings
   *
   */
  @Override
  public void playerLookUp() {
    Player foundPlayer = null;
    for (Player player : rankings) {
      if (player.getName().equalsIgnoreCase(playerName)) {
        foundPlayer = player;
        break;
      }
    }
  }

  /**
   * This generates a string representatinon of the leaderboard
   * @return a comma separated string of player stats
   */

  private String generateLeaderboardString() {
    StringBuilder sb = new StringBuilder();
    List<Player> leaderboard = generateLeaderboard();
    for (Player player : leaderboard) {
      sb.append(player.getName()).append(",")
        .append(player.getWins()).append(",")
        .append(player.getLosses()).append(",")
        .append(player.getTotalGames()).append(",");
    }
    return sb.toString();
  }

  /**
   * This will update a players stats based on the game result and also updates the rankings
   *
   * @param player The player whose stats that need to be updated
   * @param won returns true of the player won and then false if they lost
   */

  public void updatePlayerStats(Player player, boolean won) {
    if (won) {
      player.incrementWins(); // increments wins if the player has won
    } else {
      player.incrementLosses(); // increments losses if the player as lost
    }
    player.incrementTotalGames(); // increments the total number of games played
    updateRankings(); // recalucated the rankings after updating the stats
  }
}
