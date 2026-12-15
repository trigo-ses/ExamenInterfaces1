package org.example.exameninterfaces;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    /** Devuelve el cargador de una vista FXML (main, listado, alta, ficha, reparacion). */
    public static FXMLLoader leerFXML(String nombre) {
        return new FXMLLoader(App.class.getResource(nombre + ".fxml"));
    }

    public static String hojaEstilos() {
        return App.class.getResource("styles.css").toExternalForm();
    }

    @Override
    public void start(Stage stage) throws IOException {
        Parent raiz = leerFXML("main").load();
        Scene escena = new Scene(raiz, 1100, 700);
        escena.getStylesheets().add(hojaEstilos());
        stage.setTitle("AutoPlus");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(escena);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
