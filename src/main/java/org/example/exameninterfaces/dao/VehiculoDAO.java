package org.example.exameninterfaces.dao;

import org.example.exameninterfaces.Reparacion;
import org.example.exameninterfaces.Vehiculo;
import javafx.collections.ObservableList;

import java.util.Optional;

/** Acceso a datos. Hoy en memoria; mañana podría ser JDBC o JPA sin tocar el resto. */
public interface VehiculoDAO {
    ObservableList<Vehiculo> listar();
    Optional<Vehiculo> buscarPorMatricula(String matricula);
    void insertar(Vehiculo vehiculo);
    void eliminar(Vehiculo vehiculo);
    void insertarReparacion(Vehiculo vehiculo, Reparacion reparacion);
}
