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

public class ChessMatchmakingAlgorithm implements IRoomAssignmentAlgorithm
{
  // Chess requires exactly 2 players per room.
  private final int m_uiPlayersNeeded = 2;
  // Maximum ELO difference allowed for matching
  private final int MAX_ELO_DIFFERENCE = 200;
  // K-factor for ELO calculations (higher for more volatile ratings)
  private final int K_FACTOR = 32;
  // Default ELO rating for new players
  private final int DEFAULT_ELO = 1000;

  /**
   * Calculates the expected score for a player based on ELO ratings
   * @param playerRating The player's ELO rating
   * @param opponentRating The opponent's ELO rating
   * @return The expected score (between 0 and 1)
   */
  private double calculateExpectedScore(int playerRating, int opponentRating) {
    return 1.0 / (1.0 + Math.pow(10, (opponentRating - playerRating) / 400.0));
  }

  /**
   * Finds the best match for a player based on ELO ratings
   * @param players List of available players
   * @param currentPlayer The player to find a match for
   * @return The best matching player or null if no good match found
   */
  private User findBestMatch(List<User> players, User currentPlayer) {
    int currentRating = getPlayerRating(currentPlayer);
    User bestMatch = null;
    int smallestDiff = MAX_ELO_DIFFERENCE;

    for (User potentialMatch : players) {
      if (potentialMatch == currentPlayer) continue;
      
      int matchRating = getPlayerRating(potentialMatch);
      int ratingDiff = Math.abs(currentRating - matchRating);
      
      if (ratingDiff < smallestDiff) {
        smallestDiff = ratingDiff;
        bestMatch = potentialMatch;
      }
    }

    return bestMatch;
  }

  /**
   * Gets a player's ELO rating from their profile
   * @param player The player to get the rating for
   * @return The player's ELO rating, or DEFAULT_ELO if not found
   */
  private int getPlayerRating(User player) {
    try {
      // Get the player's public profile
      PublicProfile profile = PublicProfile.retrieve(player.getUsername());
      
      // Get their chess game stats
      Result<PublicGameStats> statsResult = profile.findGameStats("chess");
      if (statsResult.succeeded()) {
        PublicGameStats stats = statsResult.getValue().get();
        
        // Calculate ELO based on win rate and games played
        // This is a simplified calculation - you might want to use a more sophisticated formula
        double winRate = stats.getWinRate();
        int gamesPlayed = stats.getGamesPlayed();
        
        // Adjust the rating based on win rate and experience
        int ratingAdjustment = (int)((winRate - 0.5) * 400); // Adjust by up to ±200 based on win rate
        int experienceBonus = Math.min(gamesPlayed / 10, 100); // Bonus for experience, up to +100
        
        return DEFAULT_ELO + ratingAdjustment + experienceBonus;
      }
    } catch (Exception e) {
      Log.error("Failed to retrieve player rating for " + player.getUsername() + ": " + e.getMessage());
    }
    
    // Return default rating if anything goes wrong
    return DEFAULT_ELO;
  }

  @Override
  public void processQueue(ConcurrentLinkedQueue<User> matchmakingQueue, MatchmakingManager matchmakingManager, int iDefaultCapacity)
  {
    // First try to match players based on ELO ratings
    List<User> availablePlayers = new ArrayList<>();
    while (!matchmakingQueue.isEmpty()) {
      User user = matchmakingQueue.poll();
      if (user != null) {
        availablePlayers.add(user);
      }
    }

    // Try to find the best matches based on ELO
    while (availablePlayers.size() >= m_uiPlayersNeeded) {
      User player1 = availablePlayers.removeFirst();
      User player2 = findBestMatch(availablePlayers, player1);
      
      if (player2 != null) {
        availablePlayers.remove(player2);
        List<User> matchedPlayers = new ArrayList<>();
        matchedPlayers.add(player1);
        matchedPlayers.add(player2);

        // Create a room with a name that identifies it as a Chess room.
        Result<Room> roomResult = matchmakingManager.createRoom("ChessRoom-" + System.currentTimeMillis(), m_uiPlayersNeeded);
        if (roomResult.succeeded())
        {
          Room room = roomResult.getValue().get();
          for (User user : matchedPlayers)
          {
            Types.ignoreUnused(room.addUser(user));
          }
          Log.info("Created Chess room: " + room.getRoomId() + " with players of similar ELO ratings");
        } else
        {
          Log.error("Failed to create Chess room: " + roomResult.getErrorMessage());
        }
      }
    }

    // Return any unmatched players to the queue
    for (User user : availablePlayers) {
      matchmakingQueue.offer(user);
    }

    // Fallback to original matching logic if ELO matching didn't create enough rooms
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

      // Create a room with a name that identifies it as a Chess room.
      Result<Room> roomResult = matchmakingManager.createRoom("ChessRoom-" + System.currentTimeMillis(), m_uiPlayersNeeded);
      if (roomResult.succeeded())
      {
        Room room = roomResult.getValue().get();
        for (User user : listUsers)
        {
          Types.ignoreUnused(room.addUser(user));
        }
        Log.info("Created Chess room: " + room.getRoomId());
      } else
      {
        Log.error("Failed to create Chess room: " + roomResult.getErrorMessage());
      }
    }
  }
}
