module com.view.pixelgamers {
    requires javafx.controls;
    requires javafx.fxml;


    exports com;
    opens com to javafx.fxml;
    exports com.controller;
    opens com.controller to javafx.fxml;
}