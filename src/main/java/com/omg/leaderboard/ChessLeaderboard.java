package com.omg.leaderboard;

import java.util.ArrayList;
import java.util.Collections;

public class ChessLeaderboard
{


  public void generateLeaderboard() {
    ArrayList rankings = new ArrayList<>(playerStats.values());
    Collections.sort(rankings, new Comparator<PLayer>(){
      public int compare(Player x, Player y){
        return Integer.compare(x.ELO, y.ELO)
      }
                     }
                    );
  }
  @Override //just a rough idea of how i thi nk the code needs to be implemented using the player class and the other methods for this class that we talked about should be in the meeting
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
  @Override
  public int getELO(Player player) {
    return player.ELO;
  }
}
