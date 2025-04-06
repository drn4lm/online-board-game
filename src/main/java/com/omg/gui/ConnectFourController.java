package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class ConnectFourController {
  // Game constants
  private static final int ROWS = 6;
  private static final int COLS = 7;
  private static final int CELL_SIZE = 70;
  private static final int RADIUS = CELL_SIZE / 2 - 5;

  // Game state
  private int[][] board = new int[ROWS][COLS]; // 0=empty, 1=player1, 2=player2
  private boolean player1Turn = true;
  private boolean gameOver = false;
  private int scorePlayer1 = 0;
  private int scorePlayer2 = 0;

  // UI Components
  @FXML private GridPane gameGrid;
  @FXML private Text turnLabel;
  @FXML private Label scorePlayer1Label;
  @FXML private Label scorePlayer2Label;
  @FXML private Button restartButton;
  @FXML private Button newGameButton;
  @FXML private Button closeButton;
  @FXML private TextField player1NameField;
  @FXML private TextField player2NameField;

  @FXML
  public void initialize() {
    initializeBoard();
    createGameGrid();
    updateTurnLabel();
    updateScores();
    newGameButton.setVisible(false);
  }

  private void initializeBoard() {
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        board[row][col] = 0;
      }
    }
  }

  private void createGameGrid() {
    gameGrid.getChildren().clear();

    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        Pane cell = new Pane();
        cell.setPrefSize(CELL_SIZE, CELL_SIZE);
        cell.setStyle("-fx-border-color: navy; -fx-background-color: white;");

        final int currentCol = col;
        cell.setOnMouseClicked(e -> handleCellClick(currentCol));

        gameGrid.add(cell, col, row);
      }
    }
  }

  private void handleCellClick(int col) {
    if (gameOver) return;

    int row = findLowestEmptyRow(col);
    if (row == -1) {
      showAlert("Invalid Move", "This column is already full!");
      return;
    }

    board[row][col] = player1Turn ? 1 : 2;
    drawDisc(row, col, player1Turn ? Color.RED : Color.YELLOW);

    if (checkWin(row, col)) {
      gameOver = true;
      String winner = player1Turn ? getPlayer1Name() : getPlayer2Name();
      turnLabel.setText(winner + " wins!");
      if (player1Turn) scorePlayer1++;
      else scorePlayer2++;
      updateScores();
      newGameButton.setVisible(true);
      disableBoard();
      return;
    }

    if (isBoardFull()) {
      gameOver = true;
      turnLabel.setText("It's a draw!");
      newGameButton.setVisible(true);
      return;
    }

    player1Turn = !player1Turn;
    updateTurnLabel();
  }

  private int findLowestEmptyRow(int col) {
    for (int row = ROWS - 1; row >= 0; row--) {
      if (board[row][col] == 0) {
        return row;
      }
    }
    return -1; // Column is full
  }

  private void drawDisc(int row, int col, Color color) {
    Circle disc = new Circle(RADIUS, color);
    disc.setCenterX(CELL_SIZE / 2.0);
    disc.setCenterY(CELL_SIZE / 2.0);

    Pane cell = (Pane) gameGrid.getChildren().get(row * COLS + col);
    cell.getChildren().add(disc);
  }

  private boolean checkWin(int row, int col) {
    int player = board[row][col];

    // Check horizontal
    if (countConsecutive(row, col, 0, 1, player) >= 4) return true;

    // Check vertical
    if (countConsecutive(row, col, 1, 0, player) >= 4) return true;

    // Check diagonal (top-left to bottom-right)
    if (countConsecutive(row, col, 1, 1, player) >= 4) return true;

    // Check diagonal (top-right to bottom-left)
    if (countConsecutive(row, col, 1, -1, player) >= 4) return true;

    return false;
  }

  private int countConsecutive(int row, int col, int rowDir, int colDir, int player) {
    int count = 1; // Count the starting cell

    // Check in positive direction
    count += countInDirection(row, col, rowDir, colDir, player);

    // Check in negative direction
    count += countInDirection(row, col, -rowDir, -colDir, player);

    return count;
  }

  private int countInDirection(int row, int col, int rowDir, int colDir, int player) {
    int count = 0;
    int currentRow = row + rowDir;
    int currentCol = col + colDir;

    while (currentRow >= 0 && currentRow < ROWS &&
           currentCol >= 0 && currentCol < COLS &&
           board[currentRow][currentCol] == player) {
      count++;
      currentRow += rowDir;
      currentCol += colDir;
    }

    return count;
  }

  private boolean isBoardFull() {
    for (int col = 0; col < COLS; col++) {
      if (board[0][col] == 0) {
        return false;
      }
    }
    return true;
  }

  private void disableBoard() {
    gameGrid.setDisable(true);
  }

  private void enableBoard() {
    gameGrid.setDisable(false);
  }

  private void updateTurnLabel() {
    turnLabel.setText((player1Turn ? getPlayer1Name() : getPlayer2Name()) + "'s Turn");
  }

  private void updateScores() {
    scorePlayer1Label.setText(getPlayer1Name() + ": " + scorePlayer1);
    scorePlayer2Label.setText(getPlayer2Name() + ": " + scorePlayer2);
  }

  @FXML
  private void handleNewGame() {
    initializeBoard();
    createGameGrid();
    player1Turn = true;
    gameOver = false;
    updateTurnLabel();
    enableBoard();
    newGameButton.setVisible(false);
  }

  @FXML
  private void handleRestart() {
    scorePlayer1 = 0;
    scorePlayer2 = 0;
    handleNewGame();
    updateScores();
  }

  @FXML
  private void handleClose() {
    Stage stage = (Stage) closeButton.getScene().getWindow();
    stage.close();
  }

  private String getPlayer1Name() {
    return (player1NameField != null && !player1NameField.getText().isEmpty()) ?
           player1NameField.getText() : "Player 1 (Red)";
  }

  private String getPlayer2Name() {
    return (player2NameField != null && !player2NameField.getText().isEmpty()) ?
           player2NameField.getText() : "Player 2 (Yellow)";
  }

  private void showAlert(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}