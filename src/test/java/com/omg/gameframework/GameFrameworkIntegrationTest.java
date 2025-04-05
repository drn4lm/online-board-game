package com.omg.gameframework;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.omg.network.GameClient;
import com.omg.network.GameServerIntegrationTest;
import com.omg.network.TransmitMode;
import com.omg.types.Result;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GameFrameworkIntegrationTest
{
  private GameServerIntegrationTest m_GameServerIntegrationTest;
  private GameFramework             m_GameFramework;
  private GameClient                m_GameClient;

  @BeforeAll
  public void setupFramework() throws InterruptedException
  {
    m_GameServerIntegrationTest = new GameServerIntegrationTest();
    m_GameServerIntegrationTest.setupServer();

    m_GameClient = new GameClient("localhost", m_GameServerIntegrationTest.getLocalPort());
    Result<Void> connectionResult = m_GameClient.connect();
    assertTrue(connectionResult.succeeded(), "Client should connect successfully");

    m_GameFramework = new GameFramework(m_GameClient)
    {
      @Override
      public void initializeGame()
      {
        // Game-specific initialization logic.
      }
    };
  }

  @AfterAll
  public void tearDownFramework() throws InterruptedException
  {
    if (m_GameClient != null)
    {
      Result<Void> disconnectResult = m_GameClient.disconnect();
      assertTrue(disconnectResult.succeeded(), "Client should disconnect successfully");
    }
    m_GameServerIntegrationTest.tearDownServer();
  }

  @Test
  public void testGameTimerIntegrationWithFramework() throws InterruptedException
  {
    int       gameDurationInSeconds = 5;
    GameTimer gameTimer             = new GameTimer(gameDurationInSeconds);

    AtomicBoolean gameEnded = new AtomicBoolean(false);

    // Start the timer and execute a framework operation on game end.
    gameTimer.start(() ->
                    {
                      gameEnded.set(true);
                      CompletableFuture<Map<String, Object>> response       = m_GameFramework.sendMessageToServer(Map.of("action", "endGame"), TransmitMode.RELIABLE);
                      Object                    serverResponse = response.join();
                      assertNotNull(serverResponse, "Server response should not be null.");
                    });

    // Ensure the timer is running.
    assertTrue(gameTimer.isRunning(), "Timer should be running after start.");

    // Wait for the timer to complete.
    Thread.sleep((gameDurationInSeconds + 1) * 1000);

    // Ensure game-end logic was executed.
    assertFalse(gameTimer.isRunning(), "Timer should not be running after the duration.");
    assertTrue(gameEnded.get(), "Game-ended logic should have been executed.");
  }
}
