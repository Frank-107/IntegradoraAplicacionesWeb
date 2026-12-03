package mx.edu.utez.proyecto1D.repository.calificacion;

import mx.edu.utez.proyecto1D.model.calificacion.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    Optional<Calificacion> findByEstudiante_IdAndMateria_IdAndUnidad(Long idEstudiante, Long idMateria, Integer unidad);

    List<Calificacion> findByEstudiante_IdInAndMateria_Id(Collection<Long> idsEstudiantes, Long idMateria);

    List<Calificacion> findByEstudiante_Id(Long idEstudiante);

    long countByEstudiante_IdInAndMateria_IdIn(Collection<Long> idsEstudiantes, Collection<Long> idsMaterias);

    boolean existsByMateria_Id(Long idMateria);
}