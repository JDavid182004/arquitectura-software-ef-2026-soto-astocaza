package pe.edu.soporte.calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import org.springframework.stereotype.Component;
@Component
public class CalculadoraCostos {
 private static final Map<TipoServicio, BigDecimal> TARIFAS = Map.of(
  TipoServicio.SOFTWARE, new BigDecimal("60"), TipoServicio.HARDWARE, new BigDecimal("100"));
 private static final Map<Prioridad, BigDecimal> RECARGOS = Map.of(
  Prioridad.NORMAL, BigDecimal.ZERO, Prioridad.URGENTE, new BigDecimal("30"), Prioridad.CRITICA, new BigDecimal("70"));
 public record Desglose(BigDecimal tarifaEquipos, BigDecimal descuentoVolumen,
  BigDecimal descuentoCorporativo, BigDecimal recargoUrgencia, BigDecimal total) {}
 public Desglose calcular(TipoServicio tipo, int equipos, Prioridad prioridad, boolean corporativo) {
  validar(tipo, equipos, prioridad);
  BigDecimal base = TARIFAS.get(tipo).multiply(BigDecimal.valueOf(equipos));
  BigDecimal tasa = equipos >= 6 ? new BigDecimal("0.15") : equipos >= 3 ? new BigDecimal("0.10") : BigDecimal.ZERO;
  BigDecimal volumen = base.multiply(tasa);
  BigDecimal corporacion = corporativo ? base.subtract(volumen).multiply(new BigDecimal("0.05")) : BigDecimal.ZERO;
  BigDecimal recargo = RECARGOS.get(prioridad);
  BigDecimal total = base.subtract(volumen).subtract(corporacion).add(recargo).setScale(2, RoundingMode.HALF_UP);
  return new Desglose(base, volumen, corporacion, recargo, total);
 }
 private void validar(TipoServicio tipo, int equipos, Prioridad prioridad) {
  if (tipo == null || prioridad == null) throw new IllegalArgumentException("Tipo y prioridad son obligatorios");
  if (equipos < 1 || equipos > 10) throw new IllegalArgumentException("La cantidad debe estar entre 1 y 10");
 }
}
