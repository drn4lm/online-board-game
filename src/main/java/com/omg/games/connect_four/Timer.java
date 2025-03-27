package com.omg.games.connect_four;

class Timer {

  Integer timeLimit; // The time limit of the timer in minutes
  private Thread timerThread; // Background thread to simulate countdown

  /**
   * Constructor for Timer class
   *
   * @param timeLimit - the amount of time
   */
  protected Timer(int timeLimit){
    this.timeLimity = timeLimit;
  }

  protected void startTimer() { // Starts timer for given player color
    int totalMillis = timeLimit * 60 * 1000;

    timerThread = new Thread(() -> {
      try {
        Thread.sleep(totalMillis); // Wait until time runs out
        timeUp(); // Call timeUp when finished
      } catch (InterruptedException e) {
        System.out.println("Timer was stopped before time ran out.");
      }
    });

    timerThread.start(); // Start the countdown thread
  }

  protected void stopTimer() { // Stops timer for given player color
    if (timerThread != null && timerThread.isAlive()) {
      timerThread.interrupt(); // Stop the countdown
    }
  }
}
