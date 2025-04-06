package com.omg.usermanagement;

import com.omg.profile.User;
import com.omg.types.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AuthenticationServiceTest {

  private final String username = "xyzabc";
  private final String password = "password123";
  @BeforeEach
  void setUp() {
    // Clear and re-add a user before every test
    UserDatabase db = UserDatabase.getInstance();

    // Clean-up: if user exists from previous test, delete it
    if (db.userExists(username)) {
      db.deleteUser(username);
    }

    // Create user with hashed password
    String hashed = AuthenticationService.hashPassword(password);
    User user = new User(username, hashed);

    // Save to database using allowed public method
    Result<Void> result = db.saveUser(user);
    assertTrue(result.succeeded(), "Failed to save test user.");
  }
  @Test
  void testHashPassword_sameInputSameHash() {
    String hash1 = AuthenticationService.hashPassword("mypassword");
    String hash2 = AuthenticationService.hashPassword("mypassword");
    assertEquals(hash1, hash2);
  }}