package mx.edu.utez.proyecto1D.dto.materia;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateMateriaDTO {

    @NotNull(message = "El id del profesor es obligatorio")
    private Long idProfesor;

    @NotNull(message = "El id de la carrera es obligatorio")
    private Long idCarrera;

    @NotBlank(message = "El nombre de la materia es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;

    @NotNull(message = "El cuatrimestre es obligatorio")
    private Short cuatrimestre;

    @NotNull(message = "El número de unidades es obligatorio")
    @Min(value = 1, message = "Debe haber al menos 1 unidad")
    private Integer unidades;
}