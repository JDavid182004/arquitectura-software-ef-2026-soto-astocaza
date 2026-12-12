package pe.edu.soporte;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.time.*;
import java.util.*;
import pe.edu.soporte.flujo.*;
import pe.edu.soporte.notificacion.*;
class EstadosTest {
 private final Clock reloj=Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"),ZoneOffset.UTC);
 private final List<EventoTransicion> eventos=new ArrayList<>();
 private EventoTransicion cambiar(ContextoSolicitud c,Estado e,Long tecnico,String detalle){
  var evento=c.cambiar(1L,new CambioEstado(e,tecnico,detalle),"cliente@example.com",reloj);eventos.add(evento);return evento;
 }
 private void rechazar(ContextoSolicitud c,Estado e,Long tecnico,String detalle){
  int antes=eventos.size();Estado estado=c.estado();Long tecnicoPrevio=c.tecnicoId();
  assertThatThrownBy(()->cambiar(c,e,tecnico,detalle)).isInstanceOf(RuntimeException.class);
  assertThat(eventos).hasSize(antes);assertThat(c.estado()).isEqualTo(estado);assertThat(c.tecnicoId()).isEqualTo(tecnicoPrevio);
 }
 @Test void flujoCompleto(){var c=new ContextoSolicitud(Estado.REGISTRADA,null);cambiar(c,Estado.ASIGNADA,5L,"");cambiar(c,Estado.EN_ATENCION,null,"");cambiar(c,Estado.RESUELTA,null,"Equipo reparado");assertThat(c.estado()).isEqualTo(Estado.RESUELTA);assertThat(eventos).hasSize(3);assertThat(eventos.stream().map(EventoTransicion::id).distinct()).hasSize(3);assertThat(eventos.getFirst().fecha()).isEqualTo(reloj.instant());}
 @Test void esperaReanudacionConservaTecnico(){var c=new ContextoSolicitud(Estado.EN_ATENCION,5L);cambiar(c,Estado.EN_ESPERA,null,"Repuesto pendiente");cambiar(c,Estado.EN_ATENCION,null,"Repuesto recibido");assertThat(c.tecnicoId()).isEqualTo(5L);assertThat(eventos).hasSize(2);}
 @Test void cancelacionValida(){var c=new ContextoSolicitud(Estado.REGISTRADA,null);cambiar(c,Estado.CANCELADA,null,"Cliente desiste");assertThat(eventos).hasSize(1);}
 @Test void cancelacionAsignada(){var c=new ContextoSolicitud(Estado.ASIGNADA,2L);cambiar(c,Estado.CANCELADA,null,"Cliente desiste");assertThat(c.estado()).isEqualTo(Estado.CANCELADA);}
 @Test void resolucionSinDiagnostico(){rechazar(new ContextoSolicitud(Estado.EN_ATENCION,1L),Estado.RESUELTA,null," ");}
 @Test void asignacionSinTecnico(){rechazar(new ContextoSolicitud(Estado.REGISTRADA,null),Estado.ASIGNADA,null,"");}
 @Test void saltoInvalido(){rechazar(new ContextoSolicitud(Estado.REGISTRADA,null),Estado.RESUELTA,null,"Diagnóstico");}
 @Test void repeticion(){rechazar(new ContextoSolicitud(Estado.EN_ATENCION,1L),Estado.EN_ATENCION,null,"");}
 @Test void terminalResuelta(){rechazar(new ContextoSolicitud(Estado.RESUELTA,1L),Estado.EN_ATENCION,null,"");}
 @Test void terminalCancelada(){rechazar(new ContextoSolicitud(Estado.CANCELADA,null),Estado.ASIGNADA,1L,"");}
 @Test void cancelacionSinMotivo(){rechazar(new ContextoSolicitud(Estado.REGISTRADA,null),Estado.CANCELADA,null,"");}
 @Test void esperaSinMotivo(){rechazar(new ContextoSolicitud(Estado.EN_ATENCION,1L),Estado.EN_ESPERA,null,"");}
 @Test void reanudacionSinObservacion(){rechazar(new ContextoSolicitud(Estado.EN_ESPERA,1L),Estado.EN_ATENCION,null,"");}
 @Test void inicioSinTecnico(){rechazar(new ContextoSolicitud(Estado.ASIGNADA,null),Estado.EN_ATENCION,null,"");}
 @Test void adapterRespetaContrato(){var legacy=mock(NotificadorLegacy.class);new NotificadorAdapter(legacy).notificar("a@b.com","mensaje");verify(legacy).enviar("a@b.com","mensaje");verifyNoMoreInteractions(legacy);}
 @Test void observerDosSuscriptoresUnaVez(){var a=mock(ObservadorTransicion.class);var b=mock(ObservadorTransicion.class);var publicador=new PublicadorTransiciones(List.of(a,b));var e=cambiar(new ContextoSolicitud(Estado.REGISTRADA,null),Estado.CANCELADA,null,"Motivo");publicador.publicar(e);verify(a,times(1)).recibir(e);verify(b,times(1)).recibir(e);verifyNoMoreInteractions(a,b);}
}
