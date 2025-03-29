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

    while (gameStatus == GameStatus.IN_PROGRESS) {

      // add a move method here perhaps? Abdullah S is working on it.
      if (isCheckmate(board)) {
        gameStatus = GameStatus.CHECKMATE;
        break;
      } else if (isStalemate(board)) {
        gameStatus = GameStatus.STALEMATE;
        break;
      }
      switchPlayer();
      break;
    }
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
