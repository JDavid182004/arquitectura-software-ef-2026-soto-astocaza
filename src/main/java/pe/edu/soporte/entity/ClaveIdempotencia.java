package pe.edu.soporte.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="claves_idempotencia") @Getter @Setter
public class ClaveIdempotencia {
 @Id @Column(length=128) public String clave;
 @Column(nullable=false,length=64) public String huella;
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="solicitud_id",nullable=false,unique=true) public Solicitud solicitud;
}
