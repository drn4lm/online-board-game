package com.omg.profile;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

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

    // Using newProfile so that failures are returned as Result failures.
    var result1 = PublicProfile.newProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMapWithFakeGame, friendUsernames, "none", joinTime);
    assertTrue(result1.failed(), "Profile creation should fail when an invalid game is provided");
    assertTrue(result1.getErrorMessage().contains("backgammon"), "backgammon should not be a valid game");

    var result2 = PublicProfile.newProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMapWithMissingGame, friendUsernames, "none", joinTime);
    assertTrue(result2.failed(), "Profile creation should fail when a required game stat is missing");
    assertTrue(result2.getErrorMessage().equals("Game stats for connectfour were not given!"), "Should be missing connectfour game");
  }

  @Test
  public void testValidProfileCreation()
  {
    var emptyGameStats = new PublicGameStats(100, 60, 30, 10, 0.6, 25.5, 15);

    // Simulate player stats and ensure all required games have valid stats
    var gameStatsMap = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", emptyGameStats);
    gameStatsMap.put("tictactoe", emptyGameStats);
    gameStatsMap.put("connectfour", emptyGameStats); // All required games provided

    var friendUsernames = new HashSet<String>();                                                      // empty hashset: profile doesnt have any friends
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    // Test: Creating a valid profile with game stats for all games
    // checks if the profile was created successfully and profile object is not null
    var result = PublicProfile.newProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "none", joinTime);
    assertTrue(result.succeeded(), "Profile should be created successfully");
    assertNotNull(result.getValue(), "Profile should not be null");
  }

  @Test
  public void testMissingGameStats()
  {
    var emptyGameStats = new PublicGameStats(100, 60, 30, 10, 0.6, 25.5, 15);
    var gameStatsMap   = new HashMap<String, PublicGameStats>();             // Missing chess stats
    gameStatsMap.put("connectfour", emptyGameStats);
    gameStatsMap.put("tictactoe", emptyGameStats);

    var friendUsernames = new HashSet<String>();                                                      // no friends
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    var result = PublicProfile.newProfile(Optional.empty(), "player1", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "none", joinTime);
    assertTrue(result.failed(), "Profile creation should fail when game stats for chess are missing");
    assertTrue(result.getErrorMessage().equals("Game stats for chess were not given!"));
  }

  // This test is for the findGameStats in the PublicProfile.java file
  // It ensures that when a valid gameStats is made for a profile that it can
  // accurately find the right game statistics
  @Test
  public void testFindGameStatsForValidChessGame()
  {
    var gameStats      = new PublicGameStats(20, 10, 5, 5, 0.5, 15.2, 3);
    var emptyGameStats = new PublicGameStats(0, 0, 0, 0, 0, 0, 0);
    var gameStatsMap   = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", gameStats);
    gameStatsMap.put("tictactoe", emptyGameStats);
    gameStatsMap.put("connectfour", emptyGameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    var profileResult = PublicProfile.newProfile(Optional.of("Test Player"), "randomPlayer", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "profile icon", joinTime);
    assertTrue(profileResult.succeeded(), "Profile creation should be successful");
    PublicProfile profile = profileResult.getValue().get();

    var statsResult = profile.findGameStats("chess");
    assertTrue(statsResult.succeeded(), "Finding game stats for a valid game should be successful");
    PublicGameStats stats = statsResult.getValue().get();
    assertNotNull(stats, "Game stats should not be null for a valid game");
    assertTrue(stats.getGamesPlayed() == 20, "Games played should match input");
    assertTrue(stats.getWins() == 10, "Wins should match input");
    assertTrue(stats.getLosses() == 5, "Losses should match input");
    assertTrue(stats.getDraws() == 5, "Draws should match input");
    assertTrue(stats.getWinRate() == 0.5, "Win rate should match input");
    assertTrue(stats.getAverageMovesPerGame() == 15.2, "Average moves per game should match input");
    assertTrue(stats.getBestWinStreak() == 3, "Best win streak should match input");
  }

  @Test
  public void testFindGameStatsGameDoesNotExistFailure()
  {
    var gameStats      = new PublicGameStats(23, 30, 4, 3, 0.5, 13.2, 5);
    var emptyGameStats = new PublicGameStats(0, 0, 0, 0, 0, 0, 0);
    var gameStatsMap   = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", gameStats);
    gameStatsMap.put("tictactoe", emptyGameStats);
    gameStatsMap.put("connectfour", emptyGameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 9, 30).atZone(ZoneId.of("GMT-6")).toInstant();

    var profileResult = PublicProfile.newProfile(Optional.of("Test Player"), "RandomPlayer", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "player icon", joinTime);
    assertTrue(profileResult.succeeded(), "Profile creation should be successful");
    PublicProfile profile = profileResult.getValue().get();

    var statsResult = profile.findGameStats("checkers");
    assertTrue(statsResult.failed(), "Finding stats for a game that does not exist should fail");
    assertTrue(statsResult.getErrorMessage().contains("Game checkers does not exist!"));
  }

  @Test
  public void testFindGameStatsGameStatsNotRecordedFailure()
  {
    var gameStats    = new PublicGameStats(50, 6, 8, 36, 0.5, 20, 6);
    var gameStatsMap = new HashMap<String, PublicGameStats>();
    // Missing "tictactoe" stats intentionally.
    gameStatsMap.put("chess", gameStats);
    gameStatsMap.put("connectfour", gameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 8, 40).atZone(ZoneId.of("GMT-6")).toInstant();

    var result = PublicProfile.newProfile(Optional.of("Test Player"), "RandomPlayer", RegionEnum.NORTH_AMERICA, gameStatsMap, friendUsernames, "player icon", joinTime);
    assertTrue(result.failed(), "Profile creation should fail when game stats for tictactoe are missing");
    assertTrue(result.getErrorMessage().contains("Game stats for tictactoe were not given!"));
  }

  @Test
  public void testNullGameStatsMap()
  {
    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 12, 0).atZone(ZoneId.of("GMT-6")).toInstant();

    // A null gameStatsMap should throw a NullPointerException due to the
    // unmodifiableMap call.
    assertThrows(NullPointerException.class, () ->
    {
      PublicProfile.newProfile(Optional.of("player1"), "player1", RegionEnum.NORTH_AMERICA, null, friendUsernames, "none", joinTime);
    }, "Profile should throw an exception for null gameStatsMap");
  }

  @Test
  public void testDefaultProfileIconIsInArray()
  {
    String[] defaultIcons = {
      "assets/images/profile_picture_wolf.png",
      "assets/images/temp profile picture.png",
      "assets/images/profile picture penguin.png"
    };

    String icon = ProfileIcon.assignDefaultIcon();
    assertTrue(
      icon.equals("assets/images/profile_picture_wolf.png") ||
      icon.equals("assets/images/temp profile picture.png") ||
      icon.equals("assets/images/profile picture penguin.png"),
      "Generated icon should be one of the default icons.");
  }

  @Test
  public void testProfileCreationWithDefaultIcon()
  {
    var gameStats = new PublicGameStats(10, 5, 2, 3, 0.5, 20, 7);
    var gameStatsMap = new HashMap<String, PublicGameStats>();
    gameStatsMap.put("chess", gameStats);
    gameStatsMap.put("tictactoe", gameStats);
    gameStatsMap.put("connectfour", gameStats);

    var friendUsernames = new HashSet<String>();
    var joinTime        = LocalDateTime.of(2025, 3, 27, 9, 30).atZone(ZoneId.of("GMT-6")).toInstant();

    String defaultIcon = ProfileIcon.assignDefaultIcon(); // Generate a default icon
    assertNotNull(defaultIcon, "Default icon should not be null.");

    var result = PublicProfile.newProfile(
      Optional.of("Test Player"),
      "player1",
      RegionEnum.NORTH_AMERICA,
      gameStatsMap,
      friendUsernames,
      defaultIcon,
      joinTime
                                         );
    assertTrue(result.succeeded(), "Profile should be created successfully with the default icon.");
    assertNotNull(result.getValue(), "Profile object should not be null.");

  }


}
