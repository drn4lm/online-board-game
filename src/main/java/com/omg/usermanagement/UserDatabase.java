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

  // Cache for advanced fuzzy search by username.
  // The key is the normalized search query; the value is the list of users that
  // matched.
  private static final ConcurrentHashMap<String, List<User>> m_SearchCache = new ConcurrentHashMap<>();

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

      // Invalidate search cache since data has changed.
      invalidateSearchCache();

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

      // Invalidate search cache since data has changed.
      invalidateSearchCache();

      return Result.success();
    } finally
    {
      m_Lock.unlock();
    }
  }

  /**
   * Updates a user's email address in the database.
   *
   * @param sUsername The current username of the user.
   * @param sNewEmailAddress The new email address to assign to the user.
   * @return A Result indicating success or failure of the update operation.
   */
  public Result<Void> updateEmailAddress(String sUsername, String sNewEmailAddress)
  {
    if (sUsername == null || sUsername.isEmpty() || sNewEmailAddress == null || sNewEmailAddress.isEmpty())
    {
      return Result.failure("Username or new email address cannot be null or empty.");
    }

    m_Lock.lock();
    try
    {
      User existingUser = m_UserMap.get(sUsername);
      if (existingUser == null)
      {
        return Result.failure("User not found.");
      }

      // Update the email address
      existingUser.setEmail(sNewEmailAddress);

      // Invalidate search cache since data has changed.
      invalidateSearchCache();

      return Result.success();
    } finally
    {
      m_Lock.unlock();
    }
  }

  /**
   * Updates a user's profile icon in the database.
   *
   * @param sUsername The current username of the user.
   * @param sNewProfileIcon The new profile icon to assign to the user.
   * @return A Result indicating success or failure of the update operation.
   */
  public Result<Void> updateProfileIcon(String sUsername, String sNewProfileIcon)
  {
    if (sUsername == null || sUsername.isEmpty() || sNewProfileIcon == null || sNewProfileIcon.isEmpty())
    {
      return Result.failure("Username or new profile icon cannot be null or empty.");
    }

    m_Lock.lock();
    try
    {
      User existingUser = m_UserMap.get(sUsername);
      if (existingUser == null)
      {
        return Result.failure("User not found.");
      }

      // Update the profile icon
      existingUser.setProfileIcon(sNewProfileIcon);

      // Invalidate search cache since data has changed.
      invalidateSearchCache();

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

      // Invalidate search cache since data has changed.
      invalidateSearchCache();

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
   * Retrieves a list of users that fuzzy-match the search query by leveraging the
   * usernames stored in the map. Instead of using regex, this implementation
   * checks if every character of the normalized search query appears, in order,
   * within the normalized username.
   *
   * @param sSearchString The search query (username or part of the username).
   * @return A Result object containing the list of matched users, or an error
   *         message if the search string is null or empty.
   */
  public Result<List<User>> searchByUsername(String sSearchString)
  {
    if (sSearchString == null || sSearchString.isEmpty())
    {
      return Result.failure("Search string cannot be null or empty.");
    }

    // Normalize the search query.
    String sNormalizedSearchString = normalize(sSearchString);

    // Check the cache first.
    if (m_SearchCache.containsKey(sNormalizedSearchString))
    {
      // Return a new list to preserve immutability.
      return Result.success(new ArrayList<>(m_SearchCache.get(sNormalizedSearchString)));
    }

    List<User> matchedUsers = new ArrayList<>();

    // Iterate over the keys in the map (usernames) directly.
    for (String sUsername : m_UserMap.keySet())
    {
      // Normalize the current username.
      String sNormalizedUsername = normalize(sUsername);
      if (isSubsequenceMatch(sNormalizedUsername, sNormalizedSearchString))
      {
        matchedUsers.add(m_UserMap.get(sUsername));
      }
    }

    // Cache the result for this normalized query.
    m_SearchCache.put(sNormalizedSearchString, matchedUsers);

    return Result.success(matchedUsers);
  }

  /**
   * Checks whether the normalized search query is a subsequence of the normalized
   * username.
   *
   * For example, the search query "jm" will match "johnmiller" because 'j' and
   * 'm' appear in order.
   *
   * @param sNormalizedUsername The normalized username.
   * @param sNormalizedQuery    The normalized search query.
   * @return true if sNormalizedQuery is a subsequence of sNormalizedUsername;
   *         false otherwise.
   */
  private boolean isSubsequenceMatch(String sNormalizedUsername, String sNormalizedQuery)
  {
    int i = 0, j = 0;
    while (i < sNormalizedUsername.length() && j < sNormalizedQuery.length())
    {
      if (sNormalizedUsername.charAt(i) == sNormalizedQuery.charAt(j))
      {
        ++j;
      }
      ++i;
    }
    return j == sNormalizedQuery.length();
  }

  /**
   * Normalizes a string by converting it to lowercase and removing all
   * non-alphanumeric characters.
   *
   * @param sInput The input string.
   * @return The normalized string.
   */
  private String normalize(String sInput)
  {
    return sInput.toLowerCase().replaceAll("[^a-z0-9]", "");
  }

  /**
   * Clears the search cache. This method is called whenever the underlying user
   * database is modified (adding, updating, or deleting a user) to ensure that
   * subsequent searches reflect the current data.
   */
  private void invalidateSearchCache()
  {
    m_SearchCache.clear();
  }
}
