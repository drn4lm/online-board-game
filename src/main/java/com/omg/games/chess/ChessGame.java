package com.omg.games.chess;

import com.omg.network.MessageHandler;
import com.omg.types.Result;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

public class ChessGame {

  private ChessBoard board;
  private Player player1;
  private Player player2;
  private Player currentPlayer;
  private GameStatus gameStatus;
  private List<Player> players;
  private boolean secondPlayerStarted = false;
  private Random random;
  private CountDownLatch countDownLatch = new CountDownLatch(1);

  // Constructor to initialize players and set up the board
  public ChessGame(int playerOneID, String playerOneName, int playerTwoID, String playerTwoName, int timeLimitInSeconds) {
    random = new Random();
    players = new ArrayList<>();

    if (random.nextBoolean()) {
      player1 = new Player(playerOneID, playerOneName, PieceColor.WHITE, timeLimitInSeconds);
      addPlayerToPlayers(player1);
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player2);
      setCurrentPlayer(players.get(1)); // Black player starts
    } else {
      player1 = new Player(playerOneID, playerOneName, PieceColor.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player1);
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.WHITE, timeLimitInSeconds);
      addPlayerToPlayers(player2);
      setCurrentPlayer(players.get(0)); // White player starts
    }

    player1.setPieces(new ArrayList<>());
    player2.setPieces(new ArrayList<>());
    board = new ChessBoard();
    board.setBoard();

    setupPawns();
    setupOtherPieces();
  }
  private List<Player> getPlayers() {
    return players;
  }
  // Setup pawns on the board
  private void setupPawns() {
    ChessPiece[] whitePawns = new ChessPiece[8];
    ChessPiece[] blackPawns = new ChessPiece[8];

    for (int i = 0; i < 8; i++) {
      whitePawns[i] = new Pawn(PieceType.PAWN, PieceColor.WHITE, new Vector2(i, 1));
      blackPawns[i] = new Pawn(PieceType.PAWN, PieceColor.BLACK, new Vector2(i, 6));

      if (players.get(0).getColor() == PieceColor.WHITE) {
        players.get(0).getPieces().add(whitePawns[i]);
        players.get(1).getPieces().add(blackPawns[i]);
      } else {
        players.get(0).getPieces().add(blackPawns[i]);
        players.get(1).getPieces().add(whitePawns[i]);
      }

      board.setPieceAt(whitePawns[i].getPosition(), whitePawns[i]);
      board.setPieceAt(blackPawns[i].getPosition(), blackPawns[i]);
    }
  }

  // Setup other pieces (Rooks, Knights, etc.)
  private void setupOtherPieces() {
    ChessPiece[] whitePieces = {
      new Rook(PieceColor.WHITE, new Vector2(0, 0)),
      new Knight(PieceColor.WHITE, new Vector2(1, 0)),
      new Bishop(PieceColor.WHITE, new Vector2(2, 0)),
      new Queen(PieceColor.WHITE, new Vector2(3, 0)),
      new King(PieceColor.WHITE, new Vector2(4, 0)),
      new Bishop(PieceColor.WHITE, new Vector2(5, 0)),
      new Knight(PieceColor.WHITE, new Vector2(6, 0)),
      new Rook(PieceColor.WHITE, new Vector2(7, 0))
    };

    ChessPiece[] blackPieces = {
      new Rook(PieceColor.BLACK, new Vector2(0, 7)),
      new Knight(PieceColor.BLACK, new Vector2(1, 7)),
      new Bishop(PieceColor.BLACK, new Vector2(2, 7)),
      new Queen(PieceColor.BLACK, new Vector2(3, 7)),
      new King(PieceColor.BLACK, new Vector2(4, 7)),
      new Bishop(PieceColor.BLACK, new Vector2(5, 7)),
      new Knight(PieceColor.BLACK, new Vector2(6, 7)),
      new Rook(PieceColor.BLACK, new Vector2(7, 7))
    };

    for (int i = 0; i < 8; i++) {
      if (players.get(0).getColor() == PieceColor.WHITE) {
        players.get(0).getPieces().add(whitePieces[i]);
        players.get(1).getPieces().add(blackPieces[i]);
      } else {
        players.get(0).getPieces().add(blackPieces[i]);
        players.get(1).getPieces().add(whitePieces[i]);
      }
      board.setPieceAt(whitePieces[i].getPosition(), whitePieces[i]);
      board.setPieceAt(blackPieces[i].getPosition(), blackPieces[i]);
    }
  }

  // Set game status
  private void setGameStatus(GameStatus gameStatus) {
    this.gameStatus = gameStatus;
  }

  // Get current game status
  public GameStatus getGameStatus() {
    return gameStatus;
  }

  // Get the current player
  public Player getCurrentPlayer() {
    return currentPlayer;
  }

  // Set the current player
  private void setCurrentPlayer(Player currentPlayer) {
    this.currentPlayer = currentPlayer;
  }

  // Add a player to the list of players
  private void addPlayerToPlayers(Player player) {
    players.add(player);
  }

  // Handle a player's move
  @MessageHandler("CHESS_MOVE")
  public Result<Void> handleMove(Vector2 from, Vector2 to) {
    boolean moveSuccess = currentPlayer.makeMove(from, to, this, board);
    if (moveSuccess) {
      checkGameEndConditions();
      if (gameStatus == GameStatus.IN_PROGRESS) {
        switchPlayer();
      }
      return Result.success();
    } else {
      return Result.failure("Invalid move.");
    }
  }

  // Switch player turn
  // Switch player turn
  private void switchPlayer() {
    if (getPlayers().get(0) == getCurrentPlayer()) {
      getCurrentPlayer().timer.pause();
      setCurrentPlayer(getPlayers().get(1));
      getCurrentPlayer().timer.start(new PlayerTimeUp());
    } else {
      getCurrentPlayer().timer.pause();
      setCurrentPlayer(getPlayers().get(0));
      getCurrentPlayer().timer.start(new PlayerTimeUp());
    }
  }


  // Check if the game is over (checkmate, stalemate, etc.)
  private void checkGameEndConditions() {
    if (isCheckmate()) {
      setGameStatus(currentPlayer.getColor() == PieceColor.BLACK ? GameStatus.WHITE_CHECKMATE : GameStatus.BLACK_CHECKMATE);
    } else if (isStalemate()) {
      setGameStatus(GameStatus.STALEMATE);
    }
  }

  // Check for checkmate
  private boolean isCheckmate() {
    // Implement checkmate logic
    return false;
  }

  // Check for stalemate
  private boolean isStalemate() {
    // Implement stalemate logic
    return false;
  }

  // Handle player's time up
  private class PlayerTimeUp implements Runnable {
    @Override
    public void run() {
      setGameStatus(currentPlayer.getColor() == PieceColor.BLACK ? GameStatus.BLACK_TIME_UP : GameStatus.WHITE_TIME_UP);
      countDownLatch.countDown();
    }
  }

  // Start the game loop
  public GameStatus startGameLoop() throws InterruptedException {
    countDownLatch.await();
    getCurrentPlayer().timer.stop();
    return gameStatus;
  }

  // Forfeit game
  @MessageHandler("CHESS_FORFEIT")
  public Result<Void> handleForfeit() {
    setGameStatus(currentPlayer.forfeitGame());
    countDownLatch.countDown();
    return Result.success();
  }
}
