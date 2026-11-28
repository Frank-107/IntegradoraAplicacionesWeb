package mx.edu.utez.proyecto1D.dto.grupo;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestGrupoDTO {

    @NotNull(message = "El id de la generacion es obligatorio")
    private Long idGeneracion;

    @NotNull(message = "La letra del grupo es obligatoria")
    private Character letra;

    @NotNull(message = "El cuatrimestre actual es obligatorio")
    @Min(value = 1, message = "El cuatrimestre debe ser mayor o igual a 1")
    private Integer cuatrimestreActual;

    // Opcional: 'A' (activo) o 'I' (inactivo). Si no viene, se guarda 'A'.
    private Character estado;
}