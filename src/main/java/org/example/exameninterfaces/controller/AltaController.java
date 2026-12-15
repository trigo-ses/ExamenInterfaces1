package org.example.exameninterfaces.controller;

import org.example.exameninterfaces.AppContext;
import org.example.exameninterfaces.Vehiculo;
import org.example.exameninterfaces.service.VehiculoService;
import javafx.beans.binding.Bindings;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

public class AltaController {
    @FXML private TextField fMatricula;
    @FXML private ChoiceBox<String> fTipo;
    @FXML private DatePicker fFecha;
    @FXML private TextField fPropietario;
    @FXML private TextField fTelefono;
    @FXML private Label errMatricula;
    @FXML private Label lblAyuda;
    @FXML private Button btnAlta;

    @FXML private TextField buscarAlta;
    @FXML private TableView<Vehiculo> tablaBusqueda;
    @FXML private TableColumn<Vehiculo, String> bMatricula;
    @FXML private TableColumn<Vehiculo, String> bTipo;
    @FXML private TableColumn<Vehiculo, String> bPropietario;
    @FXML private TableColumn<Vehiculo, Void> bAcciones;

    private final AppContext ctx = AppContext.get();
    private final VehiculoService service = ctx.getVehiculos();

    @FXML
    private void initialize() {
        fTipo.setItems(Vehiculo.TIPOS);

        // Diseño defensivo: componentes que restringen la entrada
        UnaryOperator<TextFormatter.Change> soloMatricula = c -> {
            c.setText(c.getText().toUpperCase().replace(" ", ""));
            return c.getControlNewText().length() <= 8 ? c : null;
        };
        fMatricula.setTextFormatter(new TextFormatter<>(soloMatricula));
        fTelefono.setTextFormatter(new TextFormatter<>(
                c -> c.getControlNewText().matches("\\d{0,15}") ? c : null));

        // Diseño defensivo: el botón se activa solo cuando el formulario es válido
        btnAlta.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !service.validarMatricula(fMatricula.getText()).isEmpty()
                        || fTipo.getValue() == null
                        || fPropietario.getText().isBlank(),
                fMatricula.textProperty(), fTipo.valueProperty(), fPropietario.textProperty()));

        // Mensajes para humanos: qué falta y por qué
        errMatricula.textProperty().bind(Bindings.createStringBinding(
                () -> fMatricula.getText().isEmpty() ? "" : service.validarMatricula(fMatricula.getText()),
                fMatricula.textProperty()));
        lblAyuda.textProperty().bind(Bindings.createStringBinding(() -> {
            List<String> faltan = new ArrayList<>();
            if (fMatricula.getText().isEmpty()) faltan.add("matrícula");
            if (fTipo.getValue() == null) faltan.add("tipo");
            if (fPropietario.getText().isBlank()) faltan.add("propietario");
            return faltan.isEmpty() ? "" : "Para dar de alta falta: " + String.join(", ", faltan) + ".";
        }, fMatricula.textProperty(), fTipo.valueProperty(), fPropietario.textProperty()));

        // Búsqueda de vehículos
        bMatricula.setCellValueFactory(c -> c.getValue().matriculaProperty());
        bTipo.setCellValueFactory(c -> c.getValue().tipoProperty());
        bPropietario.setCellValueFactory(c -> c.getValue().propietarioProperty());
        bAcciones.setCellFactory(col -> new TableCell<>() {
            private final Hyperlink ver = new Hyperlink("Ver ficha");
            {
                ver.setOnAction(e -> {
                    ctx.setSeleccionado(getTableView().getItems().get(getIndex()));
                    ctx.navegar("ficha");
                });
            }
            @Override
            protected void updateItem(Void item, boolean vacio) {
                super.updateItem(item, vacio);
                setGraphic(vacio ? null : ver);
            }
        });

        FilteredList<Vehiculo> resultados = new FilteredList<>(service.listar(), v -> false);
        buscarAlta.textProperty().addListener((o, antes, ahora) ->
                resultados.setPredicate(v -> !ahora.isBlank() && service.coincide(v, ahora)));
        tablaBusqueda.setItems(resultados);
        tablaBusqueda.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tablaBusqueda.setPlaceholder(new Label("Ningún vehículo coincide: puedes darlo de alta."));
        tablaBusqueda.visibleProperty().bind(buscarAlta.textProperty().isNotEmpty());
        tablaBusqueda.managedProperty().bind(tablaBusqueda.visibleProperty());
    }

    @FXML
    private void guardar() {
        try {
            Vehiculo nuevo = service.alta(fMatricula.getText(), fTipo.getValue(), fFecha.getValue(),
                    fPropietario.getText(), fTelefono.getText());
            ctx.setSeleccionado(nuevo);
            ctx.setMensaje("Vehículo " + nuevo.getMatricula() + " dado de alta.");
            ctx.navegar("listado");
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    private void cancelar() {
        ctx.navegar("listado");
    }
}
