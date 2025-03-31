package com.omg.leaderboard;

import com.omg.log.Log;
import java.util.Comparator;
import java.util.List;

public class TicTacToeLeaderboard extends AbstractLeaderboard
{

  @Override
  public void updateRankings() {
    rankings.sort(Comparator.comparingDouble(TicTacToeLeaderboard::getWinRate).reversed());
  }

  private static double getWinRate(Player player) {
    if (player.getTotalGames() == 0) {
      return 0;
    }
    return (double) player.getWins() / player.getTotalGames();
  }

  @Override
  public void displayLeaderboard() {
    //TODO fix placeholders
    Log.info("\n=== TicTacToe Leaderboard ===");
    Log.info("Rank | Player Name | Wins | Losses | Win Rate");

    List<Player> leaderboard = generateLeaderboard();
    int rank = 1;
    for (Player player : leaderboard) {
      double winRate = getWinRate(player) * 100;
      Log.info(String.format("%4d | %11s | %4d | %6d | %.1f%%", rank++, player.getName(), player.getWins(), player.getLosses(), winRate));
    }
  }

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

  private String generateLeaderboardString() {
    StringBuilder sb = new StringBuilder();
    List<Player> leaderboard = generateLeaderboard();
    for (Player player : leaderboard) {
      sb.append(player.getName()).append(",")
        .append(player.getWins()).append(",")
        .append(player.getLosses()).append(",")
        .append(player.getTotalGames()).append(",")
    }
    return sb.toString();
  }

  public void updatePlayerStats(Player player, boolean won) {
    if (won) {
      player.incrementWins();
    } else {
      player.incrementLosses();
    }
    player.incrementTotalGames();
    updateRankings();
  }
}
