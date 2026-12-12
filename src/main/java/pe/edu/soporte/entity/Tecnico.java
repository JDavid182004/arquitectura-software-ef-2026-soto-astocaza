package pe.edu.soporte.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="tecnicos") @Getter @Setter
public class Tecnico {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=120) public String nombre;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) public Especialidad especialidad;
 @Column(nullable=false) public boolean activo;
}
