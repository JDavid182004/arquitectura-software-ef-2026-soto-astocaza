package pe.edu.soporte.flujo;
public final class EnAtencion extends EstadoBase {
 public Estado codigo() { return Estado.EN_ATENCION; }
 public void transicionar(ContextoSolicitud ctx, CambioEstado cambio) { aceptar(ctx, cambio, Estado.RESUELTA, Estado.EN_ESPERA); motivo(cambio); }
 }
