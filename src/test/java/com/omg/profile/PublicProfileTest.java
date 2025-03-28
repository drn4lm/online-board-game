package com.omg.profile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.HashSet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.omg.games.GameDoesNotExistException;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PublicProfileTest
{
  @Test
  public void testGameStatsMapConstraints()
  {
    var emptyGameStats = new PublicGameStats(0, 0, 0, 0, 0, 0, 0);
    var gameStatsMapWithFakeGame = new HashMap<String, PublicGameStats>();
    gameStatsMapWithFakeGame.put("backgammon", emptyGameStats);

    var gameStatsMapWithMissingGame = new HashMap<String, PublicGameStats>();
    gameStatsMapWithMissingGame.put("chess", emptyGameStats);
    gameStatsMapWithMissingGame.put("tictactoe", emptyGameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    assertThrows(GameDoesNotExistException.class, () -> {
      new PublicProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMapWithFakeGame,
          friendUsernames, "none", joinTime);
    }, "backgammon should not be a valid game");

    assertThrows(GameStatsNotRecordedException.class, () -> {
      new PublicProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMapWithMissingGame,
          friendUsernames, "none", joinTime);
    }, "Should be missing connectfour game");
  }

  @Test
  public void testValidProfileCreation() throws GameDoesNotExistException, GameStatsNotRecordedException {
    var emptyGameStats = new PublicGameStats(100, 60, 30, 10, 0.6, 25.5, 15);

    // Ensure all required games have valid stats
    var gameStatsMap = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", emptyGameStats);
    gameStatsMap.put("tictactoe", emptyGameStats);
    gameStatsMap.put("connectfour", emptyGameStats);  // Add connectfour to the map

    var friendUsernames = new HashSet<String>();
    var joinTime = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    // Test: Creating a valid profile with game stats for all games
    PublicProfile profile = new PublicProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "none", joinTime);
    assertNotNull(profile, "Profile should be created successfully");
  }


}
