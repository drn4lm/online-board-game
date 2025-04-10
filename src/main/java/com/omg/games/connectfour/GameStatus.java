package com.omg.games.connectfour;

// Enumeration of the possible game states in connect four
public enum GameStatus {
    IN_PROGRESS,  // Game is not finished
    RED_WON,      // Red player got 4 in a row
    BLACK_WON,    // Black player got 4 in a row
    RED_FORFEIT,  // Red player forfeited so black player won
    BLACK_FORFEIT,// Black player forfeited so red player won
    RED_TIME_UP,  // Red player ran out of time and loses
    BLACK_TIME_UP,// Black player ran out of time and loses
    DRAW          // Game board is filled without any player getting 4 in a row
}
