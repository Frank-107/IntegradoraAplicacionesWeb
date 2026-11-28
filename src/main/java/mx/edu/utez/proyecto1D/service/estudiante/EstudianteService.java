package mx.edu.utez.proyecto1D.service.estudiante;

import mx.edu.utez.proyecto1D.dto.estudiante.RequestEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.RequestModificarEstudianteDTO;
import mx.edu.utez.proyecto1D.dto.estudiante.ResponseEstudianteDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.GrupoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstudianteService {

    private final EstudianteRepository estudianteRepository;
    private final GrupoRepository grupoRepository;

    public EstudianteService(EstudianteRepository estudianteRepository, GrupoRepository grupoRepository) {
        this.estudianteRepository = estudianteRepository;
        this.grupoRepository = grupoRepository;
    }

    public Estudiante addEstudiante(RequestEstudianteDTO payload) {
        if (estudianteRepository.findByMatricula(payload.getMatricula()).isPresent()) {
            throw new CustomBadRequestException("El Estudiante con matricula " + payload.getMatricula() + " ya existe");
        }
        Estudiante estudiante = new Estudiante();
        estudiante.setNombre(payload.getNombre());
        estudiante.setMatricula(payload.getMatricula());
        estudiante.setApellidoPaterno(payload.getApellidoPaterno());
        estudiante.setApellidoMaterno(payload.getApellidoMaterno());
        return estudianteRepository.save(estudiante);
    }

    // S-09
    @Transactional(readOnly = true)
    public ResponseEstudianteDTO getById(Long id) {
        return ResponseEstudianteDTO.from(buscar(id));
    }

    // S-09
    @Transactional(readOnly = true)
    public ResponseEstudianteDTO getByMatricula(String matricula) {
        Estudiante e = estudianteRepository.findByMatricula(matricula)
                .orElseThrow(() -> new CustomNotFoundException("El Estudiante con matricula " + matricula + " no existe"));
        return ResponseEstudianteDTO.from(e);
    }

    // S-10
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

    // S-11
    @Transactional
    public ResponseEstudianteDTO cambiarEstado(Long id, EstadoEstudiante estado) {
        Estudiante e = buscar(id);
        e.setEstado(estado);
        return ResponseEstudianteDTO.from(estudianteRepository.save(e));
    }

    // S-12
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