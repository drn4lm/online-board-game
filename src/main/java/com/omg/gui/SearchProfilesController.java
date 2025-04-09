package com.omg.gui;

import com.omg.profile.ProfileIcon;
import com.omg.profile.User;

import com.omg.usermanagement.ProfileService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


public class SearchProfilesController
{
  @FXML private TextField searchBar;
  @FXML private Button    searchButton;
  @FXML private VBox     searchResults;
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
      var result = ProfileService.searchByUsername(searchString.trim());
      if (result.succeeded()) {
          User user = result.getValue().get();
          System.out.println("User found: " + user.getUsername());

          HBox userProfile = createUserProfileRow(user);
          searchResults.getChildren().add(userProfile);

      } else {
        profileNotFoundLabel.setText("Sorry, we couldn’t find a player with the username " + searchString + ". Confirm your friend’s username and try again!");
        resultsCount.setText("Profile (0)");
        profileNotFoundBox.setVisible(true);
        resultsCount.setVisible(true);
        searchResults.getChildren().add(profileNotFoundBox);
        System.out.println("User not found: " + result.getErrorMessage());

        // TODO: Users should not be able to challenge their own profile
      }
    }

  }


  // Functional one user search
//  @FXML
//  private void search(ActionEvent event){
//    searchResults.getChildren().clear();
//    String searchString = searchBar.getText();
//
//    if (searchString == null || searchString.trim().isEmpty()) {
//      System.out.println("Search string is empty");
//    }
//    else {
//      var result = ProfileService.findByUsername(searchString.trim());
//      if (result.succeeded()) {
//        User user = result.getValue().get();
//        System.out.println("User found: " + user.getUsername());
//
//        HBox userProfile = createUserProfileRow(user);
//        searchResults.getChildren().add(userProfile);
//
//
//
//      } else {
//        profileNotFoundLabel.setText("Sorry, we couldn’t find a player with the username " + searchString + ". Confirm your friend’s username and try again!");
//        resultsCount.setText("Profile (0)");
//        profileNotFoundBox.setVisible(true);
//        resultsCount.setVisible(true);
//        searchResults.getChildren().add(profileNotFoundBox);
//        System.out.println("User not found: " + result.getErrorMessage());
//
//        // TODO: Users should not be able to challenge their own profile
//      }
//    }
//
//  }

  private HBox createUserProfileRow(User user) {

    HBox userProfileRow = new HBox();
    userProfileRow.getStyleClass().add("user-profile-row");

//    ImageView userProfileIcon = new ImageView();
//    userProfileIcon.setImage();

    Label userName = new Label(user.getUsername());

    userProfileRow.getChildren().add(userName);

    return userProfileRow;
  }




}
