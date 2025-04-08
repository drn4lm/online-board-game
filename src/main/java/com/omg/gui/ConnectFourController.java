package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;

public class ConnectFourController
{

  private char currentPlayer = 'R'; // R for Red, Y for Yellow
  private static final int ROWS = 6;
  private static final int COLS = 7;

  @FXML private Button col0, col1, col2, col3, col4, col5, col6;
  @FXML private Button[][] cells = new Button[ROWS][COLS];
  @FXML private Button resetButton, newGameButton;
  @FXML private Text statusText;
  @FXML private Label playerRScore, playerYScore;
  @FXML private TextField playerRNameField, playerYNameField;

  private int scoreR = 0;
  private int scoreY = 0;

  @FXML
  public void initialize() {
    // Initialize column buttons
    Button[] columnButtons = {col0, col1, col2, col3, col4, col5, col6};

    for (int col = 0; col < COLS; col++) {
      final int column = col;
      columnButtons[col].setOnAction(e -> handleColumnClick(column));
    }

    updateStatusText();
  }

  @FXML
  private void handleColumnClick(int column) {
    // Find the first empty row in the selected column
    for (int row = ROWS - 1; row >= 0; row--) {
      if (cells[row][column].getText().isEmpty()) {
        cells[row][column].setText(String.valueOf(currentPlayer));
        cells[row][column].setStyle("-fx-background-color: " + (currentPlayer == 'R' ? "red" : "yellow"));

        if (checkWin(row, column)) {
          statusText.setText(getCurrentPlayerName() + " Wins!");
          disableBoard();
          newGameButton.setVisible(true);
          updateScores();
        } else if (isBoardFull()) {
          statusText.setText("It's a Draw!");
          newGameButton.setVisible(true);
        } else {
          togglePlayer();
          updateStatusText();
        }
        return;
      }
    }
  }

  @FXML
  private void startNewGame() {
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        cells[row][col].setText("");
        cells[row][col].setStyle("");
        cells[row][col].setDisable(false);
      }
    }

    currentPlayer = 'R';
    updateStatusText();
    newGameButton.setVisible(false);
  }

  @FXML
  private void resetGame() {
    startNewGame();
    scoreR = 0;
    scoreY = 0;
    updateScores();
  }

  private void updateStatusText() {
    statusText.setText(getCurrentPlayerName() + "'s Turn");
  }

  private void togglePlayer() {
    currentPlayer = (currentPlayer == 'R') ? 'Y' : 'R';
  }

  private void disableBoard() {
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        cells[row][col].setDisable(true);
      }
    }
  }

  private boolean isBoardFull() {
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        if (cells[row][col].getText().isEmpty()) {
          return false;
        }
      }
    }
    return true;
  }

  private boolean checkWin(int row, int col) {
    String p = String.valueOf(currentPlayer);

    // Check horizontal
    if (countConsecutive(row, col, 0, 1, p) >= 4) return true;
    // Check vertical
    if (countConsecutive(row, col, 1, 0, p) >= 4) return true;
    // Check diagonal (top-left to bottom-right)
    if (countConsecutive(row, col, 1, 1, p) >= 4) return true;
    // Check diagonal (top-right to bottom-left)
    if (countConsecutive(row, col, 1, -1, p) >= 4) return true;

    return false;
  }

  private int countConsecutive(int row, int col, int rowDir, int colDir, String player) {
    int count = 1; // The current cell

    // Check in positive direction
    count += countInDirection(row, col, rowDir, colDir, player);
    // Check in negative direction
    count += countInDirection(row, col, -rowDir, -colDir, player);

    return count;
  }

  private int countInDirection(int row, int col, int rowDir, int colDir, String player) {
    int count = 0;
    int r = row + rowDir;
    int c = col + colDir;

    while (r >= 0 && r < ROWS && c >= 0 && c < COLS &&
           cells[r][c].getText().equals(player)) {
      count++;
      r += rowDir;
      c += colDir;
    }

    return count;
  }

  private void updateScores() {
    if (currentPlayer == 'R') {
      scoreR++;
    } else {
      scoreY++;
    }
    playerRScore.setText(getPlayerRName() + ": " + scoreR);
    playerYScore.setText(getPlayerYName() + ": " + scoreY);
  }

  private String getCurrentPlayerName() {
    return currentPlayer == 'R' ? getPlayerRName() : getPlayerYName();
  }

  private String getPlayerRName() {
    return (playerRNameField != null && !playerRNameField.getText().isEmpty()) ?
           playerRNameField.getText() : "Player Red";
  }

  private String getPlayerYName() {
    return (playerYNameField != null && !playerYNameField.getText().isEmpty()) ?
           playerYNameField.getText() : "Player Yellow";
  }
}