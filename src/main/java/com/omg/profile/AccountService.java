package com.omg.profile;

import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

class AccountService
{
  private final UserDatabase userDatabase = UserDatabase.getInstance();
  //private final AuthenticationService authService = new AuthenticationService();
  private final Set<String> loggedInUsers = new HashSet<>();

  /**
   * Registers a new user with the given username and password.
   *
   * @param username the username to register
   * @param password the password for the new user
   */
  public Result<Void> register(String sUsername, String sPassword)
  {
    if (sUsername == null || sPassword == null || sUsername.isEmpty() || sPassword.isEmpty())
    {
      return Result.failure("Username and password cannot be empty.");
    }

    if (UserDatabase.getInstance().userExists(sUsername))
      return Result.failure(String.format("A user with the username (%s) already exists in the database.", sUsername));

    // Create a new user and set their username and password.
    User user = new User(sUsername, sPassword);

    return UserDatabase.getInstance().saveUser(user);
  }
}

/**
  public boolean login(String sUsername, String sPassword) {
    Result<User> result = UserDatabase.getInstance().findByUsername(sUsername);
    if (result.failed()) return false;

    Optional<User> user = result.getValue();
    if (authService.validateUser(user, sPassword)) {
      loggedInUsers.add(sUsername);
      return true;
    }

    return false;
  }

  public void logout(String sUsername) {
    loggedInUsers.remove(sUsername);
  }

  public Result<Void> changePassword(String sUsername, String oldPassword, String newPassword) {
    Result<User> result = UserDatabase.getInstance().findByUsername(sUsername);
    if (result.failed()) {
      return Result.failure("User does not exist.");
    }

    Optional<User> user = result.getValue();
    if (!authService.validateUser(user, oldPassword)) {
      return Result.failure("Old password is incorrect.");
    }

    user.setPassword(authService.hashPassword(newPassword));
    return UserDatabase.getInstance().updatePasswordHash(user);
  }


  public Result<Void> resetPassword(String sUsername, String newPassword) {
    Result<User> result = UserDatabase.getInstance().findByUsername(sUsername);
    if (result.failed()) {
      return Result.failure("User not found.");
    }

    Optional<User> user = result.getValue();
    user.setPassword(authService.hashPassword(newPassword));
    return UserDatabase.getInstance().updatePasswordHash(user);
  }
}*/