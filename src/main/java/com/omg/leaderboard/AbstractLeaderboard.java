package com.omg.leaderboard;

import com.omg.gameframework.AbstractGameComponent;

import java.util.ArrayList;
import java.util.HashMap;

public abstract class AbstractLeaderboard extends AbstractGameComponent
{
  // String to be replaced with PLayer later
  HashMap<Integer, String> playerStats = new HashMap<Integer, String>();
  ArrayList<String> rankings = new ArrayList<String>();

  public void addPlayer() {
    playerStats.put(player.getId(), player);
    if (!rankings.contains(player)) {
        rankings.add(player);
    }
    updateRankings();

  }

  public void removePlayer() {

  }

  public void getRanking() {

  }

  public void updateRankings() {

  }

  public void generateLeaderboard() {

  }

  public void displayLeaderboard() {

  }

  public void playerLookUp() {

  }
}

