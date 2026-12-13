package com;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
    Cargar la ventana principal definida.
*/
public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception
    {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Pixel Gamers - Tu tienda de videojuegos de confianza");
        stage.setScene(scene);
        stage.show();
    }
}
