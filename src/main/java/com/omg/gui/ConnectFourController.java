package com.omg.gui;

import java.util.Objects;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

public class ConnectFourController {

  private char currentPlayer = 'R'; // R for Red (Player 1), Y for Yellow (Player 2)
  private static final int ROWS = 6;
  private static final int COLS = 7;
  private boolean gameWon = false;
  private boolean gameDraw = false;
  private static Image redImage; // Image for red pieces
  private static Image blackImage; // Image for yellow pieces

  @FXML private GridPane board;
  @FXML private Button resetButton;
  @FXML private Button newGameButton;
  @FXML private Text statusText;
  @FXML private Text player1Name;
  @FXML private Text player2Name;
  @FXML private Text player1ScoreText;
  @FXML private Text player2ScoreText;
  @FXML private TextField player1NameField;
  @FXML private TextField player2NameField;
  @FXML private ImageView player1Symbol;
  @FXML private ImageView player2Symbol;
  @FXML private ImageView player1ProfilePicture;
  @FXML private ImageView player2ProfilePicture;

  @FXML
  private int        player1Score = 0;
  @FXML
  private int        player2Score = 0;
  private String[][] boardState   = new String[ROWS][COLS]; // Track game state

  @FXML
  public void initialize() {
    // Initialize the board buttons
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        String buttonId = "cell" + row + col;
        Button button = (Button) board.lookup("#" + buttonId);
        if (button != null) {
          button.setOnAction(this::handleColumnClick);
        }
      }
    }

    // Load piece images
    redImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream(
      "/com/omg/gui/assets/images/red_piece.png")));
    blackImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream(
      "/com/omg/gui/assets/images/black_piece.png")));

    updateStatusText();
    newGameButton.setVisible(false);
  }

  @FXML
  private void handleColumnClick(ActionEvent event) {
    if (gameWon || gameDraw) return;

    Button clickedButton = (Button) event.getSource();
    String buttonId = clickedButton.getId();

    // Extract column from button ID (format is "cell{row}{col}")
    int col = Character.getNumericValue(buttonId.charAt(buttonId.length() - 1));

    // Find the first empty row in the selected column
    for (int row = ROWS - 1; row >= 0; row--) {
      String buttonIdToCheck = "cell" + row + col;
      Button cellButton = (Button) board.lookup("#" + buttonIdToCheck);

      if (cellButton != null && cellButton.getGraphic() == null) {
        // Place the player's piece
        ImageView piece = getSymbol(currentPlayer);
        cellButton.setGraphic(piece);
        boardState[row][col] = String.valueOf(currentPlayer);

        if (checkWin(row, col)) {
          gameWon = true;
          statusText.setText(getCurrentPlayerName() + " Wins!");
          disableBoard();
          newGameButton.setVisible(true);
          updateScores();
        } else if (isBoardFull()) {
          gameDraw = true;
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
    // Clear all pieces from the board
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        String buttonId = "cell" + row + col;
        Button cellButton = (Button) board.lookup("#" + buttonId);
        if (cellButton != null) {
          cellButton.setGraphic(null);
          cellButton.setDisable(false);
          boardState[row][col] = null;
        }
      }
    }

    currentPlayer = 'R';
    gameWon = false;
    gameDraw = false;
    updateStatusText();
    newGameButton.setVisible(false);
  }

  @FXML
  private void resetGame() {
    startNewGame();
    player1Score = 0;
    player2Score = 0;
    updateScores();
  }

  @FXML
  public void setPlayer1Name(ActionEvent actionEvent) {
    String name = player1NameField.getText();
    if (!name.isEmpty()) {
      player1Name.setText(name);
    }
  }

  @FXML
  public void setPlayer2Name(ActionEvent actionEvent) {
    String name = player2NameField.getText();
    if (!name.isEmpty()) {
      player2Name.setText(name);
    }
  }

  private void updateStatusText() {
    statusText.setText(getCurrentPlayerName() + "'s Turn");
  }

  private void togglePlayer() {
    currentPlayer = (currentPlayer == 'R') ? 'B' : 'R';
  }

  private void disableBoard() {
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        String buttonId = "cell" + row + col;
        Button cellButton = (Button) board.lookup("#" + buttonId);
        if (cellButton != null) {
          cellButton.setDisable(true);
        }
      }
    }
  }

  private boolean isBoardFull() {
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        if (boardState[row][col] == null) {
          return false;
        }
      }
    }
    return true;
  }

  private boolean checkWin(int row, int col) {
    // Check horizontal, vertical, and diagonal lines for 4 in a row
    return checkDirection(row, col, 0, 1) ||  // Horizontal
           checkDirection(row, col, 1, 0) ||  // Vertical
           checkDirection(row, col, 1, 1) ||  // Diagonal down-right
           checkDirection(row, col, 1, -1);   // Diagonal down-left
  }

  private boolean checkDirection(int row, int col, int rowDir, int colDir) {
    int count = 1; // Start with the current cell

    // Check in positive direction
    count += countInDirection(row, col, rowDir, colDir);
    // Check in negative direction
    count += countInDirection(row, col, -rowDir, -colDir);

    return count >= 4;
  }

  private int countInDirection(int row, int col, int rowDir, int colDir) {
    int count = 0;
    int r = row + rowDir;
    int c = col + colDir;

    while (r >= 0 && r < ROWS && c >= 0 && c < COLS &&
           boardState[r][c] != null &&
           boardState[r][c].equals(String.valueOf(currentPlayer))) {
      count++;
      r += rowDir;
      c += colDir;
    }

    return count;
  }

  private void updateScores() {
    if (currentPlayer == 'R') {
      player1Score++;
      player1ScoreText.setText(String.valueOf(player1Score));
    } else {
      player2Score++;
      player2ScoreText.setText(String.valueOf(player2Score));
    }
  }

  private String getCurrentPlayerName() {
    return currentPlayer == 'R' ? getPlayer1Name() : getPlayer2Name();
  }

  private String getPlayer1Name() {
    return (player1NameField != null && !player1NameField.getText().isEmpty()) ?
           player1NameField.getText() : "Player 1";
  }

  private String getPlayer2Name() {
    return (player2NameField != null && !player2NameField.getText().isEmpty()) ?
           player2NameField.getText() : "Player 2";
  }

  private ImageView getSymbol(char player) {
    ImageView imageView = new ImageView(player == 'R' ? redImage : blackImage);
    imageView.setFitWidth(48);
    imageView.setFitHeight(48);
    return imageView;
  }
}