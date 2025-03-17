package com.omg.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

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
}
