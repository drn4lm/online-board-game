package com.omg.entrypoint;

import com.omg.log.Log;
import com.omg.network.GameServer;
import com.omg.types.Result;

public class ServerEntryPoint
{
  public static void serverMain(String[] args)
  {
    GameServer gameServer = new GameServer(Integer.parseInt(args[1]));

    gameServer.registerAnnotatedHandlersRaw("com.omg");

    // Since start() never returns under normal operation, we only see a result if
    // an error occurs.
    Result<Void> result = gameServer.start();
    if (result.failed())
    {
      Log.error("Server terminated with failure.");
    }
  }
}
