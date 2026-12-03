package mx.edu.utez.proyecto1D.dto.usuario;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.proyecto1D.model.usuario.EstadoUsuario;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestCambiarEstadoUsuarioDTO {

    @NotNull(message = "el estado es requerido (ACTIVO o INACTIVO)")
    private EstadoUsuario estado;
}
