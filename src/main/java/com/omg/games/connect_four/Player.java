package com.omg.games.connect_four;

import com.omg.gameframework.GameTimer;

import java.util.Timer;

class Player {

  private Integer playerID; // Integer ID number of the player
  private String  playerName; // Username of the player
  private Colour colour; // Colour of the player
  GameTimer timer;

  /**
   * Constructor for the player class
   *
   * @param playerID - The Integer ID number of the player
   * @param playerName - Username of the player
   * @param colour - Colour of the player
   */
  protected Player(int playerID, String playerName, Colour colour, int timeLimitInSeconds){
    this.playerID = playerID;
    this.playerName = playerName;
    this.colour = colour;
    timer = new GameTimer(timeLimitInSeconds);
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
   *
   *
   * @param column - the column that the player selected to drop their checker into
   * @param connectFourBoard - the board that the game is played with
   *
   * @return true if the checker was dropped, false if the column selected was full
   */
  protected boolean dropChecker(int column, ConnectFourBoard connectFourBoard){
    // Return false if checker cannot be placed in the selected column
    if(!connectFourBoard.checkValidColumn(column)) {
      return false;
    }
    else {
      Checker checker = new Checker(getColour());
      connectFourBoard.findEmptyCellInColumn(column).setChecker(checker);
    }
    return true;
  }

  /**
   * End the game and give the forfeiting player a loss
   *
   * @return GameStatus.RED_FORFEIT if red forfeited, GameStatus.BLACK_FORFEIT otherwise
   */
  protected GameStatus forfeitGame(){
    if(getColour() == Colour.BLACK) {
      return GameStatus.BLACK_FORFEIT;
    }
    else{
      return GameStatus.RED_FORFEIT;
    }
  }

  /**
   * Set the game status to give the player who ran out of time a loss
   *
   * @return BLACK_TIME_UP if black player ran out of time, RED_TIME_UP otherwise
   */
  protected GameStatus timeUp()
  {
    if (getColour() == Colour.BLACK)
    {
      return GameStatus.BLACK_TIME_UP;
    } else
    {
      return GameStatus.RED_TIME_UP;
    }
  }
}