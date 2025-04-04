package com.omg.gui;

import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class ChatController
{
  @FXML
  private ListView<String> chatBox;

  @FXML
  private TextField chatInput;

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
}