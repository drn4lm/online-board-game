package com.omg.gameframework;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

class GameTimerTest
{
  /**
   * Tests that the timer completes normally and triggers the onGameEnd callback.
   */
  @Test
  void testTimerCompletion() throws InterruptedException
  {
    // Arrange: game timer of 1 second.
    CountDownLatch latch = new CountDownLatch(1);
    GameTimer      timer = new GameTimer(1);
    try
    {
      // Act: start the timer.
      timer.start(latch::countDown);
      assertTrue(timer.isRunning(), "Timer should be running after start.");

      // Wait a little longer than the timer duration.
      boolean bFinished = latch.await(1500, TimeUnit.MILLISECONDS);
      assertTrue(bFinished, "Timer did not complete its callback within the expected time.");
      assertFalse(timer.isRunning(), "Timer should not be running after completion.");
    } finally
    {
      timer.dispose();
    }
  }

  /**
   * Tests that pausing and then resuming the timer works as expected.
   */
  @Test
  void testPauseAndResume() throws InterruptedException
  {
    // Arrange: game timer for 2 seconds.
    CountDownLatch latch = new CountDownLatch(1);
    GameTimer      timer = new GameTimer(2);
    try
    {
      timer.start(latch::countDown);
      // Let the timer run for 700ms.
      Thread.sleep(700);
      timer.pause();

      // Assert state after pause.
      assertFalse(timer.isRunning(), "Timer should not be running after pause.");
      assertTrue(timer.isPaused(), "Timer must be flagged as paused.");
      long uiRemainingAfterPause = timer.getRemainingTimeMillis();
      long uiExpectedRemaining   = 2000 - 700;                    // Expected around 1300ms.
      assertTrue(Math.abs(uiRemainingAfterPause - uiExpectedRemaining) < 150, "Remaining time (" + uiRemainingAfterPause + "ms) is not within tolerance of expected " + uiExpectedRemaining + "ms");

      // During pause, waiting further should not change the remaining time.
      Thread.sleep(500);
      long uiRemainingAfterWait = timer.getRemainingTimeMillis();
      assertTrue(Math.abs(uiRemainingAfterPause - uiRemainingAfterWait) <= 50, "Remaining time should not decrement during pause.");

      // Act: resume the timer.
      timer.resume();
      assertTrue(timer.isRunning(), "Timer should be running after resume.");

      // Now wait for the remaining time plus a margin and check that the callback
      // triggers.
      boolean bFinished = latch.await(uiRemainingAfterPause + 500, TimeUnit.MILLISECONDS);
      assertTrue(bFinished, "Timer callback did not complete after resume.");
      assertFalse(timer.isRunning(), "Timer should not be running after completion.");
    } finally
    {
      timer.dispose();
    }
  }

  /**
   * Tests that stopping the timer prevents the onGameEnd callback from executing.
   */
  @Test
  void testStopPreventsCallback() throws InterruptedException
  {
    CountDownLatch latch = new CountDownLatch(1);
    GameTimer      timer = new GameTimer(1);
    try
    {
      timer.start(latch::countDown);
      // Immediately stop the timer.
      timer.stop();
      boolean bFinished = latch.await(1500, TimeUnit.MILLISECONDS);
      assertFalse(bFinished, "Callback should not be triggered after stopping the timer.");
      assertFalse(timer.isRunning(), "Timer should not be running after stop.");
    } finally
    {
      timer.dispose();
    }
  }

  /**
   * Tests that calling reset when the timer is running or paused throws an
   * exception, and that reset succeeds after the timer is fully stopped.
   */
  @Test
  void testResetBehavior()
  {
    GameTimer timer = new GameTimer(2);
    try
    {
      timer.start(() ->
      {
      });
      // Expect an exception if reset is called while running.
      IllegalStateException runningException = assertThrows(IllegalStateException.class, timer::reset);
      assertEquals("Timer must be stopped before resetting.", runningException.getMessage());

      // Pause the timer and try again.
      timer.pause();
      IllegalStateException pausedException = assertThrows(IllegalStateException.class, timer::reset);
      assertEquals("Timer must be stopped before resetting.", pausedException.getMessage());

      // Now stop and then reset should work.
      timer.stop();
      assertDoesNotThrow(timer::reset);
      // After reset, remaining time should be exactly the full duration.
      assertEquals(2000, timer.getRemainingTimeMillis(), "Remaining time should equal the initial duration after reset.");
    } finally
    {
      timer.dispose();
    }
  }

  /**
   * Tests that starting a timer twice throws an exception.
   */
  @Test
  void testDoubleStartThrowsException()
  {
    GameTimer timer = new GameTimer(2);
    try
    {
      timer.start(() ->
      {
      });
      IllegalStateException exception = assertThrows(IllegalStateException.class, () -> timer.start(() ->
      {
      }));
      assertEquals("Timer has already been started.", exception.getMessage());
    } finally
    {
      timer.stop();
      timer.dispose();
    }
  }

  /**
   * Tests that pausing a non-running timer throws an exception.
   */
  @Test
  void testPauseWhenNotRunningThrowsException()
  {
    GameTimer timer = new GameTimer(2);
    try
    {
      IllegalStateException exception = assertThrows(IllegalStateException.class, timer::pause);
      assertEquals("Timer is not running, cannot pause.", exception.getMessage());
    } finally
    {
      timer.dispose();
    }
  }

  /**
   * Tests that resuming a timer that is not paused throws an exception.
   */
  @Test
  void testResumeWhenNotPausedThrowsException()
  {
    GameTimer timer = new GameTimer(2);
    try
    {
      IllegalStateException exception = assertThrows(IllegalStateException.class, timer::resume);
      assertEquals("Timer is not paused, cannot resume.", exception.getMessage());
    } finally
    {
      timer.dispose();
    }
  }

  /**
   * Tests that a timer with zero duration triggers the callback immediately.
   */
  @Test
  void testImmediateTimeoutWithZeroDuration() throws InterruptedException
  {
    CountDownLatch latch = new CountDownLatch(1);
    GameTimer      timer = new GameTimer(0);
    try
    {
      timer.start(latch::countDown);
      // Since game duration is 0, the callback should occur almost instantly.
      boolean bFinished = latch.await(100, TimeUnit.MILLISECONDS);
      assertTrue(bFinished, "Callback should be triggered immediately when duration is zero.");
    } finally
    {
      timer.dispose();
    }
  }

  /**
   * Verifies that getRemainingTimeMillis returns a value that closely tracks the
   * elapsed time.
   */
  @Test
  void testGetRemainingTimeAccuracyWhileRunning() throws InterruptedException
  {
    CountDownLatch latch = new CountDownLatch(1);
    GameTimer      timer = new GameTimer(2);
    try
    {
      timer.start(latch::countDown);
      // Let the timer run for 700ms.
      Thread.sleep(700);
      long uiRemainingTime = timer.getRemainingTimeMillis();
      long uiExpectedTime  = 2000 - 700;                    // Expect roughly 1300ms left.
      assertTrue(Math.abs(uiRemainingTime - uiExpectedTime) < 150, "Remaining time (" + uiRemainingTime + "ms) should be roughly " + uiExpectedTime + "ms after 700ms elapsed.");
    } finally
    {
      timer.stop();
      timer.dispose();
    }
  }
}
