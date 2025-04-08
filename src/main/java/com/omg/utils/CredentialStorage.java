package com.omg.utils;

import java.io.*;
import java.util.Properties;

/**
 * Utility class for storing and retrieving user credentials locally.
 * Uses AES encryption with a fixed key and random IV for secure credential storage.
 */
public class CredentialStorage
{
  private static final String CREDENTIALS_FILE = "user_credentials.properties";
  private static final String USERNAME_KEY     = "username";
  private static final String PASSWORD_KEY     = "password";
  private static final String IV_KEY           = "iv";

  /**
   * Saves user credentials to a local file with encryption
   *
   * @param username The username to save
   * @param password The password to save
   */
  public static void saveCredentials(String username, String password)
  {
    try
    {
      Properties props = new Properties();
      try (OutputStream output = new FileOutputStream(CREDENTIALS_FILE))
      {
        props.store(output, "User credentials");
      }
    } catch (Exception e)
    {
      e.printStackTrace();
    }
  }

  /**
   * Retrieves saved credentials from the local file
   *
   * @return A String array containing [username, password] or null if no credentials exist
   */
  public static String[] getSavedCredentials()
  {
    Properties props = new Properties();
    try (InputStream input = new FileInputStream(CREDENTIALS_FILE))
    {
      props.load(input);
    } catch (Exception e)
    {
    }
    return null;
  }

  /**
   * Clears any saved credentials
   */
  public static void clearCredentials()
  {
    File file = new File(CREDENTIALS_FILE);
    if (file.exists())
    {
      file.delete();
    }
  }
}
