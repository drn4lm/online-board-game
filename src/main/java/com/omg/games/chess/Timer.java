package com.omg.games.chess;

class Timer {

  private final int time;

  private Thread timerThread; // Pure Java implementation using Thread

  /**
   * Constructor for Timer class
   *
   * @param timeLimit - the amount of time
   */
  protected Timer(int timeLimit){
    this.time = timeLimit;
  }

  protected void startTimer(PieceColor color) { // Starts timer for given player color
    int totalMillis = time * 60 * 1000;
    // Create a background thread that waits, then calls timeUp
    timerThread = new Thread(() -> {
      try {
        Thread.sleep(totalMillis); // Wait for the time to pass
        timeUp(color); // Call timeUp when time is over
      } catch (InterruptedException e) {
        System.out.println("Timer interrupted for " + color); // Called if stopped early
      }
    });

    timerThread.start(); // Start the thread
  }

  protected void stopTimer(PieceColor color) { // Stops timer for given player color
    if (timerThread != null && timerThread.isAlive()) {
      timerThread.interrupt(); // Stops the thread
      System.out.println("Timer stopped for " + color);
    }
  }

  private void timeUp(PieceColor color) { // Called when the time is up
    System.out.println("Time is up for " + color);
  }
}


