package com.omg.profile;

public class User
{
  private String username;
  private String passwordHash;
  private String email;

  /**
   * Returns the username of the user.
   *
   * @return the username
   */
  public String getUsername()
  {
    return username;
  }

  /**
   * Returns the hashed password of the user.
   *
   * @return the hashed password
   */
  public String getPasswordHash()
  {
    return passwordHash;
  }

  /**
   * Returns the email address of the user.
   *
   * @return the email address
   */
  public String getEmail()
  {
    return email;
  }

  /**
   * Sets the username of the user.
   *
   * @param username the username to set
   */
  public void setUsername(String username)
  {
    this.username = username;
  }

  /**
   * Sets the password of the user.
   *
   * @param password the plaintext password to set
   */
  public void setPassword(String password)
  {
    this.passwordHash = password; // Temp, may need to change
  }

  /**
   * Sets the email address of the user.
   *
   * @param email the email address to set
   */
  public void setEmail(String email)
  {
    this.email = email;
  }
}
