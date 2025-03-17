package com.omg.entrypoint;

import com.omg.log.Log;
import com.omg.network.GameServer;
import com.omg.types.Result.ResultException;

public class ServerEntryPoint
{
  public static void serverMain(String[] args)
  {
    GameServer gameServer = new GameServer(Integer.parseInt(args[1]));

    if (!gameServer.initializeServerSocket().succeeded())
    {
      Log.error(String.format("Failed to initialize server socket at %s:%d.", args[1], args[2]));
      return;
    }

    try
    {
      gameServer.runServer();
    } catch (ResultException e)
    {
      e.printStackTrace();
    }

    gameServer.shutdownServerSocket();
  }
}
