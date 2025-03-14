package com.omg.games.connect_four;


public class Cell
{
    Checker checker; // The checker that is stored in the cell

    /**
    * Constructor for the Cell class
    * Initializes the checker variable
    *
    * @param checker - checker that will be placed into the cell
    */
    protected Cell(Checker checker){
        this.checker = checker;
    }

    /**
    * Getter for the checker variable
    *
    * @return checker - the checker stored in the cell of the board
    */
    protected Checker getChecker(){
        return checker;
    }

  /**
   * Setter for the checker variable
   *
   * @param checker - the checker being placed into the cell
   */
    protected void setChecker(Checker checker){
        this.checker = checker;
    }

  /**
   * Checks if the cell is empty and returns true or false accordingly
   *
   * @return true if the cell does not have a checker placed in it, false otherwise
   */
    protected boolean checkEmptyCell(){
        return checker == null;
    }
}
