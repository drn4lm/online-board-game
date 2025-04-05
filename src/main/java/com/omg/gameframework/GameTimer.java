package com.omg.gameframework;

import java.util.concurrent.*;

/**
 * Class representing a game timer that tracks the duration of a game and
 * schedules the end-of-game logic. It supports pausing, resuming, resetting,
 * and proper resource disposal.
 *
 * @version 1.1.0
 */
public class GameTimer
{
  private final ScheduledExecutorService m_Scheduler;
  private final int                      m_uiGameDurationInSeconds;

  // Flags for timer state.
  private volatile boolean m_bIsTimerRunning;
  private volatile boolean m_bIsPaused;

  // Time tracking fields (in milliseconds)
  private long m_uiRemainingTimeMillis;
  private long m_uiStartTimeMillis;    // Records the most recent resume time

  // Reference to the scheduled task for ending the game.
  private ScheduledFuture<?> m_GameEndFuture;

  // Callback for order-of-game logic.
  private Runnable m_OnGameEnd;

  /**
   * Constructs a GameTimer with the specified game duration.
   *
   * @param uiDurationInSeconds The full game duration in seconds.
   */
  public GameTimer(int uiDurationInSeconds)
  {
    m_uiGameDurationInSeconds = uiDurationInSeconds;
    // Create a dedicated single-thread scheduler.
    m_Scheduler             = Executors.newSingleThreadScheduledExecutor();
    m_bIsTimerRunning       = false;
    m_bIsPaused             = false;
    m_uiRemainingTimeMillis = uiDurationInSeconds * 1000L;
  }

  /**
   * Starts the timer and schedules the end-of-game task.
   *
   * @param onGameEnd The Runnable task to execute when the game ends.
   * @throws IllegalStateException if the timer is already started or paused.
   */
  public synchronized void start(Runnable onGameEnd)
  {
    if (m_bIsTimerRunning || m_bIsPaused)
    {
      throw new IllegalStateException("Timer has already been started.");
    }
    m_OnGameEnd = onGameEnd;
    // Reset remaining time in case the timer is reused.
    m_uiRemainingTimeMillis = m_uiGameDurationInSeconds * 1000L;
    m_uiStartTimeMillis     = System.currentTimeMillis();
    m_bIsTimerRunning       = true;
    m_GameEndFuture         = m_Scheduler.schedule(() ->
                                                   {
                                                     m_bIsTimerRunning = false;
                                                     m_OnGameEnd.run();
                                                   }, m_uiRemainingTimeMillis, TimeUnit.MILLISECONDS);
  }

  /**
   * Pauses the timer if it is currently running. Saves the remaining time and
   * cancels the scheduled end-of-game task.
   *
   * @throws IllegalStateException if the timer is not running.
   */
  public synchronized void pause()
  {
    if (!m_bIsTimerRunning)
    {
      throw new IllegalStateException("Timer is not running, cannot pause.");
    }
    // Calculate elapsed time since the last start or resume.
    long uiTimeNow     = System.currentTimeMillis();
    long uiElapsedTime = uiTimeNow - m_uiStartTimeMillis;
    m_uiRemainingTimeMillis = Math.max(m_uiRemainingTimeMillis - uiElapsedTime, 0);

    // Cancel the scheduled task.
    if (m_GameEndFuture != null)
    {
      m_GameEndFuture.cancel(false);
    }
    m_bIsTimerRunning = false;
    m_bIsPaused       = true;
  }

  /**
   * Resumes a paused timer. Schedules a new task to end the game after the
   * remaining time.
   *
   * @throws IllegalStateException if the timer is not paused.
   */
  public synchronized void resume()
  {
    if (!m_bIsPaused)
    {
      throw new IllegalStateException("Timer is not paused, cannot resume.");
    }
    m_uiStartTimeMillis = System.currentTimeMillis();
    m_bIsTimerRunning   = true;
    m_bIsPaused         = false;
    m_GameEndFuture     = m_Scheduler.schedule(() ->
                                               {
                                                 m_bIsTimerRunning = false;
                                                 m_OnGameEnd.run();
                                               }, m_uiRemainingTimeMillis, TimeUnit.MILLISECONDS);
  }

  /**
   * Stops the timer, canceling any scheduled tasks. Once stopped, the timer
   * cannot be resumed; it must be reset.
   */
  public synchronized void stop()
  {
    if (m_bIsTimerRunning || m_bIsPaused)
    {
      if (m_GameEndFuture != null)
      {
        m_GameEndFuture.cancel(false);
      }
      m_bIsTimerRunning = false;
      m_bIsPaused       = false;
    }
  }

  /**
   * Returns whether the timer is currently running.
   *
   * @return true if the timer is active; false otherwise.
   */
  public boolean isRunning()
  {
    return m_bIsTimerRunning;
  }

  /**
   * Returns whether the timer is currently paused.
   *
   * @return true if the timer is in a paused state; false otherwise.
   */
  public boolean isPaused()
  {
    return m_bIsPaused;
  }

  /**
   * Returns the remaining time in milliseconds. If the timer is running, it
   * computes the time based on current progress.
   *
   * @return Remaining time in milliseconds.
   */
  public synchronized long getRemainingTimeMillis()
  {
    if (m_bIsTimerRunning)
    {
      long uiTimeNow     = System.currentTimeMillis();
      long uiElapsedTime = uiTimeNow - m_uiStartTimeMillis;
      return Math.max(m_uiRemainingTimeMillis - uiElapsedTime, 0);
    }
    return m_uiRemainingTimeMillis;
  }

  /**
   * Resets the timer to its initial duration. The timer must be stopped before
   * calling reset.
   *
   * @throws IllegalStateException if the timer is running or paused.
   */
  public synchronized void reset()
  {
    if (m_bIsTimerRunning || m_bIsPaused)
    {
      throw new IllegalStateException("Timer must be stopped before resetting.");
    }
    m_uiRemainingTimeMillis = m_uiGameDurationInSeconds * 1000L;
  }

  /**
   * Shuts down the scheduler and releases resources. Call this when the timer is
   * no longer needed.
   */
  public synchronized void dispose()
  {
    m_Scheduler.shutdownNow();
  }
}
