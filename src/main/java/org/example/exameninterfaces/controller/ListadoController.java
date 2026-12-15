package org.example.exameninterfaces.controller;

import org.example.exameninterfaces.AppContext;
import org.example.exameninterfaces.Vehiculo;
import org.example.exameninterfaces.service.VehiculoService;
import javafx.animation.PauseTransition;
import javafx.beans.binding.Bindings;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ListadoController {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private Label subtitulo;
    @FXML private TextField buscar;
    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colMatricula;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colFecha;
    @FXML private TableColumn<Vehiculo, String> colPropietario;
    @FXML private TableColumn<Vehiculo, String> colTelefono;
    @FXML private TableColumn<Vehiculo, Number> colReparaciones;
    @FXML private TableColumn<Vehiculo, Void> colAcciones;
    @FXML private HBox barraEstado;
    @FXML private Label lblEstado;
    @FXML private Hyperlink lnkDeshacer;

    private final AppContext ctx = AppContext.get();
    private final VehiculoService service = ctx.getVehiculos();
    private final PauseTransition pausa = new PauseTransition(Duration.seconds(6));

    @FXML
    private void initialize() {
        subtitulo.textProperty().bind(Bindings.size(service.listar()).asString("%d vehículos en el taller."));

        // Columnas enlazadas a las propiedades del modelo
        colMatricula.setCellValueFactory(c -> c.getValue().matriculaProperty());
        colTipo.setCellValueFactory(c -> c.getValue().tipoProperty());
        colFecha.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> formatear(c.getValue().getFechaMatriculacion()), c.getValue().fechaMatriculacionProperty()));
        colPropietario.setCellValueFactory(c -> c.getValue().propietarioProperty());
        colTelefono.setCellValueFactory(c -> Bindings.createStringBinding(
                () -> c.getValue().getTelefono().isEmpty() ? "—" : c.getValue().getTelefono(),
                c.getValue().telefonoProperty()));
        colReparaciones.setCellValueFactory(c -> c.getValue().numReparacionesProperty());

        colAcciones.setCellFactory(col -> new TableCell<>() {
            private final Hyperlink ver = new Hyperlink("Ver ficha");
            private final Hyperlink eliminar = new Hyperlink("Eliminar");
            private final HBox caja = new HBox(8, ver, eliminar);

            {
                eliminar.getStyleClass().add("peligro");
                caja.setAlignment(Pos.CENTER_RIGHT);
                ver.setOnAction(e -> {
                    ctx.setSeleccionado(getTableView().getItems().get(getIndex()));
                    ctx.navegar("ficha");
                });
                eliminar.setOnAction(e -> confirmarEliminar(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean vacio) {
                super.updateItem(item, vacio);
                setGraphic(vacio ? null : caja);
            }
        });

        FilteredList<Vehiculo> filtrados = new FilteredList<>(service.listar(), v -> true);
        buscar.textProperty().addListener((o, antes, ahora) -> filtrados.setPredicate(v -> service.coincide(v, ahora)));
        tabla.setItems(filtrados);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tabla.setPlaceholder(new Label("No hay vehículos que coincidan. Prueba con otra matrícula o da de alta uno nuevo."));

        barraEstado.managedProperty().bind(barraEstado.visibleProperty());
        lnkDeshacer.managedProperty().bind(lnkDeshacer.visibleProperty());
        pausa.setOnFinished(e -> barraEstado.setVisible(false));

        String mensaje = ctx.consumirMensaje();
        if (!mensaje.isEmpty()) avisar(mensaje, false);
    }

    private String formatear(LocalDate fecha) {
        return fecha == null ? "—" : FECHA.format(fecha);
    }

    private void confirmarEliminar(Vehiculo v) {
        ButtonType si = new ButtonType("Sí, eliminar", ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION,
                "Se eliminará el vehículo " + v.getMatricula() + " con todas sus reparaciones.", si, no);
        alerta.setTitle("Eliminar vehículo");
        alerta.setHeaderText("¿Eliminar " + v.getMatricula() + "?");
        alerta.showAndWait().filter(b -> b == si).ifPresent(b -> {
            service.eliminar(v);
            if (ctx.getSeleccionado() == v) ctx.setSeleccionado(null);
            avisar("Vehículo " + v.getMatricula() + " eliminado.", true);
        });
    }

    @FXML
    private void deshacer() {
        Vehiculo recuperado = service.deshacerEliminar();
        if (recuperado != null) avisar("Eliminación deshecha: " + recuperado.getMatricula() + ".", false);
    }

    /** Feedback visible durante unos segundos, con opción de deshacer. */
    private void avisar(String texto, boolean conDeshacer) {
        lblEstado.setText(texto);
        lnkDeshacer.setVisible(conDeshacer && service.puedeDeshacer());
        barraEstado.setVisible(true);
        pausa.playFromStart();
    }

    @FXML
    private void crear() {
        ctx.navegar("alta");
    }
}
