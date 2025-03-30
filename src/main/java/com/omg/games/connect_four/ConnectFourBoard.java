package com.omg.games.connect_four;

class ConnectFourBoard {

  Cell[][] connectFourBoard; // Board that connect four is played on

  /**
   * Connector for ConnectFourBoard class
   */
  ConnectFourBoard(){
    connectFourBoard = new Cell[6][7];
    // Initialize cells and place them inside the board
    for(int row = 0; row < 6; row++){
      for(int column = 0; column < 7; column++){
        Cell cell = new Cell();
        connectFourBoard[row][column] = cell;
      }
    }
  }

  /**
   * Getter for the connectFourBoard array
   *
   * @return connectFourBoard - the board that connect four is played on
   */
  protected Cell[][] getConnectFourBoard() {
    return connectFourBoard;
  }

  /**
   * Setter for the connectFourBoard array
   *
   * @param connectFourBoard - the board that is being set
   */
  protected void setConnectFourBoard(Cell[][] connectFourBoard) {
    this.connectFourBoard = connectFourBoard;
  }

  /**
   * Getter for the specified cell in the connectFourBoard array
   *
   * @param row - the row that the cell being retrieved is from
   * @param column - the column that the cell being retrieved is from
   *
   * @return connectFourBoard - the board that connect four is played on
   */
  protected Cell getCell(int row, int column) {
    return getConnectFourBoard()[row][column];
  }

  /**
   * Setter for the specified cell in the connectFourBoard array
   *
   * @param row - the row that the cell being set is located in
   * @param column - the column that the cell being set is located in
   * @param cell - the cell that is being set in connectFourBoard[row][column]
   */
  protected void setCell(int row, int column, Cell cell) {
     getConnectFourBoard()[row][column] = cell;
  }
  
  /**
   * Checks if there is an empty space to play in the column selected by the player
   *
   * @param column - The column which the user intends to play their checker in
   * @return true if there is space in the column selected by the player, false otherwise
   */
  protected boolean checkValidColumn(int column){
    // Check to see if top row of selected column is empty
      return connectFourBoard[0][column].emptyCell();
  }

  /**
   * Finds the lowest empty cell in the column to place a checker into
   *
   * @param column - an integer representing the selected column on the board
   *
   * @return - the lowest empty cell in the column
   */
  protected Cell findEmptyCellInColumn(int column){
    int row = 5; // Initialize row to bottom row of board
    // Find the lowest row that is empty
    while(!getConnectFourBoard()[row][column].emptyCell()) {
      row--;
    }
    return getCell(row, column);
  }

  /**
   * Checks if there is a draw (all columns are full and there wasn't a win)
   *
   * @return - true if all columns are full, false otherwise
   */
  protected boolean CheckDraw(){
    // Check if all columns are full
    for(int i = 0; i < 7; i++){
      // Check if column full
      if(checkValidColumn(i)){
        return false;
      }
    }
    // All columns are full
    return true;
  }

  /**
   * Checks if there is 4 checkers of the same colour in a row orthogonally or diagonally
   * 
   * @param playerColour - the colour of the checkers played by the player
   * 
   * @return true if there is 4 checkers of the same colour in a row orthogonally or diagonally, false otherwise
   */
  protected boolean CheckWin(Colour playerColour){
    // Check all possible vertical positions
    for(int row = 0; row<getConnectFourBoard().length-3; row++){
      for(int column = 0; column<getConnectFourBoard()[0].length; column++) {
        // Check if any of the 4 cells being checked for a win are empty
        if(!getCell(row, column).emptyCell() && ! getCell(row + 1, column).emptyCell() &&
           !getCell(row + 2, column).emptyCell() && !getCell(row + 3, column).emptyCell()) {
          // Check if 4 vertically adjacent tiles are of the current player's colour
          if (getCell(row, column).getChecker().getColour() == playerColour &&
              getCell(row + 1, column).getChecker().getColour() == playerColour &&
              getCell(row + 2, column).getChecker().getColour() == playerColour &&
              getCell(row + 3, column).getChecker().getColour() == playerColour) {
            return true;
          }
        }
      }
    }

    // Check all possible horizontal positions
    for(int row = 0; row<getConnectFourBoard().length; row++){
      for(int column = 0; column<getConnectFourBoard()[0].length-3; column++) {
        // Check if any of the 4 cells being checked for a win are empty
        if(!getCell(row, column).emptyCell() && ! getCell(row, column + 1).emptyCell() &&
           !getCell(row, column + 2).emptyCell() && !getCell(row, column + 3).emptyCell()) {
          // Check if 4 horizontally adjacent tiles are of the current player's colour
          if (getCell(row, column).getChecker().getColour() == playerColour &&
              getCell(row, column + 1).getChecker().getColour() == playerColour &&
              getCell(row, column + 2).getChecker().getColour() == playerColour &&
              getCell(row, column + 3).getChecker().getColour() == playerColour) {
            return true;
          }
        }
      }
    }

    // Check all possible / diagonal positions
    for(int row = 3; row<getConnectFourBoard().length; row++){
      for(int column = 0; column<getConnectFourBoard()[0].length-3; column++) {
        // Check if any of the 4 cells being checked for a win are empty
        if(!getCell(row, column).emptyCell() && ! getCell(row - 1, column + 1).emptyCell() &&
           !getCell(row - 2, column + 2).emptyCell() && !getCell(row - 3, column + 3).emptyCell()) {
          // Check if 4 / diagonal adjacent tiles are of the current player's colour
          if (getCell(row, column).getChecker().getColour() == playerColour &&
              getCell(row - 1, column + 1).getChecker().getColour() == playerColour &&
              getCell(row - 2, column + 2).getChecker().getColour() == playerColour &&
              getCell(row - 3, column + 3).getChecker().getColour() == playerColour) {
            return true;
          }
        }
      }
    }

    // Check all possible \ diagonal positions
    for(int row = 0; row<getConnectFourBoard().length-3; row++){
      for(int column = 0; column<getConnectFourBoard()[0].length-3; column++) {
        // Check if 4 \ diagonal adjacent tiles are of the current player's colour
        if(!getCell(row, column).emptyCell() && ! getCell(row + 1, column + 1).emptyCell() &&
           !getCell(row + 2, column + 2).emptyCell() && !getCell(row + 3, column + 3).emptyCell()) {
          // Check if any of the 4 cells being checked for a win are empty
          if (getCell(row, column).getChecker().getColour() == playerColour &&
              getCell(row + 1, column + 1).getChecker().getColour() == playerColour &&
              getCell(row + 2, column + 2).getChecker().getColour() == playerColour &&
              getCell(row + 3, column + 3).getChecker().getColour() == playerColour) {
            return true;
          }
        }
      }
    }

    // No winning configurations
    return false;
  }
}
