package com.omg.gui;

import com.omg.games.matchmaking.Room;
import com.omg.games.tictactoe.GameState;
import com.omg.games.tictactoe.Marker;
import com.omg.games.tictactoe.TicTacToeGame;
import com.omg.log.Log;
import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;

import com.omg.types.Result;

import com.omg.usermanagement.ProfileService;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;

import java.util.Objects;

public class TicTacToeController
{
  private Room   m_Room;
  private String m_sSelfUsername;
  private String m_sOpponentUsername;
  private User   m_SelfUser;
  private User   m_OpponentUser;

  TicTacToeGame ticTacToeGame;

  // TODO: Get the player who is starting first and their symbol from the server
  private User    currentPlayer;
  private boolean gameWon  = false; // Boolean denoting whether the game has been won by a player with 3 in a row
  private boolean gameDraw = false; // Boolean denoting whether the game has ended in a draw

  private static Image xImage;
  private static Image oImage;
  private User         playerX;
  private User         playerO;

  private String[][] ticTacToeBoardState = new String[3][3]; // The board storing the state of the game even through displayBoardRefresh()

  @FXML
  private Text statusText;

  @FXML
  private GridPane ticTacToeGrid;

  @FXML
  private Text playerXName, playerOName;

  @FXML
  private Text playerXScore, playerOScore;

  @FXML
  private ImageView playerXProfileIcon, playerOProfileIcon;

  @FXML
  private Button[][] ticTacToeBoardButtons = new Button[3][3];

  /**
   * Initialize the tictactoe controller
   */
  @FXML
  public void initialize()
  {
  }

  public void initializeGame()
  {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    User        currentUser = userService.getUser().get();

    // Assign usernames.
    m_sSelfUsername = currentUser.getUsername();
    for (User user : m_Room.getUsers())
    {
      if (!user.getUsername().equals(m_sSelfUsername))
      {
        m_sOpponentUsername = user.getUsername();
        break;
      }
    }

    ticTacToeGame = new TicTacToeGame(1, m_sSelfUsername, 2, m_sOpponentUsername, 300);


    // Assign users.
    for (User user : m_Room.getUsers())
    {
      if (user.getUsername().equals(m_sSelfUsername))
      {
        m_SelfUser = user;
      }
      if (user.getUsername().equals(m_sOpponentUsername))
      {
        m_OpponentUser = user;
      }
    }

    // Use username.compareTo for consistency across clients.
    boolean bIsPlayerX = m_sSelfUsername.compareTo(m_sOpponentUsername) > 0;

    playerX = bIsPlayerX ? m_SelfUser : m_OpponentUser;
    playerO = bIsPlayerX ? m_OpponentUser : m_SelfUser;

    playerXName.setText(Objects.requireNonNull(playerX).getUsername());
    playerOName.setText(Objects.requireNonNull(playerO).getUsername());

    String playerXProfileIconPath = playerX.getProfileIcon();
    String playerOProfileIconPath = playerO.getProfileIcon();

    if (playerXProfileIconPath.startsWith("file:")) {
      playerXProfileIcon.setImage(new Image(playerXProfileIconPath));
    } else {
      playerXProfileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(playerXProfileIconPath))));
    }

    if (playerOProfileIconPath.startsWith("file:")) {
      playerOProfileIcon.setImage(new Image(playerOProfileIconPath));
    } else {
      playerOProfileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(playerOProfileIconPath))));
    }

    currentPlayer = playerX;
    Log.info(playerX.getUsername() + " is X");
    Log.info(playerO.getUsername() + " is O");

    // Initialize the board
    for (int row = 0; row < 3; row++)
    {
      for (int col = 0; col < 3; col++)
      {
        String buttonId = String.format("cell%d%d", row, col);
        Button button   = (Button) ticTacToeGrid.lookup("#" + buttonId);
        if (button != null)
        {
          ticTacToeBoardButtons[row][col] = button;
          ticTacToeBoardState[row][col]   = "";
          button.setOnAction(this::handleCellClick);
        }
      }
    }

    // Load images
    xImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/omg/gui/assets/images/x_image.png")));
    oImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/omg/gui/assets/images/o_image.png")));
    updateTurnStatus();
  }

  /**
   * Handle the event that a cell is clicked by the player
   *
   * @param event - the click of a button
   */
  @FXML
  private void handleCellClick(javafx.event.ActionEvent event)
  {
    Button clicked = (Button) event.getSource();

    // Inform user that buttons cannot be pressed
    if (clicked.isDisabled())
    {
      Log.info("Game Over! No more moves can be made.");
      return;
    }

    // Find the row and col of the clicked button
    int row = -1, col = -1;
    for (int i = 0; i < 3; i++)
    {
      for (int j = 0; j < 3; j++)
      {
        if (ticTacToeBoardButtons[i][j] == clicked)
        {
          row = i;
          col = j;
          break;
        }
      }
    }

    // Check that cell is empty
    if (row != -1 && col != -1 && clicked.getText().isEmpty() && clicked.getGraphic() == null)
    {
      // Set cell to player symbol
      clicked.setText(getText(currentPlayer));
      clicked.setGraphic(getSymbol(currentPlayer));
      // Put move into board state which is preserved on refresh
      ticTacToeBoardState[row][col] = getText(currentPlayer);

      if(currentPlayer == playerX)
      {
        ticTacToeGame.getBoard().setCell(row, col, Marker.X);
      }
      else
      {
        ticTacToeGame.getBoard().setCell(row, col, Marker.O);
      }

      refreshBoardDisplay();

      boolean xForfeit = false;
      boolean oForfeit = false;
      boolean xTimeUp  = false;
      boolean oTimeUp  = false;

      // Allows playing locally pending server query implementation
      if (currentPlayer == playerX)
      {
        currentPlayer = playerO;
      } else if (currentPlayer == playerO)
      {
        currentPlayer = playerX;
      }

      // Check if there is 3 in a row
      if(ticTacToeGame.getBoard().checkWin(ticTacToeGame.getCurrentPlayer().getMarker())){
          gameWon = true;
      }
      else if(ticTacToeGame.getBoard().isFull()){
        gameDraw = true;
      }

      // Display status message based on the outcome of the game
      if (gameWon)
      {
        statusText.setText(currentPlayer.getUsername() + " Wins!");
        disableBoard();
      } else if (gameDraw)
      {
        statusText.setText("It's a Draw!");
        disableBoard();
      } else if (xForfeit)
      {
        statusText.setText("X Wins by Forfeit!");
        disableBoard();
      } else if (oForfeit)
      {
        statusText.setText("O Wins by Forfeit!");
        disableBoard();
      } else if (xTimeUp)
      {
        statusText.setText("X Wins by Timeout!");
        disableBoard();
      } else if (oTimeUp)
      {
        statusText.setText("X Wins by Timeout!");
        disableBoard();
      } else
      {
        updateTurnStatus();
      }
    }
  }

  /**
   * Set the statusText of the game to reflect whose move it is
   */
  private void updateTurnStatus()
  {
    statusText.setText(currentPlayer.getUsername() + "'s Turn");
  }

  /**
   * Disable the board upon game end to prevent player from interacting with it
   */
  private void disableBoard()
  {
    for (Button[] row : ticTacToeBoardButtons)
      for (Button cell : row)
        cell.setDisable(true);
  }

  /**
   * Refreshes the board when a move is made by either player
   */
  private void refreshBoardDisplay()
  {
    for (int row = 0; row < 3; row++)
    {
      for (int col = 0; col < 3; col++)
      {
        Button button = ticTacToeBoardButtons[row][col];
        if (button != null)
        {
          button.setText(ticTacToeBoardState[row][col]);
        }
      }
    }
  }

  /**
   * Get the image of the symbol that the player represents
   *
   * @param user - the user
   * @return - the image of the symbol of the player
   */
  @FXML
  private ImageView getSymbol(User user)
  {
    ImageView imageView = new ImageView(user == playerX ? xImage : oImage);
    imageView.setFitWidth(48);
    imageView.setFitHeight(48);
    return imageView;
  }

  /**
   *
   * @param user - the player
   * @return the text "X" or "O" that corresponds to the player
   */
  private String getText(User user)
  {
    return user == playerX ? "X" : "O";
  }

  public void setRoom(Room room)
  {
    m_Room = room;
  }

  public Room getRoom()
  {
    return m_Room;
  }
}