package com.omg.leaderboard;
import com.omg.gameframework.GameFramework;
import com.omg.games.components.LeaderboardComponent;
import com.omg.profile.PublicGameStats;
import com.omg.profile.PublicProfile;
import com.omg.profile.User;
import com.omg.types.Result;
import com.omg.usermanagement.UserDatabase;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;

public class Connect4Leaderboard extends LeaderboardComponent {
    private final Result<Collection<User>> result = UserDatabase.getInstance().getAllUsers();
    protected ArrayList<PublicGameStats> rankings = new ArrayList<>();

    public Connect4Leaderboard(GameFramework gameFramework) {
        super(gameFramework);
    }

    public void addPlayers() {
        result.getValue().ifPresent(users -> {
            for (User user : users) {
                String username = user.getUsername();
                PublicProfile profile = PublicProfile.retrieve(username);
                Result<PublicGameStats> stats = profile.findGameStats("connectfour");

                stats.getValue().ifPresent(gameStats -> {
                    if (!rankings.contains(gameStats)) {
                        rankings.add(gameStats);
                        updateRankings();
                    }
                });
            }
        });
    }

    public void updateRankings() {
        rankings.sort(Comparator.comparingInt(PublicGameStats::getGamesPlayed).reversed());
        rankings.sort(Comparator.comparingInt(PublicGameStats::getWins).reversed());
        rankings.sort(Comparator.comparingInt(PublicGameStats::getLosses));
        rankings.sort(Comparator.comparingInt(PublicGameStats::getDraws));
        rankings.sort(Comparator.comparingInt(PublicGameStats::getBestWinStreak).reversed());
        rankings.sort(Comparator.comparingDouble(PublicGameStats::getWinRate).reversed());
        rankings.sort(Comparator.comparingDouble(PublicGameStats::getAverageMovesPerGame).reversed());;
    }

    public void displayLeaderboard() {
        // Placeholder for displaying leaderboard logic
        int rank = 1;
        for (Player player : leaderboard) {
          double winRate = getWinRate(player) * 100;
          //converts the win rate to percentage for easier readability
          Log.info(String.format("%4d | %11s | %4d | %6d | %.1f%%", rank++, player.getName(), player.getWins(), player.getLosses(), winRate));
        }
    }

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
        updateRankings(); // recalculated the rankings after updating the stats
    }

}
