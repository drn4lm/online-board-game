package com.omg.profile;

public class GameStats {
    // member variables
    private int gamesPlayed;
    private int wins;
    private int losses;
    private int draws;
    private double winRate;
    private double avgMovesPerGame;
    private int bestWinStreak;
    
    // constructor
    public GameStats(int sGamesPlayed, int sWins, int sLosses, int sDraws, double sWinRate, double sAvgMovesPerGame,
            int sBestWinStreak) throws GameStatsNotRecordedException {
        // initialize the game stats
        this.gamesPlayed = sGamesPlayed;
        this.wins = sWins;
        this.losses = sLosses;
        this.draws = sDraws;
        this.winRate = sWinRate;
        this.avgMovesPerGame = sAvgMovesPerGame;
        this.bestWinStreak = sBestWinStreak;
    }
    
    // Setters
    public void setDraws(int draws) {
        this.draws = draws;
    }

    public void setWinRate(double winRate) {
        this.winRate = winRate;
    }

    public void setAvgMovesPerGame(double avgMovesPerGame) {
        this.avgMovesPerGame = avgMovesPerGame;
    }

    public void setBestWinStreak(int bestWinStreak) {
        this.bestWinStreak = bestWinStreak;
    }

    // Getters
    public double getWinRate() {
        return winRate;
    }

    public double getAvgMovesPerGame() {
        return avgMovesPerGame;
    }

    public int getBestWinStreak() {
        return bestWinStreak;
    }
}
