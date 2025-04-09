package com.omg.gui;

import com.omg.games.connectfour.Cell;
import com.omg.games.connectfour.Colour;
import com.omg.games.connectfour.ConnectFourGame;
import com.omg.games.connectfour.GameStatus;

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

  private ConnectFourGame game;
  private static final int ROWS = 6;
  private static final int COLS = 7;
  private static Image redImage;
  private static Image blackImage;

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

  private int player1Score = 0;
  private int player2Score = 0;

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

    startNewGame();
  }

  @FXML
  private void handleColumnClick(ActionEvent event) {
    Button clickedButton = (Button) event.getSource();
    String buttonId = clickedButton.getId();

    // Extract column from button ID (format is "cell{row}{col}")
    int col = Character.getNumericValue(buttonId.charAt(buttonId.length() - 1));

    // Make the move in the game logic
    boolean moveSuccessful = game.playerMove(col);

    if (moveSuccessful) {
      // Update the UI based on the game state
      refreshBoard();

      // Check game status
      GameStatus status = game.getGameStatus();
      if (status != GameStatus.IN_PROGRESS) {
        handleGameEnd(status);
      } else {
        updateStatusText();
      }
    }
  }

  private void refreshBoard() {
    // Clear all pieces from the board
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        String buttonId = "cell" + row + col;
        Button cellButton = (Button) board.lookup("#" + buttonId);
        if (cellButton != null) {
          cellButton.setGraphic(null);
        }
      }
    }

    // Add pieces based on game board state
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        Cell cell = game.getConnectFourBoard().getCell(row, col);
        if (cell != null && cell.getChecker() != null) {
          String buttonId = "cell" + row + col;
          Button cellButton = (Button) board.lookup("#" + buttonId);
          if (cellButton != null) {
            cellButton.setGraphic(getSymbol(cell.getChecker().getColour()));
          }
        }
      }
    }
  }

  private void handleGameEnd(GameStatus status) {
    disableBoard();
    newGameButton.setVisible(true);

    switch (status) {
      case RED_WON:
        statusText.setText(player1Name.getText() + " Wins!");
        player1Score++;
        break;
      case BLACK_WON:
        statusText.setText(player2Name.getText() + " Wins!");
        player2Score++;
        break;
      case DRAW:
        statusText.setText("It's a Draw!");
        break;
      case RED_FORFEIT:
        statusText.setText(player2Name.getText() + " Wins by Forfeit!");
        player2Score++;
        break;
      case BLACK_FORFEIT:
        statusText.setText(player1Name.getText() + " Wins by Forfeit!");
        player1Score++;
        break;
      case RED_TIME_UP:
        statusText.setText(player2Name.getText() + " Wins by Timeout!");
        player2Score++;
        break;
      case BLACK_TIME_UP:
        statusText.setText(player1Name.getText() + " Wins by Timeout!");
        player1Score++;
        break;
    }

    updateScores();
  }

  @FXML
  private void startNewGame() {
    // Initialize new game
    String player1Name = player1NameField.getText().isEmpty() ? "Player 1" : player1NameField.getText();
    String player2Name = player2NameField.getText().isEmpty() ? "Player 2" : player2NameField.getText();

    // Using dummy IDs (0) and time limit (300 seconds = 5 minutes)
    game = new ConnectFourGame(0, player1Name, 0, player2Name, 300);

    // Clear the board
    refreshBoard();

    // Enable board and update status
    enableBoard();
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
    statusText.setText(game.getCurrentPlayer().getPlayerName() + "'s Turn");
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

  private void enableBoard() {
    for (int row = 0; row < ROWS; row++) {
      for (int col = 0; col < COLS; col++) {
        String buttonId = "cell" + row + col;
        Button cellButton = (Button) board.lookup("#" + buttonId);
        if (cellButton != null) {
          cellButton.setDisable(false);
        }
      }
    }
  }

  private void updateScores() {
    player1ScoreText.setText(String.valueOf(player1Score));
    player2ScoreText.setText(String.valueOf(player2Score));
  }

  private ImageView getSymbol(Colour colour) {
    ImageView imageView = new ImageView(colour == Colour.RED ? redImage : blackImage);
    imageView.setFitWidth(48);
    imageView.setFitHeight(48);
    return imageView;
  }

  @FXML
  private void player1Forfeit() {
    game.playerForfeit(game.getPlayers().get(0));
    handleGameEnd(game.getGameStatus());
  }

  @FXML
  private void player2Forfeit() {
    game.playerForfeit(game.getPlayers().get(1));
    handleGameEnd(game.getGameStatus());
  }
}