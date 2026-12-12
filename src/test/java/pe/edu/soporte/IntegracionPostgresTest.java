package pe.edu.soporte;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import org.springframework.dao.DataIntegrityViolationException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import pe.edu.soporte.service.*;
import pe.edu.soporte.repository.*;
import pe.edu.soporte.entity.*;
import pe.edu.soporte.calculo.*;
import pe.edu.soporte.flujo.*;
import pe.edu.soporte.notificacion.*;
import pe.edu.soporte.dto.Datos.*;
@SpringBootTest(properties={"spring.datasource.url=${TEST_DB_URL:jdbc:postgresql://127.0.0.1:55432/soporte_test}","spring.datasource.username=${TEST_DB_USER:soporte}","spring.datasource.password=${TEST_DB_PASSWORD:}","demo.enabled=false"})
@AutoConfigureMockMvc
class IntegracionPostgresTest {
 @Autowired MockMvc mvc;@Autowired ObjectMapper json;@Autowired CatalogoService catalogo;@Autowired SolicitudService servicio;@Autowired JdbcTemplate jdbc;
 @MockitoSpyBean HistorialRepository historiales;@MockitoSpyBean NotificacionCliente notificacion;@MockitoSpyBean AuditoriaTransicion auditoria;
 Long cliente;Long software;Long hardware;Long inactivo;
 @BeforeEach void limpiar(){
  reset(historiales,notificacion,auditoria);jdbc.execute("TRUNCATE claves_idempotencia,historial_estado,solicitudes,clientes,tecnicos RESTART IDENTITY CASCADE");
  cliente=catalogo.guardarCliente(null,new ClienteEntrada("Cliente prueba","12345678","prueba@example.com",TipoCliente.CORPORATIVO)).id();
  software=catalogo.guardarTecnico(null,new TecnicoEntrada("Software",Especialidad.SOFTWARE,true)).id();
  hardware=catalogo.guardarTecnico(null,new TecnicoEntrada("Hardware",Especialidad.HARDWARE,true)).id();
  inactivo=catalogo.guardarTecnico(null,new TecnicoEntrada("Inactivo",Especialidad.AMBAS,false)).id();
 }
 SolicitudEntrada entrada(){return new SolicitudEntrada(cliente,TipoServicio.SOFTWARE,3,Prioridad.CRITICA);}
 SolicitudSalida crear(){return servicio.crear(entrada(),UUID.randomUUID().toString()).solicitud();}
 @Test void apiCreaYRepiteMismoId()throws Exception{
  String body=json.writeValueAsString(entrada());var r=mvc.perform(post("/api/solicitudes").header("Idempotency-Key","clave-1").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.costoTotal").value(223.90)).andReturn();
  long id=json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
  mvc.perform(post("/api/solicitudes").header("Idempotency-Key","clave-1").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
  assertThat(jdbc.queryForObject("select count(*) from solicitudes",Long.class)).isEqualTo(1);assertThat(servicio.historial(id)).hasSize(1);
 }
 @Test void claveOtroContenido409()throws Exception{servicio.crear(entrada(),"clave");var otra=new SolicitudEntrada(cliente,TipoServicio.SOFTWARE,4,Prioridad.NORMAL);mvc.perform(post("/api/solicitudes").header("Idempotency-Key","clave").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(otra))).andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").exists()).andExpect(jsonPath("$.fecha").exists());}
 @Test void faltaClave400()throws Exception{mvc.perform(post("/api/solicitudes").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(entrada()))).andExpect(status().isBadRequest());}
 @Test void cantidadesInvalidasYTipo400()throws Exception{
  for(String body:List.of("{\"clienteId\":1,\"tipo\":\"SOFTWARE\",\"equipos\":0,\"prioridad\":\"NORMAL\"}","{\"clienteId\":1,\"tipo\":\"SOFTWARE\",\"equipos\":11,\"prioridad\":\"NORMAL\"}","{\"clienteId\":1,\"tipo\":\"OTRO\",\"equipos\":1,\"prioridad\":\"NORMAL\"}","{\"clienteId\":1,\"tipo\":\"SOFTWARE\",\"equipos\":1,\"prioridad\":null}"))
   mvc.perform(post("/api/solicitudes").header("Idempotency-Key","invalida").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
  assertThat(jdbc.queryForObject("select count(*) from solicitudes",Long.class)).isZero();
 }
 @Test void rechazaAlterarCostoEstadoYVersion()throws Exception{String body=json.writeValueAsString(entrada());for(String extra:List.of("\"costoTotal\":1","\"estado\":\"RESUELTA\"","\"version\":99"))mvc.perform(post("/api/solicitudes").header("Idempotency-Key","protegida").contentType(MediaType.APPLICATION_JSON).content(body.substring(0,body.length()-1)+","+extra+"}")).andExpect(status().isBadRequest());}
 @Test void idInexistente404()throws Exception{mvc.perform(get("/api/solicitudes/99999")).andExpect(status().isNotFound());mvc.perform(get("/api/solicitudes/99999/historial")).andExpect(status().isNotFound());}
 @Test void duplicidadDocumentoYEliminacionRestringida()throws Exception{
  var d=new ClienteEntrada("Otro","12345678","otro@example.com",TipoCliente.REGULAR);
  mvc.perform(post("/api/clientes").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(d))).andExpect(status().isConflict());
  var s=crear();assertThatThrownBy(()->catalogo.eliminarCliente(cliente)).isInstanceOf(NegocioException.class);
  s=servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.ASIGNADA,s.version(),software,"Asignado"));
  assertThatThrownBy(()->catalogo.eliminarTecnico(software)).isInstanceOf(NegocioException.class);
 }
 @Test void asignacionIncompatibleEInactivaSinEventos(){
  var s=crear();for(Long id:List.of(hardware,inactivo))assertThatThrownBy(()->servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.ASIGNADA,s.version(),id,"Asignar"))).isInstanceOf(NegocioException.class);
  assertThat(servicio.detalle(s.id()).estado()).isEqualTo(Estado.REGISTRADA);assertThat(servicio.historial(s.id())).hasSize(1);verifyNoInteractions(notificacion,auditoria);
 }
 @Test void transicionValidaUnEventoYVersionObsoleta409()throws Exception{
  var s=crear();var entrada=new TransicionEntrada(Estado.ASIGNADA,s.version(),software,"Asignación");
  mvc.perform(patch("/api/solicitudes/"+s.id()+"/estado").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(entrada))).andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("ASIGNADA")).andExpect(jsonPath("$.version").value(1));
  verify(notificacion,times(1)).recibir(any());verify(auditoria,times(1)).recibir(any());
  mvc.perform(patch("/api/solicitudes/"+s.id()+"/estado").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(new TransicionEntrada(Estado.EN_ATENCION,s.version(),null,"")))).andExpect(status().isConflict());
  assertThat(servicio.historial(s.id())).hasSize(2);verifyNoMoreInteractions(notificacion,auditoria);
 }
 @Test void saltoInvalido409NoNotifica()throws Exception{var s=crear();mvc.perform(patch("/api/solicitudes/"+s.id()+"/estado").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(new TransicionEntrada(Estado.RESUELTA,s.version(),null,"Diagnóstico")))).andExpect(status().isConflict());assertThat(servicio.historial(s.id())).hasSize(1);verifyNoInteractions(notificacion,auditoria);}
 @Test void rollbackSiFallaHistorial(){
  var s=crear();doThrow(new DataIntegrityViolationException("Fallo simulado al persistir historial")).when(historiales).saveAndFlush(any(HistorialEstado.class));
  assertThatThrownBy(()->servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.ASIGNADA,s.version(),software,""))).isInstanceOf(DataIntegrityViolationException.class);
  var despues=servicio.detalle(s.id());assertThat(despues.estado()).isEqualTo(Estado.REGISTRADA);assertThat(despues.tecnico()).isNull();assertThat(despues.version()).isEqualTo(s.version());assertThat(servicio.historial(s.id())).hasSize(1);verifyNoInteractions(notificacion,auditoria);
 }
 @Test void filtrosCombinadosPaginacionYDiasInclusivos()throws Exception{
  for(int i=0;i<12;i++)crear();
  jdbc.update("update solicitudes set fecha_registro='2026-12-12 23:59:59-05'");
  mvc.perform(get("/api/solicitudes").param("estado","REGISTRADA").param("prioridad","CRITICA").param("clienteId",cliente.toString()).param("desde","2026-12-12").param("hasta","2026-12-12")).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(12)).andExpect(jsonPath("$.content.length()").value(10)).andExpect(jsonPath("$.totalPages").value(2));
  mvc.perform(get("/api/solicitudes").param("page","1").param("size","10")).andExpect(jsonPath("$.content.length()").value(2));
  mvc.perform(get("/api/solicitudes").param("desde","2026-12-13")).andExpect(jsonPath("$.totalElements").value(0));
  var s=servicio.listar(new Filtro(null,null,null,null,null,null),0,10).content().getFirst();servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.ASIGNADA,s.version(),software,""));
  mvc.perform(get("/api/solicitudes").param("estado","ASIGNADA").param("prioridad","CRITICA").param("tecnicoId",software.toString()).param("clienteId",cliente.toString()).param("desde","2026-12-12").param("hasta","2026-12-12")).andExpect(jsonPath("$.totalElements").value(1));
 }
 @Test void dashboardDinamicoYTerminalProtegida(){
  var s=crear();assertThat(servicio.dashboard().totalSolicitudes()).isEqualTo(1);assertThat(servicio.dashboard().urgentesCriticasAbiertas()).isEqualTo(1);
  s=servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.ASIGNADA,s.version(),software,""));
  assertThat(servicio.dashboard().cargaPorTecnico().stream().filter(c->c.tecnicoId().equals(software)).findFirst().orElseThrow().solicitudes()).isEqualTo(1);
  s=servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.EN_ATENCION,s.version(),null,""));
  s=servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.EN_ESPERA,s.version(),null,"Repuesto"));assertThat(s.tecnico().id()).isEqualTo(software);
  s=servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.EN_ATENCION,s.version(),null,"Repuesto recibido"));
  s=servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.RESUELTA,s.version(),null,"Reparado"));
  assertThat(servicio.dashboard().ingresosResueltos()).isEqualByComparingTo("223.90");assertThat(servicio.dashboard().urgentesCriticasAbiertas()).isZero();
  final var resuelta=s;assertThatThrownBy(()->servicio.eliminar(resuelta.id(),resuelta.version())).isInstanceOf(NegocioException.class);
  assertThatThrownBy(()->servicio.editar(resuelta.id(),new SolicitudEdicion(cliente,TipoServicio.SOFTWARE,1,Prioridad.NORMAL,resuelta.version()))).isInstanceOf(NegocioException.class);
 }
 @Test void crudCompletoYBajaLogica(){
  var c=catalogo.guardarCliente(null,new ClienteEntrada("Temporal","TEMP001","temp@example.com",TipoCliente.REGULAR));
  c=catalogo.guardarCliente(c.id(),new ClienteEntrada("Editado","TEMP001","edit@example.com",TipoCliente.CORPORATIVO));assertThat(c.nombre()).isEqualTo("Editado");catalogo.eliminarCliente(c.id());
  var t=catalogo.guardarTecnico(null,new TecnicoEntrada("Temporal",Especialidad.AMBAS,true));catalogo.guardarTecnico(t.id(),new TecnicoEntrada("Editado",Especialidad.AMBAS,false));catalogo.eliminarTecnico(t.id());
  var s=crear();s=servicio.editar(s.id(),new SolicitudEdicion(cliente,TipoServicio.HARDWARE,1,Prioridad.NORMAL,s.version()));assertThat(s.costoTotal()).isEqualByComparingTo("95.00");servicio.eliminar(s.id(),s.version());assertThat(servicio.dashboard().totalSolicitudes()).isZero();final Long id=s.id();assertThatThrownBy(()->servicio.detalle(id)).isInstanceOf(NegocioException.class);
 }
 @Test void idempotenciaSimultanea()throws Exception{
  try(var pool=Executors.newFixedThreadPool(2)){
   var inicio=new CountDownLatch(1);Callable<Long> tarea=()->{inicio.await();return servicio.crear(entrada(),"simultanea").solicitud().id();};
   var a=pool.submit(tarea);var b=pool.submit(tarea);inicio.countDown();assertThat(a.get(15,TimeUnit.SECONDS)).isEqualTo(b.get(15,TimeUnit.SECONDS));
   assertThat(jdbc.queryForObject("select count(*) from solicitudes",Long.class)).isEqualTo(1);
   assertThat(jdbc.queryForObject("select count(*) from claves_idempotencia",Long.class)).isEqualTo(1);
  }
 }
 @Test void dosTransicionesConcurrentesSoloUnaPersiste()throws Exception{
  var s=crear();try(var pool=Executors.newFixedThreadPool(2)){
   var inicio=new CountDownLatch(1);Callable<Boolean> tarea=()->{inicio.await();try{servicio.cambiarEstado(s.id(),new TransicionEntrada(Estado.ASIGNADA,s.version(),software,""));return true;}catch(NegocioException|org.springframework.dao.OptimisticLockingFailureException ex){return false;}};
   var a=pool.submit(tarea);var b=pool.submit(tarea);inicio.countDown();assertThat(List.of(a.get(15,TimeUnit.SECONDS),b.get(15,TimeUnit.SECONDS))).containsExactlyInAnyOrder(true,false);
   assertThat(servicio.historial(s.id())).hasSize(2);verify(notificacion,times(1)).recibir(any());verify(auditoria,times(1)).recibir(any());
  }
 }
 @Test void vistasMvcIntegradas()throws Exception{
  var s=crear();for(String ruta:List.of("/","/clientes","/clientes?editar="+cliente,"/tecnicos","/tecnicos?editar="+software,"/solicitudes","/solicitudes/nueva","/solicitudes/"+s.id()))mvc.perform(get(ruta)).andExpect(status().isOk()).andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
 }
 @Test void mvcCreaRegistroVisibleEnApi()throws Exception{
  mvc.perform(post("/solicitudes").param("clienteId",cliente.toString()).param("tipo","SOFTWARE").param("equipos","3").param("prioridad","CRITICA").param("clave","mvc-1")).andExpect(status().is3xxRedirection());
  mvc.perform(get("/api/solicitudes")).andExpect(jsonPath("$.totalElements").value(1)).andExpect(jsonPath("$.content[0].costoTotal").value(223.90));
 }
 @Test void erroresFiltro400()throws Exception{
  mvc.perform(get("/api/solicitudes").param("page","-1")).andExpect(status().isBadRequest());mvc.perform(get("/api/solicitudes").param("size","101")).andExpect(status().isBadRequest());
  mvc.perform(get("/api/solicitudes").param("desde","2026-12-13").param("hasta","2026-12-12")).andExpect(status().isBadRequest());
 }
}
