package mx.edu.utez.proyecto1D.service.profesor;

import jakarta.transaction.Transactional;
import mx.edu.utez.proyecto1D.dto.RequestProfesorDTO;
import mx.edu.utez.proyecto1D.dto.UpdateProfesorDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.profesor.Profesor;
import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;
import mx.edu.utez.proyecto1D.model.usuario.Usuario;
import mx.edu.utez.proyecto1D.repository.profesor.ProfesorRepository;
import mx.edu.utez.proyecto1D.repository.usuario.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ProfesorService {

    private final ProfesorRepository profesorRepository;
    private final UsuarioRepository usuarioRepository;

    public ProfesorService(ProfesorRepository profesorRepository, UsuarioRepository usuarioRepository) {
        this.profesorRepository = profesorRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public Profesor addProfesor(RequestProfesorDTO payload) {
        Usuario usuario = usuarioRepository.findById(payload.getIdUsuario())
                .orElseThrow(() -> new CustomNotFoundException("El Usuario con id " + payload.getIdUsuario() + " no existe"));

        if (usuario.getRol() != RolUsuario.PROFESOR) {
            throw new CustomBadRequestException("El usuario debe tener el rol PROFESOR para asignarse a un docente");
        }

        if (profesorRepository.existsByUsuario_IdUsuario(payload.getIdUsuario())) {
            throw new CustomBadRequestException("El usuario ya está ligado a otro profesor");
        }

        Profesor profesor = new Profesor();
        profesor.setUsuario(usuario);
        profesor.setNombre(payload.getNombre().trim());
        profesor.setApellido(payload.getApellido().trim());
        profesor.setTelefono(payload.getTelefono());

        return profesorRepository.save(profesor);
    }

    public List<Profesor> findAll() {
        return profesorRepository.findAll();
    }

    public Profesor getById(Long id) {
        return profesorRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El Profesor con id " + id + " no existe"));
    }

    public Profesor update(Long id, UpdateProfesorDTO payload) {
        Profesor profesor = profesorRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El Profesor con id " + id + " no existe"));

        profesor.setNombre(payload.getNombre().trim());
        profesor.setApellido(payload.getApellido().trim());
        profesor.setTelefono(payload.getTelefono());

        return profesorRepository.save(profesor);
    }
}