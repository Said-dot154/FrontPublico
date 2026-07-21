package ec.edu.utn.golmundial.publico.service;

/**
 * Excepcion lanzada cuando un servicio backend (API REST .NET) no esta
 * disponible o responde con error. Los Managed Beans la capturan para
 * mostrar un {@code FacesMessage} de advertencia al usuario sin romper
 * la pagina.
 *
 * <p>Forma parte del patron de <strong>Degradacion Controlada</strong>:
 * el frontend sigue funcionando (con tablas vacias) aunque el backend
 * este apagado o inaccesible.</p>
 */
public class ApiNoDisponibleException extends RuntimeException {

    private final String servicio;

    public ApiNoDisponibleException(String servicio, Throwable causa) {
        super("El servicio de " + servicio + " no esta disponible temporalmente.", causa);
        this.servicio = servicio;
    }

    public ApiNoDisponibleException(String servicio, String detalle) {
        super("El servicio de " + servicio + " no esta disponible temporalmente. " + detalle);
        this.servicio = servicio;
    }

    public String getServicio() {
        return servicio;
    }
}
