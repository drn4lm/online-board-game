package com.omg.profile;

public class User
{
  private String m_sUsername;
  private String m_sPasswordHash;
  private String m_sEmail;

  public User(String sUsername, String sPasswordHash)
  {
    m_sUsername     = sUsername;
    m_sPasswordHash = sPasswordHash;
    m_sEmail        = "";
  }

  /**
   * Returns the username of the user.
   *
   * @return the username
   */
  public String getUsername()
  {
    return m_sUsername;
  }

  /**
   * Returns the hashed password of the user.
   *
   * @return the hashed password
   */
  public String getPasswordHash()
  {
    return m_sPasswordHash;
  }

  /**
   * Returns the email address of the user.
   *
   * @return the email address
   */
  public String getEmail()
  {
    return m_sEmail;
  }

  /**
   * Sets the username of the user.
   *
   * @param sUsername the username to set
   */
  public void setUsername(String sUsername)
  {
    m_sUsername = sUsername;
  }

  /**
   * Sets the password of the user.
   *
   * @param sPasswordHash the plaintext password to set
   */
  public void setPassword(String sPasswordHash)
  {
    m_sPasswordHash = sPasswordHash;
  }

  /**
   * Sets the email address of the user.
   *
   * @param sEmail the email address to set
   */
  public void setEmail(String sEmail)
  {
    m_sEmail = sEmail;
  }
}
