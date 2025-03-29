package com.omg.games.Chess;

import java.util.ArrayList;

/**
 * ChessGame is a class consisting of the chess game with two players and the current game status.
 */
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

  public GameStatus getGameStatus() {
    return gameStatus;
  }

  public void switchPlayer() {
    if (currentPlayer == player1) {
      currentPlayer = player2;
    } else {
      currentPlayer = player1;
    }
  }

  public void initializeGame() {
    player1 = new Player();
    player1.setColor(PieceColor.WHITE);
    player1.setName("Player 1");

    player2 = new Player();
    player2.setColor(PieceColor.BLACK);
    player2.setName("Player 2");

    player1.setPieces(new ArrayList<ChessPiece>());
    player2.setPieces(new ArrayList<ChessPiece>());

    ChessBoard board = new ChessBoard();
    board.setBoard();

    for (int i = 0; i < 8; i++) {
      ChessPiece whitePawn = new Pawn(PieceType.PAWN, PieceColor.WHITE, new Vector2(i, 1));
      ChessPiece blackPawn = new Pawn(PieceType.PAWN, PieceColor.BLACK, new Vector2(i, 6));

      player1.getPieces().add(whitePawn);
      player2.getPieces().add(blackPawn);

      board.setPieceAt(whitePawn.getPosition(), whitePawn);
      board.setPieceAt(blackPawn.getPosition(), blackPawn);
    }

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

    for (int i = 0; i < whitePieces.length; i++) {
      player1.getPieces().add(whitePieces[i]);
      board.setPieceAt(whitePieces[i].getPosition(), whitePieces[i]);
    }

    for (int i = 0; i < blackPieces.length; i++) {
      player2.getPieces().add(blackPieces[i]);
      board.setPieceAt(blackPieces[i].getPosition(), blackPieces[i]);
    }

    currentPlayer = player1;
    gameStatus = GameStatus.IN_PROGRESS;
  }

  public boolean movePiece(Vector2 from, Vector2 to, ChessBoard board) {
    // Find the piece belonging to the current player at the source position.
    ChessPiece movingPiece = null;
    for (ChessPiece piece : currentPlayer.getPieces()) {
      if (piece.getPosition().getX() == from.getX() &&
          piece.getPosition().getY() == from.getY()) {
        movingPiece = piece;
        break;
      }
    }
    if (movingPiece == null) {
      // No piece at source position belongs to current player.
      return false;
    }

    // Save the original position for rollback.
    Vector2 originalPosition = new Vector2(movingPiece.getPosition().getX(), movingPiece.getPosition().getY());
    boolean validFound = false;

    // Try all possible directions and steps (1 to 7) to see if any valid move lands at 'to'.
    for (Direction direction : Direction.values()) {
      for (int step = 1; step <= 7; step++) {
        if (movingPiece.validMove(direction, step)) {
          // Simulate the move.
          movingPiece.move(direction, step);
          if (movingPiece.getPosition().getX() == to.getX() &&
              movingPiece.getPosition().getY() == to.getY()) {
            // Ensure the move does not leave the king in check.
            if (!isKingInCheck(currentPlayer, board)) {
              validFound = true;
              break;
            }
          }
          // Revert if move is invalid.
          movingPiece.setPosition(originalPosition);
        }
      }
      if (validFound) {
        break;
      }
    }

    if (!validFound) {
      return false;
    }

    // Check if the destination is occupied.
    ChessPiece target = board.getPieceAt(to);
    if (target != null) {
      // Prevent capturing your own piece.
      if (target.getColor() == movingPiece.getColor()) {
        movingPiece.setPosition(originalPosition);
        return false;
      }
      // Capture the opponent's piece.
      getOpponent().removePiece(target);
    }

    // Update the board.
    board.setPieceAt(originalPosition, null);
    board.setPieceAt(to, movingPiece);

    // After a successful move, check for game end conditions.
    if (isCheckmate(board)) {
      gameStatus = GameStatus.CHECKMATE;
    } else if (isStalemate(board)) {
      gameStatus = GameStatus.STALEMATE;
    } else {
      // If the game is still in progress, switch to the next player's turn.
      switchPlayer();
    }

    return true;
  }


  public boolean isCheckmate(ChessBoard board) {
    if (!isKingInCheck(currentPlayer, board)) {
      return false;
    }

    ArrayList<ChessPiece> pieces = (ArrayList<ChessPiece>) currentPlayer.getPieces();
    int i = 0;
    while (i < pieces.size()) {
      ChessPiece piece = pieces.get(i);
      Vector2 original = new Vector2(piece.getPosition().getX(), piece.getPosition().getY());

      int dirIndex = 0;
      while (dirIndex < Direction.values().length) {
        Direction direction = Direction.values()[dirIndex];
        int step = 1;

        while (step <= 7) {
          if (piece.validMove(direction, step)) {
            piece.move(direction, step);
            if (!isKingInCheck(currentPlayer, board)) {
              piece.setPosition(original);
              return false;
            }
            piece.setPosition(original);
          }
          step++;
        }
        dirIndex++;
      }
      i++;
    }
    return true;
  }

  public boolean isStalemate(ChessBoard board) {
    if (isKingInCheck(currentPlayer, board)) {
      return false;
    }

    ArrayList<ChessPiece> pieces = (ArrayList<ChessPiece>) currentPlayer.getPieces();
    int i = 0;
    while (i < pieces.size()) {
      ChessPiece piece = pieces.get(i);
      Vector2 original = new Vector2(piece.getPosition().getX(), piece.getPosition().getY());

      int dirIndex = 0;
      while (dirIndex < Direction.values().length) {
        Direction direction = Direction.values()[dirIndex];
        int step = 1;

        while (step <= 7) {
          if (piece.validMove(direction, step)) {
            piece.move(direction, step);
            if (!isKingInCheck(currentPlayer, board)) {
              piece.setPosition(original);
              return false;
            }
            piece.setPosition(original);
          }
          step++;
        }
        dirIndex++;
      }
      i++;
    }
    return true;
  }

  private boolean isKingInCheck(Player player, ChessBoard board) {
    ChessPiece king = null;
    ArrayList<ChessPiece> playerPieces = (ArrayList<ChessPiece>) player.getPieces();

    int i = 0;
    while (i < playerPieces.size()) {
      ChessPiece piece = playerPieces.get(i);
      if (piece.getType() == PieceType.KING) {
        king = piece;
        break;
      }
      i++;
    }

    if (king == null) {
      return false;
    }

    Vector2 kingPos = king.getPosition();
    Player opponent;
    if (player == player1) {
      opponent = player2;
    } else {
      opponent = player1;
    }

    ArrayList<ChessPiece> enemyPieces = (ArrayList<ChessPiece>) opponent.getPieces();
    int j = 0;
    while (j < enemyPieces.size()) {
      ChessPiece enemy = enemyPieces.get(j);
      Vector2 originalPos = new Vector2(enemy.getPosition().getX(), enemy.getPosition().getY());

      int dirIndex = 0;
      while (dirIndex < Direction.values().length) {
        Direction direction = Direction.values()[dirIndex];
        int step = 1;
        while (step <= 7) {
          if (enemy.validMove(direction, step)) {
            enemy.move(direction, step);
            Vector2 newPos = enemy.getPosition();

            if (newPos.getX() == kingPos.getX() && newPos.getY() == kingPos.getY()) {
              enemy.setPosition(originalPos);
              return true;
            }

            enemy.setPosition(originalPos);
          }
          step++;
        }
        dirIndex++;
      }
      j++;
    }

    return false;
  }

  private Player getOpponent() {
    if (currentPlayer == player1) {
      return player2;
    } else {
      return player1;
    }
  }
}
