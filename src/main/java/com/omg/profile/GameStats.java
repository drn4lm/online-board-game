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
    public GameStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double dWinRate, double dAvgMovesPerGame,
            int iBestWinStreak) throws GameStatsNotRecordedException {
        // initialize the game stats
        this.gamesPlayed = iGamesPlayed;
        this.wins = iWins;
        this.losses = iLosses;
        this.draws = iDraws;
        this.winRate = dWinRate;
        this.avgMovesPerGame = dAvgMovesPerGame;
        this.bestWinStreak = iBestWinStreak;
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

    public void setGamesPlayed(int gamesPlayed){
        this.gamesPlayed = gamesPlayed;
    }

    public void setWins(int wins){
        this.wins = wins;
    }

    public void setLosses(int losses){
        this.losses = losses;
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

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public int getWins(){
        return wins;
    }

    public int getLosses(){
        return losses;
    }

    public int draws(){
        return draws;
    }
}
