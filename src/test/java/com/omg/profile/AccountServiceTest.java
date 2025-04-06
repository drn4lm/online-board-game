package com.omg.profile;

import com.omg.types.Result;

import javafx.util.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {
  private AccountService accountService;

  @BeforeEach
  void setUp() {
    // Initialize account service
    accountService = new AccountService();
  }

  @Test
  void testRegister_Success() {
    // Prepare test user details
    String username = "testUser";
    String password = "password";
    String email = "test@example.com";
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );

    // Call register method
    Result<Void> result = accountService.register(username, password, email, securityQA);

    // Validate the result
    assertTrue(result.succeeded(), "The registration should succeed.");
  }

  @Test
  void testRegister_EmptyUsername() {
    // Prepare test user details with empty username
    String username = "";
    String password = "password";
    String email = "test@example.com";
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );

    // Call register method
    Result<Void> result = accountService.register(username, password, email, securityQA);

    // Validate the result
    assertFalse(result.succeeded(), "Registration should fail with an empty username.");
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }

  @Test
  void testRegister_NullPassword() {
    // Prepare test user details with null password
    String username = "testUser";
    String password = null;
    String email = "test@example.com";
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );

    // Call register method
    Result<Void> result = accountService.register(username, password, email, securityQA);

    // Validate the result
    assertFalse(result.succeeded(), "Registration should fail with a null password.");
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }

  @Test
  void testLogin_InvalidPassword() {
    // Register a user first
    String username = "testUser";
    String password = "password";
    String email = "test@example.com";
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );
    accountService.register(username, password, email, securityQA);

    // Now, login with an invalid password
    Result<Void> result = accountService.login(username, "wrongPassword");

    // Validate the result
    assertFalse(result.succeeded(), "Login should fail with an incorrect password.");
    assertEquals("Invalid username or password.", result.getErrorMessage());
  }

  @Test
  void testResetPassword_Success() {
    // Register a user first
    String username = "testUser";
    String password = "password";
    String email = "test@example.com";
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );
    accountService.register(username, password, email, securityQA);

    // Reset password with the correct old password
    Result<Void> result = accountService.resetPassword(username, password, "newPassword");

    // Validate the result
    assertTrue(result.succeeded(), "Password reset should succeed with correct old password.");
  }

  @Test
  void testResetPassword_IncorrectOldPassword() {
    // Register a user first
    String username = "testUser";
    String password = "password";
    String email = "test@example.com";
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );
    accountService.register(username, password, email, securityQA);

    // Reset password with the incorrect old password
    Result<Void> result = accountService.resetPassword(username, "incorrectPassword", "newPassword");

    // Validate the result
    assertFalse(result.succeeded(), "Password reset should fail with incorrect old password.");
    assertEquals("Incorrect old password.", result.getErrorMessage());
  }

  @Test
  void testLogout_Success() {
    // Register and login a user first
    String username = "testUser";
    String password = "password";
    String email = "test@example.com";
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );
    accountService.register(username, password, email, securityQA);
    accountService.login(username, password);

    // Now, logout (assuming logout takes the username or user object as an argument)
    Result<Void> result = accountService.logout(username);

    // Validate the result
    assertTrue(result.succeeded(), "Logout should succeed.");
  }

  @Test
  void testLogout_FailIfNotLoggedIn() {
    // Attempt to logout without logging in
    Result<Void> result = accountService.logout("testUser");

    // Validate the result
    assertFalse(result.succeeded(), "Logout should fail if not logged in.");
    assertEquals("User is not logged in.", result.getErrorMessage());
  }
}
