package com.omg.profile;

public class GameStats {
    // member variables
    private final int gamesPlayed;
    private final int wins;
    private final int losses;
    private final int draws;
    private final double winRate;
    private final double avgMovesPerGame;
    private final int bestWinStreak;

    // constructor
    public GameStats(int sGamesPlayed, int sWins, int sLosses, int sDraws, double sWinRate, double sAvgMovesPerGame, int sBestWinStreak) throws GameStatsNotRecordedException{
        // initialize the game stats
        this.gamesPlayed = sGamesPlayed;
        this.wins = sWins;
        this.losses = sLosses;
        this.draws = sDraws;
        this.winRate = sWinRate;
        this.avgMovesPerGame = sAvgMovesPerGame;
        this.bestWinStreak = sBestWinStreak;
    }
}
