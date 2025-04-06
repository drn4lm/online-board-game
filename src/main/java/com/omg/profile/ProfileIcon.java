package com.omg.profile;

import java.util.Random;

public class ProfileIcon
{
  String[] defaultIcons = {
    "assets/images/profile_picture_wolf.png",
    "assets/images/temp profile picture.png",
    "assets/images/profile picture penguin.png"
  };

  public String assignDefaultIcon(){
    Random randomIcon = new Random();
    int    icon       = randomIcon.nextInt(defaultIcons.length);
    return defaultIcons[icon];
  }

}
