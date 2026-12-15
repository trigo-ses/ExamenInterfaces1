package org.example.exameninterfaces.dao;

import org.example.exameninterfaces.Reparacion;
import org.example.exameninterfaces.Vehiculo;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.util.Optional;

/** Implementación en memoria con datos de ejemplo que respetan el anexo. */
public class VehiculoDAOMemoria implements VehiculoDAO {
    private final ObservableList<Vehiculo> datos = FXCollections.observableArrayList();

    public VehiculoDAOMemoria() {
        Vehiculo a = new Vehiculo("1234ABC", "Turismo", LocalDate.of(2018, 6, 20), "Javier Ortega", "600555666");
        a.getReparaciones().add(new Reparacion(LocalDate.of(2025, 2, 14), "Cambio de frenos", 180.50));
        a.getReparaciones().add(new Reparacion(LocalDate.of(2025, 3, 2), "Revisión pre-ITV", 65.00));
        Vehiculo b = new Vehiculo("5821KLM", "Furgoneta", LocalDate.of(2020, 11, 3), "Lucía Fernández Roca", "611222333");
        b.getReparaciones().add(new Reparacion(LocalDate.of(2025, 5, 9), "Cambio de aceite", 79.90));
        Vehiculo c = new Vehiculo("9047HTR", "Moto", null, "Marcos Vidal Serra", "");
        datos.addAll(a, b, c);
    }

    @Override public ObservableList<Vehiculo> listar() { return datos; }

    @Override
    public Optional<Vehiculo> buscarPorMatricula(String matricula) {
        return datos.stream().filter(v -> v.getMatricula().equals(matricula)).findFirst();
    }

    @Override public void insertar(Vehiculo vehiculo) { datos.add(vehiculo); }
    @Override public void eliminar(Vehiculo vehiculo) { datos.remove(vehiculo); }

    @Override
    public void insertarReparacion(Vehiculo vehiculo, Reparacion reparacion) {
        vehiculo.getReparaciones().add(reparacion);
    }
}
