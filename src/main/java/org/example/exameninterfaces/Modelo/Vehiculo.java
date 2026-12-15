package org.example.exameninterfaces.Modelo;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.binding.IntegerBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

public class Vehiculo {
    public static final ObservableList<String> TIPOS =
            FXCollections.observableArrayList("Turismo", "Furgoneta", "Moto");

    private final StringProperty matricula = new SimpleStringProperty();
    private final StringProperty tipo = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> fechaMatriculacion = new SimpleObjectProperty<>(); // opcional
    private final StringProperty propietario = new SimpleStringProperty();
    private final StringProperty telefono = new SimpleStringProperty("");                       // opcional
    private final ObservableList<Reparacion> reparaciones = FXCollections.observableArrayList();

    // Se recalculan solos cuando cambia la lista de reparaciones
    private final IntegerBinding numReparaciones = Bindings.size(reparaciones);
    private final DoubleBinding importeTotal = Bindings.createDoubleBinding(
            () -> reparaciones.stream().mapToDouble(Reparacion::getImporte).sum(), reparaciones);

    public Vehiculo(String matricula, String tipo, LocalDate fechaMatriculacion, String propietario, String telefono) {
        this.matricula.set(matricula);
        this.tipo.set(tipo);
        this.fechaMatriculacion.set(fechaMatriculacion);
        this.propietario.set(propietario);
        this.telefono.set(telefono == null ? "" : telefono);
    }

    public String getMatricula() { return matricula.get(); }
    public StringProperty matriculaProperty() { return matricula; }

    public String getTipo() { return tipo.get(); }
    public StringProperty tipoProperty() { return tipo; }

    public LocalDate getFechaMatriculacion() { return fechaMatriculacion.get(); }
    public ObjectProperty<LocalDate> fechaMatriculacionProperty() { return fechaMatriculacion; }

    public String getPropietario() { return propietario.get(); }
    public StringProperty propietarioProperty() { return propietario; }

    public String getTelefono() { return telefono.get(); }
    public StringProperty telefonoProperty() { return telefono; }

    public ObservableList<Reparacion> getReparaciones() { return reparaciones; }
    public IntegerBinding numReparacionesProperty() { return numReparaciones; }
    public DoubleBinding importeTotalProperty() { return importeTotal; }
}
