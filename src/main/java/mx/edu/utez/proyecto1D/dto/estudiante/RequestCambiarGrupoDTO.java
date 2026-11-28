package mx.edu.utez.proyecto1D.dto.estudiante;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestCambiarGrupoDTO {

    @NotNull(message = "el id del grupo es requerido")
    private Long idGrupo;
}