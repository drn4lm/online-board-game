package com.omg.leaderboard;

import com.omg.profile.GameStats;
import com.omg.profile.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class ChessLeaderboard {
  private List<User> rankings = new ArrayList<>();  // List of ranked users
  /**
   * Updates the rankings by sorting players based on ELO in descending order.
   */
  @Override
  public void updateRankings() {
    rankings.sort(Comparator.comparingInt(Player::getELO).reversed());
  }

  /**
   * Displays the chess leaderboard with player stats.
   */
  public void displayLeaderboard() {
    System.out.println("\n=== Chess Leaderboard ===");
    System.out.println("Rank | Username     | ELO  | Wins | Losses | Level | Win Rate");

    List<User> leaderboard = generateLeaderboard();
    int rank = 1;
    for (User user : leaderboard) {
      GameStats stats = user.getGameStats();
      double winRate = stats.getChessWinRate() * 100;

      System.out.printf("%4d | %-12s | %4d | %4d | %6d | %5d | %.1f%%\n",
                        rank++,
                        user.getUsername(),
                        calculateELO(user),
                        stats.getChessWins(),
                        stats.getChessLosses(),
                        user.calculateLevel(),
                        winRate);
    }
  }

  /**
   * Helper to generate a leaderboard list sorted by ELO.
   */
  private List<User> generateLeaderboard() {
    updateRankings();
    return rankings;
  }

  private int calculateELO(User user) {
    GameStats stats = user.getGameStats();

    int wins = stats.getChessWins();
    int losses = stats.getChessLosses();
    int draws = stats.getChessDraws();
    int bestStreak = stats.getChessBestWinStreak();
    double winRate = stats.getChessWinRate(); //Should be between 0 and 1 as it is a percentage
    double avgMoves = stats.getChessAverageMovesPerGame();

    int baseELO = 1000;

    //Core performance-based ELO logic:
    int elo = baseELO;
    elo = elo + (wins * 15); // Add points for wins
    elo = elo + (draws * 5); // Add points for draws
    elo = elo - (losses * 10); // penalize for losses
    elo = elo + (bestStreak * 2); // Add points for win streaks

    return elo;
  }
}
