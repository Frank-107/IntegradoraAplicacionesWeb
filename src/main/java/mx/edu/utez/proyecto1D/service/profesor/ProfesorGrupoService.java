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
import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.repository.materia.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.profesor.ProfesorRepository;
import mx.edu.utez.proyecto1D.repository.calificacion.CalificacionRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProfesorGrupoService {

    private final ProfesorRepository profesorRepository;
    private final MateriaRepository materiaRepository;
    private final GrupoRepository grupoRepository;
    private final GeneracionRepository generacionRepository;
    private final EstudianteRepository estudianteRepository;
    private final CalificacionRepository calificacionRepository;

    public ProfesorGrupoService(ProfesorRepository profesorRepository,
                                MateriaRepository materiaRepository,
                                GrupoRepository grupoRepository,
                                GeneracionRepository generacionRepository,
                                EstudianteRepository estudianteRepository,
                                CalificacionRepository calificacionRepository) {
        this.profesorRepository = profesorRepository;
        this.materiaRepository = materiaRepository;
        this.grupoRepository = grupoRepository;
        this.generacionRepository = generacionRepository;
        this.estudianteRepository = estudianteRepository;
        this.calificacionRepository = calificacionRepository;
    }

    // S-37 (Corregido: filtra por carrera Y cuatrimestre, y oculta grupos sin materias del profesor)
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

        List<Grupo> gruposCandidatos = grupoRepository.buscarPorCuatrimestres(cuatrimestres);
        if (gruposCandidatos.isEmpty()) {
            return List.of();
        }

        // Mapa idGeneracion -> idCarrera para cruzar con la carrera de cada materia
        Set<Long> idsGeneraciones = gruposCandidatos.stream()
                .map(Grupo::getId_generacion)
                .collect(Collectors.toSet());

        Map<Long, Long> carreraPorGeneracion = generacionRepository.findAllById(idsGeneraciones).stream()
                .filter(gen -> gen.getCarrera() != null)
                .collect(Collectors.toMap(Generacion::getId, gen -> gen.getCarrera().getId()));

        List<ResponseGrupoMateriasDTO> resultado = new ArrayList<>();

        for (Grupo g : gruposCandidatos) {
            Long idCarreraGrupo = carreraPorGeneracion.get(g.getId_generacion());
            if (idCarreraGrupo == null) {
                continue;
            }

            List<ResponseMateriaDTO> materiasDelGrupo = mias.stream()
                    .filter(m -> m.getCarrera() != null
                            && idCarreraGrupo.equals(m.getCarrera().getId())
                            && m.getCuatrimestre() != null
                            && m.getCuatrimestre().intValue() == g.getCuatrimestre_actual())
                    .map(ResponseMateriaDTO::from)
                    .toList();

            // Solo incluir el grupo si el profesor realmente imparte al menos una materia ahí
            if (!materiasDelGrupo.isEmpty()) {
                resultado.add(new ResponseGrupoMateriasDTO(ResponseGrupoDTO.from(g), materiasDelGrupo));
            }
        }

        return resultado;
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

        int numUnidades = m.getUnidades();

        List<Estudiante> estudiantes = estudianteRepository
                .findByGrupoIdAndEstadoNotOrderByApellidoPaternoAscNombreAsc(idGrupo, EstadoEstudiante.BAJA);

        Map<Long, Map<Integer, Double>> notas = new HashMap<>();
        if (!estudiantes.isEmpty()) {
            List<Long> ids = estudiantes.stream().map(Estudiante::getId).toList();
            for (Calificacion c : calificacionRepository.findByEstudiante_IdInAndMateria_Id(ids, idMateria)) {
                notas.computeIfAbsent(c.getEstudiante().getId(), k -> new HashMap<>())
                        .put(c.getUnidad(), c.getValor());
            }
        }

        List<ResponseFilaCalificacionesDTO> filas = new ArrayList<>();
        for (Estudiante e : estudiantes) {
            Map<Integer, Double> porUnidad = new LinkedHashMap<>();
            Map<Integer, Double> deEste = notas.getOrDefault(e.getId(), Map.of());
            for (int u = 1; u <= numUnidades; u++) {
                porUnidad.put(u, deEste.get(u));
            }
            filas.add(new ResponseFilaCalificacionesDTO(ResponseEstudianteDTO.from(e), porUnidad));
        }

        return new ResponseHojaCalificacionesDTO(ResponseMateriaDTO.from(m), filas);
    }
}