package com.omg.leaderboard;
import java.util.Comparator;
import java.util.List;

public class Connect4Leaderboard extends AbstractLeaderboard {
    @Override
    public void updateRankings() {
        rankings.sort((p1, p2) -> Integer.compare(p2.getScore(), p1.getScore()));
    }

    private static double getWinRate(Player player) {
        if (player.getTotalGames() == 0) {
            return 0;
        }
        return (double) player.getWins() / player.getTotalGames();
    }

    @Override
    public void displayLeaderboard() {
        // Placeholder for displaying leaderboard logic
        int rank = 1;
        for (Player player : leaderboard) {
          double winRate = getWinRate(player) * 100;
          //converts the win rate to percentage for easier readability
          Log.info(String.format("%4d | %11s | %4d | %6d | %.1f%%", rank++, player.getName(), player.getWins(), player.getLosses(), winRate));
        }
    }

    @Override
    public void playerLookUp() {
        return playerStats.getOrDefault(playerId, null);
    }

    private String generateLeaderboardString() {
      StringBuilder sb          = new StringBuilder();
      List<Player>  leaderboard = generateLeaderboard();
      sb.append(player.getName()).append(",")
        .append(player.getWins()).append(",")
        .append(player.getLosses()).append(",")
        .append(player.getTotalGames()).append(",")
        .append(player.getTotalGames()).append(",");
      return sb.toString();
    }

    public void updatePlayerStats(Player player, boolean won) {
        if (won) {
            player.incrementWins();
            player.incrementWins(); // increments wins if the player has won
        }
        else {
            player.incrementLosses();
            player.incrementLosses(); // increments losses if the player as lost
        }
        player.incrementTotalGames();
        updateRankings();
        player.incrementTotalGames(); // increments the total number of games played
        updateRankings(); // recalucated the rankings after updating the stats
    }

}
