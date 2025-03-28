module com.omg
{
  requires javafx.controls;
  requires javafx.fxml;
  requires transitive javafx.graphics;
  requires javafx.base;

  opens com.omg.gui to javafx.fxml;
  opens com.omg.entrypoint to javafx.graphics;
}
