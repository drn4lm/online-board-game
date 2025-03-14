package com.omg.games.connect_four;

import java.util.Timer;

class Player {

  Integer playerID; // Integer ID number of the player
  String  playerName; // Username of the player
  Colour  colour; // Colour of the player
  Timer   timer;

  /**
   * Constructor for the player class
   *
   * @param playerID - The Integer ID number of the player
   * @param playerName - Username of the player
   * @param colour - Colour of the player
   */
  protected Player(int playerID, String playerName, Colour colour){
    this.playerID = playerID;
    this.playerName = playerName;
    this.colour = colour;
  }

  /**
   * Getter for the playerID variable
   *
   * @return playerID - the Integer ID number of the player
   */
  public Integer getPlayerID()
  {
    return playerID;
  }

  /**
   * Getter for the playerName variable
   *
   * @return playerName - the username of the player
   */
  public String getPlayerName()
  {
    return playerName;
  }

  /**
   * Getter for the colour variable
   *
   * @return colour - the colour assigned to the player
   */
  public Colour getColour()
  {
    return colour;
  }

  /**
   * Setter for the colour variable
   *
   * @param colour - the colour that will be assigned to the player
   */
  public void setColour(Colour colour)
  {
    this.colour = colour;
  }
}
