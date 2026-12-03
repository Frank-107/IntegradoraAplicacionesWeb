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

    @Query("select g from Grupo g where g.id_generacion = :idGeneracion order by g.cuatrimestre_actual, g.letra")
    List<Grupo> buscarPorGeneracion(@Param("idGeneracion") Long idGeneracion);

    @Query("select count(g) > 0 from Grupo g where g.id_generacion = :idGeneracion and g.letra = :letra")
    boolean existeLetraEnGeneracion(@Param("idGeneracion") Long idGeneracion, @Param("letra") char letra);

    @Query("select count(g) > 0 from Grupo g where g.id_generacion = :idGeneracion and g.letra = :letra and g.id <> :id")
    boolean existeLetraEnGeneracionExcepto(@Param("idGeneracion") Long idGeneracion,
                                           @Param("letra") char letra,
                                           @Param("id") Long id);

    @Query("select count(g) > 0 from Grupo g where g.id_generacion = :idGeneracion")
    boolean existsByGeneracion(@Param("idGeneracion") Long idGeneracion);

    @Query("""
            select g from Grupo g
            where (:idGeneracion is null or g.id_generacion = :idGeneracion)
              and (:idCarrera is null or g.id_generacion in
                    (select ge.id from Generacion ge where ge.carrera.id = :idCarrera))
            order by g.id_generacion, g.letra
            """)
    List<Grupo> filtrar(@Param("idGeneracion") Long idGeneracion, @Param("idCarrera") Long idCarrera);
}