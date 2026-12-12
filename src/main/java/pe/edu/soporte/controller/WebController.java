package pe.edu.soporte.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.soporte.service.*;
import pe.edu.soporte.dto.Datos.*;
import pe.edu.soporte.calculo.*;
import pe.edu.soporte.entity.*;
import pe.edu.soporte.flujo.Estado;
@Controller
public class WebController {
 private final CatalogoService catalogo; private final SolicitudService servicio;
 public WebController(CatalogoService c,SolicitudService s){catalogo=c;servicio=s;}
 @ModelAttribute public void opciones(Model m){m.addAttribute("tipos",TipoServicio.values());m.addAttribute("prioridades",Prioridad.values());m.addAttribute("estados",Estado.values());m.addAttribute("tiposCliente",TipoCliente.values());m.addAttribute("especialidades",Especialidad.values());}
 @GetMapping("/") public String inicio(Model m){m.addAttribute("d",servicio.dashboard());return "dashboard";}
 @GetMapping("/clientes") public String clientes(@RequestParam(required=false) Long editar,Model m){m.addAttribute("clientes",catalogo.clientes());m.addAttribute("editar",editar==null?null:catalogo.clientes().stream().filter(c->c.id().equals(editar)).findFirst().orElseThrow(()->NegocioException.noEncontrado("Cliente inexistente")));return "clientes";}
 @PostMapping("/clientes") public String guardarCliente(@RequestParam(required=false) Long id,@Valid @ModelAttribute ClienteEntrada d,RedirectAttributes r){catalogo.guardarCliente(id,d);r.addFlashAttribute("mensaje","Cliente guardado");return "redirect:/clientes";}
 @PostMapping("/clientes/{id}/eliminar") public String eliminarCliente(@PathVariable Long id){catalogo.eliminarCliente(id);return "redirect:/clientes";}
 @GetMapping("/tecnicos") public String tecnicos(@RequestParam(required=false) Long editar,Model m){m.addAttribute("tecnicos",catalogo.tecnicos());m.addAttribute("editar",editar==null?null:catalogo.tecnicos().stream().filter(t->t.id().equals(editar)).findFirst().orElseThrow(()->NegocioException.noEncontrado("Técnico inexistente")));return "tecnicos";}
 @PostMapping("/tecnicos") public String guardarTecnico(@RequestParam(required=false) Long id,@Valid @ModelAttribute TecnicoEntrada d){catalogo.guardarTecnico(id,d);return "redirect:/tecnicos";}
 @PostMapping("/tecnicos/{id}/eliminar") public String eliminarTecnico(@PathVariable Long id){catalogo.eliminarTecnico(id);return "redirect:/tecnicos";}
 @GetMapping("/solicitudes") public String solicitudes(@ModelAttribute("filtro") Filtro f,@RequestParam(defaultValue="0") int page,Model m){m.addAttribute("pagina",servicio.listar(f,page,10));m.addAttribute("clientes",catalogo.clientes());m.addAttribute("tecnicos",catalogo.tecnicos());return "solicitudes";}
 @GetMapping("/solicitudes/nueva") public String nueva(Model m){m.addAttribute("clientes",catalogo.clientes());m.addAttribute("clave",UUID.randomUUID().toString());return "nueva";}
 @PostMapping("/solicitudes") public String crear(@Valid @ModelAttribute SolicitudEntrada d,@RequestParam String clave){return "redirect:/solicitudes/"+servicio.crear(d,clave).solicitud().id();}
 @GetMapping("/solicitudes/{id}") public String detalle(@PathVariable Long id,Model m){m.addAttribute("s",servicio.detalle(id));m.addAttribute("historial",servicio.historial(id));m.addAttribute("tecnicos",catalogo.activos());m.addAttribute("clientes",catalogo.clientes());return "detalle";}
 @PostMapping("/solicitudes/{id}/estado") public String estado(@PathVariable Long id,@Valid @ModelAttribute TransicionEntrada d){servicio.cambiarEstado(id,d);return "redirect:/solicitudes/"+id;}
 @PostMapping("/solicitudes/{id}/editar") public String editar(@PathVariable Long id,@Valid @ModelAttribute SolicitudEdicion d){servicio.editar(id,d);return "redirect:/solicitudes/"+id;}
 @PostMapping("/solicitudes/{id}/eliminar") public String eliminar(@PathVariable Long id,@RequestParam Long version){servicio.eliminar(id,version);return "redirect:/solicitudes";}
}
