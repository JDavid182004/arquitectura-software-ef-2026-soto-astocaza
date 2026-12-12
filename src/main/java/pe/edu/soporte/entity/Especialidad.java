package pe.edu.soporte.entity;

import pe.edu.soporte.calculo.TipoServicio;
public enum Especialidad { SOFTWARE, HARDWARE, AMBAS;
 public boolean compatible(TipoServicio tipo) { return this == AMBAS || name().equals(tipo.name()); }
}
