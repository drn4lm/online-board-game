package com.omg.leaderboard;

public class ChessRanking implements RankingStrategy {

  @Override
  public int calculateRanking(Player player) {
    // Use ELO only as the ranking
    return player.getELO();
  }
}
