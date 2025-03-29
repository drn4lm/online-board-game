package com.omg.games.connect_four;

class Checker {

    final private Colour colour; // The colour of the checker piece (RED or BLACK)

    /**
    * Constructor for the Checker class
    *
    * @param playerColour - The colour assigned to the player
    */
    protected Checker(Colour playerColour) {
      colour = playerColour;

    }

  /**
    * Getter for the colour of the checker
    *
    * @return colour - the colour of the checker
    */
    protected Colour getColour(){
        return colour;
    }
}
