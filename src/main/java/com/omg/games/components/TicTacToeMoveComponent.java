package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.log.Log;
import com.omg.network.TransmitMode;

import java.util.Map;

/**
 * Component responsible for handling movement logic in the Tic Tac Toe game
 */
public class TicTacToeMoveComponent extends AbstractGameComponent {

  public TicTacToeMoveComponent(GameFramework gameFramework) {
    super(gameFramework);

    setUpdateRateMilliseconds(512);
  }

  public void selectCell(String sRowNameColonColumnName)
  {
    getGameFramework().sendMessageWithTypeToServer(Map.of("move", sRowNameColonColumnName), "[TTT-Move]", TransmitMode.RELIABLE).thenAccept(response -> {
      // Perform any action or update GUI if there was an error.
      if (response.containsKey("success"))
      {
        Boolean successfulMove = (Boolean) response.get("success");
        // Check if move was successful
        if (successfulMove)
        {
          // Update the client's GUI to reflect successful placement of marker
          // TODO.
        Log.info((String) response.get("message"));
        }
        // Requested cell was full
        else {
          // Inform player that the cell they clicked on is full
        }
      }
    });
  }

  @Override
  public void update() {
    // Periodic updates if needed
  }



}