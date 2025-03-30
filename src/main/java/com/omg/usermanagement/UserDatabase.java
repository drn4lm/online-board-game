package com.omg.usermanagement;

import com.omg.profile.User;
import com.omg.types.Result;

import java.util.Collection;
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
   * Updates a user's password hash in the database.
   *
   * @param updatedUser The user object containing the updated password hash.
   * @return A Result indicating success or failure of the update operation.
   */
  public Result<Void> updatePasswordHash(User updatedUser)
  {
    if (updatedUser == null || updatedUser.getPasswordHash() == null)
    {
      return Result.failure("Updated user or password hash cannot be null.");
    }
    User existingUser = m_UserMap.get(updatedUser.getUsername());
    if (existingUser == null)
    {
      return Result.failure("User not found.");
    }

    if (!updatedUser.getPasswordHash().equals(existingUser.getPasswordHash()))
    {
      existingUser.setPassword(updatedUser.getPasswordHash());
    }
    return Result.success();
  }

  /**
   * Updates a user's email in the database.
   *
   * @param updatedUser The user object containing the updated email address.
   * @return A Result indicating success or failure of the update operation.
   */
  public Result<Void> updateEmail(User updatedUser)
  {
    if (updatedUser == null || updatedUser.getEmail() == null)
    {
      return Result.failure("Updated user or email cannot be null.");
    }
    User existingUser = m_UserMap.get(updatedUser.getUsername());
    if (existingUser == null)
    {
      return Result.failure("User not found.");
    }

    if (!updatedUser.getEmail().equals(existingUser.getEmail()))
    {
      existingUser.setEmail(updatedUser.getEmail());
    }
    return Result.success();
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
}
