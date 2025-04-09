package com.omg.leaderboard;

import com.omg.profile.GameStats;
import com.omg.profile.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ChessLeaderboard
{
  public void generateLeaderboard() {
    ArrayList rankings = new ArrayList<>(playerStats.values());   //Create an Array List that stores the rankings using values from player stats
    Collections.sort(rankings, new Comparator<PLayer>(){   //Sorts the players using comparator by ranking
      public int compare(Player x, Player y){      //Compares each players rankings
        return Integer.compare(x.ELO, y.ELO)     //Assigns integer value to ELO and compares
      }
                     }
                    );
  }
  /**
   * Updates the rankings by sorting players based on ELO in descending order.
   */
  @Override
  public void updateRankings() {
    rankings.sort(Comparator.comparingInt(Player::getELO).reversed());
  }

  /**
   * Displays the chess leaderboard with player ELO and basic stats.
   */
  @Override
  public void displayLeaderboard() {
    Log.info("\n=== Chess Leaderboard ===");
    Log.info("Rank | Player Name | ELO | Wins | Losses | Win Rate");

    List<Player> leaderboard = generateLeaderboard();
    int rank = 1;
    for (Player player : leaderboard) {
      double winRate = getWinRate(player) * 100;
      Log.info(String.format("%4d | %11s | %4d | %4d | %6d | %.1f%%",
              rank++, player.getName(), player.getELO(), player.getWins(), player.getLosses(), winRate));
    }
  }
  @Override
  public int getELO(Player player) {
    return player.ELO;
  }

  private int calculateELO(User user) {
    GameStats stats = user.getGameStats();

    int wins = stats.getChessWins();
    int losses = stats.getChessLosses();
    int draws = stats.getChessDraws();
    int bestStreak = stats.getChessBestWinStreak();
    double winRate = stats.getChessWinRate(); //Should be between 0 and 1 as it is a percentage
    double avgMoves = stats.getChessAverageMovesPerGame();

    int baseELO = 1000;

    //Core performance-based ELO logic:
    int elo = baseELO;
    elo = elo + (wins * 15); // Add points for wins
    elo = elo + (draws * 5); // Add points for draws
    elo = elo - (losses * 10); // penalize for losses
    elo = elo + (bestStreak * 2); // Add points for win streaks

    // Bonus points added for win rate above 60%
    if (winRate > 0.6) {
      elo += (int)((winRate - 0.6) * 100 * 2); // up to +80 bonus points if win rate is 100% or 1
    }
    // Bonus/penalty based on average move efficiency, i found the info on average number of moves online. it was about 30 to 40 moves.
    if (avgMoves < 35) { // could be changed if we think that our version of chess might need a higher average number of moves to win.
      elo += 20; // Very efficient player
    } else if (avgMoves > 65) {
      elo -= 10; // Possibly struggling to finish games, hence penalized.
    }
    return elo;
  }
}
