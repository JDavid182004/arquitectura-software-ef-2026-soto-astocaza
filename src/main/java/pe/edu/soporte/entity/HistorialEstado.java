package pe.edu.soporte.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;
import pe.edu.soporte.flujo.Estado;
@Entity @Table(name="historial_estado") @Getter @Setter
public class HistorialEstado {
 @Id public UUID id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="solicitud_id",nullable=false) public Solicitud solicitud;
 @Enumerated(EnumType.STRING) @Column(name="estado_anterior",length=16) public Estado estadoAnterior;
 @Enumerated(EnumType.STRING) @Column(name="estado_nuevo",nullable=false,length=16) public Estado estadoNuevo;
 @Column(nullable=false,length=500) public String detalle;
 @Column(name="fecha_cambio",nullable=false) public Instant fechaCambio;
}
