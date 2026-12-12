package pe.edu.soporte.config;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.soporte.repository.*;
import pe.edu.soporte.service.*;
import pe.edu.soporte.dto.Datos.*;
import pe.edu.soporte.entity.*;
import pe.edu.soporte.calculo.*;
import pe.edu.soporte.flujo.Estado;
@Component @ConditionalOnProperty(name="demo.enabled",havingValue="true")
public class DatosDemo implements CommandLineRunner {
 private final CatalogoService catalogo;private final SolicitudService solicitudes;private final ClienteRepository clientes;
 private final JdbcTemplate jdbc;private final TransactionTemplate tx;
 public DatosDemo(CatalogoService c,SolicitudService s,ClienteRepository cr,JdbcTemplate j,TransactionTemplate t){catalogo=c;solicitudes=s;clientes=cr;jdbc=j;tx=t;}
 public void run(String... args) {
  tx.executeWithoutResult(status->{
   jdbc.query("select pg_advisory_xact_lock(20261212)",rs->{});
   if(clientes.count()>0)return;
   List<ClienteSalida> cs=new ArrayList<>();
   String[] nombres={"Ana Torres","Bruno Rojas","Carla Mendoza","Diego Salas","Elena Ramos","Fabio Quispe","Gina Flores","Hugo Medina","Inés Vera","Jorge Castro","Karla León","Luis Paredes"};
   for(int i=0;i<12;i++)cs.add(catalogo.guardarCliente(null,new ClienteEntrada(nombres[i],"900000"+String.format("%02d",i+1),"cliente"+(i+1)+"@example.com",i<4?TipoCliente.CORPORATIVO:TipoCliente.REGULAR)));
   List<TecnicoSalida> ts=new ArrayList<>();
   String[] nt={"Andrea Vega","Carlos Díaz","María Ruiz","Pedro Luna","Rosa Solís","Víctor Paz"};
   Especialidad[] esp={Especialidad.SOFTWARE,Especialidad.HARDWARE,Especialidad.AMBAS,Especialidad.SOFTWARE,Especialidad.HARDWARE,Especialidad.AMBAS};
   for(int i=0;i<6;i++)ts.add(catalogo.guardarTecnico(null,new TecnicoEntrada(nt[i],esp[i],i!=5)));
   for(int i=0;i<60;i++) {
    TipoServicio tipo=i%2==0?TipoServicio.SOFTWARE:TipoServicio.HARDWARE;
    var s=solicitudes.crear(new SolicitudEntrada(cs.get(i%12).id(),tipo,i%10+1,Prioridad.values()[i%3]),"demo-"+i).solicitud();
    Instant fecha=LocalDate.of(2026,11,1).plusDays(i/2).atTime(9+i%8,0).atZone(ZoneId.of("America/Lima")).toInstant();
    jdbc.update("update solicitudes set fecha_registro=? where id=?",java.sql.Timestamp.from(fecha),s.id());
    jdbc.update("update historial_estado set fecha_cambio=? where solicitud_id=?",java.sql.Timestamp.from(fecha),s.id());
    int estado=i%6;List<Estado> pasos=new ArrayList<>();
    if(estado==5)pasos.add(Estado.CANCELADA);
    else if(estado>=1){pasos.add(Estado.ASIGNADA);if(estado>=2)pasos.add(Estado.EN_ATENCION);if(estado==3)pasos.add(Estado.EN_ESPERA);if(estado==4)pasos.add(Estado.RESUELTA);}
    int numero=1;
    for(Estado destino:pasos) {
     Long tecnico=destino==Estado.ASIGNADA?ts.get(tipo==TipoServicio.SOFTWARE?0:1).id():null;
     s=solicitudes.cambiarEstado(s.id(),new TransicionEntrada(destino,s.version(),tecnico,"Caso demostrativo: "+destino));
     jdbc.update("update historial_estado set fecha_cambio=? where solicitud_id=? and estado_nuevo=?",java.sql.Timestamp.from(fecha.plusSeconds(3600L*numero++)),s.id(),destino.name());
    }
    jdbc.update("update solicitudes set fecha_registro=? where id=?",java.sql.Timestamp.from(fecha),s.id());
   }
  });
 }
}
