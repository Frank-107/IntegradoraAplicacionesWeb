package mx.edu.utez.proyecto1D.dto.grupo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestModificarGrupoDTO {

    @NotBlank(message = "La letra del grupo es obligatoria")
    @Pattern(regexp = "^[A-Za-z]$", message = "La letra debe ser una sola letra (A, B, C...)")
    private String letra;
}