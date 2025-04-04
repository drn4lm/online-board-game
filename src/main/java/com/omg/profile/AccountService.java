package com.omg.profile;

import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import javafx.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service responsible for user account-related operations such as registration,
 * login, logout, and password management.
 *
 * @version 1.0.0
 */
@HandlerComponent()
public class AccountService
{
  /**
   * Registers a new user with the given username and password.
   *
   * @param sUsername the username for the new account
   * @param sPassword the password for the new account
   * @return a successful Result if registration is done, or a failure Result with
   *         a reason message
   */
  public static Result<Void> register(String sUsername, String sPassword, String sEmail, List<Pair<String, String>> securityQA)
  {
    if (sUsername == null || sPassword == null || sUsername.isEmpty() || sPassword.isEmpty())
    {
      return Result.failure("Username and password cannot be empty.");
    }
    if (sEmail == null)
    {
      return Result.failure("Email cannot be null.");
    }
    if (securityQA == null)
    {
      return Result.failure("Security questions cannot be null.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    Map<String, Object> jsonContent = new HashMap<>();
    jsonContent.put("username", sUsername);
    jsonContent.put("password", sPassword);
    jsonContent.put("email", sEmail);

    List<String> securityQuestions = new ArrayList<>();
    List<String> securityAnswers   = new ArrayList<>();

    for (var qa : securityQA)
    {
      securityQuestions.add(qa.getKey());
      securityAnswers.add(qa.getValue());
    }

    jsonContent.put("securityquestions", securityQuestions);
    jsonContent.put("securityanswers", securityAnswers);

    Map<String, Object> response = gameClient.sendMessage(jsonContent, Optional.of("[REGISTER]"), TransmitMode.RELIABLE).join();
    Log.info("Register Content: " + response);

    if (response.get("status").equals("failed"))
    {
      return Result.failure((String) response.get("message"));
    }
    return Result.success();
  }

  @SuppressWarnings("unchecked")
  @MessageHandler("[REGISTER]")
  private static Result<Void> serverRegister(Map<String, Object> content, Map<String, Object> result)
  {
    UserDatabase userDatabase = UserDatabase.getInstance();

    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No username field provided.");
      return Result.success();
    }
    if (!content.containsKey("password"))
    {
      result.put("status", "failed");
      result.put("message", "No password field provided.");
      return Result.success();
    }

    if (!content.containsKey("email"))
    {
      result.put("status", "failed");
      result.put("message", "No email field provided.");
      return Result.success();
    }
    if (!content.containsKey("securityquestions"))
    {
      result.put("status", "failed");
      result.put("message", "No security questions field provided.");
      return Result.success();
    }
    if (!content.containsKey("securityanswers"))
    {
      result.put("status", "failed");
      result.put("message", "No security answers field provided.");
      return Result.success();
    }

    String       sUsername         = (String) content.get("username");
    String       sPassword         = (String) content.get("password");
    String       sEmail            = (String) content.get("email");
    List<String> securityQuestions = (List<String>) content.get("securityquestions");
    List<String> securityAnswers   = (List<String>) content.get("securityanswers");

    if (userDatabase.userExists(sUsername))
    {
      result.put("status", "failed");
      result.put("message", String.format("A user with the username (%s) already exists in the database.", sUsername));
      return Result.success();
    }
    if (securityQuestions.size() != securityAnswers.size())
    {
      result.put("status", "failed");
      result.put("message", String.format("There is a mismatch between the number of security questions (%d) and answers (%d) provided.", securityQuestions.size(), securityAnswers.size()));
      return Result.success();
    }

    User                       user       = new User(sUsername, sPassword, sEmail);
    List<Pair<String, String>> securityQA = new ArrayList<>();
    for (int i = 0; i < securityQuestions.size(); ++i)
    {
      securityQA.add(new Pair<String, String>(securityQuestions.get(i), securityAnswers.get(i)));
    }
    user.setSecurityQA(securityQA);

    Result<Void> saveUserResult = userDatabase.saveUser(user);
    if (saveUserResult.succeeded())
    {
      result.put("status", "succeeded");
    } else
    {
      result.put("status", "failed");
      result.put("message", saveUserResult.getErrorMessage());
    }

    return Result.success();
  }

  /**
   * Attempts to log in a user with the given username and password.
   *
   * @param sUsername the username of the account
   * @param sPassword the password for the account
   * @return a successful Result if the login message was sent, or a failure
   *         Result with a reason message if the input is invalid
   */
  @SuppressWarnings("unchecked")
  public static Result<Void> login(String sUsername, String sPassword)
  {
    if (sUsername == null || sPassword == null || sUsername.isEmpty() || sPassword.isEmpty())
    {
      return Result.failure("Username and password cannot be empty.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    Map<String, Object> jsonContent = new HashMap<>();
    jsonContent.put("username", sUsername);
    jsonContent.put("password", sPassword);

    Map<String, Object> response = gameClient.sendMessage(jsonContent, Optional.of("[LOGIN]"), TransmitMode.RELIABLE).join();
    Log.info("Login Content: " + response);

    if (response.get("status").equals("failed"))
    {
      return Result.failure((String) response.get("message"));
    }

    User user = new User((String) response.get("username"), (String) response.get("password"), (String) response.get("email"));

    List<String> securityQuestions = (List<String>) response.get("securityquestions");
    List<String> securityAnswers   = (List<String>) response.get("securityanswers");

    for (int i = 0; i < securityQuestions.size(); ++i)
    {
      user.addSecurityQA(securityQuestions.get(i), securityAnswers.get(i));
    }

    ServiceProvider.getInstance().getService(UserService.class).setUser(Optional.of(user));

    return Result.success();
  }

  @MessageHandler("[LOGIN]")
  private static Result<Void> serverLogin(Map<String, Object> content, Map<String, Object> result)
  {
    UserDatabase userDatabase = UserDatabase.getInstance();

    if (!content.containsKey("username") || !content.containsKey("password"))
    {
      result.put("status", "failed");
      result.put("message", "Username or password not provided.");
      return Result.success();
    }

    String sUsername = (String) content.get("username");
    String sPassword = (String) content.get("password");

    Result<User> findResult = userDatabase.findByUsername(sUsername);

    if (findResult.failed() || findResult.getValue().isEmpty())
    {
      result.put("status", "failed");
      result.put("message", "Invalid username or password.");
      return Result.success();
    }

    User user = findResult.getValue().get();

    // TODO(Authentication): Generate password hash with the stored salt.
    if (!user.getPasswordHash().equals(sPassword))
    {
      result.put("status", "failed");
      result.put("message", "Incorrect password.");
      return Result.success();
    }

    result.put("status", "succeeded");
    result.put("username", user.getUsername());
    result.put("password", user.getPasswordHash());
    result.put("email", user.getEmail());

    var          securityQA        = user.getSecurityQA();
    List<String> securityQuestions = new ArrayList<>();
    List<String> securityAnswers   = new ArrayList<>();
    for (var qa : securityQA)
    {
      securityQuestions.add(qa.getKey());
      securityAnswers.add(qa.getValue());
    }

    result.put("securityquestions", securityQuestions);
    result.put("securityanswers", securityAnswers);

    return Result.success();
  }

  /**
   * Sends a logout request for the given username.
   *
   * @param sUsername the username to log out
   * @return a Result indicating the logout request was sent
   */
  public static Result<Void> logout(String sUsername)
  {
    // Checking if user is empty or null (needed in order to log out)
    if (sUsername == null || sUsername.isEmpty())
    {
      return Result.failure("Username cannot be empty when logging out.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    gameClient.sendMessage(Map.of("username", sUsername), Optional.of("[LOGOUT]"), TransmitMode.RELIABLE).thenAccept(content ->
    {
      Log.info(content.toString());
    });

    return Result.success();
  }

  @MessageHandler("[LOGOUT]")
  private static Result<Void> serverLogout(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username"))
    {
      result.put("status", "failed");
      result.put("message", "No username field provided.");
      return Result.success();
    }

    String sUsername = (String) content.get("username");

    // No session tracking?, we just acknowledge the request.
    result.put("status", "succeeded");
    result.put("message", String.format("User %s logout processed.", sUsername));

    return Result.success();
  }

  /**
   * Sends a request to change the user's password.
   *
   * @param sUsername   the username
   * @param oldPassword the current password
   * @param newPassword the new password to set
   * @return a Result indicating the request was sent
   */
  public static Result<Void> changePassword(String sUsername, String oldPassword, String newPassword)
  {
    if (sUsername == null || oldPassword == null || newPassword == null || sUsername.isEmpty() || oldPassword.isEmpty() || newPassword.isEmpty())
    {
      return Result.failure("Username, old password, and new password cannot be empty.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    gameClient.sendMessage(Map.of("username", sUsername, "oldPassword", oldPassword, "newPassword", newPassword), Optional.of("[CHANGE_PASSWORD]"), TransmitMode.RELIABLE).thenAccept(content ->
    {
      Log.info(content.toString());
    });

    return Result.failure("Not yet implemented");
  }

  @MessageHandler("[CHANGE_PASSWORD]")
  private static Result<Void> serverChangePassword(Map<String, Object> content, Map<String, Object> result)
  {
    if (!content.containsKey("username") || !content.containsKey("oldPassword") || !content.containsKey("newPassword"))
    {
      result.put("status", "failed");
      result.put("message", "Missing required fields: username, oldPassword, or newPassword.");
      return Result.success();
    }

    String sUsername   = (String) content.get("username");
    String oldPassword = (String) content.get("oldPassword");
    String newPassword = (String) content.get("newPassword");

    UserDatabase          userDatabase = UserDatabase.getInstance();
    AuthenticationService authService  = AuthenticationService.getInstance();

    // Validate the old password through the auth service
    boolean isValid = authService.validateUser(sUsername, oldPassword);
    if (!isValid)
    {
      result.put("status", "failed");
      result.put("message", "Old password is incorrect.");
      return Result.success();
    }

    Result<User> userResult = userDatabase.findByUsername(sUsername);
    if (userResult == null || userResult.failed())
    {
      result.put("status", "failed");
      result.put("message", "User does not exist.");
      return Result.success();
    }

    User user = userResult.getValue().get();

    String hashedNewPassword = authService.hashPassword(newPassword);
    user.setPassword(hashedNewPassword);

    Result<Void> updateResult = userDatabase.updatePasswordHash(user);
    if (updateResult.failed())
    {
      result.put("status", "failed");
      result.put("message", updateResult.getErrorMessage());
      return Result.success();
    }

    result.put("status", "succeeded");
    return Result.success();
  }

  public static Result<Void> resetPassword(String sUsername, String newPassword)
  {
    if (sUsername == null || newPassword == null || sUsername.isEmpty() || newPassword.isEmpty())
    {
      return Result.failure("Username and new password cannot be empty.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    gameClient.sendMessage(Map.of("username", sUsername, "newPassword", newPassword), Optional.of("[RESET_PASSWORD]"), TransmitMode.RELIABLE).thenAccept(content ->
    {
      Log.info(content.toString());
    });

    return Result.failure("Not yet implemented");
  }

  @MessageHandler("[RESET_PASSWORD]")
  private static Result<Void> serverResetPassword(Map<String, Object> content, Map<String, Object> result)
  {
    UserDatabase          userDatabase = UserDatabase.getInstance();
    AuthenticationService authService  = AuthenticationService.getInstance();

    if (!content.containsKey("username") || !content.containsKey("newPassword"))
    {
      result.put("status", "failed");
      result.put("message", "Missing required fields: username or newPassword.");
      return Result.success();
    }

    String sUsername   = (String) content.get("username");
    String newPassword = (String) content.get("newPassword");

    Result<User> userResult = userDatabase.findByUsername(sUsername);
    if (userResult == null || userResult.failed())
    {
      result.put("status", "failed");
      result.put("message", "User not found.");
      return Result.success();
    }

    User user = userResult.getValue().get();

    String hashedPassword = authService.hashPassword(newPassword);
    user.setPassword(hashedPassword);

    Result<Void> updateResult = userDatabase.updatePasswordHash(user);
    if (updateResult.failed())
    {
      result.put("status", "failed");
      result.put("message", updateResult.getErrorMessage());
      return Result.success();
    }

    result.put("status", "success");
    return Result.success();
  }
}
