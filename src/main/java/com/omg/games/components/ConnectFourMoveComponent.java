package com.omg.games.components;

import com.omg.gameframework.AbstractGameComponent;
import com.omg.gameframework.GameFramework;
import com.omg.log.Log;
import com.omg.network.TransmitMode;

import java.util.Map;

/*
 * @version 1.0.0
 */
public class ConnectFourMoveComponent extends AbstractGameComponent
{
  public ConnectFourMoveComponent(GameFramework gameFramework)
  {
    super(gameFramework);

    setUpdateRateMilliseconds(512);
  }

  public void selectColumn(String sColumnName){
    // Send move message to server
    getGameFramework().sendMessageWithTypeToServer(Map.of("move", sColumnName), "[C4-Move]", TransmitMode.RELIABLE).thenAccept(response ->{
      // Get server response
      Map<String, Object> content = (Map<String,Object>)response;

      // Check if success key exists
      if (content.containsKey("success"))
      {
        // Get whether move was successful or not
        boolean successfulMove = (boolean) content.get("success");
        if (successfulMove)
        {
          // Update client to reflect successful move


          Log.info((String) response.get("message"));
        }
        // Column selected was full
        else
        {
          // Tell player that column is full

        }
      }
    });
  }

  public void forfeit(){
    // Send forfeit message to server
    getGameFramework().sendMessageWithTypeToServer(Map.of("forfeit", true), "[C4-Forfeit]", TransmitMode.RELIABLE).thenAccept(response ->{
      // Get server response
      Map<String, Object> content = (Map<String,Object>)response;

      // Check if success key exists
      if (content.containsKey("success"))
      {
        // Get whether move was successful or not
        boolean successfulMove = (boolean) content.get("success");
        if (successfulMove)
        {
          // Update client to reflect player forfeit

          Log.info((String) response.get("message"));
        }
      }
    });
  }

  @Override
  public void update()
  {
  }
}
