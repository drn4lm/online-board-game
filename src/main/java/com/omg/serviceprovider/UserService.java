package com.omg.serviceprovider;

import java.util.Optional;

import com.omg.profile.User;

/**
 * A singleton class that manages the User instance and provides centralized
 * access to it. This service ensures that the User instance is available
 * throughout the application lifecycle.
 *
 * @version 1.0.0
 */
public class UserService extends AbstractServiceProvider
{
  // Static instance of UserService (singleton).
  private static UserService m_Instance;

  // The User instance managed by this service.
  private static Optional<User> m_User;

  /**
   * Private constructor to prevent direct instantiation. This ensures the
   * singleton pattern and registers the instance with the ServiceProvider.
   */
  private UserService()
  {
    super(false);

    m_User = Optional.empty();
  }

  /**
   * Returns the singleton instance of UserService. If the instance does not
   * exist, it is created.
   *
   * @return The singleton instance of UserService.
   */
  static synchronized UserService getInstance()
  {
    if (m_Instance == null)
    {
      m_Instance = new UserService();
    }
    return m_Instance;
  }

  /**
   * Sets the User instance to be managed by this service.
   *
   * @param user The User instance to manage.
   */
  public void setUser(User user)
  {
    m_User = Optional.of(user);
  }

  /**
   * Retrieves the User instance managed by this service.
   *
   * @return The User instance, or {@code null} if no User is set.
   */
  public Optional<User> getUser()
  {
    return m_User;
  }
}
