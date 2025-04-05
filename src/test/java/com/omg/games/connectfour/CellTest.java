package com.omg.games.connectfour;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CellTest
{
  Cell cell = new Cell();
  Checker checker = new Checker(Colour.BLACK);

  @Test
  void testCheckEmptyCell()
  {
    // Test with empty cell
    assertTrue(cell.emptyCell());
    // Fill cell
    cell.setChecker(checker);
    // Test with filled cell
    assertFalse(cell.emptyCell());
  }
}