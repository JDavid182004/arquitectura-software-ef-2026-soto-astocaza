package pe.edu.soporte.flujo;

public interface EstadoSolicitud {
 Estado codigo();
 void transicionar(ContextoSolicitud contexto, CambioEstado cambio);
}
