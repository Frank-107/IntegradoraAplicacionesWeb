package mx.edu.utez.proyecto1D.dto.usuario;

import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;

public record ResponseLoginDTO(
        Long idUsuario,
        String correo,
        RolUsuario rol,
        Long idProfesor,
        Long idEstudiante) {
}
