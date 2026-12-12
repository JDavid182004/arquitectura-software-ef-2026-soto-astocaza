package pe.edu.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.soporte.entity.Cliente;
import java.util.List;
public interface ClienteRepository extends JpaRepository<Cliente,Long> {
 boolean existsByDocumento(String documento);
 boolean existsByDocumentoAndIdNot(String documento,Long id);
 List<Cliente> findAllByOrderByNombreAsc();
}
