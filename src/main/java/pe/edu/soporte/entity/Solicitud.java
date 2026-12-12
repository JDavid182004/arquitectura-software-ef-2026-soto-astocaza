package pe.edu.soporte.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import pe.edu.soporte.calculo.*;
import pe.edu.soporte.flujo.Estado;
@Entity @Table(name="solicitudes") @Getter @Setter
public class Solicitud {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=50) public String codigo;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="cliente_id",nullable=false) public Cliente cliente;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="tecnico_id") public Tecnico tecnico;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) public TipoServicio tipo;
 @Column(nullable=false) public int equipos;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) public Prioridad prioridad;
 @Column(name="costo_total",nullable=false,precision=12,scale=2) public BigDecimal costoTotal;
 @Column(name="tarifa_equipos",nullable=false,precision=14,scale=6) public BigDecimal tarifaEquipos;
 @Column(name="descuento_volumen",nullable=false,precision=14,scale=6) public BigDecimal descuentoVolumen;
 @Column(name="descuento_corporativo",nullable=false,precision=14,scale=6) public BigDecimal descuentoCorporativo;
 @Column(name="recargo_urgencia",nullable=false,precision=14,scale=6) public BigDecimal recargoUrgencia;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) public Estado estado;
 @Column(name="fecha_registro",nullable=false) public Instant fechaRegistro;
 @Version @Column(nullable=false) public Long version;
 @Column(nullable=false) public boolean eliminada=false;
}
