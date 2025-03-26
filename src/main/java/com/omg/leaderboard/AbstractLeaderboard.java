package com.omg.leaderboard;

import java.util.ArrayList;
import java.util.HashMap;

public abstract class AbstractLeaderboard
{
  HashMap<Integer, Player> playerStats = new HashMap<Integer, Player>();
  ArrayList<Player> rankings = new ArrayList<Player>();
}
