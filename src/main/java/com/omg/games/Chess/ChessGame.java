package com.omg.games.Chess;

import java.util.ArrayList;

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
   *
   */
  public void initializeGame() {
    player1 = new Player();
    player1.setColor(PieceColor.WHITE);
    player1.setName("Player 1");

    player2 = new Player();
    player2.setColor(PieceColor.BLACK);
    player2.setName("Player 2");

    player1.setPieces(new ArrayList<>());
    player2.setPieces(new ArrayList<>());

    // initializing pawns for each player
    for (int i = 0; i < 8; i++) {
      ChessPiece whitePawn = new Pawn(PieceType.PAWN, PieceColor.WHITE, new Vector2(i, 1));
      ChessPiece blackPawn = new Pawn(PieceType.PAWN, PieceColor.BLACK, new Vector2(i, 6));
      player1.getPieces().add(whitePawn);
      player2.getPieces().add(blackPawn);
    }

    // need to add rooks, knights, bishops, queen, king. (zuni or saif)

    currentPlayer = player1;
    gameStatus = GameStatus.IN_PROGRESS;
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
