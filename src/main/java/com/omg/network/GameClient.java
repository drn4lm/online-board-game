package com.omg.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import com.omg.log.Log;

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
   * @param uiPort   the port number of the server.
   * @param sAddress the address of the server.
   */
  public GameClient(int uiPort, String sAddress)
  {
    m_uiPort   = uiPort;
    m_sAddress = sAddress;
  }

  /**
   * Connects to the game server.
   */
  public void connect()
  {
    try
    {
      m_Socket         = new Socket(m_sAddress, m_uiPort);
      m_PrintWriter    = new PrintWriter(m_Socket.getOutputStream(), true);
      m_BufferedReader = new BufferedReader(new InputStreamReader(m_Socket.getInputStream()));

      Log.info("Connected to server.");
    } catch (IOException ex)
    {
      Log.error("Connection failed: " + ex.getMessage());

      reconnect();
    }
  }

  /**
   * Attempts to reconnect to the game server in case of a connection failure.
   */
  public void reconnect()
  {
    while (true)
    {
      try
      {
        Thread.sleep(2000); // Wait for 2 seconds before trying to reconnect.

        m_Socket         = new Socket(m_sAddress, m_uiPort);
        m_PrintWriter    = new PrintWriter(m_Socket.getOutputStream(), true);
        m_BufferedReader = new BufferedReader(new InputStreamReader(m_Socket.getInputStream()));

        Log.info("Reconnected to the server.");
        break;
      } catch (IOException | InterruptedException ex)
      {
        Log.error("Reconnection failed: " + ex.getMessage());
      }
    }
  }

  /**
   * Disconnects from the game server.
   */
  public void disconnect()
  {
    try
    {
      if (m_Socket != null)
      {
        m_Socket.close();

        Log.info("Disconnected from the server.");
      }
    } catch (IOException ex)
    {
      Log.error("Disconnection failed: " + ex.getMessage());
    }
  }
}
