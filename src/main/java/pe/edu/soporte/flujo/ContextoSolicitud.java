package pe.edu.soporte.flujo;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import pe.edu.soporte.service.NegocioException;
public class ContextoSolicitud {
 private static final Map<Estado, EstadoSolicitud> ESTADOS = Map.of(
  Estado.REGISTRADA,new Registrada(), Estado.ASIGNADA,new Asignada(),
  Estado.EN_ATENCION,new EnAtencion(), Estado.EN_ESPERA,new EnEspera(),
  Estado.RESUELTA,new Resuelta(), Estado.CANCELADA,new Cancelada());
 private EstadoSolicitud actual;
 private Long tecnicoId;
 public ContextoSolicitud(Estado estado, Long tecnicoId) { actual=ESTADOS.get(estado); this.tecnicoId=tecnicoId; }
 public Estado estado() { return actual.codigo(); }
 public Long tecnicoId() { return tecnicoId; }
 void asignar(Long id) { tecnicoId=id; }
 public EventoTransicion cambiar(Long id, CambioEstado cambio, String correo, Clock reloj) {
  if (cambio == null || cambio.destino() == null) throw new IllegalArgumentException("Destino obligatorio");
  if (cambio.destino() != Estado.ASIGNADA && cambio.tecnicoId()!=null)
   throw NegocioException.conflicto("Solo puede indicar técnico durante la asignación");
  Estado previo = estado();
  actual.transicionar(this,cambio);
  actual=ESTADOS.get(cambio.destino());
  return new EventoTransicion(UUID.randomUUID(),id,previo,estado(),cambio.detalleLimpio(),Instant.now(reloj),correo);
 }
}
