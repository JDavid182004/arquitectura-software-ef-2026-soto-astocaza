package pe.edu.soporte.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.soporte.repository.*;
import pe.edu.soporte.dto.Datos.*;
import pe.edu.soporte.entity.*;
@Service @Transactional
public class CatalogoService {
 private final ClienteRepository clientes; private final TecnicoRepository tecnicos; private final SolicitudRepository solicitudes;
 public CatalogoService(ClienteRepository c,TecnicoRepository t,SolicitudRepository s) { clientes=c;tecnicos=t;solicitudes=s; }
 @Transactional(readOnly=true) public List<ClienteSalida> clientes() { return clientes.findAllByOrderByNombreAsc().stream().map(ClienteSalida::de).toList(); }
 @Transactional(readOnly=true) public List<TecnicoSalida> tecnicos() { return tecnicos.findAllByOrderByNombreAsc().stream().map(TecnicoSalida::de).toList(); }
 @Transactional(readOnly=true) public List<TecnicoSalida> activos() { return tecnicos.findByActivoTrueOrderByNombreAsc().stream().map(TecnicoSalida::de).toList(); }
 public ClienteSalida guardarCliente(Long id,ClienteEntrada d) {
  String documento=d.documento().strip().toUpperCase(java.util.Locale.ROOT);
  if (id==null?clientes.existsByDocumento(documento):clientes.existsByDocumentoAndIdNot(documento,id)) throw NegocioException.conflicto("El documento ya está registrado");
  Cliente c=id==null?new Cliente():clientes.findById(id).orElseThrow(()->NegocioException.noEncontrado("Cliente inexistente"));
  c.nombre=d.nombre().strip(); c.documento=documento;c.correo=d.correo().strip();c.tipo=d.tipo();
  return ClienteSalida.de(clientes.saveAndFlush(c));
 }
 public TecnicoSalida guardarTecnico(Long id,TecnicoEntrada d) {
  Tecnico t=id==null?new Tecnico():tecnicos.findById(id).orElseThrow(()->NegocioException.noEncontrado("Técnico inexistente"));
  t.nombre=d.nombre().strip();t.especialidad=d.especialidad();t.activo=d.activo();return TecnicoSalida.de(tecnicos.saveAndFlush(t));
 }
 public void eliminarCliente(Long id) {
  Cliente c=clientes.findById(id).orElseThrow(()->NegocioException.noEncontrado("Cliente inexistente"));
  if(solicitudes.existsByClienteId(id)) throw NegocioException.conflicto("Cliente con solicitudes vinculadas"); clientes.delete(c);clientes.flush();
 }
 public void eliminarTecnico(Long id) {
  Tecnico t=tecnicos.findById(id).orElseThrow(()->NegocioException.noEncontrado("Técnico inexistente"));
  if(solicitudes.existsByTecnicoId(id)) throw NegocioException.conflicto("Técnico con solicitudes vinculadas");tecnicos.delete(t);tecnicos.flush();
 }
}
