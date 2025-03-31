package com.omg.profile;
import java.util.Random;

public class ProfileIcon
{

  String[] defaultIcons = {"icon1.png", "icon2.png", "icon3.png", "icon4.png"};
  String currentIcon;

  public String assignDefaultIcon(){
    Random randomIcon = new Random();
    int icon = randomIcon.nextInt(defaultIcons.length);
    return defaultIcons[icon];
  }

  public void chooseCustomIcon(String customIcon){
    //set it
  }


}
