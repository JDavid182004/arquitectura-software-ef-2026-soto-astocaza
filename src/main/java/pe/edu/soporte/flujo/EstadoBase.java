package pe.edu.soporte.flujo;

import pe.edu.soporte.service.NegocioException;
abstract class EstadoBase implements EstadoSolicitud {
 protected void exigir(boolean valido, String mensaje) { if (!valido) throw NegocioException.conflicto(mensaje); }
 protected void motivo(CambioEstado cambio) { exigir(!cambio.detalleLimpio().isBlank(), "Debe registrar motivo, diagnóstico u observación"); }
 protected void aceptar(ContextoSolicitud ctx, CambioEstado cambio, Estado... permitidos) {
  exigir(java.util.Arrays.asList(permitidos).contains(cambio.destino()), "Transición no permitida desde " + codigo());
 }
}
