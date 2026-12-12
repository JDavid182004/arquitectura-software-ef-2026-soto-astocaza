package pe.edu.soporte.repository;

import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import pe.edu.soporte.entity.Solicitud;
import pe.edu.soporte.flujo.Estado;
public interface SolicitudRepository extends JpaRepository<Solicitud,Long>, JpaSpecificationExecutor<Solicitud> {
 boolean existsByClienteId(Long id);
 boolean existsByTecnicoId(Long id);
 long countByEliminadaFalse();
 long countByEstadoAndEliminadaFalse(Estado estado);
 Optional<Solicitud> findByIdAndEliminadaFalse(Long id);
 @Query("select coalesce(sum(s.costoTotal),0) from Solicitud s where s.estado=pe.edu.soporte.flujo.Estado.RESUELTA and s.eliminada=false")
 java.math.BigDecimal ingresosResueltos();
 @Query("select s.tecnico.id, count(s) from Solicitud s where s.eliminada=false and s.estado in :estados group by s.tecnico.id")
 List<Object[]> carga(@Param("estados") Collection<Estado> estados);
}
