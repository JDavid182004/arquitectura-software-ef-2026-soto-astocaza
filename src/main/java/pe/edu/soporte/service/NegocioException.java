package pe.edu.soporte.service;

public class NegocioException extends RuntimeException {
 public final String codigo; public final int status;
 public NegocioException(String codigo, String mensaje, int status) { super(mensaje); this.codigo=codigo; this.status=status; }
 public static NegocioException conflicto(String mensaje) { return new NegocioException("CONFLICTO", mensaje, 409); }
 public static NegocioException noEncontrado(String mensaje) { return new NegocioException("NO_ENCONTRADO", mensaje, 404); }
}
