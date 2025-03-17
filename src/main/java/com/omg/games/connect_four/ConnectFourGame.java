package com.omg.games.connect_four;

import java.util.List;
import java.util.Random;

public class ConnectFourGame {

  ConnectFourBoard connectFourBoard; // The board that the game is being played on
  GameStatus gameStatus; // The current status of the game
  Player currentPlayer; // The player whose turn it is currently

  private List<Player> players; // A list containing the two players in the game
  Random random; // Random number generator

  public ConnectFourGame(int playerOneID, String playerOneName, int playerTwoID, String playerTwoName) {
    // Set game status
    gameStatus = GameStatus.IN_PROGRESS;
    // Initialize random to randomly set player colour and start
    random = new Random();
    // Create game board
    connectFourBoard.getConnectFourBoard();
    // Initialize players
    // Randomly select player colour
    if(random.nextBoolean()){
      Player player1 = new Player(playerOneID, playerOneName, Colour.BLACK);
      addPlayerToPlayers(player1);
      Player player2 = new Player(playerTwoID, playerTwoName, Colour.RED);
      addPlayerToPlayers(player2);
    }
    else{
      Player player1 = new Player(playerOneID, playerOneName, Colour.RED);
      addPlayerToPlayers(player1);
      Player player2 = new Player(playerTwoID, playerTwoName, Colour.BLACK);
      addPlayerToPlayers(player2);
    }
    // randomly select player to go first
    if(random.nextBoolean()){
      currentPlayer = getPlayers().get(0);
    }
    else currentPlayer = getPlayers().get(1);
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

  /**
   * Getter for Players list
   *
   * @return players - the list of players in the game of connect four
   */
  protected List<Player> getPlayers()
  {
    return players;
  }

  /**
   *
   * @param player
   */
  protected void addPlayerToPlayers(Player player)
  {
    players.add(player);
  }

  /**
   *
   * @param player
   */
  protected void playerForfeit(Player player){
    setGameStatus(player.forfeitGame());
    endGame();
  }

  /**
   *
   *
   */
  protected  void startGame(){

  }

  /**
   *
   *
   * @return
   */
  protected GameStatus endGame(){
    return getGameStatus();
  }


}
