package com.omg.controllertests;

import com.omg.gui.TictactoeGamepageController;
import com.omg.gui.ConnectFourGamepageController;
import com.omg.gui.ChessGamepageController;

import javafx.scene.layout.BorderPane;
import javafx.scene.image.ImageView;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GamepageControllerTests
{

  private TictactoeGamepageController tttController;
  private ConnectFourGamepageController cfController;
  private ChessGamepageController chessController;
  private BorderPane dummyPane;

  @BeforeEach
  public void setUp() {
    tttController = new TictactoeGamepageController();
    cfController = new ConnectFourGamepageController();
    chessController = new ChessGamepageController();

    dummyPane = new BorderPane();

    // manually inject dummy image to avoid null on blur
    ImageView dummyImage = new ImageView();
    try {
      var field = TictactoeGamepageController.class.getDeclaredField("pageImage");
      field.setAccessible(true);
      field.set(tttController, dummyImage);

      field = ConnectFourGamepageController.class.getDeclaredField("pageImage");
      field.setAccessible(true);
      field.set(cfController, dummyImage);

      field = ChessGamepageController.class.getDeclaredField("pageImage");
      field.setAccessible(true);
      field.set(chessController, dummyImage);
    } catch (Exception e) {
      fail("Reflection setup failed: " + e.getMessage());
    }
  }

  @Test
  public void testTicTacToeSetBorderPaneDoesNotThrow() {
    assertDoesNotThrow(() -> tttController.setBorderPane(dummyPane));
  }

  @Test
  public void testConnectFourSetBorderPaneDoesNotThrow() {
    assertDoesNotThrow(() -> cfController.setBorderPane(dummyPane));
  }

  @Test
  public void testChessSetBorderPaneDoesNotThrow() {
    assertDoesNotThrow(() -> chessController.setBorderPane(dummyPane));
  }

  @Test
  public void testSetInitialWidthAndHeightNoCrash() {
    tttController.setInitialWidth(800);
    tttController.setInitialHeight(600);
    assertDoesNotThrow(() -> tttController.setBorderPane(dummyPane));
  }

  @Test
  public void testConnectFourLeaderboardInitSafeCall() {
    assertDoesNotThrow(() -> cfController.initialize());
  }

  @Test
  public void testChessOpenGameDoesNotThrow() {
    assertDoesNotThrow(() -> chessController.openChessGame(null));
  }

  @Test
  public void testConnectFourOpenGameDoesNotThrow() {
    assertDoesNotThrow(() -> cfController.openConnectFourGame(null));
  }
}
