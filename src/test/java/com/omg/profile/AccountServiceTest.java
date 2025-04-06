package com.omg.profile;

import com.omg.types.Result;
import javafx.util.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest
{
  private AccountService accountService;

  @BeforeEach
  void setUp()
  {
    accountService = new AccountService();
  }

  private void registerAndLoginUser(String username, String password, String email)
  {
    List<Pair<String, String>> securityQA = List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                   );
    accountService.register(username, password, email, securityQA);
    accountService.login(username, password);
  }

  @Test
  void Register_EmptyUsername()
  {
    Result<Void> result = accountService.register("", "password", "test@example.com", List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                                                             ));
    assertFalse(result.succeeded());
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }

  @Test
  void Register_NullPassword()
  {
    Result<Void> result = accountService.register("testUser", null, "test@example.com", List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                                                               ));
    assertFalse(result.succeeded());
    assertEquals("Username and password cannot be empty.", result.getErrorMessage());
  }

  @Test
  void testRegister_Success()
  {
    Result<Void> result = accountService.register("testUser", "password", "test@example.com", List.of(
      new Pair<>("What is your pet's name?", "Fluffy")
                                                                                                     ));
    assertTrue(result.succeeded());
  }

  @Test
  void testLogin_Success()
  {
    registerAndLoginUser("testUser", "password", "test@example.com");
    Result<Void> result = accountService.login("testUser", "password");
    assertTrue(result.succeeded());
  }

  @Test
  void testLogin_InvalidPassword()
  {
    registerAndLoginUser("testUser", "password", "test@example.com");
    Result<Void> result = accountService.login("testUser", "wrongPassword");
    assertFalse(result.succeeded());
    assertEquals("Invalid username or password.", result.getErrorMessage());
  }

}