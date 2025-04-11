package com.omg.gui;

import java.io.IOException;
import java.util.List;

import com.omg.games.matchmaking.Room;
import com.omg.games.serverhandlers.MatchmakingServerHandler;
import com.omg.types.Result;
import com.omg.types.Types;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class TicTacToeRoomSelectionController
{
  @FXML
  private BorderPane mainPane;

  @FXML
  private TableView<RoomElement> roomsTable;

  @FXML
  private TableColumn<RoomElement, String> roomNameColumn;

  @FXML
  private TableColumn<RoomElement, String> playerCountColumn;

  @FXML
  private TableColumn<RoomElement, String> roomStatusColumn;

  @FXML
  private TextField roomNameField;

  @FXML
  private ChoiceBox<String> visibilityChoiceBox;

  @FXML
  private ImageView pageImage;

  @FXML
  private Button createRoomButton;

  @FXML
  private Button joinRoomButton;

  @FXML
  private Button playButton;

  @FXML
  private Label statusLabel;

  private double                      initialWidth   = -1;
  private double                      initialHeight  = -1;
  private GaussianBlur                blurEffect     = new GaussianBlur(0);
  private ObservableList<RoomElement> availableRooms = FXCollections.observableArrayList();

  // For polling room status – we can update the Play button when a second player
  // has joined.
  private Timeline m_RoomStatusTimer;
  private String   m_sCurrentRoomName = null; // tracks the room that was joined or created
  private String   m_sCurrentRoomID   = null;
  private Room     m_CurrentRoom      = null;

  private enum StatusType
  {
    INFO, SUCCESS, ERROR;
  }

  @FXML
  public void initialize()
  {
    roomsTable.setItems(availableRooms);
    roomNameColumn.setCellValueFactory(cellData -> cellData.getValue().roomNameProperty());
    playerCountColumn.setCellValueFactory(cellData -> cellData.getValue().playerCountProperty());
    roomStatusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

    visibilityChoiceBox.setItems(FXCollections.observableArrayList("Public"));
    visibilityChoiceBox.setValue("Public");

    // Disable the play button by default until the room is ready
    playButton.setDisable(true);

    refreshRoomList();

    // Custom row factory to highlight selection
    roomsTable.setRowFactory(tv ->
    {
      TableRow<RoomElement> row = new TableRow<>();
      row.selectedProperty().addListener((obs, wasSelected, isNowSelected) ->
      {
        if (isNowSelected)
        {
          row.setStyle("-fx-background-color: #3c8dbc; -fx-text-fill: white;");
        } else
        {
          row.setStyle(""); // reset to default when not selected
        }
      });
      return row;
    });
  }

  /**
   * Refresh the table of available rooms. In this example we call a server
   * handler to get all rooms for "tictactoe" and then update our ObservableList.
   */
  private void refreshRoomList()
  {
    availableRooms.clear();

    Result<List<Room>> allRooms = MatchmakingServerHandler.getAllRoomsForGameType("tictactoe");

    for (Room room : allRooms.getValue().get())
    {
      int    uiUserCount = room.getUsers().size();
      String sStatus     = (uiUserCount < 2) ? "Waiting" : "Full";

      if (m_sCurrentRoomID != null && room.getRoomId().equals(m_sCurrentRoomID))
      {
        m_CurrentRoom = room;
      }

      availableRooms.add(new RoomElement(room.getRoomId(), room.getRoomName(), String.format("%s/2", uiUserCount), sStatus));
    }
  }

  /**
   * Called when the user clicks the "Join Selected Room" button. In this version
   * we check if a room is selected and then try to join it. Instead of dialogs,
   * we update our statusLabel.
   */
  @FXML
  private void handleJoinRoom(ActionEvent event)
  {
    RoomElement selectedRoom = roomsTable.getSelectionModel().getSelectedItem();
    if (selectedRoom == null)
    {
      updateStatus("No Room Selected. Please select a room to join.", StatusType.ERROR);
      return;
    }
    if ("Full".equals(selectedRoom.getStatus()))
    {
      updateStatus("Cannot join room. Room is already full.", StatusType.ERROR);
      return;
    }

    Result<Room> joinResult = MatchmakingServerHandler.joinRoom("tictactoe", selectedRoom.getRoomID());
    if (joinResult.failed())
    {
      updateStatus("Failed to join room: " + joinResult.getErrorMessage(), StatusType.ERROR);
      return;
    }
    // Save the room name and update the status.
    m_CurrentRoom      = joinResult.getValue().get();
    m_sCurrentRoomName = selectedRoom.getRoomName();
    m_sCurrentRoomID   = selectedRoom.getRoomID();

    updateStatus("Joined room '" + m_sCurrentRoomName + "'. Waiting for a second player...", StatusType.INFO);
    startRoomStatusPolling(m_sCurrentRoomID);
  }

  /**
   * Called when the user clicks "Create Room". It validates the room name and
   * then creates the room. Instead of popping up alerts, it reports status
   * through the statusLabel.
   */
  @FXML
  private void handleCreateRoom(ActionEvent event)
  {
    String roomName   = roomNameField.getText().trim();
    String visibility = visibilityChoiceBox.getValue();
    if (roomName.isEmpty())
    {
      updateStatus("Room name is required. Please enter a valid room name.", StatusType.ERROR);
      return;
    }
    Result<Room> roomResult = MatchmakingServerHandler.createRoom("tictactoe", roomName);
    if (roomResult.failed())
    {
      updateStatus("Failed to create room: " + roomResult.getErrorMessage(), StatusType.ERROR);
      return;
    }

    // Creating a room automatically places you in it.
    m_CurrentRoom      = roomResult.getValue().get();
    m_sCurrentRoomName = roomName;
    m_sCurrentRoomID   = m_CurrentRoom.getRoomId();

    updateStatus("Room '" + m_sCurrentRoomName + "' created. Waiting for a second player to join...", StatusType.INFO);

    refreshRoomList();

    startRoomStatusPolling(m_sCurrentRoomID);

    // If needed, the visibility parameter can be used in further logic.
    Types.ignoreUnused(visibility);
  }

  /**
   * Called when the user clicks the Play button. The Play button will be enabled
   * only if room conditions are met.
   */
  @FXML
  private void playGame(ActionEvent event)
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(TicTacToeController.class.getResource("TicTacToe.fxml"));
      Parent     root   = loader.load();

      TicTacToeController ticTacToeController = loader.getController();
      ticTacToeController.setRoom(m_CurrentRoom);
      ticTacToeController.initializeGame();

      Scene scene = new Scene(root);
      Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
      stage.setScene(scene);
      stage.show();

    } catch (IOException e)
    {
      e.printStackTrace();
      updateStatus("Error: Unable to load Tic Tac Toe game. " + e.getMessage(), StatusType.ERROR);
    }
  }

  /**
   * Begins polling the room by name every couple of seconds to see if it is full.
   * Once the room is full (e.g. 2 players are present), the Play button is
   * enabled.
   */
  private void startRoomStatusPolling(String sRoomID)
  {
    if (m_RoomStatusTimer != null)
    {
      m_RoomStatusTimer.stop();
    }
    m_RoomStatusTimer = new Timeline(new KeyFrame(Duration.seconds(2), event ->
    {
      checkRoomStatus(sRoomID);
    }));
    m_RoomStatusTimer.setCycleCount(Timeline.INDEFINITE);
    m_RoomStatusTimer.play();
  }

  /**
   * Checks the room status for the given room name. In this example we simply
   * refresh the room list and search for the room. If its status is “Full”, we
   * enable Play.
   */
  private void checkRoomStatus(String sRoomID)
  {
    refreshRoomList();
    for (RoomElement r : availableRooms)
    {
      if (r.getRoomID().equals(sRoomID))
      {
        if ("Full".equals(r.getStatus()))
        {
          playButton.setDisable(false);
          updateStatus("Room is full. Press Play to start the game.", StatusType.SUCCESS);
          if (m_RoomStatusTimer != null)
          {
            m_RoomStatusTimer.stop();
          }
        }
        return;
      }
    }
    // If the room is not found (perhaps it was closed), update the status.
    updateStatus("The room '" + sRoomID + "' was not found. It might have been closed.", StatusType.ERROR);
    if (m_RoomStatusTimer != null)
    {
      m_RoomStatusTimer.stop();
    }
  }

  public void setBorderPane(BorderPane pane)
  {
    this.mainPane = pane;

    mainPane.widthProperty().addListener((obs, oldWidth, newWidth) -> updateBlur());
    mainPane.heightProperty().addListener((obs, oldHeight, newHeight) -> updateBlur());

    pageImage.setEffect(blurEffect);

    updateBlur();
  }

  private void updateBlur()
  {
    if (initialWidth <= 0 || initialHeight <= 0)
      return;

    double currentWidth  = mainPane.getWidth();
    double currentHeight = mainPane.getHeight();

    if (currentWidth > initialWidth || currentHeight > initialHeight)
    {
      double blur       = ((currentWidth - initialWidth) + (currentHeight - initialHeight)) / 10;
      double blurRadius = Math.min((blur - 1), 5000);
      blurEffect.setRadius(blurRadius);
    } else
    {
      blurEffect.setRadius(0);
    }
  }

  public void setInitialWidth(double initialWidth)
  {
    this.initialWidth = initialWidth;
  }

  public void setInitialHeight(double initialHeight)
  {
    this.initialHeight = initialHeight;
  }

  /**
   * Instead of showing pop-up alerts, update the status label here. The method
   * also changes the text color based on the type of message.
   */
  private void updateStatus(String message, StatusType type)
  {
    if (statusLabel != null)
    {
      statusLabel.setText(message);
      switch (type)
      {
        case SUCCESS:
          statusLabel.setStyle("-fx-text-fill: green;");
        break;
        case ERROR:
          statusLabel.setStyle("-fx-text-fill: red;");
        break;
        case INFO:
        default:
          statusLabel.setStyle("-fx-text-fill: white;");
        break;
      }
    }
  }

  public static class RoomElement
  {
    private final SimpleStringProperty roomID;
    private final SimpleStringProperty roomName;
    private final SimpleStringProperty playerCount;
    private final SimpleStringProperty status;

    public RoomElement(String roomID, String roomName, String playerCount, String status)
    {
      this.roomID      = new SimpleStringProperty(roomID);
      this.roomName    = new SimpleStringProperty(roomName);
      this.playerCount = new SimpleStringProperty(playerCount);
      this.status      = new SimpleStringProperty(status);
    }

    public String getRoomID()
    {
      return roomID.get();
    }

    public String getRoomName()
    {
      return roomName.get();
    }

    public SimpleStringProperty roomNameProperty()
    {
      return roomName;
    }

    public String getPlayerCount()
    {
      return playerCount.get();
    }

    public SimpleStringProperty playerCountProperty()
    {
      return playerCount;
    }

    public String getStatus()
    {
      return status.get();
    }

    public SimpleStringProperty statusProperty()
    {
      return status;
    }
  }
}
