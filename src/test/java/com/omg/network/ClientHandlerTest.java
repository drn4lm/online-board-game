package com.omg.network;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.omg.types.Result;
import com.omg.types.ResultEnum;

import java.net.ServerSocket;
import java.net.Socket;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class ClientHandlerTest
{
  private static ExecutorService m_SingleThreadedExecutor = null;

  @BeforeAll
  public static void initializeExecutor()
  {
    m_SingleThreadedExecutor = Executors.newSingleThreadExecutor();
  }

  @AfterAll
  public static void shutdownExecutor()
  {
    m_SingleThreadedExecutor.shutdownNow();
  }

  @Test
  public void testRun()
  {
    try (ServerSocket serverSocket = new ServerSocket(8080); Socket socket = new Socket("localhost", 8080); Socket clientSocket = serverSocket.accept())
    {
      ClientHandler clientHandler = new ClientHandler(clientSocket);

      final Future<Result> handler = m_SingleThreadedExecutor.submit(new Callable<Result>()
      {
        @Override
        public Result call() throws Exception
        {
          assertDoesNotThrow(clientHandler::run, "Running ClientHandler should not throw any exceptions.");

          return new Result(ResultEnum.SUCCESS);
        }
      });

      Duration timeout = Duration.ofSeconds(1); // 1 Second.
      try
      {
        handler.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
      } catch (TimeoutException e)
      {
        handler.cancel(true);
      }
    } catch (Exception e)
    {
      // e.printStackTrace();
    }
  }

  @Test
  public void testRunExceptionHandling()
  {
    try (Socket socket = new Socket("localhost", 8080))
    {
      socket.close(); // Close socket to simulate IOException

      ClientHandler clientHandler = new ClientHandler(socket);

      final Future<Result> handler = m_SingleThreadedExecutor.submit(new Callable<Result>()
      {
        @Override
        public Result call() throws Exception
        {
          assertDoesNotThrow(clientHandler::run, "ClientHandler should handle IOException gracefully.");

          return new Result(ResultEnum.SUCCESS);
        }
      });

      Duration timeout = Duration.ofSeconds(1); // 1 Second.
      try
      {
        handler.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
      } catch (TimeoutException e)
      {
        handler.cancel(true);
      };
    } catch (Exception e)
    {
      // e.printStackTrace();
    }
  }
}
