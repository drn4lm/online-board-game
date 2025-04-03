package com.omg.profile;

import javafx.util.Pair;
import java.util.ArrayList;
import java.util.List;

/**
 * The User class represents a user profile containing a username, hashed
 * password, an email, and security questions for account recovery.
 */
public class User
{
  private        String m_sUsername;
  private static String m_sPasswordHash;
  private        String m_sEmail;

  private List<Pair<String, String>> m_SecurityQuestions;

  /**
   * Constructs a new User with a username and password hash. Sets email to an
   * empty string and initializes no security questions.
   *
   * @param sUsername     the username.
   * @param sPasswordHash the hashed password.
   */
  public User(String sUsername, String sPasswordHash)
  {
    m_sUsername         = sUsername;
    m_sPasswordHash     = sPasswordHash;
    m_sEmail            = "";
    m_SecurityQuestions = new ArrayList<>();
  }

  /**
   * Constructs a new User with username, password hash, and email.
   *
   * @param sUsername     the username.
   * @param sPasswordHash the hashed password.
   * @param sEmail        the email address.
   */
  public User(String sUsername, String sPasswordHash, String sEmail)
  {
    m_sUsername         = sUsername;
    m_sPasswordHash     = sPasswordHash;
    m_sEmail            = sEmail;
    m_SecurityQuestions = new ArrayList<>();
  }

  /**
   * Returns the username of the user.
   *
   * @return the username.
   */
  public String getUsername()
  {
    return m_sUsername;
  }

  /**
   * Returns the hashed password of the user.
   *
   * @return the hashed password.
   */
  public String getPasswordHash()
  {
    return m_sPasswordHash;
  }

  /**
   * Returns the email address of the user.
   *
   * @return the email address.
   */
  public String getEmail()
  {
    return m_sEmail;
  }

  /**
   * Sets the username of the user.
   *
   * @param sUsername the new username.
   */
  public void setUsername(String sUsername)
  {
    m_sUsername = sUsername;
  }

  /**
   * Sets the user's password hash.
   *
   * @param sPasswordHash the new hashed password.
   */
  public static void setPassword(String sPasswordHash)
  {
    m_sPasswordHash = sPasswordHash;
  }

  /**
   * Sets the email address of the user.
   *
   * @param sEmail the new email address.
   */
  public void setEmail(String sEmail)
  {
    m_sEmail = sEmail;
  }

  /**
   * Retrieves the list of security question–answer pairs.
   *
   * @return a list of pairs, where each pair contains a security question and its
   *         corresponding answer.
   */
  public List<Pair<String, String>> getSecurityQA()
  {
    return m_SecurityQuestions;
  }

  /**
   * Sets the security questions and answers.
   *
   * @param securityQA a list of question–answer pairs.
   */
  public void setSecurityQA(List<Pair<String, String>> securityQA)
  {
    m_SecurityQuestions = securityQA;
  }

  /**
   * Adds a security question and its corresponding answer.
   *
   * @param sQuestion the security question.
   * @param sAnswer   the answer to the security question.
   */
  public void addSecurityQA(String sQuestion, String sAnswer)
  {
    m_SecurityQuestions.add(new Pair<>(sQuestion, sAnswer));
  }
}
