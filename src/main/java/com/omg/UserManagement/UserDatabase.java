package com.omg.UserManagement;

import java.util.HashSet;

public class UserDatabase {
  HashSet<String> username = new HashSet<>();

  public void addUsername(String user) {
    username.add(user);
  }
  public User findbyUsername(String username) {
    return User;
  }

  public void save(User user) {
  }

  public void update(User user) {
  }

}
