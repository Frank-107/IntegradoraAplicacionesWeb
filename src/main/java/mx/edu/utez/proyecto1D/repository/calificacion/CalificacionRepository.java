package mx.edu.utez.proyecto1D.repository.calificacion;

import mx.edu.utez.proyecto1D.model.calificacion.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    Optional<Calificacion> findByEstudiante_IdAndMateria_IdMateriaAndUnidad(Long idEstudiante, Long idMateria, Integer unidad);

    List<Calificacion> findByEstudiante_IdInAndMateria_IdMateria(Collection<Long> idsEstudiantes, Long idMateria);
}