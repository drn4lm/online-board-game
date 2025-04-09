package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;

/**
 * Component responsible for managing game state in the Tic Tac Toe game
 * @version 1.0.0
 */
public class TicTacToeStateComponent extends AbstractGameComponent {

  public TicTacToeStateComponent(GameFramework gameFramework) {
    super(gameFramework);
    setUpdateRateMilliseconds(512);
  }

  @Override
  public void update() {
    // Optional periodic checks if needed
  }

}