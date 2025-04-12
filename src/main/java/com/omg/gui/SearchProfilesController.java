package com.omg.gui;

import com.omg.profile.User;

import com.omg.usermanagement.ProfileService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;
import java.util.Optional;


public class SearchProfilesController
{
  @FXML private TextField searchBar;
  @FXML private Button    searchButton;
  @FXML private VBox     searchResults;
  @FXML private HBox     resultsContainer;
  @FXML private VBox     profilePreview;
  @FXML private VBox     profileNotFoundBox;
  @FXML private Label    profileNotFoundLabel;
  @FXML private Label    resultsCount;

  public void initialize(){
    profileNotFoundBox.setVisible(false);
    resultsCount.setVisible(false);
    searchBar.setStyle("-fx-text-fill: -fx-grey-30; -fx-background-color: -fx-bg-primary;");
  }

  @FXML
  private void search(ActionEvent event){
    searchResults.getChildren().clear();
    String searchString = searchBar.getText();

    if (searchString == null || searchString.trim().isEmpty()) {
      System.out.println("Search string is empty");
    }
    else {
      var userResults = ProfileService.searchByUsername(searchString);

      if (userResults.succeeded()) {
        for (var user : userResults.getValue().get())
        {
          HBox userProfile = createUserProfileRow(user);

          searchResults.getChildren().add(userProfile);
        }
      } else {
        profileNotFoundLabel.setText("Sorry, we couldn’t find a player with the username " + searchString + ". Confirm your friend’s username and try again!");
        resultsCount.setText("Profile (0)");
        profileNotFoundBox.setVisible(true);
        resultsCount.setVisible(true);
        profileNotFoundBox.setVisible(true);
        searchResults.getChildren().add(profileNotFoundBox);

        System.out.println("User not found: " + userResults.getErrorMessage());

        // TODO: Users should not be able to challenge their own profile
      }
    }
  }

  private HBox createUserProfileRow(User user) {

    HBox userProfileRow = new HBox();
    userProfileRow.setSpacing(8);

    ImageView userProfileIcon = new ImageView();
    String iconPath = user.getProfileIcon();
    Image image = new Image(Objects.requireNonNull(getClass().getResourceAsStream(iconPath)));
    userProfileIcon.setImage(image);
    userProfileIcon.setFitHeight(48);
    userProfileIcon.setFitWidth(48);
    userProfileIcon.setPreserveRatio(true);
    userProfileRow.getChildren().add(userProfileIcon);

    userProfileRow.getStyleClass().add("user-profile-row");

    Label userName = new Label(user.getUsername());
    userName.getStyleClass().add("semibold-body-large");
    userName.setStyle("-fx-text-fill: white;");
    userProfileRow.getChildren().add(userName);

    return userProfileRow;
  }




}
