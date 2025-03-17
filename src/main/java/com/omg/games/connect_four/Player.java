package com.omg.games.connect_four;

import java.util.Timer;

class Player {

  private Integer playerID; // Integer ID number of the player
  private String  playerName; // Username of the player
  private Colour  colour; // Colour of the player
  Timer timer;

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
  protected Integer getPlayerID()
  {
    return playerID;
  }

  /**
   * Getter for the playerName variable
   *
   * @return playerName - the username of the player
   */
  protected String getPlayerName()
  {
    return playerName;
  }

  /**
   * Getter for the colour variable
   *
   * @return colour - the colour assigned to the player
   */
  protected Colour getColour()
  {
    return colour;
  }

  /**
   * Setter for the colour variable
   *
   * @param colour - the colour that will be assigned to the player
   */
  protected void setColour(Colour colour)
  {
    this.colour = colour;
  }

  /**
   * End the game and give the forfeiting player a loss
   *
   * @return GameStatus.RED_WON if black forfeited, GameStatus.BLACK_WON otherwise
   */
  protected GameStatus forfeitGame(){
    if(getColour() == Colour.BLACK) {
      return GameStatus.RED_WON;
    }
    else{
      return GameStatus.BLACK_WON;
    }
  }
}