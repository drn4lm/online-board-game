package com.omg.usermanagement;

import java.util.UUID;

import com.omg.profile.User;
import com.omg.types.Result;

public class AuthenticationService
{
  /**
   * Hashes the password by generating a UUID from the password string. This gives
   * a consistent UUID every time for the same password.
   */
  public static String hashPassword(String password)
  {
    return UUID.nameUUIDFromBytes(password.getBytes()).toString();
  }

  /**
   * Validates a user's login by comparing the hashed password with the stored
   * hash.
   *
   * @param username The user's username.
   * @param password The plain text password to validate.
   * @return true if valid, false otherwise.
   */
  public static boolean validateUser(String username, String password)
  {
    Result<User> result = UserDatabase.getInstance().findByUsername(username);

    if (result.failed())
      return false;

    String hashedInput = hashPassword(password);
    return hashedInput.equals(result.getValue().get().getPasswordHash());
  }
}