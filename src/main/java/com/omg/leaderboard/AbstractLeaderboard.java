package com.omg.leaderboard;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

public abstract class AbstractLeaderboard extends AbstractGameComponent
{

  // String to be replaced with PLayer later
  private final UserDatabase userDatabase;
  protected HashMap<String, User> playerStats = new HashMap<>();
  protected ArrayList<User> rankings = new ArrayList<>();

  /**
   * Constructs a new AbstractGameComponent with the specified game framework.
   *
   * @param gameFramework The game framework to associate with this game
   *                      component.
   */
  protected AbstractLeaderboard(GameFramework gameFramework, UserDatabase userDatabase)
  {
    super(gameFramework);
    this.userDatabase = userDatabase;
  }

  public void addPlayer() {
    Result<Collection<User>> result = userDatabase.getAllUsers();

    if (result.succeeded()) {
      for (User user : result.getValue().get()) {
        playerStats.put(user.getUsername(), user);

        if (!rankings.contains(user)) {
          rankings.add(user); //if player isnt in the ranking list , player is added
          updateRankings(); //updates ranking after adding player
        }
      }
    }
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

