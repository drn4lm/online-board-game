package com.omg.games.tictactoe;

import java.util.List;

public class Game {
  private Board board;
  private List<Player> players;
  private Player currentPlayer;
  private GameState state;

  public Game(Board board, List<Player> players) {
    this.board = board;
    this.players = players;
    this.currentPlayer = players.get(0);
    this.state = GameState.IN_PROGRESS;
  }

  public void start() {
    while (state == GameState.IN_PROGRESS) {
      board.display();
      System.out.println(currentPlayer.getName() + "'s turn (" + currentPlayer.getMarker() + ")");
      boolean moveMade = false;
      while (!moveMade) {
        Move move = currentPlayer.makeMove();
        moveMade = board.markCell(move);
        if (!moveMade) {
          System.out.println("Cell already taken. Try again.");
        }
      }

      if (board.checkWin(currentPlayer.getMarker())) {
        board.display();
        state = currentPlayer.getMarker() == Marker.X ? GameState.X_WINS : GameState.O_WINS;
        System.out.println("Player " + currentPlayer.getName() + " wins!");
      } else if (board.isFull()) {
        board.display();
        state = GameState.DRAW;
        System.out.println("Game is a draw!");
      } else {
        switchPlayer();
      }
    }
  }

  private void switchPlayer() {
    currentPlayer = (currentPlayer == players.get(0)) ? players.get(1) : players.get(0);
  }
}
