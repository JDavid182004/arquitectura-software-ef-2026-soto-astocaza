package pe.edu.soporte.flujo;
public final class Registrada extends EstadoBase {
 public Estado codigo() { return Estado.REGISTRADA; }
 public void transicionar(ContextoSolicitud ctx, CambioEstado cambio) { aceptar(ctx, cambio, Estado.ASIGNADA, Estado.CANCELADA);
 if (cambio.destino() == Estado.ASIGNADA) { exigir(cambio.tecnicoId()!=null, "Técnico obligatorio"); ctx.asignar(cambio.tecnicoId()); }
 else motivo(cambio); }
 }
