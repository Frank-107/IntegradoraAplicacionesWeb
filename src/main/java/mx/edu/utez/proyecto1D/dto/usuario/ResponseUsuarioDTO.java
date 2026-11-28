package mx.edu.utez.proyecto1D.dto.usuario;

import mx.edu.utez.proyecto1D.model.usuario.EstadoUsuario;
import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;
import mx.edu.utez.proyecto1D.model.usuario.Usuario;

public record ResponseUsuarioDTO(
        Long idUsuario,
        String correo,
        RolUsuario rol,
        EstadoUsuario estado) {

    public static ResponseUsuarioDTO from(Usuario u) {
        return new ResponseUsuarioDTO(u.getIdUsuario(), u.getCorreo(), u.getRol(), u.getEstado());
    }
}
