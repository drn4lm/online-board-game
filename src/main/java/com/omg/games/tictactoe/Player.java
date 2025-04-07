package com.omg.games.tictactoe;

import com.omg.gameframework.GameTimer;

public class Player {
  final private Integer playerID; // Integer ID number of the player
  final private String playerName; // Username of the player
  final private Marker marker; // Colour of the player
  GameTimer timer;

  /**
   * Constructor for the player class
   *
   * @param playerID - The Integer ID number of the player
   * @param playerName - Username of the player
   * @param marker - Symbol of the player
   * @param timeLimitInSeconds - the allotted time for the player to make all their moves in
   */
  public Player(Integer playerID, String playerName, Marker marker, int timeLimitInSeconds) {
    this.playerID = playerID;
    this.playerName = playerName;
    this.marker = marker;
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
  protected Marker getMarker()
  {
    return marker;
  }


  public boolean makeMove(int row, int column, Board board){
    Move move = new Move(row, column, getMarker());
    // Check if board is empty at specified cell
    if(board.getCell(row, column).isEmpty())
    {
      // Make move at cell
      board.markCell(move);
      return true;
    }
    // Cell was occupied
    return false;
  }

  /**
   * End the game and give the forfeiting player a loss
   *
   * @return GameState.O_FORFEIT if O forfeited, GameState.X_FORFEIT otherwise
   */
  protected GameState forfeitGame(){
    if(getMarker() == Marker.X) {
      return GameState.X_FORFEIT;
    }
    else{
      return GameState.O_FORFEIT;
    }
  }

  /**
   * Set the game status to give the player who ran out of time a loss
   *
   * @return x_TIME_UP if X player ran out of time, O_TIME_UP otherwise
   */
  protected GameState timeUp()
  {
    if (getMarker() == Marker.X)
    {
      return GameState.X_TIME_UP;
    } else
    {
      return GameState.O_TIME_UP;
    }
  }
}
