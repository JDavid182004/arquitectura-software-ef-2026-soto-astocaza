package pe.edu.soporte.service;

import java.time.*;
import java.util.*;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.JdbcTemplate;
import pe.edu.soporte.calculo.*;
import pe.edu.soporte.flujo.*;
import pe.edu.soporte.entity.*;
import pe.edu.soporte.repository.*;
import pe.edu.soporte.dto.Datos.*;
@Service @Transactional
public class SolicitudService {
 private final SolicitudRepository solicitudes; private final ClienteRepository clientes; private final TecnicoRepository tecnicos;
 private final HistorialRepository historiales; private final IdempotenciaRepository claves;
 private final CalculadoraCostos calculadora; private final JdbcTemplate jdbc; private final ApplicationEventPublisher eventos;
 private final Clock reloj=Clock.systemUTC();
 public SolicitudService(SolicitudRepository s,ClienteRepository c,TecnicoRepository t,HistorialRepository h,
  IdempotenciaRepository i,CalculadoraCostos calc,JdbcTemplate j,ApplicationEventPublisher e) {
  solicitudes=s;clientes=c;tecnicos=t;historiales=h;claves=i;calculadora=calc;jdbc=j;eventos=e;
 }
 private Solicitud entidad(Long id) { return solicitudes.findByIdAndEliminadaFalse(id).orElseThrow(()->NegocioException.noEncontrado("Solicitud inexistente")); }
 private Cliente cliente(Long id) { return clientes.findById(id).orElseThrow(()->NegocioException.noEncontrado("Cliente inexistente")); }
 private void calcular(Solicitud s) {
  var d=calculadora.calcular(s.getTipo(),s.getEquipos(),s.getPrioridad(),s.getCliente().getTipo()==TipoCliente.CORPORATIVO);
  s.tarifaEquipos=d.tarifaEquipos();s.descuentoVolumen=d.descuentoVolumen();s.descuentoCorporativo=d.descuentoCorporativo();
  s.recargoUrgencia=d.recargoUrgencia();s.costoTotal=d.total();
 }
 private String huella(SolicitudEntrada d) {
  try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(
   (d.clienteId()+":"+d.tipo()+":"+d.equipos()+":"+d.prioridad()).getBytes(StandardCharsets.UTF_8))); }
  catch(java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
 }
 public Creacion crear(SolicitudEntrada d,String clave) {
  if(clave==null || !clave.matches("[A-Za-z0-9._:-]{1,128}")) throw new IllegalArgumentException("Idempotency-Key obligatorio: 1 a 128 caracteres alfanuméricos, punto, guion, guion bajo o dos puntos");
  calculadora.calcular(d.tipo(),d.equipos(),d.prioridad(),false);
  // El bloqueo dura hasta COMMIT/ROLLBACK y se comparte entre todas las instancias de la aplicación.
  jdbc.query("select pg_advisory_xact_lock(hashtextextended(?,0))", rs->{},clave);
  String hash=huella(d);
  var anterior=claves.findById(clave);
  if(anterior.isPresent()) {
   if(!anterior.get().getHuella().equals(hash)) throw NegocioException.conflicto("Clave de idempotencia reutilizada con contenido diferente");
   return new Creacion(SolicitudSalida.de(anterior.get().getSolicitud()),false);
  }
  Solicitud s=new Solicitud();s.codigo="SOL-"+UUID.randomUUID();s.cliente=cliente(d.clienteId());
  s.tipo=d.tipo();s.equipos=d.equipos();s.prioridad=d.prioridad();s.estado=Estado.REGISTRADA;s.fechaRegistro=Instant.now(reloj);calcular(s);
  solicitudes.saveAndFlush(s);
  guardarHistoria(s,new EventoTransicion(UUID.randomUUID(),s.getId(),null,Estado.REGISTRADA,"Registro de solicitud",s.getFechaRegistro(),s.getCliente().getCorreo()));
  ClaveIdempotencia registro=new ClaveIdempotencia();registro.clave=clave;registro.huella=hash;registro.solicitud=s;claves.saveAndFlush(registro);
  return new Creacion(SolicitudSalida.de(s),true);
 }
 private void version(Solicitud s,Long version) {
  if(version==null || !Objects.equals(s.getVersion(),version)) throw new NegocioException("VERSION_OBSOLETA","La solicitud cambió. Recargue y vuelva a intentar",409);
 }
 public SolicitudSalida cambiarEstado(Long id,TransicionEntrada d) {
  Solicitud s=entidad(id);version(s,d.version());
  ContextoSolicitud contexto=new ContextoSolicitud(s.getEstado(),s.getTecnico()==null?null:s.getTecnico().getId());
  EventoTransicion evento=contexto.cambiar(s.getId(),new CambioEstado(d.destino(),d.tecnicoId(),d.detalle()),s.getCliente().getCorreo(),reloj);
  if(d.destino()==Estado.ASIGNADA) {
   Tecnico tecnico=tecnicos.findById(contexto.tecnicoId()).orElseThrow(()->NegocioException.noEncontrado("Técnico inexistente"));
   if(!tecnico.isActivo() || !tecnico.getEspecialidad().compatible(s.getTipo())) throw NegocioException.conflicto("El técnico debe estar activo y ser compatible con el servicio");
   s.tecnico=tecnico;
  }
  s.estado=contexto.estado();solicitudes.saveAndFlush(s);guardarHistoria(s,evento);eventos.publishEvent(evento);
  return SolicitudSalida.de(s);
 }
 private void guardarHistoria(Solicitud s,EventoTransicion e) {
  HistorialEstado h=new HistorialEstado();h.id=e.id();h.solicitud=s;h.estadoAnterior=e.anterior();h.estadoNuevo=e.nuevo();h.detalle=e.detalle();h.fechaCambio=e.fecha();
  historiales.saveAndFlush(h);
 }
 public SolicitudSalida editar(Long id,SolicitudEdicion d) {
  Solicitud s=entidad(id);version(s,d.version());
  if(s.getEstado().terminal()) throw NegocioException.conflicto("No se puede editar una solicitud terminal");
  if(s.getTecnico()!=null && !s.getTecnico().getEspecialidad().compatible(d.tipo())) throw NegocioException.conflicto("El tipo no es compatible con el técnico asignado");
  s.cliente=cliente(d.clienteId());s.tipo=d.tipo();s.equipos=d.equipos();s.prioridad=d.prioridad();calcular(s);solicitudes.saveAndFlush(s);return SolicitudSalida.de(s);
 }
 public void eliminar(Long id,Long version) {
  Solicitud s=entidad(id);version(s,version);if(s.getEstado().terminal()) throw NegocioException.conflicto("No se puede eliminar una solicitud terminal");
  s.eliminada=true;solicitudes.saveAndFlush(s);
 }
 @Transactional(readOnly=true) public SolicitudSalida detalle(Long id) { return SolicitudSalida.de(entidad(id)); }
 @Transactional(readOnly=true) public List<HistorialSalida> historial(Long id) {
  entidad(id);return historiales.findBySolicitudIdOrderByFechaCambioAscIdAsc(id).stream().map(HistorialSalida::de).toList();
 }
 private Specification<Solicitud> especificacion(Filtro f) {
  if(f.desde()!=null && f.hasta()!=null && f.desde().isAfter(f.hasta())) throw new IllegalArgumentException("Rango de fechas invertido");
  return (r,q,b)->{
   var p=new ArrayList<jakarta.persistence.criteria.Predicate>();p.add(b.isFalse(r.get("eliminada")));
   if(f.estado()!=null)p.add(b.equal(r.get("estado"),f.estado()));
   if(f.prioridad()!=null)p.add(b.equal(r.get("prioridad"),f.prioridad()));
   if(f.tecnicoId()!=null)p.add(b.equal(r.get("tecnico").get("id"),f.tecnicoId()));
   if(f.clienteId()!=null)p.add(b.equal(r.get("cliente").get("id"),f.clienteId()));
   ZoneId zona=ZoneId.of("America/Lima");
   if(f.desde()!=null)p.add(b.greaterThanOrEqualTo(r.get("fechaRegistro"),f.desde().atStartOfDay(zona).toInstant()));
   if(f.hasta()!=null)p.add(b.lessThan(r.get("fechaRegistro"),f.hasta().plusDays(1).atStartOfDay(zona).toInstant()));
   return b.and(p.toArray(jakarta.persistence.criteria.Predicate[]::new));
  };
 }
 @Transactional(readOnly=true) public Pagina<SolicitudSalida> listar(Filtro f,int page,int size) {
  if(page<0 || size<1 || size>100)throw new IllegalArgumentException("page >= 0 y size entre 1 y 100");
  var p=solicitudes.findAll(especificacion(f),PageRequest.of(page,size,Sort.by(Sort.Order.desc("fechaRegistro"),Sort.Order.desc("id"))));
  return new Pagina<>(p.stream().map(SolicitudSalida::de).toList(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages());
 }
 @Transactional(readOnly=true) public Dashboard dashboard() {
  Map<Estado,Long> estados=new LinkedHashMap<>();for(Estado e:Estado.values()) estados.put(e,solicitudes.countByEstadoAndEliminadaFalse(e));
  long urgentes=solicitudes.count((r,q,b)->b.and(b.isFalse(r.get("eliminada")),r.get("prioridad").in(Prioridad.URGENTE,Prioridad.CRITICA),b.not(r.get("estado").in(Estado.RESUELTA,Estado.CANCELADA))));
  Map<Long,Long> carga=new HashMap<>();for(Object[] row:solicitudes.carga(List.of(Estado.ASIGNADA,Estado.EN_ATENCION,Estado.EN_ESPERA))) carga.put((Long)row[0],(Long)row[1]);
  var cargas=tecnicos.findAllByOrderByNombreAsc().stream().map(t->new Carga(t.getId(),t.getNombre(),carga.getOrDefault(t.getId(),0L))).toList();
  return new Dashboard(solicitudes.countByEliminadaFalse(),estados,urgentes,solicitudes.ingresosResueltos(),cargas);
 }
}
