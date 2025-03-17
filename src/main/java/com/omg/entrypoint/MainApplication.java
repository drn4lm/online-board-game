package com.omg.entrypoint;

import java.util.regex.Pattern;

import com.omg.log.Log;

/**
 * This is the main program entry point. This class launches the application as
 * either a server or client.
 *
 * @version 1.0.0
 */
public class MainApplication
{
  private static boolean s_bIsServer = false;

  public static void main(String[] args)
  {
    if (!acceptCommanlineArguments(args))
    {
      Log.error("Usage: gradle run{Server, Client} <server/client address> <port>");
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
    boolean bIsAccepted = false;

    if (args.length == 2)
    {
      try
      {
        int uiPort = Integer.parseInt(args[1]); // The second is always the port.

        // Validate the port range.
        if (uiPort < 1 || uiPort > 65535)
        {
          Log.error(String.format("Invalid port number (%d). Port must be between 1 and 65535.", uiPort));
        }
      } catch (NumberFormatException e)
      {
        Log.error("Invalid port format. Port must be an integer.");
      }

      // Validate additional arguments for client-server settings.
      if (args[0].equals("server"))
      {
        s_bIsServer = true;
        bIsAccepted = true;
      } else
      {
        if (isValidServerAddress(args[0]) || args[0].equals("localhost"))
        {
          bIsAccepted = true;
        } else
        {
          Log.error(String.format("Invalid server address format (%s).", args[0]));
        }
      }
    }

    return bIsAccepted;
  }

  public static boolean isValidServerAddress(String address)
  {
    // Regular expression for validating IPv4 addresses.
    String sIPV4Regex = "^(25[0-5]|2[0-4][0-9]|[0-1]?[0-9][0-9]?)\\." + "(25[0-5]|2[0-4][0-9]|[0-1]?[0-9][0-9]?)\\." + "(25[0-5]|2[0-4][0-9]|[0-1]?[0-9][0-9]?)\\." + "(25[0-5]|2[0-4][0-9]|[0-1]?[0-9][0-9]?)$";

    // Regular expression for validating domain names.
    String sHostNameRegex = "^[a-zA-Z0-9][-a-zA-Z0-9]{0,253}[a-zA-Z0-9]\\." + "[a-zA-Z]{2,63}$";

    // Compile regex patterns.
    Pattern ipv4Pattern     = Pattern.compile(sIPV4Regex);
    Pattern hostnamePattern = Pattern.compile(sHostNameRegex);

    // Check if the address matches either an IPv4 or a hostname
    return ipv4Pattern.matcher(address).matches() || hostnamePattern.matcher(address).matches();
  }
}
