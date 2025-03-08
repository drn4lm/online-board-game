package com.omg.network;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;

import com.omg.log.Log;

/**
 * A handler for client connections that reads and responds to client requests.
 * This class implements the Runnable interface to be used with a thread pool.
 */
public class ClientHandler implements Runnable
{
  private Socket m_Socket = null;

  /**
   * Constructs a ClientHandler with the specified client socket.
   *
   * @param socket the client socket.
   */
  public ClientHandler(Socket socket)
  {
    m_Socket = socket;
  }

  /**
   * Runs the client handler to process client requests. Reads input from the
   * client and responds with a server message.
   */
  @Override
  public void run()
  {
    try (InputStream input = m_Socket.getInputStream(); BufferedReader reader = new BufferedReader(new InputStreamReader(input)); OutputStream output = m_Socket.getOutputStream(); PrintWriter writer = new PrintWriter(output, true))
    {
      String sRequest;
      while ((sRequest = reader.readLine()) != null)
      {
        Log.info("Received: " + sRequest);

        writer.println(String.format("Server Response: %s.", sRequest));
      }
    } catch (IOException e)
    {
      Log.error(String.format("Server Exception: %s.", e.getMessage()));

      // e.printStackTrace();
    } finally
    {
      try
      {
        m_Socket.close();
      } catch (IOException e)
      {
        Log.error(String.format("Failed to close socket: %s.", e.getMessage()));

        // e.printStackTrace();
      }
    }
  }
}
