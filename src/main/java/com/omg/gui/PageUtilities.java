package com.omg.gui;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class PageUtilities
{
  public static void centerWindow(Stage stage)
  {
    if (stage.isMaximized())
      return;

    Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

    // Set the minimum width and height for the stage
    // This is to prevent the main interface from having its sidebars get "pushed"
    // out of view.
    stage.setMinWidth(1528);
    stage.setMinHeight(960);

    // Calculate the center position.
    double centerX = (screenBounds.getWidth() - stage.getWidth()) / 2;
    double centerY = (screenBounds.getHeight() - stage.getHeight()) / 2;

    stage.setX(centerX);
    stage.setY(centerY);
  }
}
