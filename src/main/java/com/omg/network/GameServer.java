package com.omg.network;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.omg.log.Log;
import com.omg.types.Result;
import com.omg.types.Result.ResultException;
import com.omg.types.ResultEnum;

/**
 * A game server that listens for client connections and handles requests
 * asynchronously.
 */
public class GameServer
{
  private int             m_uiPort       = 0;
  private String          m_sAddress     = "";
  private ExecutorService m_ThreadPool   = null;
  private ServerSocket    m_ServerSocket = null;

  /**
   * Constructs a GameServer with the specified address and port.
   *
   * @param sAddress the address of the server.
   * @param uiPort   the port number of the server.
   */
  public GameServer(String sAddress, int uiPort)
  {
    m_sAddress = sAddress;
    m_uiPort   = uiPort;

    initializeThreadPool();
  }

  /**
   * Initializes the thread pool for handling client requests.
   */
  private void initializeThreadPool()
  {
    int uiAvailableProcessors = Runtime.getRuntime().availableProcessors();

    Log.info(String.format("Instantiating server at %s:%d with %d processors.", m_sAddress, m_uiPort, uiAvailableProcessors));

    m_ThreadPool = Executors.newFixedThreadPool(uiAvailableProcessors);
  }

  /**
   * Initializes the server socket.
   *
   * @return a Result indicating whether the server socket was successfully
   *         initialized.
   */
  public Result initializeServerSocket()
  {
    try
    {
      m_ServerSocket = new ServerSocket(m_uiPort);

      Log.info(String.format("Server is listening on port %s.", m_uiPort));

      return new Result(ResultEnum.SUCCESS);
    } catch (IOException | IllegalArgumentException e)
    {
      Log.error("Server encountered an error during initialization: " + e.getMessage());

      // e.printStackTrace();

      return new Result(ResultEnum.FAILURE);
    }
  }

  /**
   * Closes the server socket.
   */
  public void shutdownServerSocket()
  {
    try
    {
      if (m_ServerSocket != null && !m_ServerSocket.isClosed())
      {
        m_ServerSocket.close();

        Log.info("Server socket has been successfully shut down.");
      }
    } catch (IOException e)
    {
      Log.error("Failed to close server socket: " + e.getMessage());

      // e.printStackTrace();
    }
  }

  /**
   * Starts the server and listens for client connections.
   *
   * @throws ResultException
   */
  public void runServer() throws ResultException
  {
    Result result = initializeServerSocket();
    result.assertSuccess("Server failed to start. Please check the configuration and try again.");

    try
    {
      while (true)
      {
        Socket socket = m_ServerSocket.accept();
        Log.info(String.format("Client Connected: %s.", socket.getInetAddress().getHostAddress()));

        m_ThreadPool.submit(new ClientHandler(socket));

        yieldTimeSlice();
      }
    } catch (IOException e)
    {
      Log.error("Server encountered an error while running: " + e.getMessage());

      // e.printStackTrace();
    }
  }

  /**
   * Yields the time slice to avoid CPU overload.
   */
  private void yieldTimeSlice()
  {
    try
    {
      Thread.sleep(16); // Yield time slice.
    } catch (InterruptedException e)
    {
      Log.error("Thread interrupted: " + e.getMessage());

      // e.printStackTrace();
    }
  }
}
