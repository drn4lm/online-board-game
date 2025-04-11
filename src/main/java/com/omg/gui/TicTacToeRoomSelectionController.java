package com.omg.gui;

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

import java.io.IOException;
import java.util.List;

import com.omg.games.matchmaking.MatchmakingManager;
import com.omg.games.matchmaking.Room;
import com.omg.games.serverhandlers.MatchmakingServerHandler;
import com.omg.types.Result;
import com.omg.types.Types;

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

  private double initialWidth = -1;

  private double initialHeight = -1;

  private GaussianBlur blurEffect = new GaussianBlur(0);

  // ObservableList to hold available rooms
  private ObservableList<RoomElement> availableRooms = FXCollections.observableArrayList();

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

  private void refreshRoomList()
  {
    availableRooms.clear();

    Result<List<Room>> allRooms = MatchmakingServerHandler.getAllRoomsForGameType("tictactoe");

    for (var room : allRooms.getValue().get())
    {
      int uiUserCount = room.getUsers().size();

      availableRooms.add(new RoomElement(room.getRoomName(), String.format("%s/2", uiUserCount), (uiUserCount <= 1) ? "Waiting" : "Full"));
    }
  }

  /**
   * Joins the room selected in the TableView by navigating to the waiting room.
   */
  @FXML
  private void handleJoinRoom(ActionEvent event)
  {
    RoomElement selectedRoom = roomsTable.getSelectionModel().getSelectedItem();
    if (selectedRoom != null)
    {
      navigateToMatchmakingRoom(selectedRoom.getRoomName());
    } else
    {
      showAlert("No Room Selected", "Please select a room to join.");
    }
  }

  /**
   * Creates a new room from the form fields and navigates to the waiting room.
   */
  @FXML
  private void handleCreateRoom(ActionEvent event)
  {
    String roomName   = roomNameField.getText().trim();
    String visibility = visibilityChoiceBox.getValue();
    if (roomName.isEmpty())
    {
      showAlert("Room Name Required", "Please enter a valid room name.");
      return;
    }

    Result<Room> roomResult = MatchmakingServerHandler.createRoom("tictactoe", roomName);
    if (roomResult.failed())
    {
      showAlert("Failed to Create Room", roomResult.getErrorMessage());
    }

    Types.ignoreUnused(visibility);

    refreshRoomList();
  }

  @FXML
  private void playGame(ActionEvent event)
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(TicTacToeRoomSelectionController.class.getResource("TicTacToe.fxml"));
      Parent     root   = loader.load();
      Scene      scene  = new Scene(root);
      Stage      stage  = (Stage) ((Node) event.getSource()).getScene().getWindow();
      stage.setScene(scene);
      stage.show();
    } catch (IOException e)
    {
      e.printStackTrace();
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to load Tic Tac Toe");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }

  /**
   * Navigates to the waiting room UI (MatchmakingRoom.fxml), passing along the
   * room name.
   */
  private void navigateToMatchmakingRoom(String roomName)
  {
    try
    {
      FXMLLoader loader          = new FXMLLoader(getClass().getResource("MatchmakingRoom.fxml"));
      Parent     matchmakingRoom = loader.load();
      // Optionally pass the room name to the waiting room controller.
      // MatchmakingRoomController controller = loader.getController();
      // controller.setRoomName(roomName);
      Stage stage = (Stage) joinRoomButton.getScene().getWindow();
      stage.setScene(new Scene(matchmakingRoom));
      stage.show();
    } catch (IOException e)
    {
      e.printStackTrace();
      showAlert("Navigation Error", "Could not load the Matchmaking Room.");
    }
  }

  /**
   * Displays an informational alert dialog.
   */
  private void showAlert(String title, String message)
  {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setContentText(message);
    alert.showAndWait();
  }

  public void setBorderPane(BorderPane pane)
  {
    this.mainPane = pane;

    // Listen to size changes
    mainPane.widthProperty().addListener((obs, oldWidth, newWidth) -> updateBlur());
    mainPane.heightProperty().addListener((obs, oldHeight, newHeight) -> updateBlur());

    // Set initial effect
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
      double blur = ((currentWidth - initialWidth) + (currentHeight - initialHeight)) / 10;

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
   * A simple inner class representing a room.
   */
  public static class RoomElement
  {
    private final SimpleStringProperty roomName;
    private final SimpleStringProperty playerCount;
    private final SimpleStringProperty status;

    public RoomElement(String roomName, String playerCount, String status)
    {
      this.roomName    = new SimpleStringProperty(roomName);
      this.playerCount = new SimpleStringProperty(playerCount);
      this.status      = new SimpleStringProperty(status);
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
