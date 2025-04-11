package com.omg.entrypoint;

import java.util.Optional;

import com.omg.gui.LoginPageController;
import com.omg.log.Log;
import com.omg.network.GameClient;
import com.omg.serviceprovider.GameClientService;
import com.omg.serviceprovider.ServiceProvider;
import com.omg.types.Result;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class ClientEntryPoint extends Application
{
  private static final int s_uiInitialWidth  = 960;
  private static final int s_uiInitialHeight = 540;

  private static String s_sServerAddress;
  private static int    s_uiServerPort;

  @Override
  public void start(Stage primaryStage)
  {
    try
    {
      Parent root  = FXMLLoader.load(LoginPageController.class.getResource("LoginPage.fxml"));
      Scene  scene = new Scene(root, s_uiInitialWidth, s_uiInitialHeight);

      primaryStage.setOnCloseRequest(new EventHandler<WindowEvent>()
      {
        @Override
        public void handle(WindowEvent t)
        {
          Platform.exit();
          System.exit(0);
        }
      });

      primaryStage.setTitle("Online Multiplayer Board Game");
      primaryStage.setScene(scene);
      primaryStage.show();
    } catch (Exception e)
    {
      Log.error("An error occurred while starting the application: " + e);

      e.printStackTrace();

      Platform.exit();
      System.exit(0);
    }
  }

  public static void clientMain(String[] args)
  {
    if (args.length < 2)
    {
      Log.error("Insufficient arguments. Usage: <serverAddress> <serverPort>");
      return;
    }

    s_sServerAddress = Optional.ofNullable(args[0]).orElseThrow(() -> new IllegalArgumentException("Server address is null."));
    try
    {
      s_uiServerPort = Integer.parseInt(args[1]);
    } catch (NumberFormatException e)
    {
      Log.error("Invalid port number. Please specify a valid integer for the port." + e);
      return;
    }

    GameClient   gameClient       = new GameClient(s_sServerAddress, s_uiServerPort);
    Result<Void> connectionResult = gameClient.connect();
    if (connectionResult.failed())
    {
      Log.error("Client connection failed to server: " + s_sServerAddress + " on port: " + s_uiServerPort);
      return;
    }

    // Register game client to be accessible globally.
    ServiceProvider.getInstance().getService(GameClientService.class).setGameClient(gameClient);

    launch(args);
  }
}
