package com.omg.leaderboard;

public class ChessLeaderboard
{
  @Override //just a rough idea of how i think the code needs to be implemented using the player class and the other methods for this class that we talked about should be in the meeting
  public void displayLeaderboard() {
    System.out.println("==== Chess Leaderboard ====");
    for (int i = 0; i < rankings.size(); i++) {
      Player player = rankings.get(i);
      System.out.println("Player ID: " + player.playerID +
                         " | ELO: " + player.ELO +
                         " | Wins: " + player.wins +
                         " | Losses: " + player.losses +
                         " | Win Ratio: " + player.getWinRatio());
    }
  }
}
