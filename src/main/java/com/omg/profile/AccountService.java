package com.omg.profile;

import com.omg.types.Result;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Service responsible for user account-related operations such as registration,
 * login, logout, and password management.
 */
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
  public Result<Void> register(String sUsername, String sPassword)
  {
    // if (sUsername == null || sPassword == null || sUsername.isEmpty() || sPassword.isEmpty())
    // {
    //   return Result.failure("Username and password cannot be empty.");
    // }

    // if (userDatabase.userExists(sUsername))
    // {
    //   return Result.failure(String.format("A user with the username (%s) already exists in the database.", sUsername));
    // }

    // User user = new User(sUsername, sPassword);
    // return userDatabase.saveUser(user);
    return Result.failure("Not yet implemented.");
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
    //   return false;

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
    //   return Result.failure("User does not exist.");
    // }

    // Optional<User> user = result.getValue();

    // // if (!user.isPresent() || !authService.validateUser(user.get(), oldPassword))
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
    //   return Result.failure("User not found.");
    // }

    // Optional<User> user = result.getValue();

    // if (!user.isPresent())
    // {
    //   return Result.failure("User not found.");
    // }

    // // user.get().setPassword(authService.hashPassword(newPassword));
    // return userDatabase.updatePasswordHash(user.get());
    return Result.failure("Not yet implemented.");
  }
}
