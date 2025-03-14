package com.omg.entrypoint;

import com.omg.gui.HelloWorldController;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientEntryPoint extends Application
{
  private static final int s_uiInitialWidth  = 960;
  private static final int s_uiInitialHeight = 540;

  @Override
  public void start(Stage primaryStage) throws Exception
  {
    Parent root  = FXMLLoader.load(HelloWorldController.class.getResource("HelloWorld.fxml"));
    Scene  scene = new Scene(root, ClientEntryPoint.s_uiInitialWidth, ClientEntryPoint.s_uiInitialHeight);

    primaryStage.setTitle("Hello World");
    primaryStage.setScene(scene);
    primaryStage.show();
  }

  public static void clientMain(String[] args)
  {
    launch(args);
  }
}
