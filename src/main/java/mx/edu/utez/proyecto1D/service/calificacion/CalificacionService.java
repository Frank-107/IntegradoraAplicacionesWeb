package mx.edu.utez.proyecto1D.service.calificacion;

import mx.edu.utez.proyecto1D.dto.calificacion.RequestCalificacionDTO;
import mx.edu.utez.proyecto1D.dto.calificacion.RequestLoteCalificacionesDTO;
import mx.edu.utez.proyecto1D.dto.calificacion.ResponseCalificacionDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.calificacion.Calificacion;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.repository.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.calificacion.CalificacionRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CalificacionService {

    // Rango valido de una calificacion (ajustar si el equipo define otro)
    private static final double VALOR_MIN = 0.0;
    private static final double VALOR_MAX = 10.0;

    private final CalificacionRepository calificacionRepository;
    private final MateriaRepository materiaRepository;
    private final EstudianteRepository estudianteRepository;

    public CalificacionService(CalificacionRepository calificacionRepository,
                               MateriaRepository materiaRepository,
                               EstudianteRepository estudianteRepository) {
        this.calificacionRepository = calificacionRepository;
        this.materiaRepository = materiaRepository;
        this.estudianteRepository = estudianteRepository;
    }

    // S-39
    @Transactional
    public ResponseCalificacionDTO guardar(RequestCalificacionDTO p) {
        Calificacion c = guardarUna(p.getIdProfesor(), p.getIdEstudiante(), p.getIdMateria(),
                p.getUnidad(), p.getValor(), null);
        return ResponseCalificacionDTO.from(c);
    }

    // S-40: todo o nada. Si algo lanza excepcion, @Transactional hace rollback del lote.
    @Transactional
    public List<ResponseCalificacionDTO> guardarLote(RequestLoteCalificacionesDTO p) {
        List<ResponseCalificacionDTO> guardadas = new ArrayList<>();
        int n = 0;
        for (RequestLoteCalificacionesDTO.Item it : p.getItems()) {
            n++;
            try {
                Calificacion c = guardarUna(p.getIdProfesor(), it.getIdEstudiante(), p.getIdMateria(),
                        it.getUnidad(), it.getValor(), p.getIdGrupo());
                guardadas.add(ResponseCalificacionDTO.from(c));
            } catch (CustomBadRequestException ex) {
                throw new CustomBadRequestException(detalle(n, it) + ex.getMessage());
            } catch (CustomNotFoundException ex) {
                throw new CustomNotFoundException(detalle(n, it) + ex.getMessage());
            }
        }
        return guardadas;
    }

    private String detalle(int n, RequestLoteCalificacionesDTO.Item it) {
        return "Registro #" + n + " (estudiante " + it.getIdEstudiante() + ", unidad " + it.getUnidad() + "): ";
    }

    // Validaciones compartidas por S-39 y S-40
    private Calificacion guardarUna(Long idProfesor, Long idEstudiante, Long idMateria,
                                    Integer unidad, Double valor, Long idGrupoEsperado) {

        Materia m = materiaRepository.findById(idMateria)
                .orElseThrow(() -> new CustomNotFoundException("La Materia con id " + idMateria + " no existe"));

        // 1. La materia es del profesor
        if (!m.getProfesor().getIdProfesor().equals(idProfesor)) {
            throw new CustomBadRequestException("La materia " + idMateria + " no pertenece al profesor " + idProfesor);
        }

        // 2. Unidad entre 1 y num_unidades
        int numUnidades = m.getNumUnidades() == null ? 0 : m.getNumUnidades();
        if (unidad == null || unidad < 1 || unidad > numUnidades) {
            throw new CustomBadRequestException("La unidad debe estar entre 1 y " + numUnidades);
        }

        // 3. Valor en rango
        if (valor == null || valor < VALOR_MIN || valor > VALOR_MAX) {
            throw new CustomBadRequestException("El valor debe estar entre " + VALOR_MIN + " y " + VALOR_MAX);
        }

        Estudiante e = estudianteRepository.findById(idEstudiante)
                .orElseThrow(() -> new CustomNotFoundException("El Estudiante con id " + idEstudiante + " no existe"));

        if (e.getEstado() == EstadoEstudiante.BAJA) {
            throw new CustomBadRequestException("El estudiante esta en BAJA y no se le pueden capturar calificaciones");
        }

        Grupo g = e.getGrupo();
        if (g == null) {
            throw new CustomBadRequestException("El estudiante no tiene grupo asignado");
        }
        if (idGrupoEsperado != null && !g.getId().equals(idGrupoEsperado)) {
            throw new CustomBadRequestException("El estudiante no pertenece al grupo " + idGrupoEsperado);
        }

        // 4. Cuatrimestre de la materia = cuatrimestre actual del grupo del estudiante
        if (m.getCuatrimestre() == null || m.getCuatrimestre().intValue() != g.getCuatrimestre_actual()) {
            throw new CustomBadRequestException("La materia no corresponde al cuatrimestre actual del grupo del estudiante");
        }

        // Si ya existe se actualiza; si no, se crea
        Calificacion c = calificacionRepository
                .findByEstudiante_IdAndMateria_IdMateriaAndUnidad(idEstudiante, idMateria, unidad)
                .orElseGet(() -> {
                    Calificacion nueva = new Calificacion();
                    nueva.setEstudiante(e);
                    nueva.setMateria(m);
                    nueva.setUnidad(unidad);
                    return nueva;
                });
        c.setValor(valor);

        // TODO: cuando definan la regla de avance, llamarla aqui al final.
        return calificacionRepository.save(c);
    }
}