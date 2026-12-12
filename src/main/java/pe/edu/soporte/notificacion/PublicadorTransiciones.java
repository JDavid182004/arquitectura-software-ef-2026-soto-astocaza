package pe.edu.soporte.notificacion;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import pe.edu.soporte.flujo.EventoTransicion;
@Component
public class PublicadorTransiciones {
 private final List<ObservadorTransicion> observadores;
 private static final org.slf4j.Logger LOG=org.slf4j.LoggerFactory.getLogger(PublicadorTransiciones.class);
 public PublicadorTransiciones(List<ObservadorTransicion> observadores) { this.observadores=List.copyOf(observadores); }
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
 public void publicar(EventoTransicion evento) {
  for (var observador : observadores) {
   try { observador.recibir(evento); } catch (RuntimeException ex) { LOG.error("Fallo observador evento={}",evento.id(),ex); }
  }
 }
}
