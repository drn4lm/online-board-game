package com.omg.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.omg.types.Result;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GameServerIntegrationTest
{
  private int        m_uiPort;
  private Thread     m_ServerThread;
  private GameServer m_GameServer;

  @BeforeAll
  public void setupServer() throws InterruptedException
  {
    // Allocate a free port.
    m_uiPort = findFreePort();
    // Instantiate the server using the free port.
    m_GameServer = new GameServer(m_uiPort);
    // Start the server in a background thread.
    m_ServerThread = new Thread(() ->
    {
      // The server.start() method runs indefinitely under normal operation.
      m_GameServer.start();
    });
    // Set as daemon so that tests can exit even if the thread is still running.
    m_ServerThread.setDaemon(true);
    m_ServerThread.start();
    // Allow the server a moment to bind and start listening.
    Thread.sleep(500);
  }

  @AfterAll
  public void tearDownServer() throws InterruptedException
  {
    // Interrupt the server thread and wait briefly for shutdown.
    if (m_ServerThread != null && m_ServerThread.isAlive())
    {
      m_ServerThread.interrupt();
      m_ServerThread.join(1000);
    }
  }

  @Test
  public void testClientConnectionAndDisconnection()
  {
    GameClient client           = new GameClient("localhost", m_uiPort);
    Result     connectionResult = client.connect();
    assertTrue(connectionResult.succeeded(), "Client should connect successfully");

    Result disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  @Test
  public void testMessageExchange()
  {
    GameClient client           = new GameClient("localhost", m_uiPort);
    Result     connectionResult = client.connect();
    assertTrue(connectionResult.succeeded(), "Client connection should succeed");

    // Send a JSON message and wait for the server's response.
    CompletableFuture<Object> future   = client.sendMessage("{\"action\":\"move\",\"player\":\"player1\",\"position\":5}", TransmitMode.RELIABLE);
    Object                    response = future.join();
    assertNotNull(response, "Response should not be null");

    if (response instanceof Map)
    {
      Map<String, Object> responseMap = (Map<String, Object>) response;
      assertEquals("ack", responseMap.get("action"), "Response action should be 'ack'");

      Object original = responseMap.get("originalContent");
      assertNotNull(original, "Original content should not be null");

      if (original instanceof Map)
      {
        Map<String, Object> originalMap = (Map<String, Object>) original;
        assertEquals("move", originalMap.get("action"), "Original message action should be 'move'");
      }
    }

    Result disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  @Test
  public void testMultipleMessageExchange()
  {
    GameClient client           = new GameClient("localhost", m_uiPort);
    Result     connectionResult = client.connect();
    assertTrue(connectionResult.succeeded(), "Client connection should succeed");

    CompletableFuture<Object> futureMove   = client.sendMessage("{\"action\":\"move\",\"player\":\"player1\",\"position\":5}", TransmitMode.RELIABLE);
    CompletableFuture<Object> futureAttack = client.sendMessage("{\"action\":\"attack\",\"player\":\"player2\",\"target\":\"player1\"}", TransmitMode.RELIABLE);

    Object responseMove   = futureMove.join();
    Object responseAttack = futureAttack.join();

    assertNotNull(responseMove, "Move response should not be null");
    assertNotNull(responseAttack, "Attack response should not be null");

    if (responseMove instanceof Map)
    {
      Map<String, Object> mapMove = (Map<String, Object>) responseMove;
      assertEquals("ack", mapMove.get("action"), "Move response action should be 'ack'");

      Object originalMove = mapMove.get("originalContent");
      assertTrue(originalMove instanceof Map, "Original move content should be a Map");

      Map<String, Object> origMoveMap = (Map<String, Object>) originalMove;
      assertEquals("move", origMoveMap.get("action"), "Original move action should be 'move'");
    }
    if (responseAttack instanceof Map)
    {
      Map<String, Object> mapAttack = (Map<String, Object>) responseAttack;
      assertEquals("ack", mapAttack.get("action"), "Attack response action should be 'ack'");

      Object originalAttack = mapAttack.get("originalContent");
      assertTrue(originalAttack instanceof Map, "Original attack content should be a Map");

      Map<String, Object> origAttackMap = (Map<String, Object>) originalAttack;
      assertEquals("attack", origAttackMap.get("action"), "Original attack action should be 'attack'");
    }

    Result disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  /*
   * Helper method to find a free port on the system.
   */
  private int findFreePort()
  {
    try (ServerSocket socket = new ServerSocket(0))
    {
      return socket.getLocalPort();
    } catch (IOException e)
    {
      throw new RuntimeException("Unable to find a free port", e);
    }
  }

  public int getLocalPort()
  {
    return m_uiPort;
  }
}
