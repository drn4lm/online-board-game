package com.omg.UserManagement;

import java.util.HashMap;
import java.util.Map;

public class UserDatabase {
  private static final Map<String, User> usermap = new HashMap();

  /**
   * Searches for a user using their username
   * @param username
   * @return User
   */
  public User findbyUsername(String username) {
    return usermap.get(username);
  }

  /**
   * Saves a new user along with their username to the database
   * @param user
   */
  public void saveUsername(User user) {
    if (!usermap.containsKey(user.getusername())){
      usermap.put(user.getusername(), user);
      System.out.println("User added: " + user.getusername());
    } else {
      System.out.println("Username already exists!");
    }


  }

  /**
   * Updates a user's username/password/email if wanted
   * Reflects new changes in the database
   * @param updatedUser
   */
  public void update(User updatedUser) {
    if (updatedUser == null || updatedUser.getUsername() == null)
      return;

    User existingUser = usermap.get(updatedUser.getUsername());

    if (existingUser == null)
      return;

    String newUsername = updatedUser.getUsername();
    String currentUsername = existingUser.getUsername();

    if (!newUsername.equals(currentUsername)) {
      if (usermap.containsKey(newUsername)) {
        throw new IllegalArgumentException("Username already taken.");
      }

      usermap.remove(currentUsername);
      existingUser.setUsername(newUsername);
      usermap.put(newUsername, existingUser);
    }

    if (updatedUser.getPasswordHash() != null) {
      existingUser.setPassword(updatedUser.getPasswordHash());
    }

    if (updatedUser.getEmail() != null) {
      existingUser.setEmail(updatedUser.getEmail());
    }
  }

}
