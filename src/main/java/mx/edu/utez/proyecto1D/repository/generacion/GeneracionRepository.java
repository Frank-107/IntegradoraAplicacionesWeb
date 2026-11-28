package mx.edu.utez.proyecto1D.repository.generacion;

import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeneracionRepository extends JpaRepository<Generacion,Long> {
    boolean existsByCarrera_Id(Long id);
}
