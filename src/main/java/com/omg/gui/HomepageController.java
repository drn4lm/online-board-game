package com.omg.gui;

import javafx.collections.ObservableList;
import com.omg.profile.User;

import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;
import com.omg.types.Result;
import com.omg.usermanagement.ProfileService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.input.MouseEvent;
import javafx.application.Platform;

import com.omg.log.Log;

public class HomepageController
{
  @FXML
  private HBox profileBox;

  @FXML
  private HBox homeTab;

  @FXML
  private HBox settingsTab;

  @FXML
  private HBox chessTab;

  @FXML
  private HBox connectFourTab;

  @FXML
  private HBox tictactoeTab;

  @FXML
  private VBox mainContentArea;

  @FXML
  private Button chessGamepageButton;

  @FXML
  private Button connectFourGamepageButton;

  @FXML
  private VBox gameCardChess;

  @FXML
  private VBox gameCardConnectFour;

  @FXML
  private VBox gameCardTictactoe;

  @FXML
  private Button tictactoeGamepageButton;

  @FXML
  private BorderPane mainPane;

  @FXML
  private VBox currentPage;

  @FXML
  private Label usernameDisplay;

  @FXML
  private ImageView profileIcon;

  private double initialWidth = 1528;

  private double initialHeight = 960;

  private UserService userService;

  private User user;
  @FXML
  private List<HBox> allTabs;

  @FXML
  public void initialize()
  {
    Scale scale = new Scale(1, 1);
    mainPane.getTransforms().add(scale);

    allTabs = List.of(homeTab, settingsTab, chessTab, connectFourTab, tictactoeTab);

    userService = ServiceProvider.getInstance().getService(UserService.class);
    user = userService.getUser().orElse(null);

    Platform.runLater(() ->
    {
      switchToHomePage();
    });

    updateUI();
  }

  private void handleTabClick(HBox clickedTab)
  {
    for (HBox tab : allTabs)
    {
      setTabClicked(tab, tab == clickedTab);
    }
  }

  private void setTabClicked(HBox tab, boolean clicked)
  {
    ObservableList<String> styleClasses = tab.getStyleClass();

    styleClasses.removeAll("clicked-true", "clicked-false");

    if (clicked)
    {
      styleClasses.add("clicked-true");
    } else
    {
      styleClasses.add("clicked-false");
    }
  }

  @FXML
  public void updateUI()
  {
    usernameDisplay.setText(user.getUsername());

    String iconPath = user.getProfileIcon();
    if (iconPath.startsWith("file:")) {
      profileIcon.setImage(new Image(iconPath));
    } else {
      profileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath))));
    }
  }

  @FXML
  public void showProfileDropdown()
  {
    ContextMenu profileDropdown = new ContextMenu();
    MenuItem    profileOption   = new MenuItem("Profile");
    MenuItem    logoutOption    = new MenuItem("Log Out");

    profileOption.setOnAction(event ->
      {
        try
        {
          // Load the new VBox from the FXML file.
          FXMLLoader loader  = new FXMLLoader(getClass().getResource("Profile.fxml"));
          VBox       newPage = loader.load();

          ProfileController profileController = loader.getController();
          profileController.setBorderPane(mainPane);
          profileController.setHomepageController(this);

          mainPane.setCenter(newPage);

          currentPage = newPage;

        } catch (IOException e)
        {
          e.printStackTrace();
        }
      });
    logoutOption.setOnAction(this::openLogoutMenu);
    profileDropdown.getItems().addAll(profileOption, logoutOption);
    profileBox.setOnMouseClicked(event -> profileDropdown.show(profileBox, event.getScreenX(), event.getScreenY()));
    Log.info("Profile dropdown clicked");
  }

  @FXML
  private void openLogoutMenu(ActionEvent event)
  {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Log Out");
    alert.setHeaderText("Are you sure you want to log out?");
    alert.setContentText(null);

    ButtonType logoutButton = new ButtonType("Log Out");
    ButtonType cancelButton = new ButtonType("Cancel");
    alert.getButtonTypes().setAll(logoutButton, cancelButton);
    alert.showAndWait();

    Optional<ButtonType> result = alert.showAndWait();
    if (result.isPresent() && result.get() == logoutButton)
    {
      actionLogOut();
    }
  }

  private void actionLogOut()
  {
    try {
      FXMLLoader loader = new FXMLLoader(LoginPageController.class.getResource("LoginPage.fxml"));
      Parent root   = loader.load();

      Stage stage = new Stage();
      stage.setTitle("Online Multiplayer Board Game");
      stage.setScene(new Scene(root, 960, 540));
      stage.show();

      Stage currentStage = (Stage) mainPane.getScene().getWindow();
      currentStage.close();
    }
    catch (IOException e) {
      e.printStackTrace();
    }
  }

  @FXML
  void switchToChessGamepage(MouseEvent event)
  {
    try
    {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(ChessGamepageController.class.getResource("ChessGamepage.fxml"));
      VBox       newPage = loader.load();

      ChessGamepageController chessGamepageController = loader.getController();
      chessGamepageController.setInitialWidth(initialWidth);
      chessGamepageController.setInitialHeight(initialHeight);
      chessGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(chessTab);
    } catch (IOException e)
    {
      e.printStackTrace();
    }
  }

  @FXML
  void switchToTictactoeGamepage(MouseEvent event)
  {
    try
    {
      // Load the new VBox from the FXML file.
      FXMLLoader loader = new FXMLLoader(TictactoeGamepageController.class.getResource("TictactoeGamepage.fxml"));
      VBox       newPage = loader.load();

      TictactoeGamepageController tictactoeGamepageController = loader.getController();
      tictactoeGamepageController.setInitialWidth(initialWidth);
      tictactoeGamepageController.setInitialHeight(initialHeight);
      tictactoeGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(tictactoeTab);
    } catch (IOException e)
    {
      e.printStackTrace();
    }
  }

  @FXML
  void switchToConnectFourGamepage(MouseEvent event)
  {
    try
    {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(ConnectFourController.class.getResource("ConnectFourGamepage.fxml"));
      VBox       newPage = loader.load();

      ConnectFourGamepageController connectFourGamepageController = loader.getController();
      connectFourGamepageController.setInitialWidth(initialWidth);
      connectFourGamepageController.setInitialHeight(initialHeight);
      connectFourGamepageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(connectFourTab);
    } catch (IOException e)
    {
      e.printStackTrace();
    }
  }

  // This method is overloaded because it is also called outside the click
  // homepage button.
  @FXML
  void switchToHomePage(MouseEvent event)
  {
    switchToHomePage();
  }

  private void switchToHomePage()
  {
    try
    {
      // Load the new VBox from the FXML file.
      FXMLLoader loader  = new FXMLLoader(MainpageController.class.getResource("Mainpage.fxml"));
      VBox       newPage = loader.load();

      MainpageController mainpageController = loader.getController();

      mainpageController.setInitialWidth(initialWidth);
      mainpageController.setInitialHeight(initialHeight);
      mainpageController.setBorderPane(mainPane);

      mainPane.setCenter(newPage);

      currentPage = newPage;

      handleTabClick(homeTab);
    } catch (IOException e)
    {
      e.printStackTrace();
    }
  }

  @FXML
  private void openSearchProfilesPopUp(ActionEvent event)
  {
    try
    {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("SearchProfiles.fxml"));
      AnchorPane popUp  = loader.load();

      Scene scene = new Scene(popUp);
      scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());

      Stage stage = new Stage();
      stage.setTitle("Find Friends");
      stage.setScene(scene);
      stage.initOwner(mainPane.getScene().getWindow());
      stage.initModality(Modality.WINDOW_MODAL);
      stage.show();

    } catch (IOException e)
    {
      e.printStackTrace();
      Alert alert = new Alert(Alert.AlertType.ERROR);
      alert.setTitle("Error");
      alert.setHeaderText("Unable to search profiles at the moment");
      alert.setContentText(e.getMessage());
      alert.showAndWait();
    }
  }

  @FXML
  void switchToSettingsPage(MouseEvent event) {
    try {
      // Load the settings page from the FXML file
      FXMLLoader loader = new FXMLLoader(getClass().getResource("Settings.fxml"));
      VBox newPage = loader.load();

      // Get the controller and set up the border pane
      SettingsController settingsController = loader.getController();
      settingsController.setBorderPane(mainPane);

      // Set the current page to the settings page
      mainPane.setCenter(newPage);
      currentPage = newPage;

      // Update the tab styling to show it's selected
      handleTabClick(settingsTab);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
