package com.omg.usermanagement;

import com.omg.types.Result;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class UserDatabase {
  private static final Map<String, User> usermap = new HashMap();

  /**
   * Searches for a user using their username
   * @param username
   * @return User
   * TODO: Add result api to error
   */
  public User findbyUsername(String username) {
    if (usermap.containsKey(username)) {
      return usermap.get(username);
    }
      else{
        return null;
    }
  }

  /**
   * Saves a new user along with their username to the database
   * @param user
   * TODO: Change return Statements to Results API
   * TODO: Switch sout to Log.{info, warn, error} (sMessage)
   */
  public synchronized Result<Void> saveUser(User user) {
    if (!usermap.containsKey(user.getusername())){
      usermap.put(user.getusername(), user);
      System.out.println("User added: " + user.getusername());
    } else {
      System.out.println("Username already exists!");
    }


  }

  /**
   * Updates a user's username if wanted
   * Reflects new changes in the database
   * @param updatedUser
   * TODO: Change return/throw Statements to Results API
   */
  public void updateUsername(User updatedUser)
  {
    if (updatedUser == null || updatedUser.getUsername() == null)
      return;

    User existingUser = usermap.get(updatedUser.getUsername());

    if (existingUser == null)
      return;

    String newUsername     = updatedUser.getUsername();
    String currentUsername = existingUser.getUsername();

    if (!newUsername.equals(currentUsername))
    {
      if (usermap.containsKey(newUsername))
      {
        throw new IllegalArgumentException("Username already taken.");
      }

      usermap.remove(currentUsername);
      existingUser.setUsername(newUsername);
      usermap.put(newUsername, existingUser);
    }
  }

  /**
   * Updates a user's password if wanted
   * Reflects new changes in the database
   * @param updatedUser
   * TODO: Change return statements to result API
   * TODO: Add way to make sure password isnt the same already
   */
  public void updatePasswordHash(User updatedUser) {
    if (updatedUser == null || updatedUser.getPasswordHash() == null)
      return;

    User existingUser = usermap.get(updatedUser.getUsername());

    if (existingUser == null)
      return;

    String newPasswordHash = updatedUser.getPasswordHash();
    String currentPasswordHash = existingUser.getPasswordHash();

    if (updatedUser.getPasswordHash() != null) {
      existingUser.setPassword(updatedUser.getPasswordHash());
    }
  }

  /**
   * Updates a user's email if wanted
   * Reflects new changes in the database
   * @param updatedUser
   * TODO: Change return statements to result API
   * TODO: Find a way to not allow the same email on multiple Users or use the same email
   */
  public void updateEmail(User updatedUser) {
    if (updatedUser == null || updatedUser.getEmail() == null)
      return;

    User existingUser = usermap.get(updatedUser.getUsername());

    if (existingUser == null)
      return;

    String newEmail = updatedUser.getEmail();
    String currentEmail = existingUser.getEmail();

    if (updatedUser.getEmail() != null) {
      existingUser.setEmail(updatedUser.getEmail());
    }
  }

  /**
   * Deletes a User from the database
   * @param username
   * @return
   * TODO: Add result API to success and failure
   */
  public synchronized Result<Void> deleteUser(String username) {
    if (usermap.containsKey(username)) {
      usermap.remove(username);
    }
  }

  /**
   * Gives a collection of all users currently in the database
   * @return
   * TODO: Add result API to success and failure
   */
  public Result<Collection<User>> getAllUsers() {
  }

  /**
   * Bool check to see if a user exists in the database
   * @param username
   * @return true/false
   */
  public boolean userExists(String username) {
    return usermap.containsKey(username);
  }
}
