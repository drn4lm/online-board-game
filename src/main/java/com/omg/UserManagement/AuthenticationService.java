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
  }}