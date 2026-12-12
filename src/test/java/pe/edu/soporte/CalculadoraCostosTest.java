package pe.edu.soporte;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.*;
import java.math.BigDecimal;
import pe.edu.soporte.calculo.*;
class CalculadoraCostosTest {
 private final CalculadoraCostos calc=new CalculadoraCostos();
 // Oráculos escritos manualmente: no invocan la implementación para calcular resultados esperados.
 @ParameterizedTest @CsvSource({
  "SOFTWARE,1,NORMAL,false,60.00", "SOFTWARE,2,URGENTE,false,150.00",
  "SOFTWARE,3,NORMAL,false,162.00", "SOFTWARE,5,NORMAL,false,270.00",
  "SOFTWARE,6,NORMAL,false,306.00", "SOFTWARE,10,NORMAL,false,510.00",
  "HARDWARE,1,NORMAL,false,100.00", "HARDWARE,3,URGENTE,false,300.00",
  "HARDWARE,5,NORMAL,true,427.50", "HARDWARE,6,CRITICA,true,554.50",
  "HARDWARE,10,CRITICA,true,877.50", "SOFTWARE,3,CRITICA,true,223.90"})
 void importesIndependientes(TipoServicio tipo,int equipos,Prioridad prioridad,boolean corp,String esperado){
  assertThat(calc.calcular(tipo,equipos,prioridad,corp).total()).isEqualByComparingTo(esperado).hasScaleOf(2);
 }
 @Test void cantidadCero(){assertThatIllegalArgumentException().isThrownBy(()->calc.calcular(TipoServicio.SOFTWARE,0,Prioridad.NORMAL,false));}
 @Test void cantidadOnce(){assertThatIllegalArgumentException().isThrownBy(()->calc.calcular(TipoServicio.SOFTWARE,11,Prioridad.NORMAL,false));}
 @Test void tipoInvalido(){assertThatIllegalArgumentException().isThrownBy(()->TipoServicio.valueOf("OTRO"));}
 @Test void tipoNulo(){assertThatIllegalArgumentException().isThrownBy(()->calc.calcular(null,1,Prioridad.NORMAL,false));}
 @Test void prioridadNula(){assertThatIllegalArgumentException().isThrownBy(()->calc.calcular(TipoServicio.SOFTWARE,1,null,false));}
 @Test void desgloseNoDescuentaUrgencia(){
  var d=calc.calcular(TipoServicio.SOFTWARE,3,Prioridad.CRITICA,true);
  assertThat(d.tarifaEquipos()).isEqualByComparingTo("180");assertThat(d.descuentoVolumen()).isEqualByComparingTo("18");
  assertThat(d.descuentoCorporativo()).isEqualByComparingTo("8.10");assertThat(d.recargoUrgencia()).isEqualByComparingTo("70");assertThat(d.total()).isEqualByComparingTo("223.90");
 }
}
