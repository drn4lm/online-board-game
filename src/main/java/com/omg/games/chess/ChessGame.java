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

  public ChessGame(int playerOneID, String playerOneName, int playerTwoID,
                   String playerTwoName, int timeLimitInSeconds) {
    random = new Random();

    players = new ArrayList<>();

    if (random.nextBoolean()) {
      player1 = new Player(playerOneID, playerOneName, PieceColor.WHITE, timeLimitInSeconds);
      addPlayerToPlayers(player1);
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player2);
      setCurrentPlayer(players.get(1));
    } else {
      player1 = new Player(playerOneID, playerOneName, PieceColor.BLACK, timeLimitInSeconds);
      addPlayerToPlayers(player1);
      player2 = new Player(playerTwoID, playerTwoName, PieceColor.WHITE, timeLimitInSeconds);
      addPlayerToPlayers(player2);
      setCurrentPlayer(players.get(0));
    }

    player1.setPieces(new ArrayList<>());
    player2.setPieces(new ArrayList<>());

    board = new ChessBoard();
    board.setBoard();

    setupPawns();
    setupOtherPieces();
  }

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

  public GameStatus getGameStatus() {
    return gameStatus;
  }

  private void setGameStatus(GameStatus gameStatus) {
    this.gameStatus = gameStatus;
  }

  public ChessBoard getBoard() {
    return board;
  }

  public Player getCurrentPlayer() {
    return currentPlayer;
  }

  private void setCurrentPlayer(Player currentPlayer) {
    this.currentPlayer = currentPlayer;
  }

  private List<Player> getPlayers() {
    return players;
  }

  private void addPlayerToPlayers(Player player) {
    players.add(player);
  }

  public boolean movePiece(Vector2 from, Vector2 to, ChessBoard board) {
    ChessPiece pieceToMove = board.getPieceAt(from);

    if (pieceToMove == null || pieceToMove.getColor() != currentPlayer.getColor()) {
      return false; // No piece at the position or wrong player's turn
    }

    // Validate move based on piece type
    if (!isValidMove(pieceToMove, from, to, board)) {
      return false; // Invalid move for that piece
    }

    // Update the board and piece position
    board.removePiece(from);  // Removed piece from the original position
    pieceToMove.setPosition(to); // Set new position for the piece
    board.setPieceAt(to, pieceToMove); // Place the piece at the new position

    return true; // Move successful
  }

  private boolean isValidMove(ChessPiece pieceToMove, Vector2 from, Vector2 to, ChessBoard board) {
    // Validate move based on piece type
    if (pieceToMove instanceof King) {
      return isKingValidMove(from, to);
    } else if (pieceToMove instanceof Queen) {
      return isQueenValidMove(from, to);
    } else if (pieceToMove instanceof Knight) {
      return isKnightValidMove(from, to);
    } else if (pieceToMove instanceof Bishop) {
      return isBishopValidMove(from, to);
    } else if (pieceToMove instanceof Rook) {
      return isRookValidMove(from, to);
    }
    return false; // Add more validations if necessary
  }

  private boolean isKingValidMove(Vector2 from, Vector2 to) {
    // The King moves exactly one square in any direction.
    int deltaX = Math.abs(to.getX() - from.getX());
    int deltaY = Math.abs(to.getY() - from.getY());
    return (deltaX <= 1 && deltaY <= 1);
  }

  private boolean isQueenValidMove(Vector2 from, Vector2 to) {
    // The Queen can move horizontally, vertically, or diagonally
    int deltaX = Math.abs(to.getX() - from.getX());
    int deltaY = Math.abs(to.getY() - from.getY());
    return (deltaX == 0 || deltaY == 0 || deltaX == deltaY);
  }

  private boolean isKnightValidMove(Vector2 from, Vector2 to) {
    // The Knight moves in an "L" shape: 2 squares in one direction, then 1 square perpendicular
    int deltaX = Math.abs(to.getX() - from.getX());
    int deltaY = Math.abs(to.getY() - from.getY());
    return (deltaX == 2 && deltaY == 1) || (deltaX == 1 && deltaY == 2);
  }

  private boolean isBishopValidMove(Vector2 from, Vector2 to) {
    // The Bishop moves diagonally
    int deltaX = Math.abs(to.getX() - from.getX());
    int deltaY = Math.abs(to.getY() - from.getY());
    return deltaX == deltaY;
  }

  private boolean isRookValidMove(Vector2 from, Vector2 to) {
    // The Rook moves vertically or horizontally
    int deltaX = Math.abs(to.getX() - from.getX());
    int deltaY = Math.abs(to.getY() - from.getY());
    return deltaX == 0 || deltaY == 0;
  }

  // Remove piece at a given position
  public void removePiece(Vector2 position) {
    ChessPiece pieceToRemove = board.getPieceAt(position);
    if (pieceToRemove != null) {
      board.removePiece(position);
    }
  }

  public void switchPlayer() {
    if (getPlayers().get(0) == getCurrentPlayer()) {
      getCurrentPlayer().timer.pause();
      setCurrentPlayer(getPlayers().get(1));
      getCurrentPlayer().timer.start(new PlayerTimeUp());
      secondPlayerStarted = true;
    } else {
      getCurrentPlayer().timer.pause();
      setCurrentPlayer(getPlayers().get(0));
      getCurrentPlayer().timer.start(new PlayerTimeUp());
    }
  }

  @MessageHandler("CHESS_START")
  public Result<Void> startGame() {
    setGameStatus(GameStatus.IN_PROGRESS);
    getCurrentPlayer().timer.start(new PlayerTimeUp());
    return Result.success();
  }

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

  @MessageHandler("CHESS_FORFEIT")
  public Result<Void> handleForfeit() {
    setGameStatus(currentPlayer.forfeitGame());
    countDownLatch.countDown();
    return Result.success();
  }

  private void checkGameEndConditions() {
    if (isCheckmate()) {
      setGameStatus(currentPlayer.getColor() == PieceColor.BLACK ? GameStatus.WHITE_CHECKMATE : GameStatus.BLACK_CHECKMATE);
    } else if (isStalemate()) {
      setGameStatus(GameStatus.STALEMATE);
    }
  }

  private boolean isCheckmate() {
    // Implement checkmate logic
    return false;
  }

  private boolean isStalemate() {
    // Implement stalemate logic
    return false;
  }

  private class PlayerTimeUp implements Runnable {
    @Override
    public void run() {
      setGameStatus(currentPlayer.getColor() == PieceColor.BLACK ? GameStatus.BLACK_TIME_UP : GameStatus.WHITE_TIME_UP);
      countDownLatch.countDown();
    }
  }

  public GameStatus startGameLoop() throws InterruptedException {
    countDownLatch.await();
    getCurrentPlayer().timer.stop();
    return gameStatus;
  }
}
