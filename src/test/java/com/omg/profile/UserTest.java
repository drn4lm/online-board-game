package com.omg.profile;

import javafx.util.Pair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class UserTest
{
  private User user;

  @BeforeEach
  void setUp()
  {
    user = new User("testUser", "hash", "salt", "email", Optional.empty(), Region.ASIA, Instant.now(), ProfileIcon.assignDefaultIcon());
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
    User userWithEmail = new User("TestUser2", "hash2", "salt2", "TestUser2@example.com", Optional.empty(), Region.ASIA, Instant.now(), ProfileIcon.assignDefaultIcon());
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

  /**
   * Tests that the calculateLevel method correctly computes the level based on
   * total experience.
   */
  @Test
  void testCalculateLevel()
  {
    // With 0 exp, should be level 1 (base level).
    user.setTotalExp(0);
    assertEquals(1, user.calculateLevel());

    // For level 2: with 100 total exp, the calculation should yield level 2.
    user.setTotalExp(100);
    assertEquals(2, user.calculateLevel());

    // For level 3: with 300 total exp, the calculation should yield level 3.
    user.setTotalExp(300);
    assertEquals(3, user.calculateLevel());

    // For level 4: with 600 total exp, the calculation should yield level 4.
    user.setTotalExp(600);
    assertEquals(4, user.calculateLevel());
  }

  /**
   * Tests that adding experience updates total experience correctly and handles
   * overflow.
   */
  @Test
  void testAddExpAndOverflow()
  {
    // Add experience within limits.
    user.setTotalExp(490000);
    user.addExp(4000);
    // Expected: new totalExp = 490000 + 4000 = 494000, no overflow.
    assertEquals(494000, user.getTotalExp());

    // Test setTotalExp overflow behavior directly.
    // Since MAX_EXP is 495000, setting total exp above that should return overflow.
    int overflow = user.setTotalExp(500000);
    // Overflow should be 500000 - 495000 = 5000.
    assertEquals(5000, overflow);
    // And total experience should be capped at MAX_EXP.
    assertEquals(User.MAX_EXP, user.getTotalExp());
  }

  /**
   * Tests the friend management methods befriend and unfriend.
   */
  @Test
  void testBefriendAndUnfriend()
  {
    // Initially, friend list should be empty.
    assertTrue(user.getFriendUsernames().isEmpty());

    // Add a friend.
    assertTrue(user.befriend("friend1"));
    assertTrue(user.getFriendUsernames().contains("friend1"));

    // Adding the same friend again should return false.
    assertFalse(user.befriend("friend1"));

    // Add another friend.
    assertTrue(user.befriend("friend2"));
    assertEquals(2, user.getFriendUsernames().size());

    // Remove friend1.
    assertTrue(user.unfriend("friend1"));
    assertFalse(user.getFriendUsernames().contains("friend1"));

    // Removing a friend not in the list should return false.
    assertFalse(user.unfriend("nonexistentFriend"));
  }

  /**
   * Tests that the GameStats object is not null.
   */
  @Test
  void testGameStatsNotNull()
  {
    assertNotNull(user.getGameStats());
  }
}
