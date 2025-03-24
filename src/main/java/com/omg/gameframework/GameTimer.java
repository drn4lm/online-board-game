package com.omg.gameframework;

import java.util.concurrent.*;

/**
 * Class representing a game timer that tracks the duration of a game and
 * schedules the end-of-game logic.
 *
 * @version 1.0.0.
 */
public class GameTimer
{
  /**
   * Scheduler for managing timed tasks.
   */
  private final ScheduledExecutorService m_Scheduler;

  /**
   * Duration of the game in seconds.
   */
  private final int m_uiGameDurationInSeconds;

  /**
   * Flag indicating whether the timer is currently running.
   */
  private volatile boolean m_bIsTimerRunning;

  /**
   * Constructs a {@code GameTimer} with the specified game duration.
   *
   * @param uiDurationInSeconds The game duration in seconds.
   */
  public GameTimer(int uiDurationInSeconds)
  {
    m_uiGameDurationInSeconds = uiDurationInSeconds;
    m_Scheduler               = Executors.newSingleThreadScheduledExecutor();
    m_bIsTimerRunning         = false;
  }

  /**
   * Starts the timer and schedules the end-of-game task.
   *
   * @param onGameEnd The {@link Runnable} task to execute when the game ends.
   */
  public void start(Runnable onGameEnd)
  {
    m_bIsTimerRunning = true;

    m_Scheduler.schedule(() ->
    {
      m_bIsTimerRunning = false;
      onGameEnd.run(); // Trigger the game-end logic.
    }, m_uiGameDurationInSeconds, TimeUnit.SECONDS);
  }

  /**
   * Stops the timer if the game ends prematurely.
   */
  public void stop()
  {
    if (m_bIsTimerRunning)
    {
      m_Scheduler.shutdownNow();
      m_bIsTimerRunning = false;
    }
  }

  /**
   * Checks whether the timer is currently running.
   *
   * @return {@code true} if the timer is active, {@code false} otherwise.
   */
  public boolean isRunning()
  {
    return m_bIsTimerRunning;
  }
}
