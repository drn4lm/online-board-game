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
 *
 * @version 1.0.0
 */
public class ClientHandler implements Runnable
{
  private Socket m_Socket;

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
   * client and responds with a server message. Also logs when a client
   * disconnects.
   */
  @Override
  public void run()
  {
    try (InputStream input = m_Socket.getInputStream(); BufferedReader reader = new BufferedReader(new InputStreamReader(input)); OutputStream output = m_Socket.getOutputStream(); PrintWriter writer = new PrintWriter(output, true))
    {
      Log.info(String.format("Client Connected: %s.", m_Socket.getInetAddress().getHostAddress()));

      String sRequest;
      while ((sRequest = reader.readLine()) != null)
      {
        // Parse the JSON-like request.
        int    iMessageIdStart = sRequest.indexOf("\"messageId\":\"") + 13;
        int    iMessageIdEnd   = sRequest.indexOf("\"", iMessageIdStart);
        String sMessageId      = sRequest.substring(iMessageIdStart, iMessageIdEnd);

        int    iContentStart = sRequest.indexOf("\"content\":") + 10;
        String sContent      = sRequest.substring(iContentStart, sRequest.length() - 1);

        Log.info("Received content: " + sContent);

        // Process the content and prepare a response.
        // TODO(TE or Network Team): Implement special responses for various content
        // types.

        // Send the JSON-like response back with the same message ID.
        writer.println(String.format("{\"messageId\":\"%s\", \"content\":%s}", sMessageId, sContent));
      }
    } catch (IOException e)
    {
      Log.error(String.format("Server Exception: %s.", e.getMessage()));
    } finally
    {
      logClientDisconnect();
    }
  }

  /**
   * Logs the disconnection of a client and ensures the socket is closed.
   */
  private void logClientDisconnect()
  {
    try
    {
      if (m_Socket != null)
      {
        Log.info(String.format("Client Disconnected: %s.", m_Socket.getInetAddress().getHostAddress()));
        m_Socket.close();
      }
    } catch (IOException e)
    {
      Log.error(String.format("Failed to close socket for client %s: %s", m_Socket.getInetAddress().getHostAddress(), e.getMessage()));
    }
  }
}
