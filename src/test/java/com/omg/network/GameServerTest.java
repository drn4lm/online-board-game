package com.omg.network;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.omg.types.Result;
import com.omg.types.Result.ResultException;

public class GameServerTest
{
  private GameServer gameServer;

  @BeforeEach
  public void setUp()
  {
    gameServer = new GameServer("localhost", 8080);
  }

  @AfterEach
  public void tearDown()
  {
    gameServer.shutdownServerSocket();

    gameServer = null;
  }

  @Test
  public void testInitializeServerSocketSuccess()
  {
    Result result = gameServer.initializeServerSocket();

    assertTrue(result.succeeded(), "Server socket should be initialized successfully.");
  }

  @Test
  public void testInitializeServerSocketFailure()
  {
    gameServer.shutdownServerSocket();

    gameServer = new GameServer("localhost", -1); // Invalid port to simulate failure

    Result result = gameServer.initializeServerSocket();

    assertTrue(result.failed(), "Server socket initialization should fail.");
  }

  @Test
  public void testRunServer()
  {
    Result result = gameServer.initializeServerSocket();

    assertTrue(result.succeeded());

    try
    {
      result.assertSuccess("Server failed to start. Please check the configuration and try again.");
    } catch (ResultException e)
    {
      e.printStackTrace();
    }

    // Additional assertions can be added here to verify specific behavior.
  }
}
