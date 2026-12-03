package mx.edu.utez.proyecto1D.dto.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.proyecto1D.model.usuario.RolUsuario;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestUsuarioDTO {

    @NotBlank(message = "el correo es requerido")
    @Email(message = "el correo no tiene un formato valido")
    @Size(max = 100, message = "el correo no puede ser mayor a 100 caracteres")
    private String correo;

    @NotBlank(message = "la contrasena es requerida")
    @Size(min = 6, max = 50, message = "la contrasena debe tener entre 6 y 50 caracteres")
    private String contrasena;

    @NotNull(message = "el rol es requerido (ADMIN, PROFESOR o ESTUDIANTE)")
    private RolUsuario rol;
}
