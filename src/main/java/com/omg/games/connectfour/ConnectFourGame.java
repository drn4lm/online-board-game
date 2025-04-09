package com.omg.games.connectfour;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import java.util.concurrent.CountDownLatch;

class ConnectFourGame {

  private ConnectFourBoard connectFourBoard; // The board that the game is being played on
  private GameStatus gameStatus; // The current status of the game
  private Player currentPlayer; // The player whose turn it is currently
  private List<Player> players; // A list containing the two players in the game
  private boolean secondPlayerStarted = false; // Boolean representing whether the player whose turn
                                               // is second has had a turn or not
  Random random; // Random number generator
  CountDownLatch countDownLatch = new CountDownLatch(1); // A latch to wait for a game ending status
                                                         // before ending the game

  /**
   * Constructor for connectFourGame
   * @param playerOneID - The profile ID of player 1
   * @param playerOneName - The username of player 1
   * @param playerTwoID - The profile ID of player 2
   * @param playerTwoName - The username of player 2
   * @param timeLimitInSeconds - The amount of time each player can use over the course of the game
   */
  public ConnectFourGame(int playerOneID, String playerOneName, int playerTwoID,
                         String playerTwoName, int timeLimitInSeconds) {

    // Initialize random to randomly set player colour and who starts first
    random = new Random();

    // Create game board
    connectFourBoard = new ConnectFourBoard();

    // Initialize players
    players = new ArrayList<>();

    // Randomly select player colour
    if(random.nextBoolean()){
      // Create black player 1 and add them to players list
      Player player1 = new Player(playerOneID, playerOneName, Colour.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player1);

      // Create red player 2 and add them to players list
      Player player2 = new Player(playerTwoID, playerTwoName, Colour.RED, timeLimitInSeconds);
      addPlayerToPlayers(player2);
    }
    else{
      // Create red player 1 and add them to players list
      Player player1 = new Player(playerOneID, playerOneName, Colour.RED, timeLimitInSeconds);
      addPlayerToPlayers(player1);

      // Create black player 2 and add them to players list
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
  protected GameStatus getGameStatus() {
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
  protected ConnectFourBoard getConnectFourBoard()
  {
    return connectFourBoard;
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
      // Stop player 1 timer
      getCurrentPlayer().timer.pause();
      // Switch to player 2
      setCurrentPlayer(getPlayers().get(1));
      // Check whether timer should be started or resumed
      if (!secondPlayerStarted)
      {
        // Start player 2 timer
        getCurrentPlayer().timer.start(new playerTimeUp());
        secondPlayerStarted = true;
      }
      else{
        // Resume player 2 timer
        getCurrentPlayer().timer.resume();
      }
    }
    // Stop player 2 timer and switch to player 1
    else {
      // Stop player 2 timer
      getCurrentPlayer().timer.pause();
      // Switch to player 1
      setCurrentPlayer(getPlayers().getFirst());
      // Check whether timer should be started or resumed
      if (!secondPlayerStarted)
      {
        // Start player 1 timer
        getCurrentPlayer().timer.start(new playerTimeUp());
        secondPlayerStarted = true;
      }
      else{
        // resume player 1 timer
        getCurrentPlayer().timer.resume();
      }
    }
  }

  /**
   * Player chooses to forfeit
   *
   * @param player - the player who is forfeiting
   */
  public void playerForfeit(Player player){
    // Set game status to reflect the forfeit of the player
    setGameStatus(player.forfeitGame());
    // Allow startGame to finish
    countDownLatch.countDown();
  }

  // Runnable class that is instantiated when the player's timer runs out
  private class playerTimeUp implements Runnable {

    /**
     * The function that is triggered upon timer run out
     */
    @Override
    public void run(){
      // Set the game state to reflect that a player ran out of time
      setGameStatus(getCurrentPlayer().timeUp());
      // Allow startGame to finish
      countDownLatch.countDown();
    }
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
        // Set the game state to reflect that black player won
        setGameStatus(GameStatus.BLACK_WON);
        // Allow startGame to finish
        countDownLatch.countDown();
      }
      else{
        // Set the game state to reflect that the red player won
        setGameStatus(GameStatus.RED_WON);
        // Allow startGame to finish
        countDownLatch.countDown();
      }
    }
    // No win
    else if(getGameStatus() == GameStatus.IN_PROGRESS) {
      // If there was not a win, check if there is a draw
      if (getConnectFourBoard().CheckDraw()){
        // Set the game state to reflect that a draw was reached
        setGameStatus(GameStatus.DRAW);
        // Allow startGame to finish
        countDownLatch.countDown();
      }
      // Switch to other player if game is continuing
      else{
        // Switch to the other player
        switchPlayer();
      }
    }

    // Checker was placed into the selected column
    return true;
  }

  /**
   * Function to run the game.
   * Contains the game loop
   *
   * @return - the result of the game
   */
  public GameStatus startGame() throws InterruptedException
  {
    // Set game status to be in progress to reflect the game starting
    setGameStatus(GameStatus.IN_PROGRESS);

    // Start timer for the player who is going first
    getCurrentPlayer().timer.start(new playerTimeUp());

    // Wait until a gameStatus change releases latch
    countDownLatch.await();

    // Stop the timer of the current player as the game is over
    getCurrentPlayer().timer.stop();
    // End the game and return the result
    return getGameStatus();
  }
}

