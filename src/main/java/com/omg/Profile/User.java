package com.omg.Profile;

public class User {
  private String username;
  private String passwordHash;
  private String email;

  public String getUsername() {
    return username;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public String getEmail() {
    return email;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setPassword(String password) {
    this.passwordHash = Integer.toString(password.hashCode());
  }

  public void setEmail(String email) {
    this.email = email;
  }
}
