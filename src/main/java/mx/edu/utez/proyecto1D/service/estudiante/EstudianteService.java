package mx.edu.utez.proyecto1D.service.estudiante;

import jakarta.persistence.criteria.Predicate;
import mx.edu.utez.proyecto1D.dto.estudiante.RequestEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.RequestModificarEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.ResponseEstudianteDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import mx.edu.utez.proyecto1D.model.generacion.Generacion;
import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;
import mx.edu.utez.proyecto1D.model.usuario.Usuario;
import mx.edu.utez.proyecto1D.repository.UsuarioRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import mx.edu.utez.proyecto1D.repository.generacion.GeneracionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final GrupoRepository grupoRepository;
    private final UsuarioRepository usuarioRepository;
    private final GeneracionRepository generacionRepository;

    public EstudianteService(EstudianteRepository estudianteRepository,
                             GrupoRepository grupoRepository,
                             UsuarioRepository usuarioRepository,
                             GeneracionRepository generacionRepository) {
        this.estudianteRepository = estudianteRepository;
        this.grupoRepository = grupoRepository;
        this.usuarioRepository = usuarioRepository;
        this.generacionRepository = generacionRepository;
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

        if (usuario.getRol() != RolUsuario.ESTUDIANTE) {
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
                .map(Generacion::getId_generacion)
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

    private Estudiante buscar(Long id) {
        return estudianteRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El Estudiante con id " + id + " no existe"));
    }
}
