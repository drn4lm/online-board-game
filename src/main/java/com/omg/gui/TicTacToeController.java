package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.text.Text;
import com.omg.games.TicTacToeGame;

public class TicTacToeController {

  private TicTacToeGame game;

  @FXML private Button cell00, cell01, cell02;
  @FXML private Button cell10, cell11, cell12;
  @FXML private Button cell20, cell21, cell22;
  @FXML private Button resetButton, newGameButton;
  @FXML private Text statusText;
  @FXML private Text playerXScore, playerOScore;
  @FXML private Text playerXName, playerOName;
  @FXML private TextField playerXNameField, playerONameField;

  private Button[][] cells;

  @FXML
  public void initialize() {
    game = new TicTacToeGame();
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

    // Find the row and col of the clicked button
    int row = -1, col = -1;
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        if (cells[i][j] == clicked) {
          row = i;
          col = j;
          break;
        }
      }
    }

    if (row != -1 && col != -1 && clicked.getText().isEmpty()) {
      clicked.setText(String.valueOf(game.getCurrentPlayer()));
      boolean gameWon = game.makeMove(row, col);

      if (gameWon) {
        statusText.setText(getCurrentPlayerName() + " Wins!");
        disableBoard();
        newGameButton.setVisible(true);
        updateScores();
      } else if (game.isDraw()) {
        statusText.setText("It's a Draw!");
        newGameButton.setVisible(true);
      } else {
        updateStatusText();
      }
    }
  }

  @FXML
  private void startNewGame() {
    game.resetBoard();
    for (Button[] row : cells)
      for (Button cell : row) {
        cell.setText("");
        cell.setDisable(false);
      }

    updateStatusText();
    newGameButton.setVisible(false);
  }

  @FXML
  private void resetGame() {
    game = new TicTacToeGame(); // Reset the game and scores
    startNewGame();
    updateScores();
  }

  private void updateStatusText() {
    statusText.setText(getCurrentPlayerName() + "'s Turn");
  }

  private void disableBoard() {
    for (Button[] row : cells)
      for (Button cell : row)
        cell.setDisable(true);
  }

  private void updateScores() {
    playerXScore.setText(String.valueOf(game.getScoreX()));
    playerOScore.setText(String.valueOf(game.getScoreO()));
  }

  private String getCurrentPlayerName() {
    return game.getCurrentPlayer() == 'X' ? getPlayerXName() : getPlayerOName();
  }

  private String getPlayerXName() {
    return (playerXNameField != null && !playerXNameField.getText().isEmpty()) ? playerXNameField.getText() : "Player X";
  }

  private String getPlayerOName() {
    return (playerONameField != null && !playerONameField.getText().isEmpty()) ? playerONameField.getText() : "Player O";
  }

  @FXML
  private void setPlayerXName() {
    playerXName.setText(playerXNameField.getText());
  }

  @FXML
  private void setPlayerOName() {
    playerOName.setText(playerONameField.getText());
  }
}