package com.omg.gui;

import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;

import com.omg.usermanagement.ProfileService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class EditProfileController
{
  @FXML private TextField usernameField;
  @FXML private TextField emailAddressField;
  @FXML private ImageView profileIconView;
  @FXML private ImageView profileIcon1;
  @FXML private ImageView profileIcon2;
  @FXML private ImageView profileIcon3;
  @FXML private ImageView profileIcon4;
  @FXML private ImageView profileIcon5;
  @FXML private ImageView profileIcon6;
  @FXML private ImageView profileIcon7;
  @FXML private ImageView profileIcon8;
  @FXML private ImageView profileIcon9;
  @FXML private ImageView profileIcon10;
  @FXML private ImageView profileIcon11;
  @FXML private ImageView profileIcon12;
  @FXML private ImageView profileIcon13;
  @FXML private ImageView profileIcon14;

  private ProfileController profileController;
  private HomepageController homepageController;
  private String oldUsername;
  private String oldEmailAddress;
  private ImageView selectedProfileIcon;
  private String oldProfileIcon;
  private boolean hasUnsavedChanges = false;

  @FXML
  private void initialize(){
    initializeProfileHandlers();
    storeOldProfileDetails();
    setProfileDetails();
    usernameField.textProperty().addListener((observable, oldValue, newValue) -> {
      hasUnsavedChanges = true;
    });
    emailAddressField.textProperty().addListener((observable, oldValue, newValue) -> {
      hasUnsavedChanges = true;
    });
  }

  @FXML
  public void setProfileController(ProfileController profileController){
    this.profileController = profileController;
  }

  @FXML
  public void setHomepageController(HomepageController homepageController){
    this.homepageController = homepageController;
  }

  @FXML
  private void setProfileDetails() {
    User user = getUser();
    if (user != null)
    {
      usernameField.setText(user.getUsername());
      emailAddressField.setText(user.getEmail());
      String iconPath = user.getProfileIcon();
      if (iconPath.startsWith("file:")) {
        profileIconView.setImage(new Image(iconPath));
      } else {
        profileIconView.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath))));
      }
    }
  }

  @FXML
  private void storeOldProfileDetails() {
    User user = getUser();
    if (user != null)
    {
      oldUsername = user.getUsername();
      oldEmailAddress = user.getEmail();
      oldProfileIcon = user.getProfileIcon();
    }
  }

  @FXML
  private void handleSaveForTextFields(ActionEvent event) {
      handleSaveUsername(event);
      handleSaveEmailAddress(event);

    // Update GUI
    profileController.showProfileInfo();
    homepageController.updateUI();

    hasUnsavedChanges = false;
    closeWindow(event);
  }

  @FXML
  private void handleSaveUsername(ActionEvent event) {
    String newUsername = usernameField.getText();
    if (oldUsername.equals(newUsername)) {
      return;
    }
    if (newUsername == null) {
      newUsername = oldUsername;
    }
      User user = getUser();

      // Update on the server side
    var userResults = ProfileService.updateUsername(oldUsername, newUsername);
    if (userResults.succeeded()) {
      user.setUsername(newUsername);
      System.out.println("Username changed successfully: From " + oldUsername + " to " + newUsername);
    }
    else {
      System.out.println("Failed to update username: From " + oldUsername + " to " + newUsername);
    }

  }

  @FXML
  private void handleSaveEmailAddress(ActionEvent event) {
    String newEmailAddress = emailAddressField.getText();
    if (oldEmailAddress.equals(newEmailAddress)) {
      return;
    }
    if (newEmailAddress == null || newEmailAddress.isBlank()) {
      newEmailAddress = oldEmailAddress;
    }

    User user = getUser();

    // Update on the server side
    var userResults = ProfileService.updateEmailAddress(user.getUsername(), newEmailAddress);
    if (userResults.succeeded()) {
      user.setEmail(newEmailAddress);
      System.out.println("Email address changed successfully: From " + oldEmailAddress + " to " + newEmailAddress);
    }
    else {
      System.out.println("Failed to update email address: From " + oldEmailAddress + " to " + newEmailAddress);
    }
  }

  private void initializeProfileHandlers() {
    List<ImageView> profileIcons = Arrays.asList(
      profileIcon1, profileIcon2, profileIcon3, profileIcon4, profileIcon5, profileIcon6, profileIcon7,
      profileIcon8, profileIcon9, profileIcon10, profileIcon11, profileIcon12, profileIcon13, profileIcon14
                                                );
    for (ImageView icon : profileIcons) {
      icon.setOnMouseClicked(event -> handleProfileSelection(icon));
    }
  }

  @FXML
  private void handleProfileSelection(ImageView selectedIcon) {
    if (selectedProfileIcon != null) {
      selectedProfileIcon.getParent().getStyleClass().remove("profile-icon-selected");
    }

    selectedIcon.getParent().getStyleClass().add("profile-icon-selected");
    selectedProfileIcon = selectedIcon;

    String imageUrl = selectedIcon.getImage().getUrl();

    profileIconView.setImage(new Image(imageUrl));
  }

  public void saveNewProfileIcon(ActionEvent event) {
    String imageUrl = profileIconView.getImage().getUrl();

    User user = getUser();

    // Update on the server side
    var userResults = ProfileService.updateProfileIcon(user.getUsername(), imageUrl);
    if (userResults.succeeded()) {
      user.setProfileIcon(imageUrl);
      System.out.println("Profile icon changed successfully");
    }
    else {
      System.out.println("Failed to update profile icon");
    }

    // Update GUI
    profileController.showProfileInfo();
    homepageController.updateUI();

    hasUnsavedChanges = false;
    closeWindow(event);
  }

  @FXML
  private void closeEditProfile(ActionEvent event) {
    if(hasUnsavedChanges) {
      Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
      alert.setTitle("Unsaved changes");
      alert.setHeaderText(null);
      alert.setContentText("Do you want to save your changes before closing?");

      ButtonType saveAndClose = new ButtonType("Save", ButtonBar.ButtonData.OTHER);
      ButtonType discardAndClose = new ButtonType("Discard", ButtonBar.ButtonData.OTHER);
      ButtonType cancelAndClose = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

      alert.getButtonTypes().setAll(saveAndClose, discardAndClose, cancelAndClose);

      Optional<ButtonType> result = alert.showAndWait();

      if (result.isPresent()) {
        if (result.get() == saveAndClose) {
          handleSaveForTextFields(event);
          closeWindow(event);
        } else if (result.get() == discardAndClose) {
          closeWindow(event);
        }
      }
    } else {
      closeWindow(event);
    }
    }

  private User getUser() {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    return userService.getUser().orElse(null);
  }

  private void closeWindow(ActionEvent event) {
      Node source = (Node) event.getSource();
      Stage stage = (Stage) source.getScene().getWindow();
      stage.close();
  }

  }
