package com.omg.UserManagement;

import java.util.HashMap;
public class UserDatabase {

  HashMap<String, User> userMap = new HashMap<String, User>();

  public User findbyUsername(String username) {
    return User;
  }

  public void saveUsername(User user) {
    if (!userMap.containsKey(user.getusername())){
      userMap.put(user.getusername(), user);
      System.out.println("User added: " + user.getusername());
    } else {
      System.out.println("Username already exists!");
    }


  }

  public void update(User user) {
  }

}
