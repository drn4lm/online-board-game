package com.omg.games.tictactoe;

public class TicTacToeGameOld {
  private char[][] board = new char[3][3];
  private char currentPlayer = 'X';
  private int scoreX = 0;
  private int scoreO = 0;

  public TicTacToeGameOld() {
    resetBoard();
  }

  public char getCurrentPlayer() {
    return currentPlayer;
  }

  public int getScoreX() {
    return scoreX;
  }

  public int getScoreO() {
    return scoreO;
  }

  /**
   * Makes a move at the specified position
   * @param row Row position
   * @param col Column position
   * @return true if the move resulted in a win, false otherwise
   */
  public boolean makeMove(int row, int col) {
    if (board[row][col] == '\0') {
      board[row][col] = currentPlayer;
      if (checkWin()) {
        if (currentPlayer == 'X') scoreX++;
        else scoreO++;
        return true;
      }
      togglePlayer();
    }
    return false;
  }

  /**
   * Checks if the game is a draw
   * @return true if the game is a draw, false otherwise
   */
  public boolean isDraw() {
    for (char[] row : board) {
      for (char cell : row) {
        if (cell == '\0') return false;
      }
    }
    return !checkWin();
  }

  /**
   * Resets the game board but keeps the scores
   */
  public void resetBoard() {
    for (int i = 0; i < 3; i++)
      for (int j = 0; j < 3; j++)
           board[i][j] = '\0';
    currentPlayer = 'X';
  }

  /**
   * Switches the current player
   */
  private void togglePlayer() {
    currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
  }

  /**
   * Checks if the current player has won
   * @return true if the current player has won, false otherwise
   */
  public boolean checkWin() {
    for (int i = 0; i < 3; i++) {
      // Check rows
      if (board[i][0] != '\0' && board[i][0] == board[i][1] && board[i][1] == board[i][2]) return true;
      // Check columns
      if (board[0][i] != '\0' && board[0][i] == board[1][i] && board[1][i] == board[2][i]) return true;
    }
    // Check diagonals
    if (board[0][0] != '\0' && board[0][0] == board[1][1] && board[1][1] == board[2][2]) return true;
    if (board[0][2] != '\0' && board[0][2] == board[1][1] && board[1][1] == board[2][0]) return true;

    return false;
  }
}