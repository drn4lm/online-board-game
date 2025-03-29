package com.omg.UserManagement;
import java.util.Map;

/**
 * ProfileService handles user profile-related operations such as
 * retrieving, updating, and deleting user information.
 * It acts as an interface between the application logic and the user database.
 */
public class ProfileService {

  // Reference to the user database that stores all user records
  private final UserDatabase userDatabase;

  /**
   * Constructor to initialize ProfileService with a given UserDatabase.
   * @param userDatabase The database instance to perform operations on.
   */
  public ProfileService(UserDatabase userDatabase) {
    this.userDatabase = userDatabase;
  }

  /**
   * Retrieves the user profile based on the provided username.
   * @param username The username of the user whose profile is to be retrieved.
   * @return The User object if found, otherwise null.
   */
  public User getProfile(String username) {
    return userDatabase.findbyUsername(username);
  }}