package mx.edu.utez.proyecto1D.service.profesor;

import mx.edu.utez.proyecto1D.dto.estudiante.ResponseEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.ResponseGrupoDTO;
import mx.edu.utez.proyecto1D.dto.profesor.ResponseFilaCalificacionesDTO;
import mx.edu.utez.proyecto1D.dto.profesor.ResponseGrupoMateriasDTO;
import mx.edu.utez.proyecto1D.dto.profesor.ResponseHojaCalificacionesDTO;
import mx.edu.utez.proyecto1D.dto.profesor.ResponseMateriaDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.calificacion.Calificacion;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.repository.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.ProfesorRepository;
import mx.edu.utez.proyecto1D.repository.calificacion.CalificacionRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProfesorGrupoService {

    private final ProfesorRepository profesorRepository;
    private final MateriaRepository materiaRepository;
    private final GrupoRepository grupoRepository;
    private final EstudianteRepository estudianteRepository;
    private final CalificacionRepository calificacionRepository;

    public ProfesorGrupoService(ProfesorRepository profesorRepository,
                                MateriaRepository materiaRepository,
                                GrupoRepository grupoRepository,
                                EstudianteRepository estudianteRepository,
                                CalificacionRepository calificacionRepository) {
        this.profesorRepository = profesorRepository;
        this.materiaRepository = materiaRepository;
        this.grupoRepository = grupoRepository;
        this.estudianteRepository = estudianteRepository;
        this.calificacionRepository = calificacionRepository;
    }

    // S-37
    @Transactional(readOnly = true)
    public List<ResponseGrupoMateriasDTO> misGrupos(Long idProfesor) {
        profesorRepository.findById(idProfesor)
                .orElseThrow(() -> new CustomNotFoundException("El Profesor con id " + idProfesor + " no existe"));

        List<Materia> mias = materiaRepository.findByProfesor_IdProfesor(idProfesor);

        Set<Integer> cuatrimestres = mias.stream()
                .map(Materia::getCuatrimestre)
                .filter(Objects::nonNull)
                .map(Short::intValue)
                .collect(Collectors.toSet());

        if (cuatrimestres.isEmpty()) {
            return List.of();
        }

        return grupoRepository.buscarPorCuatrimestres(cuatrimestres).stream()
                .map(g -> new ResponseGrupoMateriasDTO(
                        ResponseGrupoDTO.from(g),
                        mias.stream()
                                .filter(m -> m.getCuatrimestre() != null
                                        && m.getCuatrimestre().intValue() == g.getCuatrimestre_actual())
                                .map(ResponseMateriaDTO::from)
                                .toList()))
                .toList();
    }

    // S-38
    @Transactional(readOnly = true)
    public ResponseHojaCalificacionesDTO hoja(Long idProfesor, Long idGrupo, Long idMateria) {
        Materia m = materiaRepository.findById(idMateria)
                .orElseThrow(() -> new CustomNotFoundException("La Materia con id " + idMateria + " no existe"));

        if (!m.getProfesor().getIdProfesor().equals(idProfesor)) {
            throw new CustomBadRequestException("La materia " + idMateria + " no pertenece al profesor " + idProfesor);
        }

        Grupo g = grupoRepository.findById(idGrupo)
                .orElseThrow(() -> new CustomNotFoundException("El Grupo con id " + idGrupo + " no existe"));

        if (m.getCuatrimestre() == null || m.getCuatrimestre().intValue() != g.getCuatrimestre_actual()) {
            throw new CustomBadRequestException("La materia no corresponde al cuatrimestre actual del grupo");
        }

        int numUnidades = m.getNumUnidades() == null ? 0 : m.getNumUnidades();

        // Los estudiantes en BAJA no cuentan en la lista de calificacion
        List<Estudiante> estudiantes = estudianteRepository
                .findByGrupoIdAndEstadoNotOrderByApellidoPaternoAscNombreAsc(idGrupo, EstadoEstudiante.BAJA);

        // idEstudiante -> (unidad -> valor)
        Map<Long, Map<Integer, Double>> notas = new HashMap<>();
        if (!estudiantes.isEmpty()) {
            List<Long> ids = estudiantes.stream().map(Estudiante::getId).toList();
            for (Calificacion c : calificacionRepository.findByEstudiante_IdInAndMateria_IdMateria(ids, idMateria)) {
                notas.computeIfAbsent(c.getEstudiante().getId(), k -> new HashMap<>())
                        .put(c.getUnidad(), c.getValor());
            }
        }

        List<ResponseFilaCalificacionesDTO> filas = new ArrayList<>();
        for (Estudiante e : estudiantes) {
            Map<Integer, Double> porUnidad = new LinkedHashMap<>();
            Map<Integer, Double> deEste = notas.getOrDefault(e.getId(), Map.of());
            for (int u = 1; u <= numUnidades; u++) {
                porUnidad.put(u, deEste.get(u));   // null si aun no hay calificacion
            }
            filas.add(new ResponseFilaCalificacionesDTO(ResponseEstudianteDTO.from(e), porUnidad));
        }

        return new ResponseHojaCalificacionesDTO(ResponseMateriaDTO.from(m), filas);
    }
}