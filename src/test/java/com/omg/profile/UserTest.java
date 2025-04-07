package com.omg.profile;

import javafx.util.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class UserTest
{
  private User user;

  @BeforeEach
  void setUp()
  {
    user = new User("testUser", "hash", "salt", "email");
  }

  @Test
  void settingUsernameAndPassword()
  {
    assertEquals("testUser", user.getUsername());
    assertEquals("hash", user.getPasswordHash());
    assertEquals("salt", user.getPasswordSalt());
    // Email should default to an empty string.
    assertEquals("email", user.getEmail());
    // Security question list should be empty by default.
    assertTrue(user.getSecurityQA().isEmpty());
  }

  @Test
  void settingUsernamePasswordAndEmail()
  {
    User userWithEmail = new User("TestUser2", "hash2", "salt2", "TestUser2@example.com");
    assertEquals("TestUser2", userWithEmail.getUsername());
    assertEquals("hash2", userWithEmail.getPasswordHash());
    assertEquals("salt2", userWithEmail.getPasswordSalt());
    assertEquals("TestUser2@example.com", userWithEmail.getEmail());
  }

  @Test
  void updateUserFieldsUsingSetters()
  {
    user.setUsername("newUser");
    user.setPassword("newHash");
    user.setPasswordSalt("newSalt");
    user.setEmail("newEmail@gmail.com");

    assertEquals("newUser", user.getUsername());
    assertEquals("newHash", user.getPasswordHash());
    assertEquals("newSalt", user.getPasswordSalt());
    assertEquals("newEmail@gmail.com", user.getEmail());
  }

  @Test
  void getSecurityQA()
  {
    // Initially, the list should be empty
    List<Pair<String, String>> emptyList = user.getSecurityQA();
    assertNotNull(emptyList);
    assertTrue(emptyList.isEmpty());

    user.addSecurityQA("What is your favorite food?", "Pizza");
    user.addSecurityQA("What is your mother's maiden name?", "Johnson");

    // Retrieve and verify the list
    List<Pair<String, String>> QAList = user.getSecurityQA();
    assertEquals(2, QAList.size());
    assertEquals("What is your favorite food?", QAList.get(0).getKey());
    assertEquals("Pizza", QAList.get(0).getValue());
    assertEquals("What is your mother's maiden name?", QAList.get(1).getKey());
    assertEquals("Johnson", QAList.get(1).getValue());
  }

  @Test
  void setSecurityQA()
  {
    List<Pair<String, String>> QA = new ArrayList<>();
    QA.add(new Pair<>("What's your pet's name?", "Fluffy"));
    QA.add(new Pair<>("What's your mother's maiden name?", "Smith"));

    user.setSecurityQA(QA);

    List<Pair<String, String>> actualQA = user.getSecurityQA();
    // Checking that the list size is as expected.
    assertEquals(2, actualQA.size());
    // Checking that the first question and answer pair is correct.
    assertEquals("What's your pet's name?", actualQA.get(0).getKey());
    assertEquals("Fluffy", actualQA.get(0).getValue());
  }

  @Test
  void addSecurityQA()
  {
    user.addSecurityQA("What's your favorite color?", "Blue");

    List<Pair<String, String>> QAList = user.getSecurityQA();
    // Check that there is exactly one entry.
    assertEquals(1, QAList.size());
    // Check that the entry matches the added values.
    assertEquals("What's your favorite color?", QAList.get(0).getKey());
    assertEquals("Blue", QAList.get(0).getValue());
  }
}