package com.omg.leaderboard;

public class Connect4Leaderboard extends AbstractLeaderboard
{
  @Override
  public void updateRankings() {
    rankings.sort((p1, p2) -> Integer.compare(p2.getScore(), p1.getScore()));
  }

  @Override
  public void displayLeaderboard() {
    // Placeholder for displaying leaderboard logic
  }

  @Override
  public void playerLookUp() {
    return playerStats.getOrDefault(playerId, null);
  }
}
