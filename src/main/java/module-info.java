module com.boardgame
{
  requires javafx.controls;
  requires javafx.fxml;
  requires transitive javafx.graphics;
  requires javafx.base;

  opens com.boardgame.gui to javafx.fxml;

  exports com.boardgame;
}
