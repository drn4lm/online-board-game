package com.omg.usermanagement;

import com.omg.profile.Region;
import com.omg.profile.User;
import com.omg.types.Result;
import org.junit.jupiter.api.*;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserDatabaseTest {

  private UserDatabase db;

  private User createDummyUser(String username) {
    return new User(
      username,
      "hashedPassword123",
      "salt123",
      username + "@example.com",
      Optional.of("Test User"),
      Region.NORTH_AMERICA,
      Instant.now(),
      "defaultIcon.png"
    );
  }

  @BeforeEach
  void setUp() {
    db = UserDatabase.getInstance();
    db.getAllUsers().getValue().ifPresent(users -> users.forEach(user -> db.deleteUser(user.getUsername())));
  }

  @Test
  void testSaveUserSuccess() {
    User user = createDummyUser("john_doe");
    Result<Void> result = db.saveUser(user);
    assertTrue(result.succeeded());
    assertTrue(db.userExists("john_doe"));
  }

  @Test
  void testSaveUserDuplicateUsername() {
    User user1 = createDummyUser("alice");
    User user2 = createDummyUser("alice");

    db.saveUser(user1);
    Result<Void> result = db.saveUser(user2);

    assertTrue(result.failed());
    assertEquals("Username already exists!", result.getErrorMessage());
  }

  @Test
  void testFindByUsernameSuccess() {
    User user = createDummyUser("bob");
    db.saveUser(user);

    Result<User> result = db.findByUsername("bob");

    assertTrue(result.succeeded());
    assertEquals("bob", result.getValue().get().getUsername());
  }

  @Test
  void testFindByUsernameNotFound() {
    Result<User> result = db.findByUsername("nonexistent");
    assertTrue(result.failed());
    assertEquals("User not found.", result.getErrorMessage());
  }

  @Test
  void testUpdateUsernameSuccess() {
    User user = createDummyUser("charlie");
    db.saveUser(user);

    Result<Void> result = db.updateUsername("charlie", "charlie_new");

    assertTrue(result.succeeded());
    assertFalse(db.userExists("charlie"));
    assertTrue(db.userExists("charlie_new"));
  }

  @Test
  void testUpdateUsernameUserNotFound() {
    Result<Void> result = db.updateUsername("ghost", "ghost_new");
    assertTrue(result.failed());
    assertEquals("User with the old username not found.", result.getErrorMessage());
  }

  @Test
  void testUpdateUsernameAlreadyTaken() {
    db.saveUser(createDummyUser("dave"));
    db.saveUser(createDummyUser("dave2"));

    Result<Void> result = db.updateUsername("dave", "dave2");

    assertTrue(result.failed());
    assertEquals("The new username is already taken.", result.getErrorMessage());
  }

  @Test
  void testDeleteUserSuccess() {
    User user = createDummyUser("erin");
    db.saveUser(user);

    Result<Void> result = db.deleteUser("erin");

    assertTrue(result.succeeded());
    assertFalse(db.userExists("erin"));
  }

  @Test
  void testDeleteUserNotFound() {
    Result<Void> result = db.deleteUser("nobody");
    assertTrue(result.failed());
    assertEquals("User not found.", result.getErrorMessage());
  }

  @Test
  void testGetAllUsers() {
    db.saveUser(createDummyUser("user1"));
    db.saveUser(createDummyUser("user2"));

    Result<Collection<User>> result = db.getAllUsers();

    assertTrue(result.succeeded());
    assertEquals(2, result.getValue().get().size());
  }

  @Test
  void testUserExists() {
    db.saveUser(createDummyUser("zack"));
    assertTrue(db.userExists("zack"));
    assertFalse(db.userExists("zoe"));
  }
}










