package mx.edu.utez.proyecto1D.service.usuario;

import mx.edu.utez.proyecto1D.dto.usuario.RequestLoginDTO;
import mx.edu.utez.proyecto1D.dto.usuario.ResponseLoginDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.profesor.Profesor;
import mx.edu.utez.proyecto1D.model.usuario.EstadoUsuario;
import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;
import mx.edu.utez.proyecto1D.model.usuario.Usuario;
import mx.edu.utez.proyecto1D.repository.profesor.ProfesorRepository;
import mx.edu.utez.proyecto1D.repository.usuario.UsuarioRepository;
import mx.edu.utez.proyecto1D.repository.estudiante.EstudianteRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final ProfesorRepository profesorRepository;
    private final EstudianteRepository estudianteRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository,
                       ProfesorRepository profesorRepository,
                       EstudianteRepository estudianteRepository,
                       PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.profesorRepository = profesorRepository;
        this.estudianteRepository = estudianteRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public ResponseLoginDTO login(RequestLoginDTO payload) {
        Usuario usuario = usuarioRepository.findByCorreo(payload.getCorreo())
                .orElseThrow(() -> new CustomBadRequestException("Correo o contrasena incorrectos"));

        if (!passwordEncoder.matches(payload.getContrasena(), usuario.getContrasena())) {
            throw new CustomBadRequestException("Correo o contrasena incorrectos");
        }

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {
            throw new CustomBadRequestException("El usuario esta inactivo");
        }

        Long idProfesor = null;
        Long idEstudiante = null;

        if (usuario.getRol() == RolUsuario.PROFESOR) {
            idProfesor = profesorRepository.findFirstByUsuario_IdUsuario(usuario.getIdUsuario())
                    .map(Profesor::getIdProfesor)
                    .orElse(null);
        } else if (usuario.getRol() == RolUsuario.ESTUDIANTE) {
            idEstudiante = estudianteRepository.findFirstByUsuario_IdUsuario(usuario.getIdUsuario())
                    .map(Estudiante::getId)
                    .orElse(null);
        }

        return new ResponseLoginDTO(usuario.getIdUsuario(), usuario.getCorreo(), usuario.getRol(),
                idProfesor, idEstudiante);
    }
}
