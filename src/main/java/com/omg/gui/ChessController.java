package com.omg.gui;

import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.usermanagement.ProfileService;

import java.util.Objects;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

public class ChessController {

  //TODO: Get the player who is starting first and their symbol from the server
  private User currentPlayer;
  private boolean gameWon = false;  // Boolean denoting whether the game has been won by a player with 3 in a row
  private boolean gameDraw = false; // Boolean denoting whether the game has ended in a draw

  private static Image xImage;
  private static Image oImage;
  private User playerWhite;
  private User playerBlack;

  private String[][]       chessBoardState = new String[3][3]; // The board storing the state of the game even through displayBoardRefresh()

  @FXML private Text statusText;

  @FXML private GridPane chessGrid;

  @FXML private Text playerWhiteName, playerBlackName;

  @FXML private Text playerWhiteScore, playerBlackScore;

  @FXML private Button[][] chessBoardButtons = new Button[8][8];

  /**
   * Initialize the chess controller
   */
  @FXML
  public void initialize() {

    // Assign players
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User        currentUser        = userService.getUser().orElse(null);
    User        otherUser = getOtherUser();

    boolean isPlayerWhite = Math.random() > 0.5;

    if (isPlayerWhite) {
      playerWhite = currentUser;
      playerBlack = otherUser;
      playerWhiteName.setText(Objects.requireNonNull(playerWhite).getUsername());
      playerBlackName.setText(Objects.requireNonNull(playerBlack).getUsername());
    } else {
      playerWhite = otherUser;
      playerBlack = currentUser;
      playerWhiteName.setText(Objects.requireNonNull(playerWhite).getUsername());
      playerBlackName.setText(Objects.requireNonNull(playerBlack).getUsername());
    }

    currentPlayer = playerWhite;
    System.out.println(playerWhite.getUsername() + " is playing White");
    System.out.println(playerBlack.getUsername() + " is playing Black");

    // Initialize the board
    for (int row = 0; row < 8; row++) {
      for (int col = 0; col < 8; col++) {
        String buttonId = String.format("cell%s%d", getCharForNumber(col + 1), row + 1);
        Button button = (Button) chessGrid.lookup("#" + buttonId);
        if (button != null) {
          chessBoardButtons[row][col] = button;
          chessBoardState[row][col] = "";
          button.setOnAction(this::handleCellClick);
        }
      }
    }

    // Load images
    xImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/omg/gui/assets/images/x_image.png")));
    oImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/omg/gui/assets/images/o_image.png")));
    updateTurnStatus();
  }

  private String getCharForNumber(int i) {
    return i > 0 && i < 27 ? String.valueOf((char)(i + 64)) : null;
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
        if (chessBoardButtons[i][j] == clicked) {
          row = i;
          col = j;
          break;
        }
      }
    }

    // Check that cell is empty
    if (row != -1 && col != -1 && clicked.getText().isEmpty() && clicked.getGraphic() == null) {
        // Set cell to player symbol
        clicked.setText(getText(currentPlayer));
        clicked.setGraphic(getSymbol(currentPlayer));
        // Put move into board state which is preserved on refresh
        chessBoardState[row][col] = getText(currentPlayer);
        refreshBoardDisplay();


      boolean xForfeit = false;
      boolean oForfeit = false;
      boolean xTimeUp = false;
      boolean oTimeUp = false;

      // Allows playing locally pending server query implementation
      if (currentPlayer == playerWhite) {
        currentPlayer = playerBlack;
      } else if (currentPlayer == playerBlack) {
        currentPlayer = playerWhite;
      }

      //TODO: Query server for opponents moves, place it into ticTacToeStateBoard, then refreshBoardDisplay()
      //TODO: Query server for game status & set corresponding flag

      // Display status message based on the outcome of the game
      if (gameWon) {
        statusText.setText(currentPlayer.getUsername() + " Wins!");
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
    statusText.setText(currentPlayer.getUsername() + "'s Turn");
  }

  /**
   * Disable the board upon game end to prevent player from interacting with it
   */
  private void disableBoard() {
    for (Button[] row : chessBoardButtons)
      for (Button cell : row)
        cell.setDisable(true);
  }

  /**
   * Refreshes the board when a move is made by either player
   */
  private void refreshBoardDisplay() {
    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        Button button = chessBoardButtons[row][col];
        if (button != null) {
          button.setText(chessBoardState[row][col]);
        }
      }
    }
  }

  /**
   * Get the image of the symbol that the player represents
   * @param user - the user
   * @return - the image of the symbol of the player
   */
  @FXML
  private ImageView getSymbol(User user) {
    ImageView imageView = new ImageView(user == playerWhite ? xImage : oImage);
    imageView.setFitWidth(48);
    imageView.setFitHeight(48);
    return imageView;
  }


  /**
   *
   * @param user - the player
   * @return the text "X" or "O" that corresponds to the player
   */
  private String getText(User user) {
    return user == playerWhite ? "X" : "O";
  }

  /**
   * Temporary method to retrieve a fixed user from the database
   *
   * @return user with username - justaplayer (create an account for this user)
   */
  public User getOtherUser() {
    Result<User> userResult = ProfileService.findByUsername("justaplayer");

    return userResult.getValue().get();
  }

}