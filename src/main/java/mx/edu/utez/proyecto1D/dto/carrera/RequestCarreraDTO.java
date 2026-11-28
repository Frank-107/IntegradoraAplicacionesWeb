package mx.edu.utez.proyecto1D.dto.carrera;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RequestCarreraDTO {

    @NotBlank(message = "El nombre de la carrera es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;

    @NotBlank(message = "La clave de la carrera es obligatoria")
    @Size(max = 15, message = "La clave no puede exceder 15 caracteres")
    private String clave;

    @NotNull(message = "La cantidad de cuatrimestres es obligatoria")
    @Min(value = 1, message = "Debe haber al menos 1 cuatrimestre")
    private Integer numCuatrimestres;
}