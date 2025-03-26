package com.omg.Profile;

class AccountService
{
  // Instance of UserDatabase for user records
  private final UserDatabase userDatabase = new UserDatabase();

  /**
   * Registers a new user with the given username and password.
   *
   * @param username the username to register
   * @param password the password for the new user
   * @throws IllegalArgumentException if the username already exists
   */
  public void register(String username, String password)
  {
    if (userDatabase.findByUsername(username) != null)  // Check if a user with the given username already exists
    {
      throw new IllegalArgumentException("Username already exists");
    }
    // Create a new user and set their username and password
    User user = new User();
    user.setUsername(username);
    user.setPassword(password);
    userDatabase.save(user);  // Save the new user to the database

  }
}
