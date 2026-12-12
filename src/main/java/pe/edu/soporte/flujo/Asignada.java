package pe.edu.soporte.flujo;
public final class Asignada extends EstadoBase {
 public Estado codigo() { return Estado.ASIGNADA; }
 public void transicionar(ContextoSolicitud ctx, CambioEstado cambio) { aceptar(ctx, cambio, Estado.EN_ATENCION, Estado.CANCELADA);
 if (cambio.destino() == Estado.EN_ATENCION) exigir(ctx.tecnicoId()!=null, "No hay técnico asignado");
 else motivo(cambio); }
 }
