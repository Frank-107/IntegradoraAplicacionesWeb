package mx.edu.utez.proyecto1D.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestLoginDTO {

    @NotBlank(message = "el correo es requerido")
    private String correo;

    @NotBlank(message = "la contrasena es requerida")
    private String contrasena;
}
