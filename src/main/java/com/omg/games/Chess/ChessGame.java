package com.omg.games.Chess;

public class ChessGame {
  private Player player1;
  private Player player2;
  private Player currentPlayer;
  private GameStatus gameStatus;

  public void setPlayer(Player player) {
    this.currentPlayer = player;
  }

  public Player getPlayer() {
    return currentPlayer;
  }

  public void startGame() {
    gameStatus = GameStatus.IN_PROGRESS;
  }

  public void endGame() {
    gameStatus = GameStatus.CHECKMATE;
  }

  public boolean isCheckmate() {
    return gameStatus == GameStatus.CHECKMATE;
  }

  public boolean isStalemate() {
    return gameStatus == GameStatus.STALEMATE;
  }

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

  public GameStatus getGameStatus() {
    return gameStatus;
  }
}
