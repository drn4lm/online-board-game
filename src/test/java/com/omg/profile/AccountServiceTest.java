package com.omg.profile;

import com.omg.types.Result;
import javafx.util.Pair;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

  // These two tests were working - keep them exactly the same
  @Test
  void Register_EmptyUsername() {
    Result<Void> result = AccountService.register("", "password", "test@example.com", List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                                                             ));
    assertFalse(result.succeeded());
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }

  @Test
  void Register_NullPassword() {
    Result<Void> result = AccountService.register("testUser", null, "test@example.com", List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                                                               ));
    assertFalse(result.succeeded());
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }

  // New simple test cases that should work with minimal dependencies
  @Test
  void Register_NullEmail() {
    Result<Void> result = AccountService.register("testUser", "password", null, List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                                                       ));
    assertFalse(result.succeeded());
    assertEquals("Email cannot be null.", result.getErrorMessage());
  }

  @Test
  void Register_NullSecurityQA() {
    Result<Void> result = AccountService.register("testUser", "password", "test@example.com", null);
    assertFalse(result.succeeded());
    assertEquals("Security questions cannot be null.", result.getErrorMessage());
  }

  @Test
  void Login_EmptyUsername() {
    Result<Void> result = AccountService.login("", "password");
    assertFalse(result.succeeded());
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }

  @Test
  void Login_EmptyPassword() {
    Result<Void> result = AccountService.login("testUser", "");
    assertFalse(result.succeeded());
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }
}