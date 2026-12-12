package pe.edu.soporte.repository;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.soporte.entity.HistorialEstado;
public interface HistorialRepository extends JpaRepository<HistorialEstado,UUID> {
 List<HistorialEstado> findBySolicitudIdOrderByFechaCambioAscIdAsc(Long id);
}
