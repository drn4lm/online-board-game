package com.omg.profile;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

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
    var emptyGameStats           = new PublicGameStats(0, 0, 0, 0, 0, 0, 0);
    var gameStatsMapWithFakeGame = new HashMap<String, PublicGameStats>();
    gameStatsMapWithFakeGame.put("backgammon", emptyGameStats);
    gameStatsMapWithFakeGame.put("chess", emptyGameStats);
    gameStatsMapWithFakeGame.put("tictactoe", emptyGameStats);
    gameStatsMapWithFakeGame.put("connectfour", emptyGameStats);

    var gameStatsMapWithMissingGame = new HashMap<String, PublicGameStats>();
    gameStatsMapWithMissingGame.put("chess", emptyGameStats);
    gameStatsMapWithMissingGame.put("tictactoe", emptyGameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    assertThrows(GameDoesNotExistException.class, () ->
    {
      new PublicProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMapWithFakeGame, friendUsernames, "none", joinTime);
    }, "backgammon should not be a valid game");

    assertThrows(GameStatsNotRecordedException.class, () ->
    {
      new PublicProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMapWithMissingGame, friendUsernames, "none", joinTime);
    }, "Should be missing connectfour game");
  }

  @Test
  public void testValidProfileCreation() throws GameDoesNotExistException, GameStatsNotRecordedException
  {
    var emptyGameStats = new PublicGameStats(100, 60, 30, 10, 0.6, 25.5, 15);
    // creates a new PublicGameStats object

    // Simulate player stats and ensure all required games have valid stats
    var gameStatsMap = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", emptyGameStats);
    gameStatsMap.put("tictactoe", emptyGameStats);
    gameStatsMap.put("connectfour", emptyGameStats); // Add connectfour to the map

    var friendUsernames = new HashSet<String>();                                                      // empty hashset: profile doesnt have any friends
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    // Test: Creating a valid profile with game stats for all games
    // checks if the profile was created successfully and profile object is not null
    PublicProfile profile = new PublicProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "none", joinTime);
    assertNotNull(profile, "Profile should be created successfully");
  }

  // profile should throw error because the profile doesnt have stats for chess
  @Test
  public void testMissingGameStats()
  {
    // create a PublicGameStats object with fake data
    var emptyGameStats = new PublicGameStats(100, 60, 30, 10, 0.6, 25.5, 15);

    var gameStatsMap = new HashMap<String, PublicGameStats>(); // stores game stats
    // dont store stats for chess
    gameStatsMap.put("connectfour", emptyGameStats);
    gameStatsMap.put("tictactoe", emptyGameStats);

    var friendUsernames = new HashSet<String>();                                                      // no friends
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    try
    {
      // Test: Creating a profile with missing game stats for "chess"
      PublicProfile profile = new PublicProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "none", joinTime);
      fail("GameStatsNotRecordedException should be thrown"); // if no exception is thrown, the test fails
    } catch (GameStatsNotRecordedException | GameDoesNotExistException e)
    {
      // Expected exception
      assertInstanceOf(GameStatsNotRecordedException.class, e);
    }
  }

  // This test is for the findGameStats in the PublicProfile.java file
  // It ensures that when a valid gameStats is made for a profile that it can
  // accurately find the right game statistics
  @Test
  public void testFindGameStatsForValidChessGame() throws GameDoesNotExistException, GameStatsNotRecordedException
  {
    var gameStats      = new PublicGameStats(20, 10, 5, 5, 0.5, 15.2, 3); // Creating random gameStats
    var emptyGameStats = new PublicGameStats(0, 0, 0, 0, 0, 0, 0);        // Creating empty game stats for tic tac toe and connect 4
    var gameStatsMap   = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", gameStats);
    gameStatsMap.put("tictactoe", emptyGameStats); // Putting the emptyGameStats for the tictactoe and connectfour because
                                                   // gameManager needs all 3 games
    gameStatsMap.put("connectfour", emptyGameStats);

    var           friendUsernames = new HashSet<String>();
    var           joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();
    PublicProfile profile         = new PublicProfile(Optional.of("Test Player"), "randomPlayer", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "profile icon", joinTime);

    PublicGameStats stats = profile.findGameStats("chess");
    assertNotNull(stats, "Game stats should not be null for a valid game");
    assertTrue(stats.getGamesPlayed() == 20, "Games played should match input");
    assertTrue(stats.getWins() == 10, "Wins should match input");
    assertTrue(stats.getLosses() == 5, "Losses should match input");
    assertTrue(stats.getDraws() == 5, "Draws should match input");
    assertTrue(stats.getWinRate() == 0.5, "Win rate should match input");
    assertTrue(stats.getAverageMovesPerGame() == 15.2, "Average moves per game should match input");
    assertTrue(stats.getBestWinStreak() == 3, "Best win streak should match input");

  }

  // This test ensures that no other game can be recorded except for tic tac toe,
  // chess and connect 4
  @Test
  public void testFindGameStatsThrowsGameDoesNotExistException()
  {
    var gameStats      = new PublicGameStats(23, 30, 4, 3, 0.5, 13.2, 5); // Creating random gameStats
    var emptyGameStats = new PublicGameStats(0, 0, 0, 0, 0, 0, 0);        // Creating empty game stats for tic tac toe and connect 4
    var gameStatsMap   = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", gameStats);
    gameStatsMap.put("tictactoe", emptyGameStats); // Putting the emptyGameStats for the tictactoe and connectfour because
                                                   // gameManager needs all 3 games
    gameStatsMap.put("connectfour", emptyGameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 9, 30).atZone(ZoneId.of("GMT-6")).toInstant();

    try
    {
      PublicProfile profile = new PublicProfile(Optional.of("Test Player"), "RandomPlayer", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "player icon", joinTime);
      profile.findGameStats("checkers"); // Trying to find a gameStats of checkers
    } catch (GameStatsNotRecordedException | GameDoesNotExistException e)
    {
      assertInstanceOf(GameDoesNotExistException.class, e);
    }
  }

  // This test ensures that the GameStatsNotRecordedException is being thrown when
  // necessary
  @Test
  public void testFindGameStatsThrowsGameStatsNotRecordedException()
  {
    var gameStats    = new PublicGameStats(50, 6, 8, 36, 0.5, 20, 6);
    var gameStatsMap = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", gameStats);
    gameStatsMap.put("connectfour", gameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 8, 40).atZone(ZoneId.of("GMT-6")).toInstant();

    try
    {
      PublicProfile profile = new PublicProfile(Optional.of("Test Player"), "RandomPlayer", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "player icon", joinTime);
      profile.findGameStats("tictactoe");
    } catch (GameStatsNotRecordedException | GameDoesNotExistException e)
    {
      assertInstanceOf(GameStatsNotRecordedException.class, e);
    }

  }

  @Test
  public void testNullGameStatsMap()
  {
    // define players friends and join time
    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    // null pointer exception should be thrown when a null value is passed for
    // gameStatsMap
    assertThrows(NullPointerException.class, () ->
    {
      new PublicProfile(Optional.of("player1"), "player1", RegionEnum.NORTH_AMERICA, null, friendUsernames, "none", joinTime);
    }, "Profile should throw an exception for null gameStatsMap");
  }

}
