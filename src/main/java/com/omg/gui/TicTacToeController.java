package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.text.Text;

public class TicTacToeController {

  private char currentPlayer = 'X';

  @FXML private Button cell00, cell01, cell02;
  @FXML private Button cell10, cell11, cell12;
  @FXML private Button cell20, cell21, cell22;
  @FXML private Button resetButton;
  @FXML private Text  statusText;
  @FXML private Label playerXScore;
  @FXML private Label playerOScore;



  private Button[][] cells;

  @FXML
  public void initialize() {
    cells = new Button[][]{
      {cell00, cell01, cell02},
      {cell10, cell11, cell12},
      {cell20, cell21, cell22}
    };
  }

  @FXML
  private void handleCellClick(javafx.event.ActionEvent event) {
    Button clicked = (Button) event.getSource();
    if (clicked.getText().isEmpty()) {
      clicked.setText(String.valueOf(currentPlayer));
      if (checkWin()) {
        statusText.setText("Player " + currentPlayer + " Wins!");
        disableBoard();
        newGameButton.setVisible(true); // Show new game button
      }
      else if (isBoardFull()) {
        statusText.setText("It's a Draw!");
        newGameButton.setVisible(true); // Show for draw too
    } else {
        currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
        statusText.setText("Player " + currentPlayer + "'s Turn");
      }
    }
  }

  @FXML private Button newGameButton;

  @FXML
  private void startNewGame() {
    for (Button[] row : cells) {
      for (Button cell : row) {
        cell.setText("");
        cell.setDisable(false);
      }
    }
    currentPlayer = 'X';
    statusText.setText("Player X's Turn");
    newGameButton.setVisible(false);
  }


  @FXML
  private void resetGame() {
    for (Button[] row : cells) {
      for (Button cell : row) {
        cell.setText("");
        cell.setDisable(false);
      }
    }
    currentPlayer = 'X';
    statusText.setText("Player X's Turn");

    // Reset points
    scoreX = 0;
    scoreO = 0;
    updateScores();
  }




  private void disableBoard() {
    for (Button[] row : cells) {
      for (Button cell : row) {
        cell.setDisable(true);
      }
    }
  }


  private int scoreX = 0;
  private int scoreO = 0;


  private boolean isBoardFull() {
    for (Button[] row : cells) {
      for (Button cell : row) {
        if (cell.getText().isEmpty()) return false;
      }
    }
    return true;
  }

  private boolean checkWin() {
    String p = String.valueOf(currentPlayer);
    boolean won = false;

    for (int i = 0; i < 3; i++) {
      if (cells[i][0].getText().equals(p) && cells[i][1].getText().equals(p) && cells[i][2].getText().equals(p)) won = true;
      if (cells[0][i].getText().equals(p) && cells[1][i].getText().equals(p) && cells[2][i].getText().equals(p)) won = true;
    }

    if (cells[0][0].getText().equals(p) && cells[1][1].getText().equals(p) && cells[2][2].getText().equals(p)) won = true;
    if (cells[0][2].getText().equals(p) && cells[1][1].getText().equals(p) && cells[2][0].getText().equals(p)) won = true;

    if (won) {
      if (currentPlayer == 'X') scoreX++;
      else scoreO++;
      updateScores();
    }

    return won;
  }

  private void updateScores() {
    playerXScore.setText("Player X: " + scoreX);
    playerOScore.setText("Player O: " + scoreO);
  }

}
