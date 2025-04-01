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
  public static Result<Void> register(String sUsername, String sPassword)
  {
    if (sUsername == null || sPassword == null || sUsername.isEmpty() || sPassword.isEmpty())
    {
      return Result.failure("Username and password cannot be empty.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    gameClient.sendMessage(Map.of("username", sUsername, "password", sPassword), Optional.of("[REGISTER]"), TransmitMode.RELIABLE).thenAccept(content -> {
      // Process the response here.
      Log.info(content.toString());
    });

    return Result.failure("Not yet implemented.");
  }

  @MessageHandler("[REGISTER]")
  private static Result<Void> serverRegister(Map<String, Object> content, Map<String, Object> result)
  {
    UserDatabase userDatabase = UserDatabase.getInstance();

    Log.info(content.toString());
    Log.info(result.toString());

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

    String sUsername = (String) content.get("username");
    String sPassword = (String) content.get("password");

    if (userDatabase.userExists(sUsername))
    {
      result.put("status", "failed");
      result.put("message", String.format("A user with the username (%s) already exists in the database.", sUsername));

      return Result.success();
    }

    User user = new User(sUsername, sPassword);

    Result<Void> saveUserResult = userDatabase.saveUser(user);
    if (saveUserResult.succeeded())
    {
      result.put("status", "succeeded");

      // TODO(NetworkingTeam): Send all the data for the player profile.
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
   * @return a successful Result if the login message was sent, or a failure Result with
   *         a reason message if the input is invalid
   */
  public static Result<Void> login(String sUsername, String sPassword)
  {
    if (sUsername == null || sPassword == null || sUsername.isEmpty() || sPassword.isEmpty())
    {
      return Result.failure("Username and password cannot be empty.");
    }

    GameClient gameClient = ServiceProvider.getInstance().getService(GameClientService.class).getGameClient();

    gameClient.sendMessage(
      Map.of("username", sUsername, "password", sPassword),
      Optional.of("[LOGIN]"), TransmitMode.RELIABLE).thenAccept(content -> {
      // Handle the server response.
      Log.info("[LOGIN Response] " + content.toString());

      String status = (String) content.get("status");
      if ("succeeded".equals(status))
      {
        Log.info("Login successful.");
      }
      else
      {
        String message = (String) content.get("message");
        Log.warn("Login failed: " + message);
      }
    });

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

    // Will need to implement hash password, from class working on by another member
    if (!user.getPasswordHash().equals(sPassword))
    {
      result.put("status", "failed");
      result.put("message", "Incorrect password.");
      return Result.success();
    }

    result.put("status", "succeeded");

    return Result.success();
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
