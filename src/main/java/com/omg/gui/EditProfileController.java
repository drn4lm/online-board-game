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

  private boolean hasUnsavedChanges = false;

  @FXML
  private void initialize(){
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
      usernameField.setPromptText(user.getUsername());
      emailAddressField.setPromptText(user.getEmail());
      profileIconView.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(user.getProfileIcon()))));
    }
  }

  @FXML
  private void handleSaveForTextFields(ActionEvent event) {
    String newUsername = usernameField.getText();
    String newEmail = emailAddressField.getText();

    User user = getUser();
    user.setUsername(newUsername);
    user.setEmail(newEmail);

    // Update on the server side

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
      ButtonType cancelAndClose = new ButtonType("Discard", ButtonBar.ButtonData.CANCEL_CLOSE);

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
