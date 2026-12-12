package pe.edu.soporte.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.soporte.entity.ClaveIdempotencia;
public interface IdempotenciaRepository extends JpaRepository<ClaveIdempotencia,String> {}
