package mx.edu.utez.proyecto1D.dto.estudiante;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestCambiarEstadoDTO {

    @NotNull(message = "el estado es requerido (ACTIVO, BAJA o EGRESADO)")
    private EstadoEstudiante estado;
}