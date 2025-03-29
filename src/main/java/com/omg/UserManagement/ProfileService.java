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
  }

  /**
     Updates the profile information of a user based on a map of updated values.
     Fields that can be updated include: email, password, and username.
     @param username The current username of the user whose profile is being updated.
     @param updates A map of field names (e.g. "email") to their new values.*/
  public void updateProfile(String username, Map<String, Object> updates) {
      User user = userDatabase.findbyUsername(username);
      if (user == null) {
          System.out.println("User not found!"); //Exit if user not found in database
          return;
        }
      if (updates.containsKey("email")) {
          user.setEmail((String) updates.get("email")); //update email if provided
        }
      if (updates.containsKey("password")) {
          user.setPassword((String) updates.get("password")); //Update password if provided
        }
      if (updates.containsKey("username")) {
          user.setUsername((String) updates.get("username")); //Update username if provided
        }
        userDatabase.update(user); //Updated user database
    }

  /**
   * Deletes the user profile from the system.
   * Currently a placeholder, since the actual delete functionality
   * needs to be implemented inside the UserDatabase class.
   *
   * @param username The username of the profile to delete.
   */
  public void deleteProfile(String username)
  {
    // Placeholder: delete method not yet implemented in UserDatabase
    System.out.println("Delete not implemented yet.");
  }

}