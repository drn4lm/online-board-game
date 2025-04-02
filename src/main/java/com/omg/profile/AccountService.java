package com.omg.profile;

import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.network.HandlerComponent;
import com.omg.network.MessageHandler;
import com.omg.network.TransmitMode;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import javafx.util.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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

    Map<String, Object> response = gameClient.sendMessage(jsonContent, Optional.of("register"), TransmitMode.RELIABLE).join();
    Log.info("Register Content: " + response);

    if (response.get("status").equals("failed"))
    {
      return Result.failure((String) response.get("message"));
    }
    return Result.success();
  }

  @SuppressWarnings("unchecked")
  @MessageHandler("register")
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
    List<String> securityAnswers   = (List<String>) content.get("securityquestions");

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
   * Attempts to log in a user by validating their credentials.
   *
   * @param sUsername the username of the account
   * @param sPassword the password for the account
   * @return true if login is successful, false otherwise
   */
  public boolean login(String sUsername, String sPassword)
  {
    // Result<User> result = userDatabase.findByUsername(sUsername);
    // if (result.failed())
    // return false;

    // Optional<User> user = result.getValue();

    // // if (user.isPresent() && authService.validateUser(user.get(), sPassword)) {
    // // loggedInUsers.add(sUsername);
    // // return true;
    // // }

    return false;
  }

  /**
   * Logs out a user by removing them from the active session list.
   *
   * @param sUsername the username to log out
   */
  public void logout(String sUsername)
  {
    // loggedInUsers.remove(sUsername);
  }

  /**
   * Changes a user's password after verifying their old password.
   *
   * @param sUsername   the username of the account
   * @param oldPassword the current password
   * @param newPassword the new password to set
   * @return a successful Result if the password was changed, or a failure Result
   *         with an error message
   */
  public Result<Void> changePassword(String sUsername, String oldPassword, String newPassword)
  {
    // Result<User> result = userDatabase.findByUsername(sUsername);
    // if (result.failed())
    // {
    // return Result.failure("User does not exist.");
    // }

    // Optional<User> user = result.getValue();

    // // if (!user.isPresent() || !authService.validateUser(user.get(),
    // oldPassword))
    // // {
    // // return Result.failure("Old password is incorrect.");
    // // }

    // // user.get().setPassword(authService.hashPassword(newPassword));
    // return userDatabase.updatePasswordHash(user.get());

    return Result.failure("Not yet implemented.");
  }

  /**
   * Resets a user's password without requiring the old password.
   *
   * @param sUsername   the username whose password is to be reset
   * @param newPassword the new password to set
   * @return a successful Result if the password was reset, or a failure Result
   *         with an error message
   */
  public Result<Void> resetPassword(String sUsername, String newPassword)
  {
    // Result<User> result = userDatabase.findByUsername(sUsername);
    // if (result.failed())
    // {
    // return Result.failure("User not found.");
    // }

    // Optional<User> user = result.getValue();

    // if (!user.isPresent())
    // {
    // return Result.failure("User not found.");
    // }

    // // user.get().setPassword(authService.hashPassword(newPassword));
    // return userDatabase.updatePasswordHash(user.get());
    return Result.failure("Not yet implemented.");
  }
}
