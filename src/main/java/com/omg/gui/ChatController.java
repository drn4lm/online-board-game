package com.omg.gui;

import com.omg.profile.User;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.serviceprovider.UserService;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.util.Objects;

public class ChatController
{
  @FXML private ListView<String> chatBox;
  @FXML private TextField chatInput;

  @FXML
  public void initialize() {
    chatBox.setCellFactory(listView -> new ListCell<String>() {
      private HBox   content;
      private Label  message;
      private Region region;
      private ImageView profileIcon;

      {
        message = new Label();
        message.isWrapText();
        message.getStyleClass().add("message-box");

        region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);

        profileIcon = new ImageView();
        profileIcon.setFitWidth(32);
        profileIcon.setFitHeight(32);
        profileIcon.setPreserveRatio(true);

        content = new HBox(8);
        content.setPadding(new Insets(4));
        content.setAlignment(Pos.TOP_LEFT);
      }

      @Override
      protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);

        if (empty || item == null) {
          setGraphic(null);
        } else {
          message.setText(item.replace("You: ", ""));

          boolean isSent = item.startsWith("You:");

          // TODO: Get opponent's profile from server
          String imagePath = isSent ? getUser().getProfileIcon() : "/com/omg/gui/assets/images/profile_picture_panda.png";
          if (imagePath.startsWith("file:")) {
            profileIcon.setImage(new Image(imagePath));
          } else {
            profileIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream(imagePath))));
          }
          message.getStyleClass().setAll("message-box", isSent ? "sent" : "received");

          content.getChildren().clear();
          if (isSent) {
            content.getChildren().addAll(region, message, profileIcon);
            content.setAlignment(Pos.BOTTOM_RIGHT);
          } else {
            content.getChildren().addAll(profileIcon, message, region);
            content.setAlignment(Pos.TOP_LEFT);
          }

          setGraphic(content);
        }
      }
    });
  }


  @FXML
  public void handleChatSend()
  {
    String message = chatInput.getText();
    if (!message.isEmpty())
    {
      chatBox.getItems().add("You: " + message);
      chatInput.clear();
    }
  }

  private User getUser() {
    UserService userService = ServiceProvider.getInstance().getService(UserService.class);
    return userService.getUser().orElse(null);
  }
}