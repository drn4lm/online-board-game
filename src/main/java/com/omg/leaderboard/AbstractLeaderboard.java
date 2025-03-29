package com.omg.leaderboard;

import com.omg.gameframework.AbstractGameComponent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public abstract class AbstractLeaderboard extends AbstractGameComponent
{

  // String to be replaced with PLayer later
  protected HashMap<Integer, Player> playerStats = new HashMap();
  protected ArrayList<Player> rankings = new ArrayList();

  public void addPlayer() {
    playerStats.put(player.getId(), player);

    if (!rankings.contains(player)) {   //if player isnt in the ranking list , player is added 
        rankings.add(player);           
    }
    updateRankings();                  //updates ranking after adding player

  }

  public void removePlayer() {
    playerStats.remove(player.getId());

    rankings.remove(player);   // Removes player from the ranking list

    updateRankings();         //updates ranking after removal

  }

  public int getRanking(Player player) {
    if (rankings.contains(player)) {
        return rankings.indexOf(player) + 1;  //This returns the index for 1 based index ( since ranks start form 1 )
    }
    return -1;  // Returns -1 if player is not found in the rankings list
    

  }

  public void updateRankings() {

  }

  public List<Player> generateLeaderboard() {
    updateRankings();
    return rankings;  // Returns list of players based on rankings

  }

  public void displayLeaderboard() {
    List<Player> leaderboard = generateLeaderboard();  // Gets the sorted leaderboard

  }

  public void playerLookUp() {

  }

  public void updateRankings() { //sorts mechanism for rankings
    rankings.sort((p1, p2) -> Integer.compare(p2.getScore(), p1.getScore()));
  }

  public Player playerLookUp(int playerId) { // method to allow user searching for a new player
    return playerStats.getOrDefault(playerId, null);
  }


}

