package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

import java.util.Objects;

public class TicTacToeController {

  //TODO: Get the player who is starting first and their symbol from the server
  private char currentPlayer = 'X'; // The player whose turn it is currently
  private boolean gameWon = false;  // Boolean denoting whether the game has been won by a player with 3 in a row
  private boolean gameDraw = false; // Boolean denoting whether the game has ended in a draw
  private static Image xImage; // The image of the X symbol
  private static Image oImage; // The image of the O symbol

  private String[][] ticTacToeBoardState = new String[3][3]; // The board storing the state of the game even through displayBoardRefresh()
  @FXML
  private Text statusText; // The text displaying the turn of the current player or game ending status
  @FXML
  GridPane ticTacToeBoardGrid;  // Gridpane that houses the ticTacToeBoard buttons
  @FXML
  private Button[][] ticTacToeBoardButtons = new Button[3][3]; // 2D array of buttons to represent tic tac toe cells

  @FXML private Text playerXName, playerOName; // The names of the players
  @FXML private TextField playerXNameField, playerONameField; // The TextField that the player names will be visible in

  /**
   * Initialize the tic tac toe controller
   */
  @FXML
  public void initialize() {

    // Initialize the board
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        String buttonId = String.format("cell%d%d", row, col);
        Button button = (Button) ticTacToeBoardGrid.lookup("#" + buttonId);
        if (button != null) {
          ticTacToeBoardButtons[row][col] = button;
          button.setOnAction(this::handleCellClick);
        }
      }
    }
    xImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/omg/gui/assets/images/x_image.png")));
    oImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/omg/gui/assets/images/o_image.png")));
    updateTurnStatus();
  }

  /**
   * Handle the event that a cell is clicked by the player
   * @param event - the click of a button
   */
  @FXML
  private void handleCellClick(javafx.event.ActionEvent event) {
    Button clicked = (Button) event.getSource();

    // Inform user that buttons cannot be pressed
    if (clicked.isDisabled()) {
      System.out.println("Game Over! No more moves can be made.");
      return;
    }

    // Find the row and col of the clicked button
    int row = -1, col = -1;
    for (int i = 0; i < 3; i++) {
      for (int j = 0; j < 3; j++) {
        if (ticTacToeBoardButtons[i][j] == clicked) {
          row = i;
          col = j;
          break;
        }
      }
    }

    // Check that cell is empty
    if (row != -1 && col != -1 && clicked.getText().isEmpty() && clicked.getGraphic() == null) {
      // Set cell to player symbol
      clicked.setText(String.valueOf(currentPlayer));
      clicked.setGraphic(getSymbol(currentPlayer));
      // Put move into board state which is preserved on refresh
      ticTacToeBoardState[row][col] =String.valueOf(currentPlayer);
      refreshBoardDisplay();


      boolean xForfeit = false;
      boolean oForfeit = false;
      boolean xTimeUp = false;
      boolean oTimeUp = false;

      //TODO: Query server for opponents moves, place it into ticTacToeStateBoard, then refreshBoardDisplay()
      //TODO: Query server for game status & set corresponding flag
      /*
      if () {
        gameWon = true;
      } else if () {
        gameDraw = true;
      } else if () {
        xForfeit = true;
      } else if () {
        oForfeit = true;
      } else if () {
        xTimeUp = true;
      } else if () {
        oTimeUp = true;
      }
      */

      // Display status message based on the outcome of the game
      if (gameWon) {
        statusText.setText(getCurrentPlayerName() + " Wins!");
        disableBoard();
      } else if (gameDraw) {
        statusText.setText("It's a Draw!");
        disableBoard();
      } else if (xForfeit){
        statusText.setText("X Wins by Forfeit!");
        disableBoard();
      }else if (oForfeit){
        statusText.setText("O Wins by Forfeit!");
        disableBoard();
      }else if (xTimeUp){
        statusText.setText("X Wins by Timeout!");
        disableBoard();
      }else if (oTimeUp){
        statusText.setText("X Wins by Timeout!");
        disableBoard();
      } else {
        updateTurnStatus();
      }
    }
  }

  /**
   * Set the statusText of the game to reflect whose move it is
   */
  private void updateTurnStatus() {
    statusText.setText("Player " + (currentPlayer == 'X' ? playerXName : playerOName) + "'s Turn");
  }

  /**
   * Disable the board upon game end to prevent player from interacting with it
   */
  private void disableBoard() {
    for (Button[] row : ticTacToeBoardButtons)
      for (Button cell : row)
        cell.setDisable(true);
  }

  /**
   * Refreshes the board when a move is made by either player
   */
  private void refreshBoardDisplay() {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        Button button = ticTacToeBoardButtons[row][col];
        if (button != null) {
          button.setText(ticTacToeBoardState[row][col]);
        }
      }
    }
  }

  /**
   * Get the name of the current player
   * @return - the name of the current player
   */
  @FXML
  private String getCurrentPlayerName() {
    return currentPlayer == 'X' ? getPlayerXName() : getPlayerOName();
  }

  /**
   * Get the name of player whose symbol is X
   * @return the name of the player whose symbol is X
   */
  private String getPlayerXName() {
    return (playerXNameField != null && !playerXNameField.getText().isEmpty()) ? playerXNameField.getText() : "Player X";
  }

  /**
   * Get the name of the player whose symbol is O
   * @return the name of the player whose symbol is O
   */
  private String getPlayerOName() {
    return (playerONameField != null && !playerONameField.getText().isEmpty()) ? playerONameField.getText() : "Player O";
  }

  /**
   * Set the name of the player whose symbol is O
   */
  @FXML
  private void setPlayerXName() {
    playerXName.setText(playerXNameField.getText());
  }

  /**
   * Set the name of the player whose symbol is O
   */
  @FXML
  private void setPlayerOName() {
    playerOName.setText(playerONameField.getText());
  }

  /**
   * Get the image of the symbol that is
   * @param player - the symbol of the player (X or O)
   * @return - the image of the symbol of the player
   */
  @FXML
  private ImageView getSymbol(char player) {
    ImageView imageView = new ImageView(player == 'X' ? xImage : oImage);
    imageView.setFitWidth(48);
    imageView.setFitHeight(48);
    return imageView;
  }

}