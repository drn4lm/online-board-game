package com.omg.usermanagement;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;

import com.omg.profile.User;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.types.Result;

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

  public static Result<User> searchByUsername(String sUsername)
  {
    Optional<GameClient> gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    if (gameClient.isPresent())
    {
      Map<String, Object> response = gameClient.get().sendMessage(Map.of("username", sUsername), Optional.of("[PROFILE_SEARCH_USERS]"), TransmitMode.RELIABLE).join();

      if ("succeeded".equals(response.get("status")))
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

  @MessageHandler("[PROFILE_SEARCH_USERS]")
  private static Result<Void> serverSearchByUsername(Map<String, Object> content, Map<String, Object> result)
  {
    String             sUsername  = (String) content.get("username");
    Result<List<User>> userResult = UserDatabase.getInstance().searchByUsername(sUsername);
    if (userResult.failed())
    {
      result.put("status", "failed");
      return Result.success();
    }

    List<User> users = userResult.getValue().get();
    result.put("status", "succeeded");

    List<Map<String, Object>> packedUsers = new ArrayList<>();
    for (User user : users) {
      Result<Map<String, Object>> packedUser = packUserMap(user);
      if(packedUser.succeeded() && packedUser.getValue().isPresent()){
        packedUsers.add(packedUser.getValue().get());
      }
    }
    result.put("users", packedUsers);
    return Result.success();
  }

  public static Result<Map<String, Object>> packUserMap(User user)
  {
    Map<String, Object> map = new HashMap<>();

    map.put("username", user.getUsername());
    map.put("password", user.getPasswordHash());
    map.put("salt", user.getPasswordSalt());
    map.put("email", user.getEmail());

    List<String> securityQuestions = new ArrayList<>();
    List<String> securityAnswers   = new ArrayList<>();

    for (var qa : user.getSecurityQA())
    {
      securityQuestions.add(qa.getKey());
      securityAnswers.add(qa.getValue());
    }

    map.put("securityquestions", securityQuestions);
    map.put("securityanswers", securityAnswers);

    return Result.success(map);
  }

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

    String       sUsername         = (String) map.get("username");
    String       sPassword         = (String) map.get("password");
    String       sSalt             = (String) map.get("salt");
    String       sEmail            = (String) map.get("email");
    List<String> securityQuestions = (List<String>) map.get("securityquestions");
    List<String> securityAnswers   = (List<String>) map.get("securityanswers");

    if (securityQuestions.size() != securityAnswers.size())
    {
      return Result.failure(String.format("There is a mismatch between the number of security questions (%d) and answers (%d) provided.", securityQuestions.size(), securityAnswers.size()));
    }

    User user = new User(sUsername, sPassword, sSalt, sEmail);
    for (int i = 0; i < securityQuestions.size(); ++i)
    {
      user.addSecurityQA(securityQuestions.get(i), securityAnswers.get(i));
    }

    return Result.success(user);
  }
}