package com.omg.usermanagement;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.profile.GameStats;
import com.omg.profile.ProfileIcon;
import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.types.Result;

import javafx.util.Pair;

/**
 * ProfileService handles user profile-related operations such as retrieving,
 * updating, and deleting user information. It acts as an interface between the
 * application logic and the user database.
 */
@HandlerComponent()
public class ProfileService
{
  public static Result<User> findByUsername(String sUsername)
  {
    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isPresent())
    {
      Map<String, Object> response = gameClient.get().sendMessage(Map.of("username", sUsername), Optional.of("[PROFILE_FIND_USER]"), TransmitMode.RELIABLE).join();

      if (response.get("status").equals("succeeded"))
      {
        return parseUserMap(response, false);
      }
    }

    return Result.failure("Failed to retrieve user by username: " + sUsername);
  }

  @MessageHandler("[PROFILE_FIND_USER]")
  private static Result<Void> serverFindByUsername(Map<String, Object> content, Map<String, Object> result)
  {
    String       sUsername  = (String) content.get("username");
    Result<User> userResult = UserDatabase.getInstance().findByUsername(sUsername);
    if (userResult.failed())
    {
      result.put("status", "failed");
      return Result.success();
    }

    result.put("status", "succeeded");
    result.putAll(packUserMap(userResult.getValue().get()).getValue().get());

    return Result.success();
  }

  public static Result<List<User>> searchByUsername(String sSearchString)
  {
    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isPresent())
    {
      Map<String, Object> response = gameClient.get().sendMessage(Map.of("searchString", sSearchString), Optional.of("[PROFILE_SEARCH_USER]"), TransmitMode.RELIABLE).join();

      if (response.get("status").equals("succeeded"))
      {
        List<User> users = new ArrayList<>();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> userList = (List<Map<String, Object>>) response.get("users");

        for (var userMap : userList)
        {
          users.add(parseUserMap(userMap, false).getValue().get());
        }

        return Result.success(users);
      }
    }

    return Result.failure("Failed to search for users by username: " + sSearchString);
  }

  @MessageHandler("[PROFILE_SEARCH_USER]")
  private static Result<Void> serverSearchByUsername(Map<String, Object> content, Map<String, Object> result)
  {
    String             sSearchString  = (String) content.get("searchString");
    Result<List<User>> userListResult = UserDatabase.getInstance().searchByUsername(sSearchString);

    if (userListResult.failed())
    {
      result.put("status", "failed");
      return Result.success();
    }

    result.put("status", "succeeded");

    // Pack all found users into a list of maps.
    List<Map<String, Object>> userList = new ArrayList<>();
    for (User user : userListResult.getValue().get())
    {
      userList.add(packUserMap(user).getValue().get());
    }
    result.put("users", userList);

    return Result.success();
  }

  /**
   * Packs a User into a Map.
   */
  public static Result<Map<String, Object>> packUserMap(User user)
  {
    Map<String, Object> map = new HashMap<>();

    map.put("username", user.getUsername());
    map.put("password", user.getPasswordHash());
    map.put("salt", user.getPasswordSalt());
    map.put("email", user.getEmail());
    // Convert Optional<String> to a String (or null if not present)
    map.put("name", user.getName().orElse(null));
    // Convert Instant to long (milliseconds since epoch)
    map.put("jointime", user.getJoinTime().toEpochMilli());
    map.put("profileicon", user.getProfileIcon());

    List<String> securityQuestions = new ArrayList<>();
    List<String> securityAnswers   = new ArrayList<>();

    for (var qa : user.getSecurityQA())
    {
      securityQuestions.add(qa.getKey());
      securityAnswers.add(qa.getValue());
    }

    map.put("securityquestions", securityQuestions);
    map.put("securityanswers", securityAnswers);

    List<String> friendUsernames = new ArrayList<>();

    for (var friend : user.getFriendUsernames())
    {
      friendUsernames.add(friend);
    }

    map.put("friendusernames", friendUsernames);

    // Pack the gamestats into a map.
    map.put("gamestats", packGameStats(user.getGameStats()).getValue().get());

    return Result.success(map);
  }

  /**
   * Packs a GameStats object into a Map.
   */
  public static Result<Map<String, Object>> packGameStats(GameStats stats)
  {
    Map<String, Object> gm = new HashMap<>();

    // TicTacToe stats
    gm.put("tttGamesPlayed", stats.getTicTacToeGamesPlayed());
    gm.put("tttWins", stats.getTicTacToeWins());
    gm.put("tttLosses", stats.getTicTacToeLosses());
    gm.put("tttDraws", stats.getTicTacToeDraws());
    gm.put("tttBestWinStreak", stats.getTicTacToeBestWinStreak());

    // Chess stats
    gm.put("chessGamesPlayed", stats.getChessGamesPlayed());
    gm.put("chessWins", stats.getChessWins());
    gm.put("chessLosses", stats.getChessLosses());
    gm.put("chessDraws", stats.getChessDraws());
    gm.put("chessBestWinStreak", stats.getChessBestWinStreak());

    // Connect4 stats
    gm.put("c4GamesPlayed", stats.getConnect4GamesPlayed());
    gm.put("c4Wins", stats.getConnect4Wins());
    gm.put("c4Losses", stats.getConnect4Losses());
    gm.put("c4Draws", stats.getConnect4Draws());
    gm.put("c4BestWinStreak", stats.getConnect4BestWinStreak());

    return Result.success(gm);
  }

  /**
   * Parses a User from a Map.
   *
   * @param map                the map to parse.
   * @param bCheckIfUserExists whether to check if the user exists in the
   *                           database.
   * @return a Result containing the parsed User.
   */
  @SuppressWarnings("unchecked")
  public static Result<User> parseUserMap(Map<String, Object> map, boolean bCheckIfUserExists)
  {
    if (!map.containsKey("username"))
    {
      return Result.failure("No username field provided.");
    }
    if (!UserDatabase.getInstance().userExists((String) map.get("username")) && bCheckIfUserExists)
    {
      return Result.failure("User does not exist.");
    }
    if (!map.containsKey("password"))
    {
      return Result.failure("No password field provided.");
    }
    if (!map.containsKey("salt"))
    {
      return Result.failure("No password salt field provided.");
    }
    if (!map.containsKey("email"))
    {
      return Result.failure("No email field provided.");
    }
    if (!map.containsKey("securityquestions"))
    {
      return Result.failure("No security questions field provided.");
    }
    if (!map.containsKey("securityanswers"))
    {
      return Result.failure("No security answers field provided.");
    }
    if (!map.containsKey("jointime"))
    {
      return Result.failure("No join time field provided.");
    }
    if (!map.containsKey("profileicon"))
    {
      return Result.failure("No profile icon field provided.");
    }
    if (!map.containsKey("gamestats"))
    {
      return Result.failure("No gamestats field provided.");
    }
    if (!map.containsKey("friendusernames"))
    {
      return Result.failure("No friend usernames field provided");
    }

    String       sUsername         = (String) map.get("username");
    String       sPassword         = (String) map.get("password");
    String       sSalt             = (String) map.get("salt");
    String       sEmail            = (String) map.get("email");
    List<String> securityQuestions = (List<String>) map.get("securityquestions");
    List<String> securityAnswers   = (List<String>) map.get("securityanswers");
    // Convert name from String to Optional<String>
    String           sName = (String) map.get("name");
    Optional<String> name  = Optional.ofNullable(sName);
    // Convert long (epoch millis) to Instant
    long         joinTimeLong    = ((Number) map.get("jointime")).longValue();
    Instant      joinTime        = Instant.ofEpochMilli(joinTimeLong);
    String       sProfileIcon    = (String) map.get("profileicon");
    List<String> friendUsernames = (List<String>) map.get("friendusernames");

    if (securityQuestions.size() != securityAnswers.size())
    {
      return Result.failure(String.format("There is a mismatch between the number of security questions (%d) and answers (%d) provided.", securityQuestions.size(), securityAnswers.size()));
    }

    User user = new User(sUsername, sPassword, sSalt, sEmail, name, Region.NORTH_AMERICA, joinTime, sProfileIcon);
    for (int i = 0; i < securityQuestions.size(); ++i)
    {
      user.addSecurityQA(securityQuestions.get(i), securityAnswers.get(i));
    }

    for (var friend : friendUsernames)
    {
      user.befriend(friend);
    }

    // Parse gamestats.
    Map<String, Object> gmMap           = (Map<String, Object>) map.get("gamestats");
    Result<GameStats>   gameStatsResult = parseGameStats(gmMap);
    if (gameStatsResult.failed())
    {
      return Result.failure("Failed to parse gamestats: " + gameStatsResult.getErrorMessage());
    }
    GameStats parsedStats = gameStatsResult.getValue().get();
    // Update the user's gamestats (since User creates its own GameStats, we update
    // its fields)
    user.getGameStats().setTicTacToeStats(parsedStats.getTicTacToeGamesPlayed(), parsedStats.getTicTacToeWins(), parsedStats.getTicTacToeLosses(), parsedStats.getTicTacToeDraws(), parsedStats.getTicTacToeBestWinStreak());
    user.getGameStats().setChessStats(parsedStats.getChessGamesPlayed(), parsedStats.getChessWins(), parsedStats.getChessLosses(), parsedStats.getChessDraws(), parsedStats.getChessBestWinStreak());
    user.getGameStats().setConnect4Stats(parsedStats.getConnect4GamesPlayed(), parsedStats.getConnect4Wins(), parsedStats.getConnect4Losses(), parsedStats.getConnect4Draws(), parsedStats.getConnect4BestWinStreak());

    return Result.success(user);
  }

  /**
   * Parses a GameStats object from a Map.
   */
  public static Result<GameStats> parseGameStats(Map<String, Object> gm)
  {
    GameStats stats = new GameStats();
    // Parse TicTacToe stats
    int tttGamesPlayed   = ((Number) gm.get("tttGamesPlayed")).intValue();
    int tttWins          = ((Number) gm.get("tttWins")).intValue();
    int tttLosses        = ((Number) gm.get("tttLosses")).intValue();
    int tttDraws         = ((Number) gm.get("tttDraws")).intValue();
    int tttBestWinStreak = ((Number) gm.get("tttBestWinStreak")).intValue();
    stats.setTicTacToeStats(tttGamesPlayed, tttWins, tttLosses, tttDraws, tttBestWinStreak);

    // Parse Chess stats
    int chessGamesPlayed   = ((Number) gm.get("chessGamesPlayed")).intValue();
    int chessWins          = ((Number) gm.get("chessWins")).intValue();
    int chessLosses        = ((Number) gm.get("chessLosses")).intValue();
    int chessDraws         = ((Number) gm.get("chessDraws")).intValue();
    int chessBestWinStreak = ((Number) gm.get("chessBestWinStreak")).intValue();
    stats.setChessStats(chessGamesPlayed, chessWins, chessLosses, chessDraws, chessBestWinStreak);

    // Parse Connect4 stats
    int c4GamesPlayed   = ((Number) gm.get("c4GamesPlayed")).intValue();
    int c4Wins          = ((Number) gm.get("c4Wins")).intValue();
    int c4Losses        = ((Number) gm.get("c4Losses")).intValue();
    int c4Draws         = ((Number) gm.get("c4Draws")).intValue();
    int c4BestWinStreak = ((Number) gm.get("c4BestWinStreak")).intValue();
    stats.setConnect4Stats(c4GamesPlayed, c4Wins, c4Losses, c4Draws, c4BestWinStreak);

    return Result.success(stats);
  }

  public static Result<Void> updateUsername(String sOldUsername, String sNewUsername)
  {
    // Dbg
    System.out.println("ProfileService: Starting username update from '" + sOldUsername + "' to '" + sNewUsername + "'");

    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isEmpty())
    {
      return Result.failure("No game client available. Please check your connection.");
    }

    try
    {
      // Dbg
      System.out.println("ProfileService: Sending update username request to server");

      Map<String, Object> requestData = new HashMap<>();
      requestData.put("oldUsername", sOldUsername);
      requestData.put("newUsername", sNewUsername);

      Map<String, Object> response = gameClient.get().sendMessage(requestData, Optional.of("[PROFILE_UPDATE_USERNAME]"), TransmitMode.RELIABLE).join();

      System.out.println("ProfileService: Received response: " + response);

      if (response == null)
      {
        return Result.failure("Server returned null response");
      }

      if (!response.containsKey("status"))
      {
        return Result.failure("Invalid server response: missing status field");
      }

      String status = (String) response.get("status");
      if ("succeeded".equals(status))
      {
        return Result.success();
      }

      if (response.containsKey("errorMessage"))
      {
        return Result.failure((String) response.get("errorMessage"));
      }

      return Result.failure("Server returned status '" + status);
    } catch (Exception e)
    {
      e.printStackTrace();
      return Result.failure("Connection error: " + e.getMessage());
    }
  }

  @MessageHandler("[PROFILE_UPDATE_USERNAME]")
  public static Result<Void> serverUpdateUsername(Map<String, Object> content, Map<String, Object> result)
  {
    // Dbg
    System.out.println("ProfileService (Server): Processing username update request: " + content);

    try
    {
      if (!content.containsKey("oldUsername") || !content.containsKey("newUsername"))
      {
        result.put("status", "failed");
        result.put("errorMessage", "Missing required fields in request");
        return Result.success();
      }

      String sOldUsername = (String) content.get("oldUsername");
      String sNewUsername = (String) content.get("newUsername");

      Result<Void> updateResult = UserDatabase.getInstance().updateUsername(sOldUsername, sNewUsername);

      if (updateResult.failed())
      {
        result.put("status", "failed");
        result.put("errorMessage", updateResult.getErrorMessage());
        return Result.success();
      }
      result.put("status", "succeeded");
      return Result.success();
    } catch (Exception e)
    {
      e.printStackTrace();
      result.put("status", "failed");
      result.put("errorMessage", "Server error: " + e.getMessage());
      return Result.success();
    }
  }

  public static Result<Void> updateEmailAddress(String sUsername, String sNewEmailAddress)
  {
    System.out.println("ProfileService: Starting email update for '" + sUsername + ". New email address: '" + sNewEmailAddress);

    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isEmpty())
    {
      return Result.failure("No game client available. Please check your connection.");
    }

    try
    {
      Map<String, Object> requestData = new HashMap<>();
      requestData.put("username", sUsername);
      requestData.put("newEmailAddress", sNewEmailAddress);

      Map<String, Object> response = gameClient.get().sendMessage(requestData, Optional.of("[PROFILE_UPDATE_EMAIL_ADDRESS]"), TransmitMode.RELIABLE).join();

      System.out.println("ProfileService: Received response: " + response);

      if (response == null)
      {
        return Result.failure("Server returned null response");
      }

      if (!response.containsKey("status"))
      {
        return Result.failure("Invalid server response: missing status field");
      }

      String status = (String) response.get("status");
      if ("succeeded".equals(status))
      {
        return Result.success();
      }

      if (response.containsKey("errorMessage"))
      {
        return Result.failure((String) response.get("errorMessage"));
      }

      return Result.failure("Server returned status '" + status);
    } catch (Exception e)
    {
      e.printStackTrace();
      return Result.failure("Connection error: " + e.getMessage());
    }
  }

  @MessageHandler("[PROFILE_UPDATE_EMAIL_ADDRESS]")
  public static Result<Void> serverUpdateEmailAddress(Map<String, Object> content, Map<String, Object> result)
  {
    System.out.println("ProfileService: Processing email update request: " + content);

    try
    {
      if (!content.containsKey("username") || !content.containsKey("newEmailAddress"))
      {
        result.put("status", "failed");
        result.put("errorMessage", "Missing required fields in request");
        return Result.success();
      }

      String sUsername        = (String) content.get("username");
      String sNewEmailAddress = (String) content.get("newEmailAddress");

      System.out.println("Updating email for user '" + sUsername + "' to: " + sNewEmailAddress);

      Result<Void> updateResult = UserDatabase.getInstance().updateEmailAddress(sUsername, sNewEmailAddress);

      if (updateResult.failed())
      {
        System.err.println("Failed to update email in database: " + updateResult.getErrorMessage());

        result.put("status", "failed");
        result.put("errorMessage", updateResult.getErrorMessage());
        return Result.success();
      }
      result.put("status", "succeeded");
      return Result.success();
    } catch (Exception e)
    {
      e.printStackTrace();
      result.put("status", "failed");
      result.put("errorMessage", "Server error: " + e.getMessage());
      return Result.success();
    }
  }

  public static Result<Void> updateProfileIcon(String sUsername, String sNewProfileIcon)
  {
    System.out.println("ProfileService: Starting profile icon update for '" + sUsername + ". New profile icon: '" + sNewProfileIcon);

    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isEmpty())
    {
      return Result.failure("No game client available. Please check your connection.");
    }

    try
    {
      Map<String, Object> requestData = new HashMap<>();
      requestData.put("username", sUsername);
      requestData.put("newProfileIcon", sNewProfileIcon);

      Map<String, Object> response = gameClient.get().sendMessage(requestData, Optional.of("[PROFILE_UPDATE_ICON]"), TransmitMode.RELIABLE).join();

      System.out.println("ProfileService: Received response: " + response);

      if (response == null)
      {
        return Result.failure("Server returned null response");
      }

      if (!response.containsKey("status"))
      {
        return Result.failure("Invalid server response: missing status field");
      }

      String status = (String) response.get("status");
      if ("succeeded".equals(status))
      {
        return Result.success();
      }

      if (response.containsKey("errorMessage"))
      {
        return Result.failure((String) response.get("errorMessage"));
      }

      return Result.failure("Server returned status '" + status);
    } catch (Exception e)
    {
      e.printStackTrace();
      return Result.failure("Connection error: " + e.getMessage());
    }
  }

  @MessageHandler("[PROFILE_UPDATE_ICON]")
  public static Result<Void> serverUpdateProfileIcon(Map<String, Object> content, Map<String, Object> result)
  {
    System.out.println("ProfileService: Processing email update request: " + content);

    try
    {
      if (!content.containsKey("username") || !content.containsKey("newProfileIcon"))
      {
        result.put("status", "failed");
        result.put("errorMessage", "Missing required fields in request");
        return Result.success();
      }

      String sUsername       = (String) content.get("username");
      String sNewProfileIcon = (String) content.get("newProfileIcon");

      System.out.println("Updating profile icon for user '" + sUsername + "' to: " + sNewProfileIcon);

      Result<Void> updateResult = UserDatabase.getInstance().updateProfileIcon(sUsername, sNewProfileIcon);

      if (updateResult.failed())
      {
        System.err.println("Failed to update profile icon in database: " + updateResult.getErrorMessage());

        result.put("status", "failed");
        result.put("errorMessage", updateResult.getErrorMessage());
        return Result.success();
      }
      result.put("status", "succeeded");
      return Result.success();
    } catch (Exception e)
    {
      e.printStackTrace();
      result.put("status", "failed");
      result.put("errorMessage", "Server error: " + e.getMessage());
      return Result.success();
    }
  }

  public static Result<Void> updateSecurityQuestions(String sUsername, List<Pair<String, String>> securityQA)
  {
    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isEmpty())
    {
      return Result.failure("No game client available. Please check your connection.");
    }

    try
    {
      Map<String, Object> requestData = new HashMap<>();
      requestData.put("username", sUsername);

      List<String> securityQuestions = new ArrayList<>();
      List<String> securityAnswers   = new ArrayList<>();

      for (var qa : securityQA)
      {
        securityQuestions.add(qa.getKey());
        securityAnswers.add(qa.getValue());
      }

      requestData.put("securityquestions", securityQuestions);
      requestData.put("securityanswers", securityAnswers);

      Map<String, Object> response = gameClient.get().sendMessage(requestData, Optional.of("[PROFILE_UPDATE_SECURITYQA]"), TransmitMode.RELIABLE).join();

      if (response == null)
      {
        return Result.failure("Server returned null response");
      }

      if (!response.containsKey("status"))
      {
        return Result.failure("Invalid server response: missing status field");
      }

      String status = (String) response.get("status");
      if ("succeeded".equals(status))
      {
        return Result.success();
      }

      if (response.containsKey("errorMessage"))
      {
        return Result.failure((String) response.get("errorMessage"));
      }

      return Result.failure("Server returned status '" + status);
    } catch (Exception e)
    {
      e.printStackTrace();
      return Result.failure("Connection error: " + e.getMessage());
    }
  }

  @SuppressWarnings("unchecked")
  @MessageHandler("[PROFILE_UPDATE_SECURITYQA]")
  public static Result<Void> serverUpdateSecurityQA(Map<String, Object> content, Map<String, Object> result)
  {
    // Dbg
    System.out.println("ProfileService (Server): Processing username update request: " + content);

    try
    {
      if (!content.containsKey("username"))
      {
        result.put("status", "failed");
        result.put("errorMessage", "No username field provided.");
        return Result.success();
      }
      if (!content.containsKey("securityquestions"))
      {
        result.put("status", "failed");
        result.put("errorMessage", "No security questions field provided.");
        return Result.success();
      }
      if (!content.containsKey("securityanswers"))
      {
        result.put("status", "failed");
        result.put("errorMessage", "No security answers field provided.");
        return Result.success();
      }

      String sUsername = (String) content.get("username");

      List<String> securityQuestions = (List<String>) content.get("securityquestions");
      List<String> securityAnswers   = (List<String>) content.get("securityanswers");

      if (securityQuestions.size() != securityAnswers.size())
      {
        result.put("status", "failed");
        result.put("errorMessage", String.format("There is a mismatch between the number of security questions (%d) and answers (%d) provided.", securityQuestions.size(), securityAnswers.size()));
        return Result.success();
      }

      User user = UserDatabase.getInstance().findByUsername(sUsername).getValue().get();
      user.setSecurityQA(new ArrayList<>());
      for (int i = 0; i < securityQuestions.size(); ++i)
      {
        user.addSecurityQA(securityQuestions.get(i), securityAnswers.get(i));
      }

      result.put("status", "succeeded");
      return Result.success();
    } catch (Exception e)
    {
      e.printStackTrace();
      result.put("status", "failed");
      result.put("errorMessage", "Server error: " + e.getMessage());
      return Result.success();
    }
  }
}
