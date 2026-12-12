package pe.edu.soporte.notificacion;

import org.springframework.stereotype.Component;
@Component
public class NotificadorAdapter implements Notificador {
 private final NotificadorLegacy legacy;
 public NotificadorAdapter() { this(new NotificadorLegacy()); }
 public NotificadorAdapter(NotificadorLegacy legacy) { this.legacy=legacy; }
 public void notificar(String destino, String mensaje) { legacy.enviar(destino,mensaje); }
}
