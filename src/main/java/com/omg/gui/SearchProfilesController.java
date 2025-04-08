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

import org.w3c.dom.Text;

public class SearchProfilesController
{
  @FXML private TextField searchBar;
  @FXML private Button    searchButton;
  @FXML private VBox     searchResults;

  @FXML
  private void search(ActionEvent event){
    searchResults.getChildren().clear();
    String searchString = searchBar.getText();

    if (searchString == null || searchString.trim().isEmpty()) {
      System.out.println("Search string is empty");
    }
    else {
      var result = ProfileService.findByUsername(searchString.trim());
      if (result.succeeded()) {
        User user = result.getValue().get();
        System.out.println("User found: " + user.getUsername());

        HBox userProfile = createUserProfileRow(user);
        searchResults.getChildren().add(userProfile);



      } else {
        System.out.println("User not found: " + result.getErrorMessage());
        // TODO: Show message in GUI
        // TODO: Users should not be able to challenge their own profile
      }
    }

  }

  private HBox createUserProfileRow(User user) {

    HBox userProfileRow = new HBox();
    userProfileRow.getStyleClass().add("user-profile-row");

//    ImageView userProfileIcon = new ImageView();
//    userProfileIcon.setImage();

    Label userName = new Label(user.getUsername());
    userName.getStyleClass().add("user-profile-row-username");

    userProfileRow.getChildren().add(userName);

    return userProfileRow;
  }




}
