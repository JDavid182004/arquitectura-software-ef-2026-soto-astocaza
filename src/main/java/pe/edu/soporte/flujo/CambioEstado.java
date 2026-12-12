package pe.edu.soporte.flujo;

public record CambioEstado(Estado destino, Long tecnicoId, String detalle) {
 public String detalleLimpio() { return detalle == null ? "" : detalle.strip(); }
}
