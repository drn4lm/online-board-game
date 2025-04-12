package com.omg.gui;

import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class PageUtilities
{
  public static void centerWindow(Stage stage)
  {
    if (stage.isMaximized())
    {
      return;
    }

    Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
    double      fAspectRatio = 1528.0 / 960.0;

    // Calculate the maximum width and height that fits within the screen.
    double fMaxWidth  = screenBounds.getWidth();
    double fMaxHeight = screenBounds.getHeight();

    double fWidth  = fMaxWidth;
    double fHeight = fWidth / fAspectRatio;

    if (fHeight > fMaxHeight)
    {
      fHeight = fMaxHeight;
      fWidth  = fHeight * fAspectRatio;
    }

    // Set the calculated width and height
    stage.setWidth(fWidth);
    stage.setHeight(fHeight);

    stage.setMinWidth(1528);
    stage.setMinHeight(960);

    // Calculate the center position.
    double fCenterX = (screenBounds.getWidth() - fWidth) / 2;
    double fCenterY = (screenBounds.getHeight() - fHeight) / 2;

    stage.setX(fCenterX);
    stage.setY(fCenterY);
  }
}
