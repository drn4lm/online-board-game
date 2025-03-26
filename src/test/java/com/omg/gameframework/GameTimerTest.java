package com.omg.gameframework;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class GameTimerTest
{
  private GameTimer m_GameTimer;

  @AfterEach
  void tearDown()
  {
    // Ensure the timer is stopped after each test.
    if (m_GameTimer != null && m_GameTimer.isRunning())
    {
      m_GameTimer.stop();
    }
  }

  @Test
  void testTimerStartsAndEnds() throws InterruptedException
  {
    AtomicBoolean gameEnded           = new AtomicBoolean(false);
    int           uiDurationInSeconds = 1;

    m_GameTimer = new GameTimer(uiDurationInSeconds);

    m_GameTimer.start(() -> gameEnded.set(true));

    // Verify the timer is running after start.
    assertTrue(m_GameTimer.isRunning(), "Timer should be running after start.");

    // Wait for the timer to complete.
    Thread.sleep((uiDurationInSeconds + 1) * 1000);

    // Verify the game has ended.
    assertFalse(m_GameTimer.isRunning(), "Timer should not be running after the duration.");
    assertTrue(gameEnded.get(), "Game-ended logic should have been executed.");
  }

  @Test
  void testTimerStopsPrematurely()
  {
    AtomicBoolean gameEnded           = new AtomicBoolean(false);
    int           uiDurationInSeconds = 5;

    m_GameTimer = new GameTimer(uiDurationInSeconds);

    m_GameTimer.start(() -> gameEnded.set(true));

    // Verify the timer is running.
    assertTrue(m_GameTimer.isRunning(), "Timer should be running after start.");

    // Stop the timer before it ends.
    m_GameTimer.stop();

    // Verify the timer is no longer running.
    assertFalse(m_GameTimer.isRunning(), "Timer should not be running after stop.");

    // Verify the game-ended logic was not executed.
    assertFalse(gameEnded.get(), "Game-ended logic should not have been executed.");
  }

  @Test
  void testTimerNotRunningInitially()
  {
    int uiDurationInSeconds = 2;

    m_GameTimer = new GameTimer(uiDurationInSeconds);

    // Verify the timer is not running initially.
    assertFalse(m_GameTimer.isRunning(), "Timer should not be running before start.");
  }
}
