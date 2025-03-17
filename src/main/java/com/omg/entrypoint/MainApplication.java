package com.omg.entrypoint;

import com.omg.log.Log;

/**
 * This is the main program entry point. This class launches the application as
 * either a server or client.
 *
 * @version 1.0
 */
public class MainApplication
{
  private static boolean s_bIsServer = false;

  public static void main(String[] args)
  {
    if (!acceptCommanlineArguments(args))
    {
      System.err.println("Failed to accept commandline arguments, either 'server' or 'server [ADDRESS] [PORT]' is permitted.");
      return;
    }

    System.out.println("Online Multiplayer Board Game (Copyright (c) Contributors. All Rights Reserved.)");

    if (MainApplication.s_bIsServer)
    {
      ServerEntryPoint.serverMain(args);
    } else
    {
      ClientEntryPoint.clientMain(args);
    }
  }

  private static boolean acceptCommanlineArguments(String[] args)
  {
    boolean bIsAccepted = true;

    if (args.length > 0)
    {
      // Validate and accept server arguments.
      if (args[0].equals("server") && args.length == 2)
      {
        try
        {
          int uiPort = Integer.parseInt(args[1]);

          // Check if the port is in the valid range.
          if (uiPort >= 1 && uiPort <= 65535)
          {
            MainApplication.s_bIsServer = true;
          } else
          {
            Log.error("Invalid port number. Port must be between 1 and 65535.");

            bIsAccepted = false;
          }
        } catch (NumberFormatException e)
        {
          Log.error("Invalid port format. Port must be an integer.");

          bIsAccepted = false;
        }
      } else
      {
        bIsAccepted = false;
      }
    }

    return bIsAccepted;
  }
}
