package mx.edu.utez.proyecto1D.repository.estudiante;

import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long>, JpaSpecificationExecutor<Estudiante> {

    Optional<Estudiante> findByMatricula(String matricula);

    boolean existsByMatriculaAndIdNot(String matricula, Long id);
    boolean existsByGrupoId(Long grupoId);

    List<Estudiante> findByGrupoIdAndEstadoNotOrderByApellidoPaternoAscNombreAsc(Long grupoId, EstadoEstudiante estado);

    List<Estudiante> findByGrupoIdOrderByApellidoPaternoAscNombreAsc(Long grupoId);

    boolean existsByUsuario_IdUsuario(Long idUsuario);

    Optional<Estudiante> findFirstByUsuario_IdUsuario(Long idUsuario);
}