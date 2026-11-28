package mx.edu.utez.proyecto1D.repository.calificacion;

import mx.edu.utez.proyecto1D.model.calificacion.Calificacion;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    @Query("select c from Calificacion c join fetch c.materia m where c.estudiante.id = :idEstudiante order by m.cuatrimestre, m.nombre, c.unidad")
    List<Calificacion> historialDeEstudiante(@Param("idEstudiante") Long idEstudiante);

    @Query("select c.materia.idMateria, count(c) from Calificacion c where c.estudiante.grupo.id = :idGrupo and c.estudiante.estado = :estado and c.materia.cuatrimestre = :cuatrimestre group by c.materia.idMateria")
    List<Object[]> contarPorMateria(@Param("idGrupo") Long idGrupo,
                                    @Param("cuatrimestre") Short cuatrimestre,
                                    @Param("estado") EstadoEstudiante estado);
}
