package com.omg.UserManagement;

import java.util.UUID;

public class AuthenticationService {

  private final UserDatabase userDatabase;

  public AuthenticationService(UserDatabase userDatabase) {
    this.userDatabase = userDatabase;
  }

  /**
   * Hashes the password by generating a UUID from the password string.
   * This gives a consistent UUID every time for the same password.
   */
  public String hashPassword(String password) {
    return UUID.nameUUIDFromBytes(password.getBytes()).toString();
  }
  /**
   * Validates a user's login by comparing the hashed password with the stored hash.
   * @param username The user's username.
   * @param password The plain text password to validate.
   * @return true if valid, false otherwise.
   */
  public boolean validateUser(String username, String password) {
    User user = userDatabase.findByUsername(username);
    if (user == null) {
      return false;
    }
    String hashedInput = hashPassword(password);
    return hashedInput.equals(user.getPasswordHash());
  }
}