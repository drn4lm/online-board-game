package com.omg.games.connect_four;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

class ConnectFourGame {

  ConnectFourBoard connectFourBoard; // The board that the game is being played on
  GameStatus gameStatus; // The current status of the game
  Player currentPlayer; // The player whose turn it is currently

  private List<Player> players; // A list containing the two players in the game
  Random random; // Random number generator

  public ConnectFourGame(int playerOneID, String playerOneName, int playerTwoID, String playerTwoName, int timeLimitInSeconds) {
    // Initialize random to randomly set player colour and who starts first
    random = new Random();
    // Create game board
    connectFourBoard = new ConnectFourBoard();
    // Initialize players
    players = new ArrayList<>();
    // Randomly select player colour
    if(random.nextBoolean()){
      Player player1 = new Player(playerOneID, playerOneName, Colour.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player1);
      Player player2 = new Player(playerTwoID, playerTwoName, Colour.RED, timeLimitInSeconds);
      addPlayerToPlayers(player2);
    }
    else{
      Player player1 = new Player(playerOneID, playerOneName, Colour.RED, timeLimitInSeconds);
      addPlayerToPlayers(player1);
      Player player2 = new Player(playerTwoID, playerTwoName, Colour.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player2);
    }
    // randomly select player to go first
    if(random.nextBoolean()){
      setCurrentPlayer(getPlayers().getFirst());
    }
    else {
      setCurrentPlayer(getPlayers().get(1));
    }
  }

  /**
   * Getter for the gameStatus variable
   *
   * @return gameStatus - the current status of the game
   */
  private GameStatus getGameStatus() {
    return gameStatus;
  }

  /**
   * Setter for the gameStatus variable
   *
   * @param gameStatus - the current status of the game
   */
  private void setGameStatus(GameStatus gameStatus)
  {
    this.gameStatus = gameStatus;
  }

  /**
   * Getter for the connectFourBoard variable
   *
   * @return connectFourBoard - the board that the game is being played on
   */
  private ConnectFourBoard getConnectFourBoard()
  {
    return connectFourBoard;
  }

  /**
   * Getter for the currentPlayer variable
   *
   * @return currentPlayer - The player whose turn it is currently
   */
  private Player getCurrentPlayer()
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

  /**
   * Getter for Players list
   *
   * @return players - the list of players in the game of connect four
   */
  private List<Player> getPlayers()
  {
    return players;
  }

  /**
   * Function to add a player to the player list
   *
   * @param player - The player being added to the players list
   */
  private void addPlayerToPlayers(Player player)
  {
    players.add(player);
  }

  /**
   * Function to stop the timer of the current player, switch the current player to the player
   * whose turn it now is and start their timer.
   */
  private void switchPlayer(){
    // Stop player 1 timer and switch to player 2
    if (getPlayers().get(0) == getCurrentPlayer()) {
      getCurrentPlayer().timer.stop();
      setCurrentPlayer(getPlayers().get(1));
      getCurrentPlayer().timer.start(playerTimeUp(getCurrentPlayer()));
    }
    // Stop player 2 timer and switch to player 1
    else {
      getCurrentPlayer().timer.stop();
      setCurrentPlayer(getPlayers().getFirst());
      getCurrentPlayer().timer.start(playerTimeUp(getCurrentPlayer()));
    }
  }

  /**
   * Player chooses to forfeit
   *
   * @param player - the player who is forfeiting
   */
  public void playerForfeit(Player player){
    setGameStatus(player.forfeitGame());
  }

  /**
   * Function that is triggered when a player's reaches the set time limit
   *
   * @param player - the player whose turn it is currently
   * @return - null
   */
  private Runnable playerTimeUp(Player player){
    setGameStatus(player.timeUp());
    return null;
  }

  /**
   * Function to perform all game actions related to a player moving.
   *
   * @param column - the column that the current player wishes to play their checker in
   *
   * @return false if the player selected a column that is full, true otherwise
   */
  public boolean playerMove(int column){
    // Attempt to drop the checker in the current player selected column
    if(!getCurrentPlayer().dropChecker(column, getConnectFourBoard())){
      // Checker could not be dropped as the column is full
      return false;
    }
    // Check if there is 4 in a row
    if(getConnectFourBoard().CheckWin(getCurrentPlayer().getColour())){
      // Set win according to player colour
      if (currentPlayer.getColour() == Colour.BLACK) {
        setGameStatus(GameStatus.BLACK_WON);
      }
      else{
        setGameStatus(GameStatus.RED_WON);
      }
    }
    // If there was not a win, check if there is a draw
    if(getGameStatus() == GameStatus.IN_PROGRESS) {
      if (getConnectFourBoard().CheckDraw()){
        setGameStatus(GameStatus.DRAW);
      }
    }
    // Switch to the other player
    switchPlayer();
    // Checker was placed into the selected column
    return true;
  }

  /**
   * Function to run the game.
   * Contains the game loop
   *
   * @return - the result of the game
   */
  public GameStatus startGame(){
    System.out.println("Entered startGame()");
    // Set game status to be in progress to reflect the game starting
    setGameStatus(GameStatus.IN_PROGRESS);
    getCurrentPlayer().timer.start(playerTimeUp(getCurrentPlayer()));
    // Break out of loop if game is no longer in progress
    while(getGameStatus() == GameStatus.IN_PROGRESS){
      // Keep function active as long as game is in progress
    }
    // Stop the timer of the current player as the game is over
    getCurrentPlayer().timer.stop();
    // End the game and return the result
    return getGameStatus();
  }
}

