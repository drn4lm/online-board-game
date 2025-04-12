package com.omg.usermanagement;

import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.types.Result;
import org.junit.jupiter.api.*;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserDatabaseTest
{

  private UserDatabase db;

  private User createDummyUser(String username)
  {
    return new User(username, "hashedPassword123", "salt123", username + "@example.com", Optional.of("Test User"), Region.NORTH_AMERICA, Instant.now(), "defaultIcon.png");
  }

  @BeforeEach
  void setUp()
  {
    db = UserDatabase.getInstance();
    db.getAllUsers().getValue().ifPresent(users -> users.forEach(user -> db.deleteUser(user.getUsername())));
  }

  @Test
  void testSaveUserSuccess()
  {
    User         user   = createDummyUser("john_doe");
    Result<Void> result = db.saveUser(user);
    assertTrue(result.succeeded());
    assertTrue(db.userExists("john_doe"));
  }

  @Test
  void testSaveUserDuplicateUsername()
  {
    User user1 = createDummyUser("alice");
    User user2 = createDummyUser("alice");

    db.saveUser(user1);
    Result<Void> result = db.saveUser(user2);

    assertTrue(result.failed());
    assertEquals("Username already exists!", result.getErrorMessage());
  }

  @Test
  void testFindByUsernameSuccess()
  {
    User user = createDummyUser("bob");
    db.saveUser(user);

    Result<User> result = db.findByUsername("bob");

    assertTrue(result.succeeded());
    assertEquals("bob", result.getValue().get().getUsername());
  }

  @Test
  void testFindByUsernameNotFound()
  {
    Result<User> result = db.findByUsername("nonexistent");
    assertTrue(result.failed());
    assertEquals("User not found.", result.getErrorMessage());
  }

  @Test
  void testUpdateUsernameSuccess()
  {
    User user = createDummyUser("charlie");
    db.saveUser(user);

    Result<Void> result = db.updateUsername("charlie", "charlie_new");

    assertTrue(result.succeeded());
    assertFalse(db.userExists("charlie"));
    assertTrue(db.userExists("charlie_new"));
  }

  @Test
  void testUpdateUsernameUserNotFound()
  {
    Result<Void> result = db.updateUsername("ghost", "ghost_new");
    assertTrue(result.failed());
    assertEquals("User with the old username not found.", result.getErrorMessage());
  }

  @Test
  void testUpdateUsernameAlreadyTaken()
  {
    db.saveUser(createDummyUser("dave"));
    db.saveUser(createDummyUser("dave2"));

    Result<Void> result = db.updateUsername("dave", "dave2");

    assertTrue(result.failed());
    assertEquals("The new username is already taken.", result.getErrorMessage());
  }

  @Test
  void testDeleteUserSuccess()
  {
    User user = createDummyUser("erin");
    db.saveUser(user);

    Result<Void> result = db.deleteUser("erin");

    assertTrue(result.succeeded());
    assertFalse(db.userExists("erin"));
  }

  @Test
  void testDeleteUserNotFound()
  {
    Result<Void> result = db.deleteUser("nobody");
    assertTrue(result.failed());
    assertEquals("User not found.", result.getErrorMessage());
  }

  @Test
  void testGetAllUsers()
  {
    db.saveUser(createDummyUser("user1"));
    db.saveUser(createDummyUser("user2"));

    Result<Collection<User>> result = db.getAllUsers();

    assertTrue(result.succeeded());
    assertEquals(2, result.getValue().get().size());
  }

  @Test
  void testUserExists()
  {
    db.saveUser(createDummyUser("zack"));
    assertTrue(db.userExists("zack"));
    assertFalse(db.userExists("zoe"));
  }

  @Test
  void testSearchByUsernameExactAndFuzzy()
  {
    UserDatabase db = UserDatabase.getInstance();

    db.saveUser(createDummyUser("john_doe")); // Exact match candidate
    db.saveUser(createDummyUser("johnny_d")); // Fuzzy match candidate
    db.saveUser(createDummyUser("jane_smith")); // Unrelated
    db.saveUser(createDummyUser("alice.smith!")); // Special character handling

    // Test exact match.
    Result<List<User>> exactMatchResult = db.searchByUsername("john_doe");
    assertTrue(exactMatchResult.succeeded(), "Exact match result should succeed");
    assertEquals(1, exactMatchResult.getValue().orElseThrow().size(), "Should find exactly one user");
    assertEquals("john_doe", exactMatchResult.getValue().get().get(0).getUsername(), "Matched username should be 'john_doe'");

    // Test fuzzy match for "john" (should match "john_doe" and "johnny_d").
    Result<List<User>> fuzzyMatchResult = db.searchByUsername("john");
    assertTrue(fuzzyMatchResult.succeeded(), "Fuzzy match result should succeed");
    List<User>   fuzzyUsers     = fuzzyMatchResult.getValue().orElseThrow();
    List<String> fuzzyUsernames = fuzzyUsers.stream().map(User::getUsername).toList();
    assertEquals(2, fuzzyUsernames.size(), "Should find two users matching 'john'");
    assertTrue(fuzzyUsernames.contains("john_doe"), "'john_doe' should be in the results");
    assertTrue(fuzzyUsernames.contains("johnny_d"), "'johnny_d' should be in the results");

    // Test case insensitivity.
    Result<List<User>> caseInsensitiveResult = db.searchByUsername("ALICE.SMITH!");
    assertTrue(caseInsensitiveResult.succeeded(), "Case-insensitive result should succeed");
    assertEquals(1, caseInsensitiveResult.getValue().orElseThrow().size(), "Should find exactly one user");
    assertEquals("alice.smith!", caseInsensitiveResult.getValue().get().get(0).getUsername(), "Matched username should be 'alice.smith!'");

    // Test for no matches.
    Result<List<User>> noMatchResult = db.searchByUsername("nonexistent_user");
    assertTrue(noMatchResult.succeeded(), "No match result should succeed");
    assertTrue(noMatchResult.getValue().orElseThrow().isEmpty(), "Should return an empty result for nonexistent user");

    // Validate error for null or empty input.
    Result<List<User>> nullInputResult = db.searchByUsername(null);
    assertTrue(nullInputResult.failed(), "Search with null input should fail");
    assertEquals("Search string cannot be null or empty.", nullInputResult.getErrorMessage(), "Error message should indicate invalid input");
  }
}
