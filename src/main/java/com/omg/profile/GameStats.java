package com.omg.profile;

/**
 * Publicly available game stats associated with a profile.
 * 
 * @version 1.0.0
 */
public class GameStats
{
  private int m_iOverallGamesPlayed;
  private int m_iOverallWins;
  private int m_iOverallLosses;
  private int    m_iOverallDraws;
  private double m_dOverallWinRate;
  private double m_dOverallAverageMovesPerGame;
  private int    m_iOverallBestWinStreak;
  private int    m_iTicTacToeGamesPlayed, m_iTicTacToeWins, m_iTicTacToeLosses, m_iTicTacToeDraws, m_iTicTacToeBestWinStreak;
  private double m_dTicTacToeWinRate, m_dTicTacToeAverageMovesPerGame;
  private int m_iChessGamesPlayed, m_iChessWins, m_iChessLosses, m_iChessDraws, m_iChessBestWinStreak;
  private double m_dChessWinRate, m_dChessAverageMovesPerGame;
  private int m_iConnect4GamesPlayed, m_iConnect4Wins, m_iConnect4Losses, m_iConnect4Draws, m_iConnect4BestWinStreak;
  private double m_dConnect4WinRate, m_dConnect4AverageMovesPerGame;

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
  public void updateTicTacToeStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double m_dWinRate, double m_dAverageMovesPerGame, int m_iBestWinStreak) {
    m_iTicTacToeGamesPlayed += iGamesPlayed;
    m_iTicTacToeWins += iWins;
    m_iTicTacToeLosses += iLosses;
    m_iTicTacToeDraws += iDraws;
    m_dTicTacToeWinRate += m_dWinRate;
    m_dTicTacToeAverageMovesPerGame += m_dAverageMovesPerGame;
    m_iTicTacToeBestWinStreak += m_iBestWinStreak;
    updateOverallStats(iGamesPlayed, iWins, iLosses, iDraws, m_dWinRate, m_dAverageMovesPerGame, m_iBestWinStreak);
  }

  /**
   * The ypdateChessStats method updates the game stats for the chess game
   * @param iGamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param iWins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param iLosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param iDraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateChessStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double m_dWinRate, double m_dAverageMovesPerGame, int m_iBestWinStreak) {
    m_iChessGamesPlayed += iGamesPlayed;
    m_iChessWins += iWins;
    m_iChessLosses += iLosses;
    m_iChessDraws += iDraws;
    m_dChessWinRate += m_dWinRate;
    m_dChessAverageMovesPerGame += m_dAverageMovesPerGame;
    m_iChessBestWinStreak += m_iBestWinStreak;
    updateOverallStats(iGamesPlayed, iWins, iLosses, iDraws, m_dWinRate, m_dAverageMovesPerGame, m_iBestWinStreak);
  }

  /**
   * The ypdateConnect4Stats method updates the game stats for the connect 4 game
   * @param iGamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param iWins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param iLosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param iDraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateConnect4Stats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double m_dWinRate, double m_dAverageMovesPerGame, int m_iBestWinStreak) {
    m_iConnect4GamesPlayed += iGamesPlayed;
    m_iConnect4Wins += iWins;
    m_iConnect4Losses += iLosses;
    m_iConnect4Draws += iDraws;
    m_dConnect4WinRate += m_dWinRate;
    m_dConnect4AverageMovesPerGame += m_dAverageMovesPerGame;
    m_iConnect4BestWinStreak += m_iBestWinStreak;
    updateOverallStats(iGamesPlayed, iWins, iLosses, iDraws, m_dWinRate, m_dAverageMovesPerGame, m_iBestWinStreak);
  }

  /**
   * The ypdateOverallStats method updates the game stats for all the games
   * @param iGamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param iWins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param iLosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param iDraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateOverallStats(int iGamesPlayed, int iWins, int iLosses, int iDraws, double m_dWinRate, double m_dAverageMovesPerGame, int m_iBestWinStreak) {
    m_iOverallGamesPlayed += iGamesPlayed;
    m_iOverallWins += iWins;
    m_iOverallLosses += iLosses;
    m_iOverallDraws += iDraws;
    m_dOverallWinRate += m_dWinRate;
    m_dOverallAverageMovesPerGame += m_dAverageMovesPerGame;
    m_iOverallBestWinStreak += m_iBestWinStreak;
  }

  /**
   * This method gets the overall games played stats
   * @return an int of the overall games played
   */
  public int getOverallGamesPlayed() { return m_iOverallGamesPlayed; }

  /**
   * This method gets the overall wins stats
   * @return an int of the overall wins
   */
  public int getOverallWins() { return m_iOverallWins; }

  /**
   * This method gets the overall losses stats
   * @return an int of the overall losses
   */
  public int getOverallLosses() { return m_iOverallLosses; }

  /**
   * This method gets the overall draws stats
   * @return an int of the overall draws
   */
  public int getOverallDraws() { return m_iOverallDraws; }


  /**
   * This method gets the tictactoe games played stats
   * @return an int of the overall tictactoe games played
   */
  public int getTicTacToeGamesPlayed() { return m_iTicTacToeGamesPlayed; }

  /**
   * This method gets the tictactoe wins stats
   * @return an int of the overall tictactoe wins
   */
  public int getTicTacToeWins() { return m_iTicTacToeWins; }

  /**
   * This method gets the tictactoe losses stats
   * @return an int of the overall tictactoe losses
   */
  public int getTicTacToeLosses() { return m_iTicTacToeLosses; }

  /**
   * This method gets the tictactoe draws stats
   * @return an int of the overall tictactoe draws
   */
  public int getTicTacToeDraws() { return m_iTicTacToeDraws; }


  /**
   * This method gets the chess games played stats
   * @return an int of the overall chess games played
   */
  public int getChessGamesPlayed() { return m_iChessGamesPlayed; }

  /**
   * This method gets the chess wins stats
   * @return an int of the overall chess wins
   */
  public int getChessWins() { return m_iChessWins; }

  /**
   * This method gets the chess losses stats
   * @return an int of the overall chess losses
   */
  public int getChessLosses() { return m_iChessLosses; }

  /**
   * This method gets the chess draws stats
   * @return an int of the overall chess draws
   */
  public int getChessDraws() { return m_iChessDraws; }


  /**
   * This method gets the connect4 games played
   * @return an int of the overall connect4 games played
   */
  public int getConnect4GamesPlayed() { return m_iConnect4GamesPlayed; }

  /**
   * This method gets the connect4 wins stats
   * @return an int of the overall connect4 wins
   */
  public int getConnect4Wins() { return m_iConnect4Wins; }

  /**
   * This method gets the connect4 losses stats
   * @return an int of the overall connect4 losses
   */
  public int getConnect4Losses() { return m_iConnect4Losses; }

  /**
   * This method gets the connect4 draws stats
   * @return an int of the overall connect4 draws
   */
  public int getConnect4Draws() { return m_iConnect4Draws; }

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
