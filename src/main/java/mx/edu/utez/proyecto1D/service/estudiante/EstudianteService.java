package mx.edu.utez.proyecto1D.service.estudiante;

import jakarta.persistence.criteria.Predicate;
import mx.edu.utez.proyecto1D.dto.estudiante.RequestEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.RequestModificarEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.ResponseEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.ResponseHistorialAcademicoDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.calificacion.Calificacion;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.model.usuario.Usuario;
import mx.edu.utez.proyecto1D.repository.materia.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.usuario.UsuarioRepository;
import mx.edu.utez.proyecto1D.repository.calificacion.CalificacionRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EstudianteService {

    private static final double CALIFICACION_APROBATORIA = 8.0;

    private final EstudianteRepository estudianteRepository;
    private final GrupoRepository grupoRepository;
    private final UsuarioRepository usuarioRepository;
    private final GeneracionRepository generacionRepository;
    private final MateriaRepository materiaRepository;
    private final CalificacionRepository calificacionRepository;

    public EstudianteService(EstudianteRepository estudianteRepository,
                             GrupoRepository grupoRepository,
                             UsuarioRepository usuarioRepository,
                             GeneracionRepository generacionRepository,
                             MateriaRepository materiaRepository,
                             CalificacionRepository calificacionRepository) {
        this.estudianteRepository = estudianteRepository;
        this.grupoRepository = grupoRepository;
        this.usuarioRepository = usuarioRepository;
        this.generacionRepository = generacionRepository;
        this.materiaRepository = materiaRepository;
        this.calificacionRepository = calificacionRepository;
    }

    @Transactional
    public ResponseEstudianteDTO addEstudiante(RequestEstudianteDTO payload) {
        if (estudianteRepository.findByMatricula(payload.getMatricula()).isPresent()) {
            throw new CustomBadRequestException("El Estudiante con matricula " + payload.getMatricula() + " ya existe");
        }

        Grupo grupo = grupoRepository.findById(payload.getIdGrupo())
                .orElseThrow(() -> new CustomBadRequestException("El Grupo con id " + payload.getIdGrupo() + " no existe"));

        Usuario usuario = usuarioRepository.findById(payload.getIdUsuario())
                .orElseThrow(() -> new CustomBadRequestException("El Usuario con id " + payload.getIdUsuario() + " no existe"));

        if (usuario.getRol() != mx.edu.utez.proyecto1D.model.usuario.RolUsuario.ESTUDIANTE) {
            throw new CustomBadRequestException("El Usuario con id " + payload.getIdUsuario() + " no tiene rol ESTUDIANTE");
        }

        if (estudianteRepository.existsByUsuario_IdUsuario(usuario.getIdUsuario())) {
            throw new CustomBadRequestException("El Usuario con id " + payload.getIdUsuario() + " ya esta ligado a otro estudiante");
        }

        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(payload.getNombre());
        estudiante.setMatricula(payload.getMatricula());
        estudiante.setApellidoPaterno(payload.getApellidoPaterno());
        estudiante.setApellidoMaterno(payload.getApellidoMaterno());
        estudiante.setContacto(payload.getContacto());
        estudiante.setGrupo(grupo);
        estudiante.setUsuario(usuario);
        estudiante.setEstado(EstadoEstudiante.ACTIVO);
        return ResponseEstudianteDTO.from(estudianteRepository.save(estudiante));
    }

    @Transactional(readOnly = true)
    public List<ResponseEstudianteDTO> listar(Long idGrupo, Long idGeneracion, Long idCarrera, EstadoEstudiante estado) {
        List<Long> idsGeneraciones = idCarrera == null ? null : generacionesDeCarrera(idCarrera);
        if (idsGeneraciones != null && idsGeneraciones.isEmpty()) {
            return List.of();
        }

        Specification<Estudiante> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (idGrupo != null) {
                filtros.add(cb.equal(root.get("grupo").get("id"), idGrupo));
            }
            if (idGeneracion != null) {
                filtros.add(cb.equal(root.get("grupo").get("id_generacion"), idGeneracion));
            }
            if (idsGeneraciones != null) {
                filtros.add(root.get("grupo").get("id_generacion").in(idsGeneraciones));
            }
            if (estado != null) {
                filtros.add(cb.equal(root.get("estado"), estado));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };

        return estudianteRepository.findAll(spec, Sort.by("apellidoPaterno", "nombre")).stream()
                .map(ResponseEstudianteDTO::from)
                .toList();
    }

    private List<Long> generacionesDeCarrera(Long idCarrera) {
        return generacionRepository.findAll().stream()
                .filter(g -> g.getCarrera() != null && idCarrera.equals(g.getCarrera().getId()))
                .map(Generacion::getId)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseEstudianteDTO getById(Long id) {
        return ResponseEstudianteDTO.from(buscar(id));
    }

    @Transactional(readOnly = true)
    public ResponseEstudianteDTO getByMatricula(String matricula) {
        Estudiante e = estudianteRepository.findByMatricula(matricula)
                .orElseThrow(() -> new CustomNotFoundException("El Estudiante con matricula " + matricula + " no existe"));
        return ResponseEstudianteDTO.from(e);
    }

    @Transactional
    public ResponseEstudianteDTO modificar(Long id, RequestModificarEstudianteDTO payload) {
        Estudiante e = buscar(id);

        String nuevaMatricula = payload.getMatricula();
        if (nuevaMatricula != null && !nuevaMatricula.isBlank() && !nuevaMatricula.equals(e.getMatricula())) {
            if (estudianteRepository.existsByMatriculaAndIdNot(nuevaMatricula, id)) {
                throw new CustomBadRequestException("La matricula " + nuevaMatricula + " ya pertenece a otro estudiante");
            }
            e.setMatricula(nuevaMatricula);
        }

        e.setNombre(payload.getNombre());
        e.setApellidoPaterno(payload.getApellidoPaterno());
        e.setApellidoMaterno(payload.getApellidoMaterno());
        e.setContacto(payload.getContacto());
        return ResponseEstudianteDTO.from(estudianteRepository.save(e));
    }

    @Transactional
    public ResponseEstudianteDTO cambiarEstado(Long id, EstadoEstudiante estado) {
        Estudiante e = buscar(id);
        e.setEstado(estado);
        return ResponseEstudianteDTO.from(estudianteRepository.save(e));
    }

    @Transactional
    public ResponseEstudianteDTO cambiarGrupo(Long id, Long idGrupo) {
        Estudiante e = buscar(id);
        Grupo g = grupoRepository.findById(idGrupo)
                .orElseThrow(() -> new CustomNotFoundException("El Grupo con id " + idGrupo + " no existe"));
        e.setGrupo(g);
        return ResponseEstudianteDTO.from(estudianteRepository.save(e));
    }

    @Transactional(readOnly = true)
    public ResponseHistorialAcademicoDTO consultarHistorial(Long idEstudiante) {
        Estudiante e = buscar(idEstudiante);
        Grupo g = e.getGrupo();
        if (g == null) {
            throw new CustomBadRequestException("El estudiante no tiene grupo asignado");
        }

        Generacion gen = generacionRepository.findById(g.getId_generacion())
                .orElseThrow(() -> new CustomNotFoundException("La Generacion con id " + g.getId_generacion() + " no existe"));

        Long idCarrera = gen.getCarrera().getId();
        String nombreCarrera = gen.getCarrera().getNombre();
        int cuatrimestreActual = g.getCuatrimestre_actual();

        List<Materia> materiasCarrera = materiaRepository.findByCarrera_Id(idCarrera);
        List<Calificacion> calificaciones = calificacionRepository.findByEstudiante_Id(idEstudiante);

        Map<Long, Map<Integer, Double>> notasPorMateria = new HashMap<>();
        for (Calificacion c : calificaciones) {
            notasPorMateria.computeIfAbsent(c.getMateria().getId(), k -> new HashMap<>())
                    .put(c.getUnidad(), c.getValor());
        }

        Map<Integer, List<Materia>> materiasPorCuatrimestre = materiasCarrera.stream()
                .filter(m -> m.getCuatrimestre() != null && m.getCuatrimestre().intValue() <= cuatrimestreActual)
                .collect(Collectors.groupingBy(m -> m.getCuatrimestre().intValue(), TreeMap::new, Collectors.toList()));

        List<ResponseHistorialAcademicoDTO.CuatrimestreHistorial> historialCuatrimestres = new ArrayList<>();
        List<Double> promediosAprobadosOFinalizados = new ArrayList<>();

        for (Map.Entry<Integer, List<Materia>> entry : materiasPorCuatrimestre.entrySet()) {
            int cuatri = entry.getKey();
            List<ResponseHistorialAcademicoDTO.MateriaHistorial> materiasDto = new ArrayList<>();
            List<Double> promediosDelCuatri = new ArrayList<>();

            for (Materia m : entry.getValue()) {
                Map<Integer, Double> notasMateria = notasPorMateria.getOrDefault(m.getId(), Map.of());
                Map<Integer, Double> mapaUnidades = new LinkedHashMap<>();
                double suma = 0.0;
                int capturadas = 0;

                for (int u = 1; u <= m.getUnidades(); u++) {
                    Double val = notasMateria.get(u);
                    mapaUnidades.put(u, val);
                    if (val != null) {
                        suma += val;
                        capturadas++;
                    }
                }

                Double promedioMateria = null;
                String estatus;
                if (capturadas == m.getUnidades() && m.getUnidades() > 0) {
                    promedioMateria = Math.round((suma / m.getUnidades()) * 100.0) / 100.0;
                    estatus = promedioMateria >= CALIFICACION_APROBATORIA ? "APROBADA" : "REPROBADA";
                    promediosDelCuatri.add(promedioMateria);
                    promediosAprobadosOFinalizados.add(promedioMateria);
                } else if (capturadas > 0 || cuatri == cuatrimestreActual) {
                    estatus = "CURSANDO";
                } else {
                    estatus = "PENDIENTE";
                }

                String profesor = m.getProfesor() != null
                        ? m.getProfesor().getNombre() + " " + m.getProfesor().getApellido()
                        : null;

                materiasDto.add(new ResponseHistorialAcademicoDTO.MateriaHistorial(
                        m.getId(),
                        m.getNombre(),
                        profesor,
                        m.getUnidades(),
                        mapaUnidades,
                        promedioMateria,
                        estatus
                ));
            }

            Double promedioCuatri = promediosDelCuatri.isEmpty()
                    ? null
                    : Math.round((promediosDelCuatri.stream().mapToDouble(Double::doubleValue).average().orElse(0.0)) * 100.0) / 100.0;

            historialCuatrimestres.add(new ResponseHistorialAcademicoDTO.CuatrimestreHistorial(
                    cuatri,
                    promedioCuatri,
                    materiasDto
            ));
        }

        Double promedioGeneral = promediosAprobadosOFinalizados.isEmpty()
                ? null
                : Math.round((promediosAprobadosOFinalizados.stream().mapToDouble(Double::doubleValue).average().orElse(0.0)) * 100.0) / 100.0;

        return new ResponseHistorialAcademicoDTO(
                ResponseEstudianteDTO.from(e),
                nombreCarrera,
                gen.getNombre(),
                cuatrimestreActual,
                promedioGeneral,
                historialCuatrimestres
        );
    }

    private Estudiante buscar(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El Estudiante con id " + id + " no existe"));
    }
}