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

}
