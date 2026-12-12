package pe.edu.soporte.flujo;
public final class Resuelta extends EstadoBase {
 public Estado codigo() { return Estado.RESUELTA; }
 public void transicionar(ContextoSolicitud ctx, CambioEstado cambio) { throw pe.edu.soporte.service.NegocioException.conflicto("Una solicitud resuelta es terminal"); }
 }
