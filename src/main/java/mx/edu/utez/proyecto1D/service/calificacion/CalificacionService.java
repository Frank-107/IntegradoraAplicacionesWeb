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
import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.repository.materia.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.calificacion.CalificacionRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CalificacionService {

    private static final double VALOR_MIN = 0.0;
    private static final double VALOR_MAX = 10.0;

    private final CalificacionRepository calificacionRepository;
    private final MateriaRepository materiaRepository;
    private final EstudianteRepository estudianteRepository;
    private final GrupoRepository grupoRepository;
    private final GeneracionRepository generacionRepository;

    public CalificacionService(CalificacionRepository calificacionRepository,
                               MateriaRepository materiaRepository,
                               EstudianteRepository estudianteRepository,
                               GrupoRepository grupoRepository,
                               GeneracionRepository generacionRepository) {
        this.calificacionRepository = calificacionRepository;
        this.materiaRepository = materiaRepository;
        this.estudianteRepository = estudianteRepository;
        this.grupoRepository = grupoRepository;
        this.generacionRepository = generacionRepository;
    }

    @Transactional
    public ResponseCalificacionDTO guardar(RequestCalificacionDTO p) {
        Calificacion c = guardarUna(p.getIdProfesor(), p.getIdEstudiante(), p.getIdMateria(),
                p.getUnidad(), p.getValor(), null);
        verificarYAvanzarGrupo(c.getEstudiante().getGrupo());
        return ResponseCalificacionDTO.from(c);
    }

    @Transactional
    public List<ResponseCalificacionDTO> guardarLote(RequestLoteCalificacionesDTO p) {
        List<ResponseCalificacionDTO> guardadas = new ArrayList<>();
        Set<Grupo> gruposAfectados = new HashSet<>();
        int n = 0;
        for (RequestLoteCalificacionesDTO.Item it : p.getItems()) {
            n++;
            try {
                Calificacion c = guardarUna(p.getIdProfesor(), it.getIdEstudiante(), p.getIdMateria(),
                        it.getUnidad(), it.getValor(), p.getIdGrupo());
                guardadas.add(ResponseCalificacionDTO.from(c));
                gruposAfectados.add(c.getEstudiante().getGrupo());
            } catch (CustomBadRequestException ex) {
                throw new CustomBadRequestException(detalle(n, it) + ex.getMessage());
            } catch (CustomNotFoundException ex) {
                throw new CustomNotFoundException(detalle(n, it) + ex.getMessage());
            }
        }
        for (Grupo g : gruposAfectados) {
            verificarYAvanzarGrupo(g);
        }
        return guardadas;
    }

    private String detalle(int n, RequestLoteCalificacionesDTO.Item it) {
        return "Registro #" + n + " (estudiante " + it.getIdEstudiante() + ", unidad " + it.getUnidad() + "): ";
    }

    private Calificacion guardarUna(Long idProfesor, Long idEstudiante, Long idMateria,
                                    Integer unidad, Double valor, Long idGrupoEsperado) {

        Materia m = materiaRepository.findById(idMateria)
                .orElseThrow(() -> new CustomNotFoundException("La Materia con id " + idMateria + " no existe"));

        if (!m.getProfesor().getIdProfesor().equals(idProfesor)) {
            throw new CustomBadRequestException("La materia " + idMateria + " no pertenece al profesor " + idProfesor);
        }

        int numUnidades = m.getUnidades();
        if (unidad == null || unidad < 1 || unidad > numUnidades) {
            throw new CustomBadRequestException("La unidad debe estar entre 1 y " + numUnidades);
        }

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

        if (m.getCuatrimestre() == null || m.getCuatrimestre().intValue() != g.getCuatrimestre_actual()) {
            throw new CustomBadRequestException("La materia no corresponde al cuatrimestre actual del grupo del estudiante");
        }

        Calificacion c = calificacionRepository
                .findByEstudiante_IdAndMateria_IdAndUnidad(idEstudiante, idMateria, unidad)
                .orElseGet(() -> {
                    Calificacion nueva = new Calificacion();
                    nueva.setEstudiante(e);
                    nueva.setMateria(m);
                    nueva.setUnidad(unidad);
                    return nueva;
                });
        c.setValor(valor);

        return calificacionRepository.save(c);
    }

    private void verificarYAvanzarGrupo(Grupo grupo) {
        if (grupo == null || grupo.getEstado() != 'A') {
            return;
        }

        Generacion generacion = generacionRepository.findById(grupo.getId_generacion()).orElse(null);
        if (generacion == null || generacion.getCarrera() == null) {
            return;
        }

        Long idCarrera = generacion.getCarrera().getId();
        short cuatrimestreActual = (short) grupo.getCuatrimestre_actual();

        List<Estudiante> estudiantesActivos = estudianteRepository
                .findByGrupoIdAndEstadoNotOrderByApellidoPaternoAscNombreAsc(grupo.getId(), EstadoEstudiante.BAJA);
        if (estudiantesActivos.isEmpty()) {
            return;
        }

        List<Materia> materiasCuatrimestre = materiaRepository
                .findByCarrera_IdAndCuatrimestre(idCarrera, cuatrimestreActual);
        if (materiasCuatrimestre.isEmpty()) {
            return;
        }

        long totalUnidadesPorAlumno = materiasCuatrimestre.stream()
                .mapToLong(Materia::getUnidades)
                .sum();
        if (totalUnidadesPorAlumno <= 0) {
            return;
        }

        long totalCalificacionesEsperadas = estudiantesActivos.size() * totalUnidadesPorAlumno;

        List<Long> idsEstudiantes = estudiantesActivos.stream().map(Estudiante::getId).toList();
        List<Long> idsMaterias = materiasCuatrimestre.stream().map(Materia::getId).toList();

        long calificacionesRegistradas = calificacionRepository
                .countByEstudiante_IdInAndMateria_IdIn(idsEstudiantes, idsMaterias);

        if (calificacionesRegistradas >= totalCalificacionesEsperadas) {
            Integer maxCuatrimestres = generacion.getCarrera().getNum_Cuatrimestres();
            if (maxCuatrimestres != null && grupo.getCuatrimestre_actual() >= maxCuatrimestres) {
                grupo.setEstado('F');
            } else {
                grupo.setCuatrimestre_actual(grupo.getCuatrimestre_actual() + 1);
            }
            grupoRepository.save(grupo);
        }
    }
}