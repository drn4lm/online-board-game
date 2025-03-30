package com.omg.profile;

import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class AccountService {
  private final UserDatabase userDatabase = UserDatabase.getInstance();
  //private final AuthenticationService authService = new AuthenticationService();
  private final Set<String> loggedInUsers = new HashSet<>();

  public Result<Void> register(String sUsername, String sPassword) {
    if (sUsername == null || sPassword == null || sUsername.isEmpty() || sPassword.isEmpty()) {
      return Result.failure("Username and password cannot be empty.");
    }

    if (userDatabase.userExists(sUsername)) {
      return Result.failure(String.format("A user with the username (%s) already exists in the database.", sUsername));
    }

    User user = new User(sUsername, sPassword);
    return userDatabase.saveUser(user);
  }
}

  /**
  public boolean login(String sUsername, String sPassword) {
    Result<User> result = userDatabase.findByUsername(sUsername);
    if (result.failed()) return false;

    Optional<User> user = result.getValue();
    if (user.isPresent() && authService.validateUser(user.get(), sPassword)) {
      loggedInUsers.add(sUsername);
      return true;
    }

    return false;
  }

  public void logout(String sUsername) {
    loggedInUsers.remove(sUsername);
  }

  public Result<Void> changePassword(String sUsername, String oldPassword, String newPassword) {
    Result<User> result = userDatabase.findByUsername(sUsername);
    if (result.failed()) {
      return Result.failure("User does not exist.");
    }

    Optional<User> user = result.getValue();
    if (!user.isPresent() || !authService.validateUser(user.get(), oldPassword)) {
      return Result.failure("Old password is incorrect.");
    }

    user.get().setPassword(authService.hashPassword(newPassword));
    return userDatabase.updatePasswordHash(user.get());
  }

  public Result<Void> resetPassword(String sUsername, String newPassword) {
    Result<User> result = userDatabase.findByUsername(sUsername);
    if (result.failed()) {
      return Result.failure("User not found.");
    }

    Optional<User> user = result.getValue();
    if (!user.isPresent()) {
      return Result.failure("User not found.");
    }

    user.get().setPassword(authService.hashPassword(newPassword));
    return userDatabase.updatePasswordHash(user.get());
  }
} */
