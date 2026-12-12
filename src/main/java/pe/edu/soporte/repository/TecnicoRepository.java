package pe.edu.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.soporte.entity.Tecnico;
import java.util.List;
public interface TecnicoRepository extends JpaRepository<Tecnico,Long> {
 List<Tecnico> findByActivoTrueOrderByNombreAsc();
 List<Tecnico> findAllByOrderByNombreAsc();
}
