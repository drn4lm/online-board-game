package com.omg.profile;

import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

class AccountService
{
  /**
   * Registers a new user with the given username and password.
   *
   * @param username the username to register
   * @param password the password for the new user
   */
  public Result<Void> register(String sUsername, String sPassword)
  {
    if (UserDatabase.getInstance().userExists(sUsername))
      return Result.failure(String.format("A user with the username (%s) already exists in the database.", sUsername));

    // Create a new user and set their username and password.
    User user = new User(sUsername, sPassword);

    return UserDatabase.getInstance().saveUser(user);
  }
}
