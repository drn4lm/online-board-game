package com.omg.entrypoint;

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
      // \todo(TE): Accept server arguments.
      if (args[0].equals("server") && args.length == 3)
      {
        MainApplication.s_bIsServer = true;

      } else if (args.length == 1)
      {
        if (args[0].equals("server"))
        {
          MainApplication.s_bIsServer = true;
        } else
        {
        }
      }
    }

    return bIsAccepted;
  }
}
