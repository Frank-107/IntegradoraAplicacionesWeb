package mx.edu.utez.proyecto1D.dto.materia;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestCambiarProfesorMateriaDTO {

    @NotNull(message = "El id del profesor es obligatorio")
    private Long idProfesor;
}