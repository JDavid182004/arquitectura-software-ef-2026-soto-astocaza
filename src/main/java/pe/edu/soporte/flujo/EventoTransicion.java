package pe.edu.soporte.flujo;

import java.time.Instant;
import java.util.UUID;
public record EventoTransicion(UUID id, Long solicitudId, Estado anterior, Estado nuevo,
 String detalle, Instant fecha, String correo) {}
