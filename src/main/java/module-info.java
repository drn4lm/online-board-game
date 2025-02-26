module com.omg
{
  requires javafx.controls;
  requires javafx.fxml;
  requires transitive javafx.graphics;
  requires javafx.base;

  opens com.omg.gui to javafx.fxml;

  exports com.omg;
}
