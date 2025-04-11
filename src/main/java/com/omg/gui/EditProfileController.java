package com.omg.gui;

import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;

import com.omg.usermanagement.ProfileService;

import com.omg.usermanagement.UserDatabase;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.util.Objects;
import java.util.Optional;

public class EditProfileController
{
  @FXML private TextField usernameField;
  @FXML private TextField emailAddressField;
  @FXML private ImageView profileIconView;

  private String oldUsername;
  private String oldEmailAddress;
  private String oldProfileIcon;
  private boolean hasUnsavedChanges = false;

  @FXML
  private void initialize(){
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
  private void setProfileDetails() {
    User user = getUser();
    if (user != null)
    {
      usernameField.setText(user.getUsername());
      emailAddressField.setText(user.getEmail());
      profileIconView.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(user.getProfileIcon()))));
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
    hasUnsavedChanges = false;
    closeWindow(event);
  }

  @FXML
  private void handleSaveUsername(ActionEvent event) {
    String newUsername = usernameField.getText();
    String newEmailAddress = emailAddressField.getText();

    if (newUsername == null) {
      newUsername = oldUsername;
    }
      User user = getUser();
      user.setUsername(newUsername);

      // Update on the server side
  }

  @FXML
  private void handleSaveEmailAddress(ActionEvent event) {
    String newEmailAddress = emailAddressField.getText();

    if (newEmailAddress == null) {
      newEmailAddress = oldEmailAddress;
    }

    User user = getUser();
    user.setEmail(newEmailAddress);

    // Update on the server side
  }

  @FXML
  private void handleSaveProfileIcon(ActionEvent event) {
    String newEmailAddress = emailAddressField.getText();

    if (newEmailAddress == null) {
      newEmailAddress = oldEmailAddress;
    }

    User user = getUser();
    user.setEmail(newEmailAddress);

    // Update on the server side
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
