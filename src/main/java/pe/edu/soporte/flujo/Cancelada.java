package pe.edu.soporte.flujo;
public final class Cancelada extends EstadoBase {
 public Estado codigo() { return Estado.CANCELADA; }
 public void transicionar(ContextoSolicitud ctx, CambioEstado cambio) { throw pe.edu.soporte.service.NegocioException.conflicto("Una solicitud cancelada es terminal"); }
 }
