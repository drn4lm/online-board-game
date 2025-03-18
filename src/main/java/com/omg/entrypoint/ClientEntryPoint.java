package com.omg.entrypoint;

import com.omg.gui.HelloWorldController;
import com.omg.log.Log;
import com.omg.network.GameClient;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientEntryPoint extends Application
{
  private static final int s_uiInitialWidth  = 960;
  private static final int s_uiInitialHeight = 540;

  private static String s_sAddress = null;
  private static int    s_uiPort   = 0;

  @Override
  public void start(Stage primaryStage) throws Exception
  {
    Parent root  = FXMLLoader.load(HelloWorldController.class.getResource("HelloWorld.fxml"));
    Scene  scene = new Scene(root, ClientEntryPoint.s_uiInitialWidth, ClientEntryPoint.s_uiInitialHeight);

    primaryStage.setTitle("Hello World");
    primaryStage.setScene(scene);
    primaryStage.show();

    GameClient gameClient = new GameClient(s_sAddress, s_uiPort);

    gameClient.connect();
    gameClient.reconnect();
    // Send a message and specify a custom callback
    gameClient.sendMessage("{\"action\":\"move\",\"player\":\"player1\",\"position\":5}", sResponse ->
    {
      Log.info("Server responded: " + sResponse);
      // Custom logic for this specific message
    });

    gameClient.sendMessage("{\"action\":\"attack\",\"player\":\"player2\",\"target\":\"player1\"}", sResponse ->
    {
      Log.info("Attack response: " + sResponse);
      // Different custom logic for another message
    });

    Thread.sleep(3000);

    gameClient.disconnect();
  }

  public static void clientMain(String[] args)
  {
    s_sAddress = args[0];
    s_uiPort   = Integer.parseInt(args[1]);

    launch(args);
  }
}
