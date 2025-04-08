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
   * @param iwins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param ilosses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param idraws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateTicTacToeStats(int iGamesPlayed, int iwins, int ilosses, int idraws) {
    m_ticTacToeGamesPlayed += iGamesPlayed;
    m_ticTacToeWins += iwins;
    m_ticTacToeLosses += ilosses;
    m_ticTacToeDraws += idraws;
    updateOverallStats(iGamesPlayed, iwins, ilosses, idraws);
  }

  /**
   * The ypdateChessStats method updates the game stats for the chess game
   * @param gamesPlayed This int takes in the new number of games played and adds it to the overall games played game stat
   * @param wins This int takes in the new number of wins and adds it to the overall wins game stat
   * @param losses This int takes in the new number of losses and adds it to the overall losses game stat
   * @param draws This int takes in the new number of draws and adds it to the overall draws game stat
   */
  public void updateChessStats(int gamesPlayed, int wins, int losses, int draws) {
    m_chessGamesPlayed += gamesPlayed;
    m_chessWins += wins;
    m_chessLosses += losses;
    m_chessDraws += draws;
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
    m_connect4GamesPlayed += gamesPlayed;
    m_connect4Wins += wins;
    m_connect4Losses += losses;
    m_connect4Draws += draws;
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
    m_overallGamesPlayed += gamesPlayed;
    m_overallWins += wins;
    m_overallLosses += losses;
    m_overallDraws += draws;
  }

  /**
   * This method gets the overall games played stats
   * @return an int of the overall games played
   */
  public int getM_overallGamesPlayed() { return m_overallGamesPlayed; }

  /**
   * This method gets the overall wins stats
   * @return an int of the overall wins
   */
  public int getM_overallWins() { return m_overallWins; }

  /**
   * This method gets the overall losses stats
   * @return an int of the overall losses
   */
  public int getM_overallLosses() { return m_overallLosses; }

  /**
   * This method gets the overall draws stats
   * @return an int of the overall draws
   */
  public int getM_overallDraws() { return m_overallDraws; }


  /**
   * This method gets the tictactoe games played stats
   * @return an int of the overall tictactoe games played
   */
  public int getM_ticTacToeGamesPlayed() { return m_ticTacToeGamesPlayed; }

  /**
   * This method gets the tictactoe wins stats
   * @return an int of the overall tictactoe wins
   */
  public int getM_ticTacToeWins() { return m_ticTacToeWins; }

  /**
   * This method gets the tictactoe losses stats
   * @return an int of the overall tictactoe losses
   */
  public int getM_ticTacToeLosses() { return m_ticTacToeLosses; }

  /**
   * This method gets the tictactoe draws stats
   * @return an int of the overall tictactoe draws
   */
  public int getM_ticTacToeDraws() { return m_ticTacToeDraws; }


  /**
   * This method gets the chess games played stats
   * @return an int of the overall chess games played
   */
  public int getM_chessGamesPlayed() { return m_chessGamesPlayed; }

  /**
   * This method gets the chess wins stats
   * @return an int of the overall chess wins
   */
  public int getM_chessWins() { return m_chessWins; }

  /**
   * This method gets the chess losses stats
   * @return an int of the overall chess losses
   */
  public int getM_chessLosses() { return m_chessLosses; }

  /**
   * This method gets the chess draws stats
   * @return an int of the overall chess draws
   */
  public int getM_chessDraws() { return m_chessDraws; }


  /**
   * This method gets the connect4 games played
   * @return an int of the overall connect4 games played
   */
  public int getM_connect4GamesPlayed() { return m_connect4GamesPlayed; }

  /**
   * This method gets the connect4 wins stats
   * @return an int of the overall connect4 wins
   */
  public int getM_connect4Wins() { return m_connect4Wins; }

  /**
   * This method gets the connect4 losses stats
   * @return an int of the overall connect4 losses
   */
  public int getM_connect4Losses() { return m_connect4Losses; }

  /**
   * This method gets the connect4 draws stats
   * @return an int of the overall connect4 draws
   */
  public int getM_connect4Draws() { return m_connect4Draws; }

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
