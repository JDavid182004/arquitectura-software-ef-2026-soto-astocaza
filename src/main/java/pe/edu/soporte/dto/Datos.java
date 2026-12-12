package pe.edu.soporte.dto;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import jakarta.validation.constraints.*;
import pe.edu.soporte.calculo.*;
import pe.edu.soporte.entity.*;
import pe.edu.soporte.flujo.Estado;
public final class Datos {
 private Datos() {}
 public record ClienteEntrada(@NotBlank @Size(max=120) String nombre,
  @NotBlank @Pattern(regexp="[A-Za-z0-9-]{6,24}") String documento,
  @NotBlank @Email @Size(max=160) String correo, @NotNull TipoCliente tipo) {}
 public record ClienteSalida(Long id,String nombre,String documento,String correo,TipoCliente tipo) {
  public static ClienteSalida de(Cliente c) { return new ClienteSalida(c.getId(),c.getNombre(),c.getDocumento(),c.getCorreo(),c.getTipo()); }
 }
 public record TecnicoEntrada(@NotBlank @Size(max=120) String nombre,@NotNull Especialidad especialidad,boolean activo) {}
 public record TecnicoSalida(Long id,String nombre,Especialidad especialidad,boolean activo) {
  public static TecnicoSalida de(Tecnico t) { return new TecnicoSalida(t.getId(),t.getNombre(),t.getEspecialidad(),t.isActivo()); }
 }
 public record SolicitudEntrada(@NotNull @Positive Long clienteId,@NotNull TipoServicio tipo,
  @Min(1) @Max(10) int equipos,@NotNull Prioridad prioridad) {}
 public record SolicitudEdicion(@NotNull @Positive Long clienteId,@NotNull TipoServicio tipo,
  @Min(1) @Max(10) int equipos,@NotNull Prioridad prioridad,@NotNull @PositiveOrZero Long version) {}
 public record TransicionEntrada(@NotNull Estado destino,@NotNull @PositiveOrZero Long version,
  @Positive Long tecnicoId,@Size(max=500) String detalle) {}
 public record SolicitudSalida(Long id,String codigo,ClienteSalida cliente,TecnicoSalida tecnico,
  TipoServicio tipo,int equipos,Prioridad prioridad,BigDecimal costoTotal,
  CalculadoraCostos.Desglose desglose,Estado estado,Instant fechaRegistro,Long version) {
  public static SolicitudSalida de(Solicitud s) {
   return new SolicitudSalida(s.getId(),s.getCodigo(),ClienteSalida.de(s.getCliente()),s.getTecnico()==null?null:TecnicoSalida.de(s.getTecnico()),
    s.getTipo(),s.getEquipos(),s.getPrioridad(),s.getCostoTotal(),new CalculadoraCostos.Desglose(s.getTarifaEquipos(),s.getDescuentoVolumen(),
     s.getDescuentoCorporativo(),s.getRecargoUrgencia(),s.getCostoTotal()),s.getEstado(),s.getFechaRegistro(),s.getVersion());
  }
 }
 public record HistorialSalida(UUID id,Estado estadoAnterior,Estado estadoNuevo,String detalle,Instant fechaCambio) {
  public static HistorialSalida de(HistorialEstado h) { return new HistorialSalida(h.getId(),h.getEstadoAnterior(),h.getEstadoNuevo(),h.getDetalle(),h.getFechaCambio()); }
 }
 public record Filtro(Estado estado,Prioridad prioridad,Long tecnicoId,Long clienteId,LocalDate desde,LocalDate hasta) {}
 public record Pagina<T>(List<T> content,int number,int size,long totalElements,int totalPages) {}
 public record Creacion(SolicitudSalida solicitud,boolean nueva) {}
 public record Carga(Long tecnicoId,String nombre,long solicitudes) {}
 public record Dashboard(long totalSolicitudes,Map<Estado,Long> porEstado,long urgentesCriticasAbiertas,
  BigDecimal ingresosResueltos,List<Carga> cargaPorTecnico) {}
 public record ErrorApi(String codigo,String mensaje,Instant fecha) {}
}
