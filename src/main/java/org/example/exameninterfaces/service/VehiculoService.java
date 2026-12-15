package org.example.exameninterfaces.service;

import org.example.exameninterfaces.dao.VehiculoDAO;
import org.example.exameninterfaces.Reparacion;
import org.example.exameninterfaces.Vehiculo;
import javafx.collections.ObservableList;

import java.time.LocalDate;

/** Lógica de negocio y validación según el anexo de datos. */
public class VehiculoService {
    private final VehiculoDAO dao;
    private Vehiculo ultimoEliminado;

    public VehiculoService(VehiculoDAO dao) {
        this.dao = dao;
    }

    public ObservableList<Vehiculo> listar() { return dao.listar(); }

    public static String normalizar(String matricula) {
        return matricula == null ? "" : matricula.trim().toUpperCase().replaceAll("\\s", "");
    }

    /** Devuelve un mensaje para humanos, o cadena vacía si la matrícula es válida. */
    public String validarMatricula(String matricula) {
        String m = normalizar(matricula);
        if (m.isEmpty()) return "Escribe la matrícula.";
        if (dao.buscarPorMatricula(m).isPresent()) return "Esta matrícula ya está dada de alta.";
        return "";
    }

    public Vehiculo alta(String matricula, String tipo, LocalDate fecha, String propietario, String telefono) {
        String m = normalizar(matricula);
        String error = validarMatricula(m);
        if (!error.isEmpty()) throw new IllegalArgumentException(error);
        if (tipo == null || !Vehiculo.TIPOS.contains(tipo)) throw new IllegalArgumentException("Elige el tipo de vehículo.");
        if (propietario == null || propietario.isBlank()) throw new IllegalArgumentException("Escribe nombre y apellidos.");
        String tel = telefono == null ? "" : telefono.trim();
        if (!tel.matches("\\d*")) throw new IllegalArgumentException("El teléfono solo puede tener números.");

        Vehiculo v = new Vehiculo(m, tipo, fecha, propietario.trim(), tel);
        dao.insertar(v);
        return v;
    }

    public void eliminar(Vehiculo v) {
        dao.eliminar(v);
        ultimoEliminado = v;
    }

    public boolean puedeDeshacer() { return ultimoEliminado != null; }

    /** Recupera el último vehículo eliminado (con sus reparaciones). */
    public Vehiculo deshacerEliminar() {
        Vehiculo v = ultimoEliminado;
        if (v != null) {
            dao.insertar(v);
            ultimoEliminado = null;
        }
        return v;
    }

    public void registrarReparacion(Vehiculo v, LocalDate fecha, String motivo, double importe) {
        if (fecha == null) throw new IllegalArgumentException("Elige una fecha.");
        if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("Escribe el motivo.");
        if (importe <= 0) throw new IllegalArgumentException("El importe debe ser mayor que 0.");
        dao.insertarReparacion(v, new Reparacion(fecha, motivo.trim(), importe));
    }

    public boolean coincide(Vehiculo v, String texto) {
        String q = texto == null ? "" : texto.trim().toLowerCase();
        return q.isEmpty()
                || v.getMatricula().toLowerCase().contains(q)
                || v.getPropietario().toLowerCase().contains(q)
                || v.getTipo().toLowerCase().contains(q);
    }
}
