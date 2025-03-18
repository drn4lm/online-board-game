package com.omg.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import com.omg.log.Log;
import com.omg.types.Result;
import com.omg.types.ResultEnum;

/**
 * A game client that connects to a game server and handles communication.
 */
public class GameClient
{
  private int            m_uiPort         = 0;
  private String         m_sAddress       = "";
  private Socket         m_Socket         = null;
  private PrintWriter    m_PrintWriter    = null;
  private BufferedReader m_BufferedReader = null;

  /*
   * Map to track message ID's and their callbacks.
   */
  private final Map<String, Consumer<String>> m_PendingCallbacks    = new HashMap<>();
  Thread                                      m_ListenMessageThread = null;

  /**
   * Constructs a GameClient with the specified port and address.
   *
   * @param sAddress the address of the server.
   * @param uiPort   the port number of the server.
   */
  public GameClient(String sAddress, int uiPort)
  {
    m_sAddress = sAddress;
    m_uiPort   = uiPort;
  }

  /**
   * Connects to the game server.
   *
   * @return a Result indicating whether the connection was successful.
   */
  public Result connect()
  {
    if (m_Socket != null && m_Socket.isConnected())
      return new Result(ResultEnum.SUCCESS);

    try
    {
      m_Socket         = new Socket(m_sAddress, m_uiPort);
      m_PrintWriter    = new PrintWriter(m_Socket.getOutputStream(), true);
      m_BufferedReader = new BufferedReader(new InputStreamReader(m_Socket.getInputStream()));

      Log.info("Connected to server.");

      m_ListenMessageThread = new Thread(this::listenForResponses);
      m_ListenMessageThread.start();

      return new Result(ResultEnum.SUCCESS);
    } catch (IOException e)
    {
      Log.error("Connection failed: " + e.getMessage());

      return new Result(ResultEnum.FAILURE);
    }
  }

  /**
   * Attempts to reconnect to the game server in case of a connection failure.
   */
  public void reconnect()
  {
    while (true)
    {
      Result result = connect();

      if (result.succeeded())
      {
        Log.info("Reconnected to the server.");
        break;
      }

      try
      {
        Thread.sleep(2000); // Wait for 2 seconds before trying to reconnect.
      } catch (InterruptedException e)
      {
        Log.error("Reconnection attempt interrupted: " + e.getMessage());
      }
    }
  }

  /**
   * Disconnects from the game server.
   *
   * @return a Result indicating whether the disconnection was successful.
   */
  public Result disconnect()
  {
    try
    {
      if (m_Socket != null)
      {
        m_Socket.close();

        Log.info("Disconnected from the server.");

        return new Result(ResultEnum.SUCCESS);
      }
      return new Result(ResultEnum.FAILURE);
    } catch (IOException e)
    {
      Log.error("Disconnection failed: " + e.getMessage());

      return new Result(ResultEnum.FAILURE);
    }
  }

  private void listenForResponses()
  {
    try
    {
      String sResponse;
      while ((sResponse = m_BufferedReader.readLine()) != null)
      {
        // Parse the JSON-like response.
        int    iMessageIdStart = sResponse.indexOf("\"messageId\":\"") + 13;
        int    iMessageIdEnd   = sResponse.indexOf("\"", iMessageIdStart);
        String sMessageId      = sResponse.substring(iMessageIdStart, iMessageIdEnd);

        int    iContentStart = sResponse.indexOf("\"content\":") + 10;
        String sContent      = sResponse.substring(iContentStart, sResponse.length() - 1);

        // Find and execute the corresponding callback.
        Consumer<String> callback = m_PendingCallbacks.remove(sMessageId);
        if (callback != null)
        {
          callback.accept(sContent);
        } else
        {
          Log.warn("No callback found for message ID: " + sMessageId);
        }
      }
    } catch (IOException e)
    {
      Log.error("Error reading server response: " + e.getMessage());
    }
  }

  public void sendMessage(String sJSONContent, Consumer<String> onResponse)
  {
    // Generate a unique message ID.
    String sMessageID = UUID.randomUUID().toString();

    // Store the callback in the map.
    m_PendingCallbacks.put(sMessageID, onResponse);

    // Create a JSON-like structure for the request.
    String sJSONMessage = String.format("{\"messageId\":\"%s\", \"content\":%s}", sMessageID, sJSONContent);

    Log.info(sJSONContent);

    if (m_PrintWriter != null)
    {
      m_PrintWriter.println(sJSONMessage);
    }
  }
}
