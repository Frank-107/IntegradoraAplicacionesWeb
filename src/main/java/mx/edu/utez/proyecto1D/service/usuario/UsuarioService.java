package mx.edu.utez.proyecto1D.service.usuario;

import jakarta.persistence.criteria.Predicate;
import mx.edu.utez.proyecto1D.dto.usuario.RequestModificarUsuarioDTO;
import mx.edu.utez.proyecto1D.dto.usuario.RequestUsuarioDTO;
import mx.edu.utez.proyecto1D.dto.usuario.ResponseUsuarioDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.usuario.EstadoUsuario;
import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;
import mx.edu.utez.proyecto1D.model.usuario.Usuario;
import mx.edu.utez.proyecto1D.repository.usuario.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ResponseUsuarioDTO crear(RequestUsuarioDTO payload) {
        String correo = payload.getCorreo().trim();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new CustomBadRequestException("El correo " + correo + " ya esta registrado");
        }
        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(payload.getContrasena()));
        usuario.setRol(payload.getRol());
        usuario.setEstado(EstadoUsuario.ACTIVO);
        return ResponseUsuarioDTO.from(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public List<ResponseUsuarioDTO> listar(RolUsuario rol, EstadoUsuario estado) {
        Specification<Usuario> spec = (root, query, cb) -> {
            List<Predicate> filtros = new ArrayList<>();
            if (rol != null) {
                filtros.add(cb.equal(root.get("rol"), rol));
            }
            if (estado != null) {
                filtros.add(cb.equal(root.get("estado"), estado));
            }
            return cb.and(filtros.toArray(new Predicate[0]));
        };
        return usuarioRepository.findAll(spec, Sort.by("idUsuario")).stream()
                .map(ResponseUsuarioDTO::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseUsuarioDTO getById(Long id) {
        return ResponseUsuarioDTO.from(buscar(id));
    }

    @Transactional
    public ResponseUsuarioDTO modificar(Long id, RequestModificarUsuarioDTO payload) {
        Usuario usuario = buscar(id);
        String correo = payload.getCorreo().trim();
        if (usuarioRepository.existsByCorreoAndIdUsuarioNot(correo, id)) {
            throw new CustomBadRequestException("El correo " + correo + " ya pertenece a otro usuario");
        }
        usuario.setCorreo(correo);
        usuario.setRol(payload.getRol());
        return ResponseUsuarioDTO.from(usuarioRepository.save(usuario));
    }

    @Transactional
    public ResponseUsuarioDTO cambiarEstado(Long id, EstadoUsuario estado) {
        Usuario usuario = buscar(id);
        usuario.setEstado(estado);
        return ResponseUsuarioDTO.from(usuarioRepository.save(usuario));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("El Usuario con id " + id + " no existe"));
    }
}
