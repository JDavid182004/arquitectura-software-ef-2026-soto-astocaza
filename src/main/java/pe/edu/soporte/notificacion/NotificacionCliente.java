package pe.edu.soporte.notificacion;

import org.springframework.stereotype.Component;
import pe.edu.soporte.flujo.EventoTransicion;
@Component
public class NotificacionCliente implements ObservadorTransicion {
 private final Notificador notificador;
 public NotificacionCliente(Notificador notificador) { this.notificador=notificador; }
 public void recibir(EventoTransicion e) { notificador.notificar(e.correo(),"Solicitud " + e.solicitudId() + ": " + e.anterior() + " → " + e.nuevo() + " [" + e.id() + "]"); }
}
