package pe.edu.soporte.flujo;
public final class EnEspera extends EstadoBase {
 public Estado codigo() { return Estado.EN_ESPERA; }
 public void transicionar(ContextoSolicitud ctx, CambioEstado cambio) { aceptar(ctx, cambio, Estado.EN_ATENCION); motivo(cambio); }
 }
