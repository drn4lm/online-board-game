package com.omg.usermanagement;

import com.omg.types.Result;
import com.omg.types.ResultEnum;

import java.util.HashSet;
import java.util.Set;

public class AccountService {
  private final UserDatabase userDatabase;
  private final AuthenticationService authService;
  private final Set<String> usersLoggedIn = new HashSet<>();

  public AccountService(UserDatabase userDatabase, AuthenticationService authService) {
    this.userDatabase = userDatabase;
    this.authService = authService;
  }

  /**
   * Registers a new user
   */
  public Result<Void> register(String username, String password) {
    if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
      return new Result<>(ResultEnum.FAILURE);
    }

    if (userDatabase.userExists(username)) {
      return new Result<>(ResultEnum.FAILURE);
    }

    user user = new user(username, authService.hashPassword(password));
    return userDatabase.saveUser(user);
  }

  /**
   * Logs in a user
   */
  public boolean login(String username, String password) {
    user user = userDatabase.findbyUsername(username);

    if (authService.validateUser(user, password)) {
      usersLoggedIn.add(username);
      return true;
    }

    return false;
  }

  /**
   * Logs out a user
   */
  public void logout(String username) {
    usersLoggedIn.remove(username);
  }

  /**
   * Changes the password if the old one is valid
   */
  public boolean changePassword(String username, String oldPassword, String newPassword) {
    user user = userDatabase.findbyUsername(username);

    if (authService.validateUser(user, oldPassword)) {
      user.setPassword(authService.hashPassword(newPassword));
      return true;
    }

    return false;
  }

  /**
   * Resets the password
   */
  public boolean resetPassword(String username, String newPassword) {
    user user = userDatabase.findbyUsername(username);
    if (user == null) return false;

    user.setPassword(authService.hashPassword(newPassword));
    return true;
  }
}
