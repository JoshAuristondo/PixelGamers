module com.view.pixelgamers {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.view.pixelgamers to javafx.fxml;
    exports com.view.pixelgamers;
}