module com.view.pixelgamers {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    exports com;
    opens com to javafx.fxml;
    exports com.controller;
    opens com.controller to javafx.fxml;
    opens com.model to javafx.base;
}