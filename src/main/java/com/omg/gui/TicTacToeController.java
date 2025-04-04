package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

public class TicTacToeController {

  private char currentPlayer = 'X';

  @FXML private Button cell00, cell01, cell02;
  @FXML private Button cell10, cell11, cell12;
  @FXML private Button cell20, cell21, cell22;
  @FXML private Button resetButton, newGameButton;
  @FXML private Text statusText;
  @FXML private Label playerXScore, playerOScore;
  @FXML private TextField playerXNameField, playerONameField;

  private Button[][] cells;
  private int scoreX = 0;
  private int scoreO = 0;

  @FXML
  public void initialize() {
    cells = new Button[][]{
      {cell00, cell01, cell02},
      {cell10, cell11, cell12},
      {cell20, cell21, cell22}
    };
    updateStatusText();
  }

  @FXML
  private void handleCellClick(javafx.event.ActionEvent event) {
    Button clicked = (Button) event.getSource();
    if (clicked.getText().isEmpty()) {
      clicked.setText(String.valueOf(currentPlayer));
      if (checkWin()) {
        statusText.setText(getCurrentPlayerName() + " Wins!");
        disableBoard();
        newGameButton.setVisible(true);
      } else if (isBoardFull()) {
        statusText.setText("It's a Draw!");
        newGameButton.setVisible(true);
      } else {
        togglePlayer();
        updateStatusText();
      }
    }
  }

  @FXML
  private void startNewGame() {
    for (Button[] row : cells)
      for (Button cell : row) {
        cell.setText("");
        cell.setDisable(false);
      }

    currentPlayer = 'X';
    updateStatusText();
    newGameButton.setVisible(false);
  }

  @FXML
  private void resetGame() {
    startNewGame();
    scoreX = 0;
    scoreO = 0;
    updateScores();
  }

  private void updateStatusText() {
    statusText.setText(getCurrentPlayerName() + "'s Turn");
  }

  private void togglePlayer() {
    currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
  }

  private void disableBoard() {
    for (Button[] row : cells)
      for (Button cell : row)
        cell.setDisable(true);
  }

  private boolean isBoardFull() {
    for (Button[] row : cells)
      for (Button cell : row)
        if (cell.getText().isEmpty()) return false;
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
    playerXScore.setText(getPlayerXName() + ": " + scoreX);
    playerOScore.setText(getPlayerOName() + ": " + scoreO);
  }

  private String getCurrentPlayerName() {
    return currentPlayer == 'X' ? getPlayerXName() : getPlayerOName();
  }

  private String getPlayerXName() {
    return (playerXNameField != null && !playerXNameField.getText().isEmpty()) ? playerXNameField.getText() : "Player X";
  }

  private String getPlayerOName() {
    return (playerONameField != null && !playerONameField.getText().isEmpty()) ? playerONameField.getText() : "Player O";
  }
}

