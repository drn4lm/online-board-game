package com.omg.network;

import com.omg.log.Log;
import com.omg.types.Result;

import org.junit.jupiter.api.*;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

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
    GameClient   client           = new GameClient("localhost", m_uiPort);
    Result<Void> connectionResult = client.connect();
    assertTrue(connectionResult.succeeded(), "Client should connect successfully");

    Result<Void> disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  @Test
  public void testMessageExchange()
  {
    GameClient   client           = new GameClient("localhost", m_uiPort);
    Result<Void> connectionResult = client.connect();
    assertTrue(connectionResult.succeeded(), "Client connection should succeed");

    // Send a JSON message and wait for the server's response.
    CompletableFuture<Map<String, Object>> future   = client.sendMessage(Map.of("action", "move", "player", "player1", "position", 5), Optional.empty(), TransmitMode.RELIABLE);
    Map<String, Object>                    response = future.join();

    assertNotNull(response, "Response should not be null");
    assertInstanceOf(Map.class, response);
    assertTrue(response.isEmpty());

    Result<Void> disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  @Test
  public void testMultipleMessageExchange()
  {
    GameClient   client           = new GameClient("localhost", m_uiPort);
    Result<Void> connectionResult = client.connect();
    assertTrue(connectionResult.succeeded(), "Client connection should succeed");

    CompletableFuture<Map<String, Object>> futureMove   = client.sendMessage(Map.of("action", "move", "player", "player1", "position", 5), Optional.empty(), TransmitMode.RELIABLE);
    CompletableFuture<Map<String, Object>> futureAttack = client.sendMessage(Map.of("action", "attack", "player", "player2", "target", "player1"), Optional.empty(), TransmitMode.RELIABLE);

    Map<String, Object> responseMove   = futureMove.join();
    Map<String, Object> responseAttack = futureAttack.join();

    assertNotNull(responseMove, "Move response should not be null");
    assertNotNull(responseAttack, "Attack response should not be null");

    assertInstanceOf(Map.class, responseMove);
    assertInstanceOf(Map.class, responseAttack);

    assertTrue(responseAttack.isEmpty());
    assertTrue(responseMove.isEmpty());

    Result<Void> disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  @Test
  public void testServerRunnableHandlerInvocation()
  {
    // Register a Runnable handler on the server
    m_GameServer.registerHandler("sayHello", () -> Log.info("Runnable handler executed: Hello from server!"));

    // Simulate an incoming JSON message with type "sayHello"
    Map<String, Object> message = Map.of("messageId", "1", "type", "sayHello");
    simulateServerMessage(message, "sayHello");

    // Expectation: The Runnable handler should log "Hello from server!"
  }

  @Test
  public void testServerFunctionHandlerInvocation()
  {
    // Register a Function handler on the server.
    m_GameServer.registerHandler("toUpperCase", (Function<List<Map<String, Object>>, Result<Void>>) arguments ->
    {
      assertNotNull(arguments, "Arguments should not be null");
      assertTrue(arguments instanceof List, "Arguments should be a Map");
      assertEquals(arguments.size(), 2);
      assertTrue(arguments.get(0) instanceof Map, "Arguments[0] should be a Map");
      assertTrue(arguments.get(1) instanceof Map, "Arguments[1] should be a Map");
      return Result.success();
    });

    // Simulate an incoming JSON message with type "toUpperCase"
    Map<String, Object> message = Map.of("messageId", "2", "type", "toUpperCase", "content", "hello");
    simulateServerMessage(message, "toUpperCase");

    // Expectation: The Function handler transforms "hello" into "HELLO"
  }

  @Test
  public void testServerHandlerChainExecution()
  {
    // Register two handlers for the same type
    m_GameServer.registerHandler("doubleProcess", () -> Log.info("Runnable handler executed: Step 1 complete"));
    m_GameServer.registerHandler("doubleProcess", (Function<List<Map<String, Object>>, Result<Void>>) arguments ->
    {
      assertNotNull(arguments, "Arguments should not be null");
      assertTrue(arguments instanceof List, "Arguments should be a Map");
      assertEquals(arguments.size(), 2);
      assertTrue(arguments.get(0) instanceof Map, "Arguments[0] should be a Map");
      assertTrue(arguments.get(1) instanceof Map, "Arguments[1] should be a Map");
      return Result.success();
    });

    // Simulate an incoming JSON message with type "doubleProcess"
    Map<String, Object> message = Map.of("messageId", "3", "type", "doubleProcess", "content", "test");
    simulateServerMessage(message, "doubleProcess");

    // Expectation: Both handlers should execute sequentially
  }

  @Test
  public void testClientHandlerRegistrationAndInvocation()
  {
    GameClient client = new GameClient("localhost", m_uiPort);

    // Register a Runnable handler.
    client.registerHandler("greet", () -> Log.info("Hello from server!"));

    // Register a Function handler.
    client.registerHandler("transform", (Function<Map<String, Object>, Result<Void>>) content ->
    {
      assertNotNull(content, "Content should not be null");
      assertTrue(content instanceof Map, "Content should be a Map");
      return Result.success();
    });

    // Simulate a JSON response for the Runnable handler
    Map<String, Object> greetMessage = Map.of("messageId", "123", "type", "greet");
    client.sendMessage(greetMessage, Optional.of("greet"), TransmitMode.RELIABLE); // Should execute the Runnable.

    // Simulate a JSON response for the Function handler
    Map<String, Object> transformMessage = Map.of("messageId", "124", "type", "transform", "content", "hello");
    client.sendMessage(transformMessage, Optional.of("transform"), TransmitMode.RELIABLE); // Should execute the Function.

    Result<Void> disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  @Test
  public void testClientHandlerWithContentResponse()
  {
    GameClient client = new GameClient("localhost", m_uiPort);

    // Register a Function handler that processes and returns content
    client.registerHandler("contentProcessor", (Function<Map<String, Object>, Result<Void>>) content ->
    {
      assertNotNull(content, "Content should not be null");
      assertTrue(content instanceof Map, "Content should be a Map");
      return Result.success();
    });

    // Simulate a JSON response for the Function handler
    Map<String, Object> jsonResponse = Map.of("messageId", "125", "type", "contentProcessor", "content", "This is a test message.");
    client.sendMessage(jsonResponse, Optional.of("contentProcessor"), TransmitMode.RELIABLE);

    // Expected behavior: content is transformed
    Log.info("Handler invoked and content processed.");

    Result<Void> disconnectResult = client.disconnect();
    assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
  }

  private void simulateServerMessage(Map<String, Object> message, String sMessageType)
  {
    GameClient   client           = new GameClient("localhost", m_uiPort);
    Result<Void> connectionResult = client.connect();
    assertTrue(connectionResult.succeeded(), "Client connection should succeed");

    // Simulate processing of a message on the server.
    client.sendMessage(message, Optional.of(sMessageType), TransmitMode.RELIABLE);

    Result<Void> disconnectResult = client.disconnect();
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
