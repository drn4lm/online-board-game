package com.omg.profile;

import java.util.Random;

/**
 * Publicly available profile icons associated with a profile.
 *
 * @version 1.0.0
 */
public class ProfileIcon
{
  public static final String[] defaultIcons = {
    "assets/images/temp profile picture.png",
    "assets/images/profile picture penguin.png",
    "assets/images/profile_picture_crocodile.png",
    "assets/images/profile_picture_dog.png",
    "assets/images/profile_picture_giraffe.png",
    "assets/images/profile_picture_lion.png",
    "assets/images/profile_picture_panda.png",
    "assets/images/profile_picture_panda_2.png",
    "assets/images/profile_picture_penguin.png",
    "assets/images/profile_picture_tiger.png",
    "assets/images/profile_picture_wolf.png",
  };

  /**
   * This function picks a random icon from the default icon array
   * @return a string with the source icon image
   */
  public static String assignDefaultIcon(){
    Random randomIcon = new Random();
    int    icon       = randomIcon.nextInt(defaultIcons.length);
    return defaultIcons[icon];
  }

}
