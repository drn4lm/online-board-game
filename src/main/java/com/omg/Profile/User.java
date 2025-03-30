package com.omg.profile;

/**
 * The User class represents a user profile containing a username, hashed
 * password, and an optional email address.
 */
public class User
{
  private String m_sUsername;
  private String m_sPasswordHash;
  private String m_sEmail;

  /**
   * Constructs a new User instance with the specified username and password hash.
   * The email address is initialized to an empty string.
   *
   * @param sUsername     The username of the user.
   * @param sPasswordHash The hashed password of the user.
   */
  public User(String sUsername, String sPasswordHash)
  {
    m_sUsername     = sUsername;
    m_sPasswordHash = sPasswordHash;
    m_sEmail        = "";           // Default email is an empty string.
  }

  /**
   * Constructs a new User instance with the specified username, password hash,
   * and email address.
   *
   * @param sUsername     The username of the user.
   * @param sPasswordHash The hashed password of the user.
   * @param sEmail        The email address of the user.
   */
  public User(String sUsername, String sPasswordHash, String sEmail)
  {
    m_sUsername     = sUsername;
    m_sPasswordHash = sPasswordHash;
    m_sEmail        = sEmail;
  }

  /**
   * Retrieves the username of the user.
   *
   * @return The username of the user.
   */
  public String getUsername()
  {
    return m_sUsername;
  }

  /**
   * Retrieves the hashed password of the user.
   *
   * @return The hashed password of the user.
   */
  public String getPasswordHash()
  {
    return m_sPasswordHash;
  }

  /**
   * Retrieves the email address of the user.
   *
   * @return The email address of the user. Returns an empty string if no email is
   *         set.
   */
  public String getEmail()
  {
    return m_sEmail;
  }

  /**
   * Updates the username of the user.
   *
   * @param sUsername The new username to set for the user.
   */
  public void setUsername(String sUsername)
  {
    m_sUsername = sUsername;
  }

  /**
   * Updates the hashed password of the user.
   *
   * @param sPasswordHash The new hashed password to set for the user.
   */
  public void setPassword(String sPasswordHash)
  {
    m_sPasswordHash = sPasswordHash;
  }

  /**
   * Updates the email address of the user.
   *
   * @param sEmail The new email address to set for the user.
   */
  public void setEmail(String sEmail)
  {
    m_sEmail = sEmail;
  }
}
