package mx.edu.utez.proyecto1D.dto.calificacion;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestCalificacionDTO {

    @NotNull(message = "el id del profesor es requerido")
    private Long idProfesor;

    @NotNull(message = "el id del estudiante es requerido")
    private Long idEstudiante;

    @NotNull(message = "el id de la materia es requerido")
    private Long idMateria;

    @NotNull(message = "la unidad es requerida")
    private Integer unidad;

    @NotNull(message = "el valor es requerido")
    private Double valor;
}