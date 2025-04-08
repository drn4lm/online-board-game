package com.omg.profile;

/**
 * Publicly available game stats associated with a profile.
 * 
 * @version 1.0.0
 */
public class GameStats
{
  private int overallGamesPlayed;
  private int overallWins;
  private int overallLosses;
  private int overallDraws;
  private int ticTacToeGamesPlayed, ticTacToeWins, ticTacToeLosses, ticTacToeDraws;
  private int chessGamesPlayed, chessWins, chessLosses, chessDraws;
  private int connect4GamesPlayed, connect4Wins, connect4Losses, connect4Draws;

  /**
   * This GameStats constructor initializes all the stats to zero
   * Since when a user is first made they don't have any stats
   */
  public GameStats() {}

  /**
   * The ypdateTicTacToeStats method updates the game stats for the tictactoe game
   * @param gamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param wins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param losses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param draws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateTicTacToeStats(int gamesPlayed, int wins, int losses, int draws) {
    ticTacToeGamesPlayed += gamesPlayed;
    ticTacToeWins += wins;
    ticTacToeLosses += losses;
    ticTacToeDraws += draws;
    updateOverallStats(gamesPlayed, wins, losses, draws);
  }

  /**
   * The ypdateChessStats method updates the game stats for the chess game
   * @param gamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param wins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param losses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param draws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateChessStats(int gamesPlayed, int wins, int losses, int draws) {
    chessGamesPlayed += gamesPlayed;
    chessWins += wins;
    chessLosses += losses;
    chessDraws += draws;
    updateOverallStats(gamesPlayed, wins, losses, draws);
  }

  /**
   * The ypdateConnect4Stats method updates the game stats for the connect 4 game
   * @param gamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param wins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param losses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param draws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateConnect4Stats(int gamesPlayed, int wins, int losses, int draws) {
    connect4GamesPlayed += gamesPlayed;
    connect4Wins += wins;
    connect4Losses += losses;
    connect4Draws += draws;
    updateOverallStats(gamesPlayed, wins, losses, draws);
  }

  /**
   * The ypdateOverallStats method updates the game stats for all the games
   * @param gamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param wins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param losses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param draws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateOverallStats(int gamesPlayed, int wins, int losses, int draws) {
    overallGamesPlayed += gamesPlayed;
    overallWins += wins;
    overallLosses += losses;
    overallDraws += draws;
  }

  /**
   * This method gets the overall games played stats
   * @return an int of the overall games played
   */
  public int getOverallGamesPlayed() { return overallGamesPlayed; }

  /**
   * This method gets the overall wins stats
   * @return an int of the overall wins
   */
  public int getOverallWins() { return overallWins; }

  /**
   * This method gets the overall losses stats
   * @return an int of the overall losses
   */
  public int getOverallLosses() { return overallLosses; }

  /**
   * This method gets the overall draws stats
   * @return an int of the overall draws
   */
  public int getOverallDraws() { return overallDraws; }


  /**
   * This method gets the tictactoe games played stats
   * @return an int of the overall tictactoe games played
   */
  public int getTicTacToeGamesPlayed() { return ticTacToeGamesPlayed; }

  /**
   * This method gets the tictactoe wins stats
   * @return an int of the overall tictactoe wins
   */
  public int getTicTacToeWins() { return ticTacToeWins; }

  /**
   * This method gets the tictactoe losses stats
   * @return an int of the overall tictactoe losses
   */
  public int getTicTacToeLosses() { return ticTacToeLosses; }

  /**
   * This method gets the tictactoe draws stats
   * @return an int of the overall tictactoe draws
   */
  public int getTicTacToeDraws() { return ticTacToeDraws; }


  /**
   * This method gets the chess games played stats
   * @return an int of the overall chess games played
   */
  public int getChessGamesPlayed() { return chessGamesPlayed; }

  /**
   * This method gets the chess wins stats
   * @return an int of the overall chess wins
   */
  public int getChessWins() { return chessWins; }

  /**
   * This method gets the chess losses stats
   * @return an int of the overall chess losses
   */
  public int getChessLosses() { return chessLosses; }

  /**
   * This method gets the chess draws stats
   * @return an int of the overall chess draws
   */
  public int getChessDraws() { return chessDraws; }


  /**
   * This method gets the connect4 games played
   * @return an int of the overall connect4 games played
   */
  public int getConnect4GamesPlayed() { return connect4GamesPlayed; }

  /**
   * This method gets the connect4 wins stats
   * @return an int of the overall connect4 wins
   */
  public int getConnect4Wins() { return connect4Wins; }

  /**
   * This method gets the connect4 losses stats
   * @return an int of the overall connect4 losses
   */
  public int getConnect4Losses() { return connect4Losses; }

  /**
   * This method gets the connect4 draws stats
   * @return an int of the overall connect4 draws
   */
  public int getConnect4Draws() { return connect4Draws; }

  /*
  private final int    m_iGamesPlayed;
  private final int    m_iWins;
  private final int    m_iLosses;
  private final int    m_iDraws;
  private final double m_dWinRate;
  private final double m_dAverageMovesPerGame;
  private final int    m_iBestWinStreak;

  protected GameStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double dWinRate, double dAverageMovesPerGame, int iBestWinStreak)
  {
    this.m_iGamesPlayed         = iGamesPlayed;
    this.m_iWins                = iWins;
    this.m_iLosses              = iLosses;
    this.m_iDraws               = iDraws;
    this.m_dWinRate             = dWinRate;
    this.m_dAverageMovesPerGame = dAverageMovesPerGame;
    this.m_iBestWinStreak       = iBestWinStreak;
  }

  public double getWinRate()
  {
    return m_dWinRate;
  }

  public double getAverageMovesPerGame()
  {
    return m_dAverageMovesPerGame;
  }

  public int getBestWinStreak()
  {
    return m_iBestWinStreak;
  }

  public int getGamesPlayed()
  {
    return m_iGamesPlayed;
  }

  public int getWins()
  {
    return m_iWins;
  }

  public int getLosses()
  {
    return m_iLosses;
  }

  public int getDraws()
  {
    return m_iDraws;
  }*/
}
