package com.omg.leaderboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class ChessLeaderboard {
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

  /**
   * Looks up a player by name.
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
    // Optionally display or return the player info
  }

  /**
   * Helper to generate a leaderboard list sorted by ELO.
   */
  private List<Player> generateLeaderboard() {
    updateRankings();
    return rankings;
  }

  @Override
  public int getELO(Player player) {
    return player.ELO;
  }
}
