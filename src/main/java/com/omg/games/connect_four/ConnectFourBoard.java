package com.omg.games.connect_four;

class ConnectFourBoard {
  Cell[][] connectFourBoard = new Cell[6][7]; //Board that connect four is played on

  /**
   * Connector for ConnectFourBoard class
   */
  ConnectFourBoard(){}

  /**
   * Checks if there is a valid space to play in the column selected by the player
   *
   * @param column - The column which the user intends to play their checker in
   * @return true if there is space in the column selected by the player, false otherwise
   */
  protected boolean CheckValidColumn(int column){
    // Check to see if top row of selected column is empty
    if(connectFourBoard[column][0].checkEmptyCell()){
      return true;
    }
    return false;
  }

  protected int FindValidCellInColumn(int column){
    for(int i = 6; i > 0; i--){
      if(connectFourBoard[i][column].checkEmptyCell()){
        return i;
      }
    }
    return 0;
  }



}
