package com.omg.entrypoint;

import java.util.Optional;

import com.omg.gui.HomepageController;
import com.omg.gui.LoginPageController;
import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.network.TransmitMode;
import com.omg.types.Result;

import java.util.Map;
import java.util.Optional;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientEntryPoint extends Application
{
  private static final int s_uiInitialWidth  = 1240;
  private static final int s_uiInitialHeight = 800;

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

    Result<Void> connectionResult = gameClient.connect();
    if (connectionResult.failed())
    {
      Log.error("Client connection failed.");
      return;
    }

    // Send an "attack" message.
    gameClient.sendMessage(Map.of("action", "attack", "player", "player2", "target", "player1"), Optional.empty(), TransmitMode.RELIABLE).thenAccept(response ->
                                                                                                                                                     {
                                                                                                                                                       Log.info("Client Received: " + response);
                                                                                                                                                     });

    // Send a "move" message and attach a callback.
    gameClient.sendMessage(Map.of("action", "move", "player", "player1", "position", 5), Optional.empty(), TransmitMode.RELIABLE).thenAccept(response ->
                                                                                                                                             {
                                                                                                                                               Log.info("Client Received: " + response);
                                                                                                                                             });

    // Send an "unreliable" message.
    gameClient.sendMessage(Map.of("action", "unreliable", "player", "player55", "target", "player22"), Optional.empty(), TransmitMode.UNRELIABLE).thenAccept(response ->
                                                                                                                                                             {
                                                                                                                                                               Log.info("Unreliable accepts immediately: " + response);
                                                                                                                                                             });

    try
    {
      // Keep the client alive briefly for responses.
      Thread.sleep(5000);
    } catch (InterruptedException e)
    {
      Log.error("Sleep interrupted: " + e.getMessage());
    }
    Result<Void> disconnectionResult = gameClient.disconnect();
    if (disconnectionResult.succeeded())
    {
      Log.info("Client disconnected successfully.");
    } else
    {
      Log.error("Client disconnection failed.");
    }
  }

  public static void clientMain(String[] args)
  {
    s_sAddress = args[0];
    s_uiPort   = Integer.parseInt(args[1]);

    launch(args);
  }
}
