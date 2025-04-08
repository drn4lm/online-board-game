package com.omg.games.matchmaking;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.omg.log.Log;
import com.omg.profile.PublicGameStats;
import com.omg.profile.PublicProfile;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.types.Types;

public class TicTacToeMatchmakingAlgorithm implements IRoomAssignmentAlgorithm
{
  // TicTacToe requires exactly 2 players per room.
  private final int m_uiPlayersNeeded = 2;
  // Maximum win/loss ratio difference allowed for matching
  private final double MAX_RATIO_DIFFERENCE = 0.5;

  @Override
  public void processQueue(ConcurrentLinkedQueue<User> matchmakingQueue, MatchmakingManager matchmakingManager, int iDefaultCapacity)
  {
    // First try to match players based on win/loss ratios
    List<User> availablePlayers = new ArrayList<>();
    while (!matchmakingQueue.isEmpty()) {
      User user = matchmakingQueue.poll();
      if (user != null) {
        availablePlayers.add(user);
      }
    }

    // Try to find the best matches based on win/loss ratio
    while (availablePlayers.size() >= m_uiPlayersNeeded) {
      User player1 = availablePlayers.removeFirst();
      User player2 = findBestMatch(availablePlayers, player1);
      
      if (player2 != null) {
        availablePlayers.remove(player2);
        List<User> matchedPlayers = new ArrayList<>();
        matchedPlayers.add(player1);
        matchedPlayers.add(player2);

        // Create a room with a name that identifies it as a TicTacToe room.
        Result<Room> roomResult = matchmakingManager.createRoom("TicTacToeRoom-" + System.currentTimeMillis(), m_uiPlayersNeeded);
        if (roomResult.succeeded())
        {
          Room room = roomResult.getValue().get();
          for (User user : matchedPlayers)
          {
            Types.ignoreUnused(room.addUser(user));
          }
          Log.info("Created TicTacToe room: " + room.getRoomId() + " with players of similar win/loss ratios");
        } else
        {
          Log.error("Failed to create TicTacToe room: " + roomResult.getErrorMessage());
        }
      }
    }

    // Return any unmatched players to the queue
    for (User user : availablePlayers) {
      matchmakingQueue.offer(user);
    }

    // Fallback to original matching logic if ratio matching didn't create enough rooms
    while (matchmakingQueue.size() >= m_uiPlayersNeeded)
    {
      List<User> listUsers = new ArrayList<>();
      for (int i = 0; i < m_uiPlayersNeeded; ++i)
      {
        User user = matchmakingQueue.poll();
        if (user != null)
        {
          listUsers.add(user);
        }
      }

      // Create a room with a name that identifies it as a TicTacToe room.
      Result<Room> roomResult = matchmakingManager.createRoom("TicTacToeRoom-" + System.currentTimeMillis(), m_uiPlayersNeeded);
      if (roomResult.succeeded())
      {
        Room room = roomResult.getValue().get();
        for (User user : listUsers)
        {
          Types.ignoreUnused(room.addUser(user));
        }
        Log.info("Created TicTacToe room: " + room.getRoomId());
      } else {
        Log.error("Failed to create TicTacToe room: " + roomResult.getErrorMessage());
      }
    }
  }

  /**
   * Gets a player's win/loss ratio from their profile
   * @param player The player to get the ratio for
   * @return The player's win/loss ratio, or 0.5 if not found
   */
  protected double getPlayerWinLossRatio(User player) {
    try {
      // Get the player's public profile
      PublicProfile profile = PublicProfile.retrieve(player.getUsername());
      
      // Get their TicTacToe game stats
      Result<PublicGameStats> statsResult = profile.findGameStats("tictactoe");
      if (statsResult.succeeded()) {
        PublicGameStats stats = statsResult.getValue().get();
        
        // Calculate win/loss ratio
        int wins = stats.getWins();
        int losses = stats.getLosses();
        
        // Avoid division by zero
        if (losses == 0) {
          return wins > 0 ? 1.0 : 0.5;
        }
        
        return (double)wins / losses;
      }
    } catch (Exception e) {
      Log.error("Failed to retrieve player stats for " + player.getUsername() + ": " + e.getMessage());
    }
    
    // Return default ratio if anything goes wrong
    return 0.5;
  }

  /**
   * Finds the best match for a player based on win/loss ratios
   * @param players List of available players
   * @param currentPlayer The player to find a match for
   * @return The best matching player or null if no good match found
   */
  protected User findBestMatch(List<User> players, User currentPlayer)
  {
    double currentRatio = getPlayerWinLossRatio(currentPlayer);
    User bestMatch = null;
    double smallestDiff = MAX_RATIO_DIFFERENCE;

    for (User potentialMatch : players)
    {
      if (potentialMatch == currentPlayer) continue;

      double matchRatio = getPlayerWinLossRatio(potentialMatch);
      double ratioDiff = Math.abs(currentRatio - matchRatio);

      if (ratioDiff < smallestDiff)
      {
        smallestDiff = ratioDiff;
        bestMatch = potentialMatch;
      }
    }

    return bestMatch;
  }
}
