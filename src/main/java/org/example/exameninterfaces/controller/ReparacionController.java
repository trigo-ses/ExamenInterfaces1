package org.example.exameninterfaces.controller;

import org.example.exameninterfaces.AppContext;
import org.example.exameninterfaces.Vehiculo;
import org.example.exameninterfaces.service.VehiculoService;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReparacionController {
    @FXML private DatePicker fecha;
    @FXML private TextField motivo;
    @FXML private TextField importe;
    @FXML private Label lblAyuda;
    @FXML private Button btnGuardar;

    private final VehiculoService service = AppContext.get().getVehiculos();
    private Vehiculo vehiculo;
    private boolean guardada;

    @FXML
    private void initialize() {
        fecha.setValue(LocalDate.now());

        // Solo admite importes tipo 123, 123.5 o 123,50
        importe.setTextFormatter(new TextFormatter<>(
                c -> c.getControlNewText().matches("\\d{0,7}([.,]\\d{0,2})?") ? c : null));

        // El botón se activa solo cuando los tres datos son válidos
        btnGuardar.disableProperty().bind(Bindings.createBooleanBinding(
                () -> fecha.getValue() == null || motivo.getText().isBlank() || valorImporte() <= 0,
                fecha.valueProperty(), motivo.textProperty(), importe.textProperty()));

        lblAyuda.textProperty().bind(Bindings.createStringBinding(() -> {
            List<String> faltan = new ArrayList<>();
            if (fecha.getValue() == null) faltan.add("fecha");
            if (motivo.getText().isBlank()) faltan.add("motivo");
            if (valorImporte() <= 0) faltan.add("importe mayor que 0");
            return faltan.isEmpty() ? "" : "Falta: " + String.join(", ", faltan) + ".";
        }, fecha.valueProperty(), motivo.textProperty(), importe.textProperty()));
    }

    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public boolean isGuardada() { return guardada; }

    private double valorImporte() {
        try {
            return Double.parseDouble(importe.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @FXML
    private void guardar() {
        service.registrarReparacion(vehiculo, fecha.getValue(), motivo.getText(), valorImporte());
        guardada = true;
        cerrar();
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) motivo.getScene().getWindow()).close();
    }
}
