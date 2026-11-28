package mx.edu.utez.proyecto1D.repository.estudiante;

import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    @Query("select g from Grupo g where g.cuatrimestre_actual in :cuatrimestres")
    List<Grupo> buscarPorCuatrimestres(@Param("cuatrimestres") Collection<Integer> cuatrimestres);
}