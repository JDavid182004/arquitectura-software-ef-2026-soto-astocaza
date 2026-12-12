package pe.edu.soporte.notificacion;

import org.springframework.stereotype.Component;
import pe.edu.soporte.flujo.EventoTransicion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Component
public class AuditoriaTransicion implements ObservadorTransicion {
 private static final Logger LOG=LoggerFactory.getLogger(AuditoriaTransicion.class);
 public void recibir(EventoTransicion e) { LOG.info("AUDITORIA evento={} solicitud={} anterior={} nuevo={} fecha={}",e.id(),e.solicitudId(),e.anterior(),e.nuevo(),e.fecha()); }
}
