package org.example.exameninterfaces.controller;

import org.example.exameninterfaces.App;
import org.example.exameninterfaces.AppContext;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

public class MainController {
    @FXML private StackPane contenido;
    @FXML private Button btnListado;
    @FXML private Button btnAlta;
    @FXML private Button btnFicha;

    @FXML
    private void initialize() {
        AppContext.get().setNavegador(this::mostrar);
        mostrar("listado");

        // Atajos de teclado: acceso rápido sin pasar por el menú
        contenido.sceneProperty().addListener((o, antes, escena) -> {
            if (escena == null) return;
            atajo(escena, KeyCode.DIGIT1, "listado");
            atajo(escena, KeyCode.DIGIT2, "alta");
            atajo(escena, KeyCode.DIGIT3, "ficha");
            atajo(escena, KeyCode.N, "alta");
        });
    }

    @FXML private void irListado() { mostrar("listado"); }
    @FXML private void irAlta() { mostrar("alta"); }
    @FXML private void irFicha() { mostrar("ficha"); }

    private void atajo(Scene escena, KeyCode tecla, String vista) {
        escena.getAccelerators().put(new KeyCodeCombination(tecla, KeyCombination.SHORTCUT_DOWN), () -> mostrar(vista));
    }

    private void mostrar(String vista) {
        try {
            Node nodo = App.leerFXML(vista).load();
            contenido.getChildren().setAll(nodo);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Button activo = switch (vista) {
            case "alta" -> btnAlta;
            case "ficha" -> btnFicha;
            default -> btnListado;
        };
        for (Button b : List.of(btnListado, btnAlta, btnFicha)) {
            b.getStyleClass().remove("activo");
        }
        activo.getStyleClass().add("activo");
    }
}
