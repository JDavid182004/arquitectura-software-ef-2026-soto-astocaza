package pe.edu.soporte.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="clientes") @Getter @Setter
public class Cliente {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,length=120) public String nombre;
 @Column(nullable=false,unique=true,length=24) public String documento;
 @Column(nullable=false,length=160) public String correo;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) public TipoCliente tipo;
}
