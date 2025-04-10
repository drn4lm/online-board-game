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

  private com.omg.usermanagement.UserDatabase db;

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
    db = com.omg.usermanagement.UserDatabase.getInstance();

    // Clear all users before each test
    db.getAllUsers().getValue().ifPresent(users -> users.forEach(user -> db.deleteUser(user.getUsername())));
  }

  @Test
  void testSaveUserSuccess() {
    User user = createDummyUser("john_doe");
    Result<Void> result = db.saveUser(user);
    assertTrue(result.succeeded());
    assertTrue(db.userExists("john_doe"));
  }
}

