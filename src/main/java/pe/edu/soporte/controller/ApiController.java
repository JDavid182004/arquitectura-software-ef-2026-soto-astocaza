package pe.edu.soporte.controller;

import java.net.URI;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import pe.edu.soporte.service.*;
import pe.edu.soporte.dto.Datos.*;
@RestController @RequestMapping("/api")
public class ApiController {
 private final CatalogoService catalogo; private final SolicitudService servicio;
 public ApiController(CatalogoService c,SolicitudService s) {catalogo=c;servicio=s;}
 @GetMapping("/clientes") public List<ClienteSalida> clientes(){return catalogo.clientes();}
 @PostMapping("/clientes") public ResponseEntity<ClienteSalida> cliente(@Valid @RequestBody ClienteEntrada d){var c=catalogo.guardarCliente(null,d);return ResponseEntity.created(URI.create("/api/clientes/"+c.id())).body(c);}
 @GetMapping("/tecnicos") public List<TecnicoSalida> tecnicos(){return catalogo.tecnicos();}
 @PostMapping("/tecnicos") public ResponseEntity<TecnicoSalida> tecnico(@Valid @RequestBody TecnicoEntrada d){var t=catalogo.guardarTecnico(null,d);return ResponseEntity.status(201).body(t);}
 @GetMapping("/solicitudes") public Pagina<SolicitudSalida> solicitudes(@ModelAttribute Filtro filtro,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){return servicio.listar(filtro,page,size);}
 @GetMapping("/solicitudes/{id}") public SolicitudSalida detalle(@PathVariable Long id){return servicio.detalle(id);}
 @PostMapping("/solicitudes") public ResponseEntity<SolicitudSalida> crear(@Valid @RequestBody SolicitudEntrada d,@RequestHeader("Idempotency-Key") String clave){
  var resultado=servicio.crear(d,clave);return resultado.nueva()?ResponseEntity.created(URI.create("/api/solicitudes/"+resultado.solicitud().id())).body(resultado.solicitud()):ResponseEntity.ok(resultado.solicitud());
 }
 @PatchMapping("/solicitudes/{id}/estado") public SolicitudSalida estado(@PathVariable Long id,@Valid @RequestBody TransicionEntrada d){return servicio.cambiarEstado(id,d);}
 @GetMapping("/solicitudes/{id}/historial") public List<HistorialSalida> historial(@PathVariable Long id){return servicio.historial(id);}
 @GetMapping("/dashboard") public Dashboard dashboard(){return servicio.dashboard();}
}
