package mx.edu.utez.proyecto1D.dto.estudiante;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestEstudianteDTO {

    @NotBlank(message = "el nombre es requerido")
    @Size(max = 50, message = "el nombre no puede ser mayor a 50 caracteres")
    private String nombre;

    @NotBlank(message = "la matricula es requerida")
    @Size(max = 10, message = "la matricula no puede ser mayor a 10 caracteres")
    private String matricula;

    @NotBlank(message = "el apellido paterno es requerido")
    @Size(max = 50, message = "el apellido paterno no puede ser mayor a 50 caracteres")
    private String apellidoPaterno;

    @Size(max = 50, message = "el apellido materno no puede ser mayor a 50 caracteres")
    private String apellidoMaterno;

    @Size(max = 100, message = "el contacto no puede ser mayor a 100 caracteres")
    private String contacto;

    @NotNull(message = "el id del grupo es requerido")
    private Long idGrupo;

    @NotNull(message = "el id del usuario es requerido")
    private Long idUsuario;
}
