package com.omg.games.Chess;

/**
 * ChessGame is class consisting of the chess game with two players and the current game status.
 */
public class ChessGame {
  private Player player1;
  private Player player2;
  private Player currentPlayer;
  private GameStatus gameStatus;

  /**
   * Sets the current player.
   * @param player the player to set as current
   */
  public void setPlayer(Player player) {
    this.currentPlayer = player;
  }

  /**
   * Gets the current player.
   * @return the current player
   */
  public Player getPlayer() {
    return currentPlayer;
  }

  /**
   * Starts the game by setting the status to IN_PROGRESS.
   */
  public void startGame() {
    gameStatus = GameStatus.IN_PROGRESS;
  }

  /**
   * Checks if the game is in checkmate.
   * @return true if the game is in checkmate, false otherwise.
   */
  public boolean isCheckmate() {
    return gameStatus == GameStatus.CHECKMATE;
  }

  /**
   * Checks if the game is in stalemate.
   * @return true if the game is in stalemate, false otherwise
   */
  public boolean isStalemate() {
    return gameStatus == GameStatus.STALEMATE;
  }

  /**
   * Switches the current player to the other player.
   */
  public void switchPlayer()
  {
    if (currentPlayer == player1)
    {
      currentPlayer = player2;
    } else
    {
      currentPlayer = player1;
    }
  }

  /**
   * Gets the current game status.
   * @return the game status
   */
  public GameStatus getGameStatus() {
    return gameStatus;
  }
}
