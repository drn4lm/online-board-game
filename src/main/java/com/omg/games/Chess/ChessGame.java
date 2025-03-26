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

    // Initializing Bishops for each player
    player1.getPieces().add(new Bishop(PieceColor.WHITE, new Vector2(2, 0)));
    player1.getPieces().add(new Bishop(PieceColor.WHITE, new Vector2(5, 0)));
    player2.getPieces().add(new Bishop(PieceColor.BLACK, new Vector2(2, 7)));
    player2.getPieces().add(new Bishop(PieceColor.BLACK, new Vector2(5, 7)));

    // Initializing Knight for each player
    player1.getPieces().add(new Knight(PieceColor.WHITE, new Vector2(1, 0)));
    player1.getPieces().add(new Knight(PieceColor.WHITE, new Vector2(6, 0)));
    player2.getPieces().add(new Knight(PieceColor.BLACK, new Vector2(1, 7)));
    player2.getPieces().add(new Knight(PieceColor.BLACK, new Vector2(6, 7)));

    // Initializing Rooks for each player
    player1.getPieces().add(new Rook(PieceColor.WHITE, new Vector2(0, 0)));
    player1.getPieces().add(new Rook(PieceColor.WHITE, new Vector2(7, 0)));
    player2.getPieces().add(new Rook(PieceColor.BLACK, new Vector2(0, 7)));
    player2.getPieces().add(new Rook(PieceColor.BLACK, new Vector2(7, 7)));

    // Initializing Queen for each player
    player1.getPieces().add(new Queen(PieceColor.WHITE, new Vector2(3, 0)));
    player2.getPieces().add(new Queen(PieceColor.BLACK, new Vector2(3, 7)));

    // Initializing King for each player
    player1.getPieces().add(new King(PieceColor.WHITE, new Vector2(4, 0)));
    player2.getPieces().add(new King(PieceColor.BLACK, new Vector2(4, 7)));

    currentPlayer = player1;
    gameStatus = GameStatus.IN_PROGRESS;

    while (gameStatus == GameStatus.IN_PROGRESS)
    {
      // Add game logic to stimulate game. NEED TO BE DONE
      // switchPlayer();
    }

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
