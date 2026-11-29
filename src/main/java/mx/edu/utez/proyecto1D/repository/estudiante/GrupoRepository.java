package mx.edu.utez.proyecto1D.repository.estudiante;

import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface GrupoRepository extends JpaRepository<Grupo, Long> {

    // S-37: grupos cuyo cuatrimestre actual esta en la lista
    @Query("select g from Grupo g where g.cuatrimestre_actual in :cuatrimestres")
    List<Grupo> buscarPorCuatrimestres(@Param("cuatrimestres") Collection<Integer> cuatrimestres);

    // Grupos de una generacion
    @Query("select g from Grupo g where g.id_generacion = :idGeneracion order by g.cuatrimestre_actual, g.letra")
    List<Grupo> buscarPorGeneracion(@Param("idGeneracion") Long idGeneracion);

    // No repetir letra dentro de la misma generacion (al crear)
    @Query("select count(g) > 0 from Grupo g where g.id_generacion = :idGeneracion and g.letra = :letra")
    boolean existeLetraEnGeneracion(@Param("idGeneracion") Long idGeneracion, @Param("letra") char letra);

    // Lo mismo, ignorando el propio grupo (al modificar)
    @Query("select count(g) > 0 from Grupo g where g.id_generacion = :idGeneracion and g.letra = :letra and g.id <> :id")
    boolean existeLetraEnGeneracionExcepto(@Param("idGeneracion") Long idGeneracion,
                                           @Param("letra") char letra,
                                           @Param("id") Long id);

    // de ivn: S-31 y S-32 (saber si una generacion tiene grupos)
    @Query("select count(g) > 0 from Grupo g where g.id_generacion = :idGeneracion")
    boolean existsByGeneracion(@Param("idGeneracion") Long idGeneracion);

    // de ivn: S-34 (filtros opcionales por generacion y carrera)
    @Query("""
            select g from Grupo g
            where (:idGeneracion is null or g.id_generacion = :idGeneracion)
              and (:idCarrera is null or g.id_generacion in
                    (select ge.id_generacion from Generacion ge where ge.carrera.id = :idCarrera))
            order by g.id_generacion, g.letra
            """)
    List<Grupo> filtrar(@Param("idGeneracion") Long idGeneracion, @Param("idCarrera") Long idCarrera);
}