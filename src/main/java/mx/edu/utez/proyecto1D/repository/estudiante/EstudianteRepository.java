package mx.edu.utez.proyecto1D.repository.estudiante;

import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    Optional<Estudiante> findByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);

    List<Estudiante> findByGrupoIdAndEstadoNotOrderByApellidoPaternoAscNombreAsc(Long grupoId, EstadoEstudiante estado);

    List<Estudiante> findByGrupoIdOrderByApellidoPaternoAscNombreAsc(Long grupoId);
}