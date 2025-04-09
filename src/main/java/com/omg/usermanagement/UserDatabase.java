package com.omg.usermanagement;

import com.omg.profile.User;
import com.omg.types.Result;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * UserDatabase class provides functionality to manage users in a thread-safe,
 * singleton manner. It supports adding, retrieving, updating, and deleting
 * users while ensuring proper synchronization.
 */
public class UserDatabase
{
  private static final ConcurrentHashMap<String, User> m_UserMap = new ConcurrentHashMap<>();
  private static final ReentrantLock                   m_Lock    = new ReentrantLock();
  private static UserDatabase                          m_Instance;

  /**
   * Private constructor to enforce Singleton pattern.
   */
  private UserDatabase()
  {
  }

  /**
   * Retrieves the singleton instance of UserDatabase.
   *
   * @return The singleton instance of UserDatabase.
   */
  public static UserDatabase getInstance()
  {
    if (m_Instance == null)
    {
      synchronized (UserDatabase.class)
      {
        if (m_Instance == null)
        {
          m_Instance = new UserDatabase();
        }
      }
    }
    return m_Instance;
  }

  /**
   * Retrieves a user by their username.
   *
   * @param sUsername The username of the user to retrieve.
   * @return A Result object containing the user if found, or an error message if
   *         not.
   */
  public Result<User> findByUsername(String sUsername)
  {
    if (sUsername == null || sUsername.isEmpty())
    {
      return Result.failure("Username cannot be null or empty.");
    }
    User user = m_UserMap.get(sUsername);
    if (user == null)
    {
      return Result.failure("User not found.");
    }
    return Result.success(user);
  }

  /**
   * Saves a user to the database.
   *
   * @param user The user object to save.
   * @return A Result indicating success or failure of the save operation.
   */
  public Result<Void> saveUser(User user)
  {
    if (user == null || user.getUsername() == null)
    {
      return Result.failure("User or username cannot be null.");
    }
    m_Lock.lock();
    try
    {
      if (m_UserMap.containsKey(user.getUsername()))
      {
        return Result.failure("Username already exists!");
      }
      m_UserMap.put(user.getUsername(), user);
      return Result.success();
    } finally
    {
      m_Lock.unlock();
    }
  }

  /**
   * Updates a user's username in the database.
   *
   * @param sOldUsername The current username of the user.
   * @param sNewUsername The new username to assign to the user.
   * @return A Result indicating success or failure of the update operation.
   */
  public Result<Void> updateUsername(String sOldUsername, String sNewUsername)
  {
    if (sOldUsername == null || sOldUsername.isEmpty() || sNewUsername == null || sNewUsername.isEmpty())
    {
      return Result.failure("Old username or new username cannot be null or empty.");
    }

    m_Lock.lock();
    try
    {
      User existingUser = m_UserMap.get(sOldUsername);
      if (existingUser == null)
      {
        return Result.failure("User with the old username not found.");
      }

      if (m_UserMap.containsKey(sNewUsername))
      {
        return Result.failure("The new username is already taken.");
      }

      // Update the username and hashmap key.
      m_UserMap.remove(sOldUsername);
      existingUser.setUsername(sNewUsername);
      m_UserMap.put(sNewUsername, existingUser);

      return Result.success();
    } finally
    {
      m_Lock.unlock();
    }
  }


  /**
   * Deletes a user from the database.
   *
   * @param sUsername The username of the user to delete.
   * @return A Result indicating success or failure of the deletion operation.
   */
  public Result<Void> deleteUser(String sUsername)
  {
    if (sUsername == null || sUsername.isEmpty())
    {
      return Result.failure("Username cannot be null or empty.");
    }
    m_Lock.lock();
    try
    {
      if (!m_UserMap.containsKey(sUsername))
      {
        return Result.failure("User not found.");
      }
      m_UserMap.remove(sUsername);
      return Result.success();
    } finally
    {
      m_Lock.unlock();
    }
  }

  /**
   * Retrieves all users currently in the database.
   *
   * @return A Result containing a collection of all users or an error if
   *         retrieval fails.
   */
  public Result<Collection<User>> getAllUsers()
  {
    return Result.success(m_UserMap.values());
  }

  /**
   * Checks if a user exists in the database.
   *
   * @param username The username to check for existence.
   * @return true if the user exists, false otherwise.
   */
  public boolean userExists(String username)
  {
    return m_UserMap.containsKey(username);
  }


  /**
   * Retrieves a list of users that match the search string
   *
   * @param sSearchString The username or part of the username to be retrieved
   * @return A Result object containing the list of users if matched, or an error message otherwise
   */
  public Result<List<User>> searchByUsername(String sSearchString)
  {
    if (sSearchString == null || sSearchString.isEmpty())
    {
      return Result.failure("Username cannot be null or empty.");
    }

    String normalizedSearchString = normalize(sSearchString);

    Result<Collection<User>> allUsers         = getAllUsers();
    List<User>               matchedUsernames = new ArrayList<>();

    System.out.println("Searching for: " + normalizedSearchString);
    System.out.println(allUsers.succeeded());

    if (allUsers.succeeded()){
      for (User user : allUsers.getValue().get()){
        String username = user.getUsername();
        String normalizedUsername = normalize(username);
        System.out.println("Checking: " + normalizedUsername);

        if (normalizedUsername.contains(normalizedSearchString)){
          User matchedUser = m_UserMap.get(username);
          matchedUsernames.add(matchedUser);
          System.out.println("Matched: " + matchedUsernames.size());
        }

      }
    } else {
      return Result.failure("User not found.");
    }
    return Result.success(matchedUsernames);
  }

  /**
   *
   * @param input search query to be normalized
   * @return normalized query
   */
  private String normalize(String input) {
    return input.toLowerCase().replaceAll("[^a-z0-9]", "");
  }

}
