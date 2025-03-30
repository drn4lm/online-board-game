package com.omg.games.connect_four;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CellTest
{
  Cell cell = new Cell();
  Checker checker = new Checker(Colour.BLACK);

  @Test
  void testCheckEmptyCell()
  {
    // Test with empty cell
    assertTrue(cell.checkEmptyCell());
    // Fill cell
    cell.setChecker(checker);
    // Test with filled cell
    assertFalse(cell.checkEmptyCell());
  }
}