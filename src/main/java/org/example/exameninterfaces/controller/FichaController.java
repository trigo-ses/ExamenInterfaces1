package org.example.exameninterfaces.controller;

import org.example.exameninterfaces.App;
import org.example.exameninterfaces.AppContext;
import org.example.exameninterfaces.Reparacion;
import org.example.exameninterfaces.Vehiculo;
import javafx.animation.ScaleTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ChangeListener;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.StringConverter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Locale;

public class FichaController {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat EUR = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

    @FXML private Label subtitulo;
    @FXML private ChoiceBox<Vehiculo> selector;
    @FXML private VBox panel;
    @FXML private VBox historial;
    @FXML private Label matricula;
    @FXML private Label datTipo;
    @FXML private Label datFecha;
    @FXML private Label datPropietario;
    @FXML private Label datTelefono;
    @FXML private Label contador;
    @FXML private Button btnVerFicha;
    @FXML private TableView<Reparacion> tablaReps;
    @FXML private TableColumn<Reparacion, String> colFecha;
    @FXML private TableColumn<Reparacion, String> colMotivo;
    @FXML private TableColumn<Reparacion, String> colImporte;
    @FXML private Label total;

    private final AppContext ctx = AppContext.get();
    private Vehiculo actual;
    private ScaleTransition rebote;

    // Cuando el número de reparaciones sube, el contador "rebota" para dar feedback
    private final ChangeListener<Number> alCambiarContador = (o, antes, ahora) -> {
        if (ahora.intValue() > antes.intValue()) rebote.playFromStart();
    };

    @FXML
    private void initialize() {
        rebote = new ScaleTransition(Duration.millis(220), contador);
        rebote.setToX(1.3);
        rebote.setToY(1.3);
        rebote.setAutoReverse(true);
        rebote.setCycleCount(2);

        selector.setItems(ctx.getVehiculos().listar());
        selector.setConverter(new StringConverter<>() {
            @Override public String toString(Vehiculo v) { return v == null ? "" : v.getMatricula(); }
            @Override public Vehiculo fromString(String s) { return null; }
        });

        colFecha.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> FECHA.format(c.getValue().getFecha()), c.getValue().fechaProperty()));
        colMotivo.setCellValueFactory(c -> c.getValue().motivoProperty());
        colImporte.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> EUR.format(c.getValue().getImporte()), c.getValue().importeProperty()));
        tablaReps.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaReps.setPlaceholder(new Label("Este vehículo aún no tiene reparaciones. Añade la primera con «Nueva reparación»."));

        panel.managedProperty().bind(panel.visibleProperty());
        historial.managedProperty().bind(historial.visibleProperty());
        // Binding condicional: el texto del botón depende de si el historial está abierto
        btnVerFicha.textProperty().bind(
                Bindings.when(historial.visibleProperty()).then("Ocultar ficha").otherwise("Ver ficha"));

        selector.setValue(ctx.getSeleccionado());
        selector.valueProperty().addListener((o, antes, ahora) -> {
            ctx.setSeleccionado(ahora);
            mostrar(ahora);
        });
        mostrar(ctx.getSeleccionado());
    }

    private void mostrar(Vehiculo v) {
        if (actual != null) actual.numReparacionesProperty().removeListener(alCambiarContador);
        actual = v;
        contador.textProperty().unbind();
        total.textProperty().unbind();
        panel.setVisible(v != null);
        historial.setVisible(false);
        subtitulo.setText(v == null ? "Elige un vehículo para ver sus datos y reparaciones." : "Datos y reparaciones.");
        if (v == null) return;

        matricula.setText(v.getMatricula());
        datTipo.setText(v.getTipo());
        datFecha.setText(v.getFechaMatriculacion() == null ? "—" : FECHA.format(v.getFechaMatriculacion()));
        datPropietario.setText(v.getPropietario());
        datTelefono.setText(v.getTelefono().isEmpty() ? "—" : v.getTelefono());

        // El contador y el total siguen a la lista de reparaciones sin código extra
        contador.textProperty().bind(v.numReparacionesProperty().asString());
        total.textProperty().bind(Bindings.createStringBinding(
                () -> EUR.format(v.importeTotalProperty().get()), v.importeTotalProperty()));
        v.numReparacionesProperty().addListener(alCambiarContador);

        tablaReps.setItems(new SortedList<>(v.getReparaciones(),
                Comparator.comparing(Reparacion::getFecha).reversed()));
    }

    @FXML
    private void alternarFicha() {
        historial.setVisible(!historial.isVisible());
    }

    @FXML
    private void nuevaReparacion() {
        if (actual == null) return;
        try {
            FXMLLoader fxl = App.leerFXML("reparacion");
            Parent raiz = fxl.load();
            ReparacionController controlador = fxl.getController();
            controlador.setVehiculo(actual);               // pasamos datos a la ventana emergente

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.hojaEstilos());
            Stage dialogo = new Stage();
            dialogo.initOwner(panel.getScene().getWindow());
            dialogo.initModality(Modality.WINDOW_MODAL);
            dialogo.setTitle("Nueva reparación");
            dialogo.setResizable(false);
            dialogo.setScene(escena);
            dialogo.showAndWait();

            if (controlador.isGuardada()) historial.setVisible(true);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
