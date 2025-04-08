package com.omg.profile;

/**
 * Publicly available game stats associated with a profile.
 * 
 * @version 1.0.0
 */
public class GameStats
{
  private int m_overallGamesPlayed;
  private int m_overallWins;
  private int m_overallLosses;
  private int m_overallDraws;
  private int m_ticTacToeGamesPlayed, m_ticTacToeWins, m_ticTacToeLosses, m_ticTacToeDraws;
  private int m_chessGamesPlayed, m_chessWins, m_chessLosses, m_chessDraws;
  private int m_connect4GamesPlayed, m_connect4Wins, m_connect4Losses, m_connect4Draws;

  /**
   * This GameStats constructor initializes all the stats to zero
   * Since when a user is first made they don't have any stats
   */
  public GameStats() {}

  /**
   * The ypdateTicTacToeStats method updates the game stats for the tictactoe game
   * @param iGamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param iWins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param iLosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param iDraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateTicTacToeStats(int iGamesPlayed, int iWins, int iLosses, int iDraws) {
    m_ticTacToeGamesPlayed += iGamesPlayed;
    m_ticTacToeWins += iWins;
    m_ticTacToeLosses += iLosses;
    m_ticTacToeDraws += iDraws;
    updateOverallStats(iGamesPlayed, iWins, iLosses, iDraws);
  }

  /**
   * The ypdateChessStats method updates the game stats for the chess game
   * @param iGamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param iWins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param iLosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param iDraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateChessStats(int iGamesPlayed, int iWins, int iLosses, int iDraws) {
    m_chessGamesPlayed += iGamesPlayed;
    m_chessWins += iWins;
    m_chessLosses += iLosses;
    m_chessDraws += iDraws;
    updateOverallStats(iGamesPlayed, iWins, iLosses, iDraws);
  }

  /**
   * The ypdateConnect4Stats method updates the game stats for the connect 4 game
   * @param iGamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param iWins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param iLosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param iDraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateConnect4Stats(int iGamesPlayed, int iWins, int iLosses, int iDraws) {
    m_connect4GamesPlayed += iGamesPlayed;
    m_connect4Wins += iWins;
    m_connect4Losses += iLosses;
    m_connect4Draws += iDraws;
    updateOverallStats(iGamesPlayed, iWins, iLosses, iDraws);
  }

  /**
   * The ypdateOverallStats method updates the game stats for all the games
   * @param iGamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param iWins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param iLosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param iDraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateOverallStats(int iGamesPlayed, int iWins, int iLosses, int iDraws) {
    m_overallGamesPlayed += iGamesPlayed;
    m_overallWins += iWins;
    m_overallLosses += iLosses;
    m_overallDraws += iDraws;
  }

  /**
   * This method gets the overall games played stats
   * @return an int of the overall games played
   */
  public int getOverallGamesPlayed() { return m_overallGamesPlayed; }

  /**
   * This method gets the overall wins stats
   * @return an int of the overall wins
   */
  public int getOverallWins() { return m_overallWins; }

  /**
   * This method gets the overall losses stats
   * @return an int of the overall losses
   */
  public int getOverallLosses() { return m_overallLosses; }

  /**
   * This method gets the overall draws stats
   * @return an int of the overall draws
   */
  public int getOverallDraws() { return m_overallDraws; }


  /**
   * This method gets the tictactoe games played stats
   * @return an int of the overall tictactoe games played
   */
  public int getTicTacToeGamesPlayed() { return m_ticTacToeGamesPlayed; }

  /**
   * This method gets the tictactoe wins stats
   * @return an int of the overall tictactoe wins
   */
  public int getTicTacToeWins() { return m_ticTacToeWins; }

  /**
   * This method gets the tictactoe losses stats
   * @return an int of the overall tictactoe losses
   */
  public int getTicTacToeLosses() { return m_ticTacToeLosses; }

  /**
   * This method gets the tictactoe draws stats
   * @return an int of the overall tictactoe draws
   */
  public int getTicTacToeDraws() { return m_ticTacToeDraws; }


  /**
   * This method gets the chess games played stats
   * @return an int of the overall chess games played
   */
  public int getChessGamesPlayed() { return m_chessGamesPlayed; }

  /**
   * This method gets the chess wins stats
   * @return an int of the overall chess wins
   */
  public int getChessWins() { return m_chessWins; }

  /**
   * This method gets the chess losses stats
   * @return an int of the overall chess losses
   */
  public int getChessLosses() { return m_chessLosses; }

  /**
   * This method gets the chess draws stats
   * @return an int of the overall chess draws
   */
  public int getChessDraws() { return m_chessDraws; }


  /**
   * This method gets the connect4 games played
   * @return an int of the overall connect4 games played
   */
  public int getConnect4GamesPlayed() { return m_connect4GamesPlayed; }

  /**
   * This method gets the connect4 wins stats
   * @return an int of the overall connect4 wins
   */
  public int getConnect4Wins() { return m_connect4Wins; }

  /**
   * This method gets the connect4 losses stats
   * @return an int of the overall connect4 losses
   */
  public int getConnect4Losses() { return m_connect4Losses; }

  /**
   * This method gets the connect4 draws stats
   * @return an int of the overall connect4 draws
   */
  public int getConnect4Draws() { return m_connect4Draws; }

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
