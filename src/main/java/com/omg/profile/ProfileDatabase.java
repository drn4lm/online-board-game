package com.omg.profile;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

public class ProfileDatabase
{
  protected static Result<Void> saveProfile()
  {
    return Result.failure("not implemented");
  }

  private static final ConcurrentHashMap<String, Object> m_ProfileMap = new ConcurrentHashMap<>();
  private static final ReentrantLock                     m_Lock       = new ReentrantLock();
  private static ProfileDatabase                         m_Instance;

  /**
   * Private constructor to enforce Singleton pattern.
   */
  private ProfileDatabase()
  {
  }

  /**
   * Retrieves the singleton instance of UserDatabase.
   *
   * @return The singleton instance of UserDatabase.
   */
  public static ProfileDatabase getInstance()
  {
    if (m_Instance == null)
    {
      synchronized (UserDatabase.class)
      {
        if (m_Instance == null)
        {
          m_Instance = new ProfileDatabase();
        }
      }
    }
    return m_Instance;
  }
}
