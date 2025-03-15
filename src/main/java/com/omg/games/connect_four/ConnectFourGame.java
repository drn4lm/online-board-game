package com.omg.games.connect_four;

import java.util.List;

public class ConnectFourGame {

  ConnectFourBoard connectFourBoard; // The board that the game is being played on
  GameStatus gameStatus; // The current status of the game
  Player currentPlayer; // The player whose turn it is currently
  List<Player> players; // A list containing the two players in the game

  public ConnectFourGame() {
    gameStatus = GameStatus.IN_PROGRESS;
    // Create game board
    // randomly select player colour
    // initialize players, put in player list
    // randomly select player to go first
    // initialize current player
  }

  /**
   * Getter for the gameStatus variable
   *
   * @return gameStatus - the current status of the game
   */
  private GameStatus getGameStatus()
  {
    return gameStatus;
  }

  /**
   * Setter for the gameStatus variable
   *
   * @param gameStatus - the current status of the game
   */
  protected void setGameStatus(GameStatus gameStatus)
  {
    this.gameStatus = gameStatus;
  }

  /**
   * Getter for the connectFourBoard variable
   *
   * @return connectFourBoard - the board that the game is being played on
   */
  protected ConnectFourBoard getConnectFourBoard()
  {
    return connectFourBoard;
  }

  /**
   * Setter for the connectFourBoard variable
   *
   * @param connectFourBoard - The board that the game is being played on
   */
  protected void setConnectFourBoard(ConnectFourBoard connectFourBoard)
  {
    this.connectFourBoard = connectFourBoard;
  }

  /**
   * Getter for the currentPlayer variable
   *
   * @return currentPlayer - The player whose turn it is currently
   */
  protected Player getCurrentPlayer()
  {
    return currentPlayer;
  }

  /**
   * Setter for the currentPlayer variable
   *
   * @param currentPlayer - The player whose turn it is currently
   */
  private void setCurrentPlayer(Player currentPlayer)
  {
    this.currentPlayer = currentPlayer;
  }

  protected void playerForfeit(Player player){
    setGameStatus(player.forfeitGame());
    endGame();
  }

  protected GameStatus endGame(){
    return getGameStatus();
  }
}
