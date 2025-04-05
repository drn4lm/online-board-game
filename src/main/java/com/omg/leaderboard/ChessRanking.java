package com.omg.leaderboard;

public class ChessRanking implements RankingStrategy {

  @Override
  public int calculateRanking(Player player) {
    // Simple version: use ELO only
    return player.getELO();

        /*
        // Alternate version: use ELO and win ratio
        float winRatio = player.getWinRatio(); // value between 0.0 and 1.0
        int elo = player.getELO();

        // Composite ranking formula (adjust weights as needed)
        return (int) (elo + (winRatio * 100));
        */
  }
}
