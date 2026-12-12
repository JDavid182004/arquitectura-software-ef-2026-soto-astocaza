package pe.edu.soporte.flujo;

public enum Estado { REGISTRADA, ASIGNADA, EN_ATENCION, EN_ESPERA, RESUELTA, CANCELADA;
 public boolean terminal() { return this == RESUELTA || this == CANCELADA; }
}
