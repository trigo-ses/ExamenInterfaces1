package org.example.exameninterfaces;

import org.example.exameninterfaces.dao.VehiculoDAOMemoria;
import org.example.exameninterfaces.service.VehiculoService;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.function.Consumer;

/** Singleton que da acceso a los servicios y comparte datos entre las vistas. */
public final class AppContext {
    private static final AppContext INSTANCIA = new AppContext();

    public static AppContext get() { return INSTANCIA; }

    private final VehiculoService vehiculos = new VehiculoService(new VehiculoDAOMemoria());
    private final ObjectProperty<Vehiculo> seleccionado = new SimpleObjectProperty<>();
    private Consumer<String> navegador = vista -> { };
    private String mensaje = "";

    private AppContext() { }

    public VehiculoService getVehiculos() { return vehiculos; }

    public Vehiculo getSeleccionado() { return seleccionado.get(); }
    public void setSeleccionado(Vehiculo v) { seleccionado.set(v); }

    public void setNavegador(Consumer<String> navegador) { this.navegador = navegador; }
    public void navegar(String vista) { navegador.accept(vista); }

    /** Mensaje de feedback para la siguiente pantalla (p. ej. «Vehículo dado de alta»). */
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }

    public String consumirMensaje() {
        String m = mensaje;
        mensaje = "";
        return m;
    }
}
