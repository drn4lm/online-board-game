package com.omg.leaderboard;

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
}
