package com.omg.games.connect_four;

import com.omg.games.Vector2;

class Checker {

    private Colour  colour; // The colour of the checker piece (RED or BLACK)

  private Vector2 position; // The x and y coordinates of the checker on the checkerboard

    /**
    * Constructor for the Checker class
    *
    * @param playerColour - The colour assigned to the player
    * @param position - The position on the board where the checker is located
    */
    protected Checker(Colour playerColour, Vector2 position){
        colour = playerColour;
        this.position = position;
    }

    /**
    * Getter for the position of the checker
    *
    * @return position - the Vector2 position of the checker
    */
    protected Vector2 getPosition() {
        return position;
    }

  /**
    * Getter for the colour of the checker
    *
    * @return colour - the colour of the checker
    */
    protected Colour getColour(){
        return colour;
    }

    /**
    * Setter for the colour of the checker
    *
    * @param playerColour - the colour assigned to the player
    */
    protected void setColour(Colour playerColour){
        colour = playerColour;
    }
}
