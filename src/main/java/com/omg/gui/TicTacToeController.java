package com.omg.gui;

import com.omg.games.TicTacToeFramework;
import com.omg.log.Log;

import com.omg.network.MessageHandler;
import javafx.application.Platform;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

public class TicTacToeController {

  private char currentPlayer = 'X';
  private TicTacToeFramework framework;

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

  public void setFramework(TicTacToeFramework framework) {
    this.framework = framework;
  }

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

      Integer row = GridPane.getRowIndex(clicked);
      Integer col = GridPane.getColumnIndex(clicked);
      if (row == null) row = 0;
      if (col == null) col = 0;

      // Send the move to the server
      if (framework != null) {
        framework.sendMove(row, col, currentPlayer);
      }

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
  @MessageHandler("TICTACTOE_UPDATE")
  public void onMoveUpdate(String message) {
    String[] parts = message.split("\\|");

    if (parts.length < 4) {
      Log.warn("Invalid move update message received: " + message);
      return;
    }

    try {
      int row = Integer.parseInt(parts[1]);
      int col = Integer.parseInt(parts[2]);
      String symbol = parts[3];
      String status = (parts.length > 4) ? parts[4] : "VALID_MOVE";

      if (!"VALID_MOVE".equalsIgnoreCase(status)) {
        Log.warn("Server rejected move at [" + row + "," + col + "]: " + status);
        return;
      }

      Log.info("Move applied: " + symbol + " at [" + row + "," + col + "]");
      updateCell(row, col, symbol); // Update GUI board

      if (parts.length > 5) {
        String gameState = parts[5];
        Log.info("Game state update from server: " + gameState);
        // Optionally reflect win/draw in UI
      }

    } catch (NumberFormatException e) {
      Log.error("Failed to parse move update: " + message);
    }
  }
  private void updateCell(int row, int col, String symbol) {
    Platform.runLater(() -> cells[row][col].setText(symbol));
  }
}


