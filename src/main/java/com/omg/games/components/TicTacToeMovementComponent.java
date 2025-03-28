package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;

/*
 * @version 1.0.0
 */
public class TicTacToeMovementComponent extends AbstractGameComponent
{
  public TicTacToeMovementComponent(GameFramework gameFramework)
  {
    super(gameFramework);

    setUpdateRateMilliseconds(512);
  }

  @Override
  public void update()
  {
  }
}
