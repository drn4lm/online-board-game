package com.omg.gui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class TicTacToeRoomSelectionController
{
  @FXML
  private TableView<Room> roomsTable;

  @FXML
  private TableColumn<Room, String> roomNameColumn;

  @FXML
  private TableColumn<Room, String> playerCountColumn;

  @FXML
  private TableColumn<Room, String> roomStatusColumn;

  @FXML
  private TextField roomNameField;

  @FXML
  private ChoiceBox<String> visibilityChoiceBox;

  @FXML
  private Button createRoomButton;

  @FXML
  private Button joinRoomButton;

  // ObservableList to hold available rooms
  private ObservableList<Room> availableRooms = FXCollections.observableArrayList();

  @FXML
  public void initialize()
  {
    // Populate with some dummy room data for demonstration.
    availableRooms.add(new Room("Room A", "1/2", "Waiting"));
    availableRooms.add(new Room("Room B", "2/2", "Full"));
    availableRooms.add(new Room("Room C", "1/2", "Waiting"));

    roomsTable.setItems(availableRooms);

    // Set cell value factories so that the TableView knows how to extract data from
    // a Room.
    roomNameColumn.setCellValueFactory(cellData -> cellData.getValue().roomNameProperty());
    playerCountColumn.setCellValueFactory(cellData -> cellData.getValue().playerCountProperty());
    roomStatusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());

    // Populate the ChoiceBox with options and set default.
    visibilityChoiceBox.setItems(FXCollections.observableArrayList("Public", "Private"));
    visibilityChoiceBox.setValue("Public");
  }

  /**
   * Joins the room selected in the TableView by navigating to the waiting room.
   */
  @FXML
  private void handleJoinRoom(ActionEvent event)
  {
    Room selectedRoom = roomsTable.getSelectionModel().getSelectedItem();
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
    // (For demonstration only) Add new room to the list.
    Room newRoom = new Room(roomName, "1/2", "Waiting (" + visibility + ")");
    availableRooms.add(newRoom);
    navigateToMatchmakingRoom(roomName);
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

  /**
   * A simple inner class representing a room.
   */
  public static class Room
  {
    private final SimpleStringProperty roomName;
    private final SimpleStringProperty playerCount;
    private final SimpleStringProperty status;

    public Room(String roomName, String playerCount, String status)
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
